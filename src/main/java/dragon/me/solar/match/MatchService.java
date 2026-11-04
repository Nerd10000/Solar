package dragon.me.solar.match;

import com.sk89q.worldedit.math.BlockVector3;
import dragon.me.solar.Solar;
import dragon.me.solar.api.events.MatchEndEvent;
import dragon.me.solar.api.events.MatchRoundEndEvent;
import dragon.me.solar.api.events.MatchRoundStartEvent;
import dragon.me.solar.api.events.MatchStartEvent;
import dragon.me.solar.arena.ArenaManager;
import dragon.me.solar.arena.GridManager;
import dragon.me.solar.arena.InMemoryArena;
import dragon.me.solar.configs.ConfigManager;
import dragon.me.solar.hooks.FaweHook;
import dragon.me.solar.hooks.api.match.MatchImpl;
import dragon.me.solar.hooks.api.match.TeamImpl;
import dragon.me.solar.kit.InMemoryKit;
import dragon.me.solar.kit.KitManager;
import dragon.me.solar.kit.KitService;
import dragon.me.solar.match.player.TeamPlayer;
import dragon.me.solar.match.ratings.RatingService;
import dragon.me.solar.match.teams.InMemoryTeam;
import dragon.me.solar.match.utils.MatchEndReason;
import dragon.me.solar.match.utils.MatchStageEnum;
import dragon.me.solar.queue.InMemoryQueue;
import java.util.Objects;
import java.util.logging.Level;
import org.bukkit.*;
import org.bukkit.command.CommandException;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Item;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.Nullable;

public class MatchService {

    private final MatchManager matchManager;
    private final GridManager gridManager;
    private final ConfigManager configManager;
    private final KitManager kitManager;
    private final KitService kitService;
    private final MatchPlayerStateService playerStateService;
    private final MatchAnnouncementService announcementService;
    private final MatchCountdownService countdownService;
    private final ArenaManager arenaManager;

    public MatchService(
            MatchManager matchManager,
            GridManager gridManager,
            ConfigManager configManager,
            KitManager kitManager,
            KitService kitService,
            MatchPlayerStateService playerStateService,
            MatchAnnouncementService announcementService,
            MatchCountdownService countdownService,
            ArenaManager arenaManager) {
        this.matchManager = matchManager;
        this.gridManager = gridManager;
        this.configManager = configManager;
        this.kitManager = kitManager;
        this.kitService = kitService;
        this.playerStateService = playerStateService;
        this.announcementService = announcementService;
        this.countdownService = countdownService;
        this.arenaManager = arenaManager;
    }

    public void startMatch(InMemoryMatch match, boolean isFFA, @Nullable InMemoryQueue queue) {
        match.setStage(MatchStageEnum.STARTING);
        match.setFFA(isFFA);
        // Start the next round.
        match.setCurrentRound(match.getCurrentRound() + 1);

        Bukkit.getPluginManager().callEvent(new MatchRoundStartEvent(new MatchImpl(match)));

        BlockVector3 center = gridManager.getCenter(match.getGridSlot());

        FaweHook.pasteArena(match.getArenaName(), center)
                .thenAccept(success -> {
                    Bukkit.getScheduler().runTask(Solar.instance(), () -> {
                        if (!success) {
                            gridManager.free(match.getGridSlot());

                            Solar.instance().getLogger().warning("Failed to paste arena");

                            return;
                        }

                        for (TeamPlayer tp : match.getMembers()) {
                            Solar.context().queueService.leaveAllQueues(tp.uuid());
                        }

                        if (match.getCurrentRound() == 1) {
                            matchManager.add(match);
                            playerStateService.saveSnapshots(match);

                            Bukkit.getPluginManager().callEvent(new MatchStartEvent(new MatchImpl(match)));
                        }

                        validateAndApplyKit(match);

                        if (!prepareArena(match, isFFA)) {
                            return;
                        }
                        clearDroppedItems(match);
                        countdownService.start(match);
                    });
                })
                .exceptionally(throwable -> {
                    Bukkit.getScheduler().runTask(Solar.instance(), () -> {
                        gridManager.free(match.getGridSlot());

                        Solar.instance()
                                .getLogger()
                                .log(Level.SEVERE, "Error while pasting arena " + match.getArenaName(), throwable);
                    });

                    return null;
                });
    }

