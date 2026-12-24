package dragon.me.solar.match;

import com.sk89q.worldedit.math.BlockVector3;
import dragon.me.solar.Solar;
import dragon.me.solar.api.events.MatchCreateEvent;
import dragon.me.solar.api.events.MatchEndEvent;
import dragon.me.solar.api.events.MatchPlayerJoinEvent;
import dragon.me.solar.api.events.MatchPlayerLeaveEvent;
import dragon.me.solar.api.events.MatchRoundEndEvent;
import dragon.me.solar.api.events.MatchRoundStartEvent;
import dragon.me.solar.api.events.MatchStartEvent;
import dragon.me.solar.api.kit.KitFlagKeys;
import dragon.me.solar.arena.ArenaManager;
import dragon.me.solar.arena.GridManager;
import dragon.me.solar.arena.InMemoryArena;
import dragon.me.solar.configs.ConfigManager;
import dragon.me.solar.database.models.kits.KitLayout;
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
import java.util.List;
import java.util.Objects;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.logging.Level;
import org.bukkit.*;
import org.bukkit.command.CommandException;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Item;
import org.bukkit.entity.Player;
import org.bukkit.potion.PotionEffect;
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
        startMatch(match, isFFA, queue, null);
    }

    public void startMatch(
            InMemoryMatch match, boolean isFFA, @Nullable InMemoryQueue queue, @Nullable Runnable onStarted) {
        boolean firstRound = match.getCurrentRound() == 0;
        if (match.getGridSlot() < 0
                || match.getRounds() < 1
                || match.getMembers().isEmpty()
                || match.getTeamList().isEmpty()
                || match.getTeamList().stream()
                        .anyMatch(team -> team.getMembers().isEmpty())
                || (!isFFA && match.getTeamList().size() != 2)) {
            abortMatchStart(match, new IllegalStateException("The match configuration is invalid."));
            return;
        }
        if (firstRound && !matchManager.reserveStartingMembers(match)) {
            abortMatchStart(match, new IllegalStateException("One or more players are already in a match."));
            return;
        }

        match.setStage(MatchStageEnum.STARTING);
        match.setFFA(isFFA);
        match.setCurrentRound(match.getCurrentRound() + 1);

        try {
            InMemoryKit kit = kitManager.getKit(match.getKit());
            if (kit == null) {
                throw new IllegalStateException("No such a kit as '" + match.getKit() + "'!");
            }
            if (match.getArenaName() == null) {
                throw new IllegalStateException("No arena is available for this match.");
            }
            if (firstRound) {
                Bukkit.getPluginManager().callEvent(new MatchCreateEvent(new MatchImpl(match)));
            }
            BlockVector3 center = gridManager.getCenter(match.getGridSlot());
            // On the first round the slot is still empty, so air can be skipped.
            FaweHook.pasteArena(match.getArenaName(), center, firstRound).whenComplete((success, error) -> {
                try {
                    Bukkit.getScheduler()
                            .runTask(
                                    Solar.instance(),
                                    () -> handleArenaPaste(match, kit, isFFA, firstRound, success, error, onStarted));
                } catch (RuntimeException schedulingError) {
                    Solar.instance()
                            .getLogger()
                            .log(
                                    Level.SEVERE,
                                    "Could not schedule match startup for " + match.getUuid(),
                                    schedulingError);
                }
            });
        } catch (RuntimeException error) {
            abortMatchStart(match, error);
        }
    }

    public boolean isPlayerInMatchOrStarting(UUID playerId) {
        return matchManager.isPlayerInAMatch(playerId);
    }

    public boolean restorePendingPlayerState(Player player) {
        return playerStateService.restorePendingFailedStart(player);
    }

    private void handleArenaPaste(
            InMemoryMatch match,
            InMemoryKit kit,
            boolean isFFA,
            boolean firstRound,
            Boolean success,
            Throwable error,
            @Nullable Runnable onStarted) {
        if (match.getStage() != MatchStageEnum.STARTING) return;
        if (error != null || !Boolean.TRUE.equals(success)) {
            abortMatchStart(
                    match,
                    error != null ? error : new IllegalStateException("Arena paste did not complete successfully."));
            return;
        }

        try {
            Solar.context().gateService.prepare(match, gridManager.getCenter(match.getGridSlot()));
            List<TeamPlayer> members = match.getMembers();
            List<CompletableFuture<KitLayout>> layouts = members.stream()
                    .map(member -> kitService.loadLayout(member.uuid(), kit.kitId))
                    .toList();

            CompletableFuture.allOf(layouts.toArray(CompletableFuture[]::new)).whenComplete((ignored, layoutError) -> {
                try {
                    Bukkit.getScheduler()
                            .runTask(
                                    Solar.instance(),
                                    () -> finishMatchStartup(
                                            match, kit, members, layouts, isFFA, firstRound, layoutError, onStarted));
                } catch (RuntimeException schedulingError) {
                    Solar.instance()
                            .getLogger()
                            .log(
                                    Level.SEVERE,
                                    "Could not schedule match setup for " + match.getUuid(),
                                    schedulingError);
                    matchManager.remove(match.getUuid());
                    gridManager.free(match.getGridSlot());
                }
            });
        } catch (RuntimeException layoutLoadError) {
            abortMatchStart(match, layoutLoadError);
        }
    }

    private void finishMatchStartup(
            InMemoryMatch match,
            InMemoryKit kit,
            List<TeamPlayer> members,
            List<CompletableFuture<KitLayout>> layouts,
            boolean isFFA,
            boolean firstRound,
            Throwable layoutError,
            @Nullable Runnable onStarted) {
        if (match.getStage() != MatchStageEnum.STARTING || match.getGridSlot() < 0) return;
        if (layoutError != null) {
            abortMatchStart(match, layoutError);
            return;
        }

        try {
            List<Player> players = members.stream()
                    .map(member -> Bukkit.getPlayer(member.uuid()))
                    .toList();
            if (players.stream().anyMatch(Objects::isNull)) {
                throw new IllegalStateException("A player left before match setup completed.");
            }

            if (firstRound) {
                playerStateService.saveSnapshots(match);

                if (configManager.settingsRecord().enableBetterReplaySupport()
                        && Solar.context().betterReplayHook != null) {
                    Solar.instance().getLogger().info("[DEBUG] Started the replay!");
                    Solar.context().betterReplayHook.startReplay(match);
                }
            }

            for (int i = 0; i < members.size(); i++) {
                Player player = players.get(i);
                kitService.applyLayoutKit(player, kit.kitId, layouts.get(i).join());
                double maxHealth = kit.flags.get(KitFlagKeys.MAX_HEALTH);
                if (maxHealth != 20 && maxHealth != -1) {
                    player.setMaxHealth(maxHealth);
                }
                player.heal(Integer.MAX_VALUE);
                player.setLevel(0);
                player.setExp(0);
                player.setTotalExperience(0);
                player.setFoodLevel(20);
            }

            if (!prepareArena(match, isFFA)) {
                throw new IllegalStateException("Arena preparation failed.");
            }

            clearDroppedItems(match);
            if (firstRound) {
                matchManager.add(match);
                for (TeamPlayer member : members) {
                    Solar.context().queueService.leaveAllQueues(member.uuid());
                }
                MatchImpl apiMatch = new MatchImpl(match);
                Bukkit.getPluginManager().callEvent(new MatchStartEvent(apiMatch));
                members.forEach(member ->
                        Bukkit.getPluginManager().callEvent(new MatchPlayerJoinEvent(apiMatch, member.uuid())));
            }

            Bukkit.getPluginManager().callEvent(new MatchRoundStartEvent(new MatchImpl(match)));
            countdownService.start(match);
            if (onStarted != null) {
                onStarted.run();
            }
        } catch (RuntimeException error) {
            abortMatchStart(match, error);
        }
    }

    private void abortMatchStart(InMemoryMatch match, Throwable error) {
        boolean restored;
        try {
            restored = playerStateService.restoreAfterFailedStart(match);
        } catch (RuntimeException restoreError) {
            restored = false;
            error.addSuppressed(restoreError);
        }

        match.setStage(MatchStageEnum.ENDED);
        matchManager.remove(match.getUuid());

        try {
            cleanupArena(match);
        } catch (RuntimeException cleanupError) {
            error.addSuppressed(cleanupError);
            gridManager.free(match.getGridSlot());
        }

        InMemoryQueue queue = match.getMatchSource();
        if (queue != null) {
            List<UUID> restorablePlayers = match.getMembers().stream()
                    .map(TeamPlayer::uuid)
                    .filter(playerId -> !matchManager.isPlayerInAMatch(playerId))
                    .toList();
            queue.requeueAtFront(restorablePlayers);
            for (UUID playerId : restorablePlayers) {
                Player player = Bukkit.getPlayer(playerId);
                if (player != null) {
                    try {
                        Solar.context().queueActionbarService.startActionbar(player, queue);
                    } catch (RuntimeException actionbarError) {
                        error.addSuppressed(actionbarError);
                    }
                }
            }
        }

        for (TeamPlayer member : match.getMembers()) {
            Player player = Bukkit.getPlayer(member.uuid());
            if (player != null && !matchManager.isPlayerInAMatch(member.uuid())) {
                try {
                    Solar.context()
                            .messageService
                            .send(
                                    player,
                                    Solar.context().messageService.language().matchStartFailed());
                } catch (RuntimeException messageError) {
                    error.addSuppressed(messageError);
                }
            }
        }

        Solar.instance()
                .getLogger()
                .log(
                        Level.SEVERE,
                        "Failed to start match " + match.getUuid() + "; player state restoration was attempted.",
                        error);
        if (restored) {
            match.getSavedInventories().clear();
        }
    }

    private boolean prepareArena(InMemoryMatch match, boolean isFFA) {
        World world = Bukkit.getWorld("arenas");

        if (world == null) {
            Solar.instance().getLogger().severe("Arena world does not exist!");
            return false;
        }

        InMemoryArena arena = arenaManager.getArena(match.getArenaName());

        BlockVector3 center = gridManager.getCenter(match.getGridSlot());

        if (arena == null || arena.spawn1 == null || arena.spawn2 == null) {
            Solar.instance().getLogger().warning("Arena spawn points missing for " + match.getArenaName());
            return false;
        }

        Location team1Spawn = arena.spawn1.toLocation(world, center);
        Location team2Spawn = arena.spawn2.toLocation(world, center);

        if (!isFFA) {
            if (match.getTeamList().size() != 2
                    || !teleportTeam(match.getTeamList().get(0), team1Spawn)
                    || !teleportTeam(match.getTeamList().get(1), team2Spawn)) {
                return false;
            }
        } else {
            if (arena.center == null) {
                Solar.instance().getLogger().severe("FFA center is not configured for " + arena.name);
                return false;
            }

            Location ffaSpawn = arena.center.toLocation(world, center);

            for (InMemoryTeam team : match.getTeamList()) {
                for (TeamPlayer member : team.getMembers()) {
                    Player player = Bukkit.getPlayer(member.uuid());

                    if (player != null) {
                        if (!player.teleport(ffaSpawn)) {
                            return false;
                        }
                        player.setGameMode(GameMode.SURVIVAL);
                    } else {
                        return false;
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
                .info("Starting round " + match.getCurrentRound()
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

    private boolean teleportTeam(InMemoryTeam team, Location location) {
        for (TeamPlayer teamPlayer : team.getMembers()) {
            Player player = Bukkit.getPlayer(teamPlayer.uuid());
            if (player == null || !player.teleport(location)) {
                return false;
            }
            player.setGameMode(GameMode.SURVIVAL);
        }
        return true;
    }

    public void endMatch(InMemoryMatch match, @Nullable InMemoryTeam winner, MatchEndReason reason) {
        if (match.getStage() != MatchStageEnum.ONGOING) {
            return;
        }

        match.setStage(MatchStageEnum.STARTING);
        Solar.context().gateService.close(match);

        if (winner != null) {
            winner.setRoundWins(winner.getRoundWins() + 1);

            Bukkit.getPluginManager().callEvent(new MatchRoundEndEvent(new MatchImpl(match), new TeamImpl(winner)));
        }

        playerStateService.clearInventories(match);
        playerStateService.resetMaxHealth(match);
        resetCombatState(match);

        String winnerName = announcementService.resolveWinnerName(winner);
        announcementService.announceResults(match, winner, winnerName, reason);

        boolean matchFinished = winner != null && winner.getRoundWins() >= match.getRounds();

        if (!matchFinished) {
            if (winner != null) {
                for (String command : configManager.settingsRecord().victoryRoundCommands()) {
                    for (TeamPlayer tp : winner.getMembers()) {
                        Player player = Bukkit.getPlayer(tp.uuid());

                        if (player == null) {
                            continue;
                        }

                        try {
                            Bukkit.dispatchCommand(
                                    Bukkit.getConsoleSender(), command.replace("%player%", player.getName()));
                        } catch (CommandException e) {
                            Solar.instance()
                                    .getLogger()
                                    .warning("An error happened while executing '" + command
                                            + "'. Message: "
                                            + e.getMessage());
                        }
                    }
                }

                for (String command : configManager.settingsRecord().loserRoundCommands()) {
                    for (TeamPlayer tp : match.getMembers()) {
                        if (winner.getMembers().contains(tp)) {
                            continue;
                        }

                        Player player = Bukkit.getPlayer(tp.uuid());

                        if (player == null) {
                            continue;
                        }

                        try {
                            Bukkit.dispatchCommand(
                                    Bukkit.getConsoleSender(), command.replace("%player%", player.getName()));
                        } catch (CommandException e) {
                            Solar.instance()
                                    .getLogger()
                                    .warning("An error happened while executing '" + command
                                            + "'. Message: "
                                            + e.getMessage());
                        }
                    }
                }
            }

            World world = Bukkit.getWorld("arenas");

            if (world != null) {
                BlockVector3 center = gridManager.getCenter(match.getGridSlot());
                int offset = configManager.settingsRecord().arena().offset();

                world
                        .getNearbyEntities(
                                new Location(world, center.x(), center.y(), center.z()), offset, offset, offset)
                        .stream()
                        .filter(entity -> !(entity instanceof Player))
                        .forEach(Entity::remove);
            }

            long delayTicks = Math.max(0L, configManager.settingsRecord().roundDelay()) * 20L;

            Bukkit.getScheduler()
                    .runTaskLater(
                            Solar.instance(),
                            () -> {
                                if (match.getStage() != MatchStageEnum.STARTING) {
                                    return;
                                }

                                startMatch(match, match.isFFA(), match.getMatchSource());
                            },
                            delayTicks);

            return;
        }

        if (configManager.settingsRecord().enableBetterReplaySupport() && Solar.context().betterReplayHook != null) {
            Solar.instance().getLogger().info("[DEBUG] Stopped the replay!");
            Solar.context().betterReplayHook.stopReplay(match);
        }

        long delayTicks = Math.max(0L, configManager.settingsRecord().roundDelay()) * 20L;

        Bukkit.getScheduler()
                .runTaskLater(
                        Solar.instance(),
                        () -> {
                            if (match.getStage() != MatchStageEnum.STARTING) {
                                return;
                            }

                            finishMatch(match, winner, reason);
                        },
                        delayTicks);
    }

    private void resetCombatState(InMemoryMatch match) {
        for (TeamPlayer member : match.getMembers()) {
            Player player = Bukkit.getPlayer(member.uuid());

            if (player == null || player.isDead()) {
                continue;
            }

            for (PotionEffect effect : List.copyOf(player.getActivePotionEffects())) {
                player.removePotionEffect(effect.getType());
            }

            player.setAbsorptionAmount(0);
            player.setHealth(player.getMaxHealth());
            player.setFireTicks(0);
            player.setFreezeTicks(0);
            player.setFallDistance(0);
            player.setArrowsInBody(0);
        }
    }

    public void finishMatch(InMemoryMatch match, InMemoryTeam winner, MatchEndReason reason) {
        if (match.getStage() == MatchStageEnum.ENDED) {
            return;
        }

        match.setStage(MatchStageEnum.ENDED);

        MatchImpl apiMatch = new MatchImpl(match);
        match.getMembers().forEach(member -> Bukkit.getPluginManager()
                .callEvent(new MatchPlayerLeaveEvent(apiMatch, member.uuid())));

        playerStateService.restoreAndTeleport(match);
        playerStateService.resetMaxHealth(match);
        playerStateService.resetSpectators(match);

        dragon.me.solar.api.match.MatchEndReason apiReason =
                switch (reason) {
                    case DEATH -> dragon.me.solar.api.match.MatchEndReason.COMPLETE;
                    case TERMINATED -> dragon.me.solar.api.match.MatchEndReason.TERMINATED;
                    case FORFEIT -> dragon.me.solar.api.match.MatchEndReason.FORFEIT;
                };

        Bukkit.getPluginManager()
                .callEvent(new MatchEndEvent(apiMatch, apiReason, winner == null ? null : new TeamImpl(winner)));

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
                                    .warning("An error happened while executing '" + c
                                            + "'. Message: "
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
                                    .warning("An error happened while executing '" + c
                                            + "'. Message: "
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
                                    .warning("An error happened while executing '" + c
                                            + "'. Message: "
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
                        },
                        20 * 5L);
    }

    public void terminate(InMemoryMatch match) {
        finishMatch(match, null, MatchEndReason.TERMINATED);
    }

    private void cleanupArena(InMemoryMatch match) {
        Solar.context().gateService.close(match);
        int gridSlot = match.getGridSlot();
        String arenaName = match.getArenaName();
        if (gridSlot < 0) {
            return;
        }

        match.setGridSlot(-1);
        if (arenaName != null) {
            BlockVector3 center = gridManager.getCenter(gridSlot);
            FaweHook.clearArena(arenaName, center)
                    .whenComplete((ignored, error) -> Bukkit.getScheduler().runTask(Solar.instance(), () -> {
                        if (error != null) {
                            Solar.instance().getLogger().log(Level.SEVERE, "Could not clear slot " + gridSlot, error);
                            return;
                        }
                        gridManager.free(gridSlot);
                    }));
        } else {
            gridManager.free(gridSlot);
        }
    }
}
