package dragon.me.solar.queue;

import dragon.me.solar.Solar;
import dragon.me.solar.api.events.QueueJoinEvent;
import dragon.me.solar.api.events.QueueLeaveEvent;
import dragon.me.solar.api.queue.QueueJoinResult;
import dragon.me.solar.hooks.api.queue.QueueImpl;
import dragon.me.solar.match.InMemoryMatch;
import dragon.me.solar.match.MatchService;
import dragon.me.solar.match.player.TeamPlayer;
import dragon.me.solar.match.teams.InMemoryTeam;
import dragon.me.solar.utils.SoundUtils;
import java.util.*;
import java.util.stream.Collectors;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.Bukkit;
import org.bukkit.Sound;
import org.bukkit.entity.Player;

public class QueueService {

    private final QueueManager queueManager;
    private final MatchService matchService;

    public QueueService(QueueManager queueManager, MatchService matchService) {

        this.queueManager = queueManager;
        this.matchService = matchService;
    }

    public boolean isAbleToStart(String queueName) {

        InMemoryQueue queue = queueManager.get(queueName);

        if (queue == null) {
            return false;
        }

        return queue.queue.size() >= (queue.flags.teamSize() * 2);
    }

    public QueueJoinResult joinQueue(UUID playerId, String queueName) {

        InMemoryQueue queue = queueManager.get(queueName);

        if (queue == null) {
            return QueueJoinResult.QUEUE_NOT_FOUND;
        }
        if (!queue.isEnabled) {
            return QueueJoinResult.QUEUE_DISABLED;
        }
        if (matchService.isPlayerInMatchOrStarting(playerId)) {
            Player player = Bukkit.getPlayer(playerId);
            if (player != null) {
                var context = Solar.context();
                String message = context.messageService.language().canTStartMatchDueToConflict();
                context.messageService.send(player, message);
            }
            return QueueJoinResult.PLAYER_IN_MATCH;
        }
        if (queue.queue.contains(playerId)) return QueueJoinResult.PLAYER_ALREADY_QUEUED;

        // Elo requirement
        Player player = Bukkit.getPlayer(playerId);
        int playerElo = Solar.context().cache.getElo(playerId, queueName);

        if (playerElo < queue.flags.minRating()) {

            if (player != null) {
                Solar.context()
                        .messageService
                        .send(
                                player,
                                Solar.context().messageService.language().notEnoughEloForQueue(),
                                Placeholder.parsed("elo", String.valueOf(queue.flags.minRating())));
            }

            return QueueJoinResult.RATING_TOO_LOW;
        }

        QueueJoinEvent joinEvent = new QueueJoinEvent(new QueueImpl(queue), playerId);
        Bukkit.getPluginManager().callEvent(joinEvent);
        if (joinEvent.isCancelled()) {
            return QueueJoinResult.CANCELLED;
        }

        queue.join(playerId);

        if (player != null) {

            Solar.context().queueActionbarService.startActionbar(player, queue);
        }
        startMatch(Bukkit.getPlayer(playerId), queue);
        return QueueJoinResult.JOINED;
    }

    public boolean leaveQueue(UUID playerId, String queueName) {

        InMemoryQueue queue = queueManager.get(queueName);

        if (queue == null) {
            return false;
        }

        boolean wasQueued = queue.inQueue(playerId);
        queue.leave(playerId);

        Player player = Bukkit.getPlayer(playerId);
        if (player != null) {
            Solar.context().queueActionbarService.stopActionbar(player, queue);
        }
        if (wasQueued) {
            Bukkit.getPluginManager().callEvent(new QueueLeaveEvent(new QueueImpl(queue), playerId));
        }
        return wasQueued;
    }

    public void leaveAllQueues(UUID playerId) {

        for (Map.Entry<String, InMemoryQueue> entry : queueManager.queueManagerMap.entrySet()) {
            leaveQueue(playerId, entry.getKey());
        }
    }

    public boolean isPlayerInAQueue(UUID playerId) {

        for (Map.Entry<String, InMemoryQueue> entry : queueManager.queueManagerMap.entrySet()) {

            if (entry.getValue().inQueue(playerId)) {
                return true;
            }
        }
        return false;
    }

    public void startMatch(Player p, InMemoryQueue queue) {

        if (queue != null) {

            if (queue.flags == null || queue.flags.teamSize() < 1) {
                Solar.instance()
                        .getLogger()
                        .warning("Failed to start queue match: invalid team size for " + queue.name);
                return;
            }
            if (!queue.isEnoughForNextMatch(queue.flags.teamSize())) {
                return;
            }
            var kit = Solar.context().kitManager.getKit(queue.kitId);
            String arenaName = kit == null ? null : Solar.context().arenaManager.resolveArenaName("random", kit);

            if (arenaName == null) {
                Solar.instance()
                        .getLogger()
                        .warning("Failed to start queue match: no valid kit or arena is " + "available for "
                                + queue.name);
                queue.queue.forEach(playerId -> {
                    Player player = Bukkit.getPlayer(playerId);
                    if (player != null) {
                        Solar.context()
                                .messageService
                                .send(
                                        player,
                                        Solar.context()
                                                .messageService
                                                .language()
                                                .matchStartFailed());
                    }
                });
                return;
            }

            List<UUID> players = Arrays.asList(queue.getBestParticipants(
                    (queue.flags.teamSize() * 2), Solar.context().cache.getElo(p.getUniqueId(), queue.name)));

            List<List<UUID>> teams = new ArrayList<>();

            for (int i = 0; i < 2; i++) {
                int from = i * queue.flags.teamSize();
                int to = from + queue.flags.teamSize();

                teams.add(new ArrayList<>(players.subList(from, to)));
            }

            players.forEach(player -> {
                Player bukkitPlayer = Bukkit.getPlayer(player);

                if (bukkitPlayer != null) {
                    Solar.context()
                            .messageService
                            .sendTitle(
                                    bukkitPlayer,
                                    Solar.context().messageService.language().matchFound(),
                                    Solar.context().messageService.language().matchFoundSubtitle());

                    SoundUtils.playConfiguredSound(
                            bukkitPlayer,
                            Solar.context()
                                    .configManager
                                    .settingsRecord()
                                    .soundRecords()
                                    .matchFound(),
                            Sound.ENTITY_PLAYER_LEVELUP);
                }
            });
            InMemoryMatch match = new InMemoryMatch(
                    teams.stream()
                            .map(team -> new InMemoryTeam(
                                    team.stream()
                                            .map(uuid -> new TeamPlayer(uuid, true))
                                            .collect(Collectors.toCollection(ArrayList::new)),
                                    true))
                            .collect(Collectors.toCollection(ArrayList::new)),
                    queue.kitId);

            int slot = Solar.context().gridManager.allocate();

            if (slot < 0) {
                Solar.instance().getLogger().warning("Failed to start a queue match: no available grid!");
                queue.requeueAtFront(players);
                for (UUID playerId : players) {
                    Player player = Bukkit.getPlayer(playerId);
                    if (player != null) {
                        Solar.context()
                                .messageService
                                .send(
                                        player,
                                        Solar.context()
                                                .messageService
                                                .language()
                                                .matchStartFailed());
                    }
                }
                return;
            }

            match.setArenaName(arenaName);
            match.setGridSlot(slot);
            match.setMatchSource(queue);

            players.forEach(playerId ->
                    Bukkit.getPluginManager().callEvent(new QueueLeaveEvent(new QueueImpl(queue), playerId)));
            matchService.startMatch(match, false, queue);
        }
    }
}