    private boolean prepareArena(InMemoryMatch match, boolean isFFA) {

        World world = Bukkit.getWorld("arenas");

        if (world == null) {
            gridManager.free(match.getGridSlot());
            Solar.instance().getLogger().severe("Arena world does not exist!");
            return false;
        }

        InMemoryArena arena = arenaManager.getArena(match.getArenaName());

        BlockVector3 center = gridManager.getCenter(match.getGridSlot());

        if (arena == null || arena.spawn1 == null || arena.spawn2 == null) {
            gridManager.free(match.getGridSlot());
            Solar.instance().getLogger().warning("Arena spawn points missing for " + match.getArenaName());
            return false;
        }

        Location team1Spawn = arena.spawn1.toLocation(world, center);
        Location team2Spawn = arena.spawn2.toLocation(world, center);

        if (!isFFA) {

            teleportTeam(match.getTeamList().get(0), team1Spawn);
            teleportTeam(match.getTeamList().get(1), team2Spawn);

        } else {

            if (arena.center == null) {
                Solar.instance().getLogger().severe("FFA center is not configured for " + arena.name);

                gridManager.free(match.getGridSlot());
                return false;
            }

            Location ffaSpawn = arena.center.toLocation(world, center);

            for (InMemoryTeam team : match.getTeamList()) {
                for (TeamPlayer member : team.getMembers()) {
                    Player player = Bukkit.getPlayer(member.uuid());

                    if (player != null) {
                        player.teleport(ffaSpawn);
                        player.setGameMode(GameMode.SURVIVAL);
                    }
                }
            }
        }
        for (InMemoryTeam team : match.getTeamList()) {
            for (TeamPlayer member : team.getMembers()) {
                team.setMemberStateTo(true, member.uuid());
            }

            team.updateTeamStatus();
        }
        Solar.instance()
                .getLogger()
                .info("Starting round "
                        + match.getCurrentRound()
                        + " / FT"
                        + match.getRounds()
                        + " with "
                        + match.getTeamList().size()
                        + " teams.");

        return true;
    }

    private void clearDroppedItems(InMemoryMatch match) {
        World world = Bukkit.getWorld("arenas");

        if (world == null) {
            return;
        }

        BlockVector3 center = gridManager.getCenter(match.getGridSlot());

        int radius = configManager.settingsRecord().arena().offset();
        int minY = world.getMinHeight();
        int maxY = world.getMaxHeight();

        for (Entity entity : world.getNearbyEntities(
                new Location(world, center.x(), center.y(), center.z()), radius, maxY - minY, radius)) {
            if (entity instanceof Item item) {
                item.remove();
            }
        }
    }

    private void teleportTeam(InMemoryTeam team, Location location) {
        for (TeamPlayer teamPlayer : team.getMembers()) {
            Player player = Bukkit.getPlayer(teamPlayer.uuid());
            if (player != null) {
                player.setGameMode(GameMode.SURVIVAL);
                player.teleport(location);
            }
        }
    }

    public void endMatch(InMemoryMatch match, @Nullable InMemoryTeam winner, MatchEndReason reason) {
        if (match.getStage() == MatchStageEnum.ENDED) {
            return;
        }

        if (winner != null) {
            winner.setRoundWins(winner.getRoundWins() + 1);

            Bukkit.getPluginManager().callEvent(new MatchRoundEndEvent(new MatchImpl(match), new TeamImpl(winner)));
        }

        playerStateService.clearInventories(match);
        playerStateService.resetMaxHealth(match);

        String winnerName = announcementService.resolveWinnerName(winner);

        announcementService.announceResults(match, winner, winnerName, reason);

        boolean matchFinished = winner != null && winner.getRoundWins() >= match.getRounds();

        if (!matchFinished) {

            for (String c : configManager.settingsRecord().victoryRoundCommands()) {

                for (TeamPlayer tp : winner.getMembers()) {
                    Player p = Bukkit.getPlayer(tp.uuid());

                    if (p == null) {
                        continue;
                    }

                    try {
                        Bukkit.dispatchCommand(Bukkit.getConsoleSender(), c.replace("%player%", p.getName()));
                    } catch (CommandException e) {
                        Solar.instance()
                                .getLogger()
                                .warning("An error happened while executing '" + c + "'. Message: " + e.getMessage());
                    }
                }
            }

            for (String c : configManager.settingsRecord().loserRoundCommands()) {

                for (TeamPlayer tp : match.getMembers()) {
                    Player p = Bukkit.getPlayer(tp.uuid());

                    if (winner.getMembers().contains(tp)) continue;

                    if (p == null) {
                        continue;
                    }

                    try {
                        Bukkit.dispatchCommand(Bukkit.getConsoleSender(), c.replace("%player%", p.getName()));
                    } catch (CommandException e) {
                        Solar.instance()
                                .getLogger()
                                .warning("An error happened while executing '" + c + "'. Message: " + e.getMessage());
                    }
                }
            }

            InMemoryArena arena = Solar.context().arenaManager.getArena(match.getArenaName());

            Location center = arena.center.toLocation(Bukkit.getWorld("arenas"), arena.getPasteOrigin());
            int offset = Solar.context().configManager.settingsRecord().arena().offset();

            Objects.requireNonNull(Bukkit.getWorld("arenas")).getNearbyEntities(center, offset, offset, offset).stream()
                    .forEach(entity -> {
                        if (entity instanceof Player) {

                        } else {

                            entity.remove();
                        }
                    });

            startMatch(match, match.isFFA(), match.getMatchSource());

            return;
        }

        finishMatch(match, winner, reason);
    }

    public void finishMatch(InMemoryMatch match, InMemoryTeam winner, MatchEndReason reason) {
        match.setStage(MatchStageEnum.ENDED);

        /*
         * The complete match is over.
         *
         * NOW players can be restored and sent back to the lobby.
         */
        playerStateService.restoreAndTeleport(match);
        playerStateService.resetMaxHealth(match);
        playerStateService.resetSpectators(match);

        dragon.me.solar.api.match.MatchEndReason apiReason =
                switch (reason) {
                    case DEATH -> dragon.me.solar.api.match.MatchEndReason.COMPLETE;
                    case TERMINATED -> dragon.me.solar.api.match.MatchEndReason.TERMINATED;
                    case FORFEIT -> dragon.me.solar.api.match.MatchEndReason.FORFEIT;
                };

        Bukkit.getPluginManager().callEvent(new MatchEndEvent(new MatchImpl(match), apiReason, new TeamImpl(winner)));

        for (String c : configManager.settingsRecord().victoryMatchCommands()) {

            if (winner != null) {

                for (TeamPlayer p : winner.getMembers()) {

                    Player player = Bukkit.getPlayer(p.uuid());

                    if (player != null) {

                        try {
                            Bukkit.dispatchCommand(Bukkit.getConsoleSender(), c.replace("%player%", player.getName()));
                        } catch (CommandException e) {
                            Solar.instance()
                                    .getLogger()
                                    .warning("An error happened while executing '" + c + "'. Message: "
                                            + e.getMessage());
                        }
                    }
                }
            }
        }

        /*
         * Update W/L only once for the entire FT X match.
         */
        for (InMemoryTeam team : match.getTeamList()) {

            boolean isWinner = team.equals(winner);

            for (TeamPlayer tp : team.getMembers()) {

                if (isWinner) {
                    for (String c : configManager.settingsRecord().victoryMatchCommands()) {

                        Player p = Bukkit.getPlayer(tp.uuid());

                        if (p == null) {
                            continue;
                        }

                        try {
                            Bukkit.dispatchCommand(Bukkit.getConsoleSender(), c.replace("%player%", p.getName()));
                        } catch (CommandException e) {
                            Solar.instance()
                                    .getLogger()
                                    .warning("An error happened while executing '" + c + "'. Message: "
                                            + e.getMessage());
                        }
                    }
                } else {

                    for (String c : configManager.settingsRecord().loserMatchCommands()) {

                        Player p = Bukkit.getPlayer(tp.uuid());

                        if (p == null) {
                            continue;
                        }

                        try {
                            Bukkit.dispatchCommand(Bukkit.getConsoleSender(), c.replace("%player%", p.getName()));
                        } catch (CommandException e) {
                            Solar.instance()
                                    .getLogger()
                                    .warning("An error happened while executing '" + c + "'. Message: "
                                            + e.getMessage());
                        }
                    }
                }

                Solar.context()
                        .cache
                        .getPlayer(tp.uuid(), match.getKit())
                        .thenCompose(stat -> {
                            if (isWinner) {
                                stat.setWins(stat.getWins() + 1);
                            } else {
                                stat.setLosses(stat.getLosses() + 1);
                            }

                            return Solar.context().databaseManager.updateStats(stat);
                        })
                        .exceptionally(error -> {
                            Solar.instance()
                                    .getLogger()
                                    .log(Level.SEVERE, "Failed to update stats for " + tp.uuid(), error);

                            return null;
                        });
            }
        }

        /*
         * Rating is updated once for the complete match.
         */
        if (match.getTeamList().size() == 2
                && match.getMatchSource() != null
                && !match.getMatchSource().flags.weight().equalsIgnoreCase("None")) {

            InMemoryTeam loser = null;

            for (InMemoryTeam team : match.getTeamList()) {
                if (!team.equals(winner)) {
                    loser = team;
                    break;
                }
            }

            if (loser != null) {
                RatingService.updateRating(winner, loser, match.getMatchSource());
            }
        }

        Bukkit.getScheduler()
                .runTaskLater(
                        Solar.instance(),
                        () -> {
                            cleanupArena(match);
                            match.getSavedInventories().clear();
                            matchManager.remove(match.getUuid());
                            gridManager.free(match.getGridSlot());
                        },
                        20 * 5L);
    }

    public void terminate(InMemoryMatch match) {

        finishMatch(match, null, MatchEndReason.TERMINATED);
    }

    private void validateAndApplyKit(InMemoryMatch match) {
        for (var teamPlayer : match.getMembers()) {
            Player player = Bukkit.getPlayer(teamPlayer.uuid());
            if (player == null) {
                return;
            }
            if (match.getKit() == null) {
                throw new IllegalStateException("Match has no kit!");
            }

            InMemoryKit kit = kitManager.getKit(match.getKit());
            if (kit == null) {
                throw new IllegalStateException("No such a kit as '" + match.getKit() + "'! ");
            }

            kitService.applyLayoutKit(player, kit.kitId);
            if (kit.flags.maxHealth() != 20 && kit.flags.maxHealth() != -1) {
                player.setMaxHealth(kit.flags.maxHealth());
            }
            player.heal(Integer.MAX_VALUE);
            player.setLevel(0);
            player.setFoodLevel(20);
        }
    }

    private void cleanupArena(InMemoryMatch match) {
        int gridSlot = match.getGridSlot();
        String arenaName = match.getArenaName();
        if (gridSlot < 0) {
            return;
        }

        gridManager.free(gridSlot);
        if (arenaName != null) {
            BlockVector3 center = gridManager.getCenter(gridSlot);
            FaweHook.clearArenaSync(arenaName, center);
        }
    }
}
