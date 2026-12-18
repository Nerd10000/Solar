package dragon.me.solar.hooks.papi;

import dragon.me.solar.Solar;
import dragon.me.solar.match.InMemoryMatch;
import dragon.me.solar.match.player.TeamPlayer;
import dragon.me.solar.match.teams.InMemoryTeam;
import dragon.me.solar.party.InMemoryParty;
import java.time.Duration;
import java.time.Instant;
import java.util.*;
import me.clip.placeholderapi.expansion.PlaceholderExpansion;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class SolarExpansion extends PlaceholderExpansion {

    /** Returned by text placeholders when there is nothing to show. */
    private static final String NONE = "null";

    /** Returned by numeric placeholders when there is no data. */
    private static final String ZERO = "0";

    /** Returned by the winrate placeholder when no games were played. */
    private static final String NO_WINRATE = "0.0%";

    /** Argument meaning "every kit" or "every queue". */
    private static final String ALL = "*";

    /** Token replaced with the requesting player's name. */
    private static final String SELF_TOKEN = "{player}";

    /** Names listed by members/opponents when no limit is given. */
    private static final int DEFAULT_NAME_LIMIT = 1;

    private final Solar instance;

    public SolarExpansion(Solar instance) {
        this.instance = instance;
    }

    @Override
    public @NotNull String getIdentifier() {
        return "solar";
    }

    @Override
    public @NotNull String getAuthor() {
        return "DragonPvp";
    }

    @Override
    public @NotNull String getVersion() {
        return instance.getPluginMeta().getVersion();
    }

    @Override
    public boolean persist() {
        return true;
    }

    @Override
    public @Nullable String onRequest(OfflinePlayer player, @NotNull String params) {
        String[] args = params.split(":");

        if (args.length < 2) {
            return null;
        }

        String type = args[0].toLowerCase(Locale.ROOT);

        switch (type) {
            case "inqueue":
                return handleInQueue(args[1]);

            case "wins":
            case "losses":
            case "elo":
            case "isinqueue":
            case "winrate":
                if (args.length < 3) {
                    return null;
                }
                return handleTargeted(type, args[1], resolveTarget(player, args[2]));

            case "match":
                if (player == null) {
                    return null;
                }
                return handleMatchPlaceholders(player.getUniqueId(), args[1], parseLimit(args));

            case "party":
                if (player == null) {
                    return null;
                }
                return handleParty(player.getUniqueId(), args[1], parseLimit(args));

            default:
                return null;
        }
    }

    private @Nullable OfflinePlayer resolveTarget(@Nullable OfflinePlayer requester, String raw) {
        if (SELF_TOKEN.equals(raw)) {
            return requester;
        }

        String name = raw;
        if (raw.contains(SELF_TOKEN)) {
            if (requester == null || requester.getName() == null) {
                return null;
            }
            name = raw.replace(SELF_TOKEN, requester.getName());
        }

        return Bukkit.getOfflinePlayerIfCached(name);
    }

    private String handleTargeted(String type, String key, @Nullable OfflinePlayer target) {
        if (target == null) {
            if (type.equals("isinqueue")) return "false";
            if (type.equals("winrate")) return NO_WINRATE;
            return ZERO;
        }

        UUID uuid = target.getUniqueId();

        return switch (type) {
            case "wins" -> String.valueOf(totalWins(uuid, key));
            case "losses" -> String.valueOf(totalLosses(uuid, key));
            case "elo" -> handleElo(uuid, key);
            case "isinqueue" -> handleIsInQueue(uuid, key);
            case "winrate" -> handleWinrate(uuid, key);
            default -> null;
        };
    }

    private int parseLimit(String[] args) {
        if (args.length < 3) {
            return DEFAULT_NAME_LIMIT;
        }

        try {
            return Math.max(0, Integer.parseInt(args[2]));
        } catch (NumberFormatException e) {
            return DEFAULT_NAME_LIMIT;
        }
    }

    private String joinLimited(List<String> names, int total, int limit) {
        String joined = String.join(", ", names);
        return total > limit ? joined + "..." : joined;
    }

    private String handleParty(UUID uuid, String arg, int limit) {
        InMemoryParty party = Solar.context().partyManager.getPartyByMember(uuid);
        String key = arg.toLowerCase(Locale.ROOT);

        if (key.equals("inparty")) {
            return String.valueOf(party != null);
        }

        if (party == null) {
            return NONE;
        }

        switch (key) {
            case "leader":
                return nameOf(party.getOwner());
            case "size":
                return String.valueOf(party.getMemberList().size());
            case "max":
                return String.valueOf(party.getMaxMembers());
            case "members":
                List<String> names = party.getMemberList().stream()
                        .limit(limit)
                        .map(this::nameOf)
                        .toList();
                return joinLimited(names, party.getMemberList().size(), limit);
            default:
                return NONE;
        }
    }

    private String nameOf(UUID uuid) {
        String name = Bukkit.getOfflinePlayer(uuid).getName();
        return name != null ? name : NONE;
    }

    //  Match placeholders ( %solar_match:xxxx% )
    private String handleMatchPlaceholders(UUID uuid, String arg, int limit) {
        InMemoryMatch match = Solar.context().matchManager.getMatchForViewer(uuid);
        String key = arg.toLowerCase(Locale.ROOT);

        switch (key) {
            case "active":
                return String.valueOf(match != null);
            case "score":
                return match == null ? ZERO : getScore(match, uuid);
            case "opponent_score":
                return match == null ? ZERO : getOpponentScore(match, uuid);
            default:
                break;
        }

        if (match == null) {
            return NONE;
        }

        switch (key) {
            case "kit":
                return match.getKit();
            case "arena":
                return match.getArenaName();
            case "state":
                return match.getStage().name();
            case "rounds":
                return "FT" + match.getRounds();
            case "round":
                return String.valueOf(match.getCurrentRound());
            case "duration":
                return formatDuration(match.getStartMillis());
            case "opponents":
                return getOpponents(match, uuid, limit);
            default:
                return null;
        }
    }

    private String formatDuration(long startMillis) {
        Duration duration = Duration.between(Instant.ofEpochMilli(startMillis), Instant.now());
        long secs = Math.max(0, duration.getSeconds());

        return String.format(Locale.ROOT, "%02d:%02d", secs / 60, secs % 60);
    }

    private String getOpponents(InMemoryMatch match, UUID uuid, int limit) {
        InMemoryTeam ownTeam = match.getTeamByMember(uuid);
        boolean spectator = match.getSpectatorList().contains(uuid);
        List<String> names = new ArrayList<>();

        for (InMemoryTeam team : match.getTeamList()) {
            if (!spectator && team.equals(ownTeam)) {
                continue;
            }

            for (TeamPlayer tp : team.getMembers()) {
                Player target = Bukkit.getPlayer(tp.uuid());

                if (target != null) {
                    names.add(target.getName());
                }
            }
        }

        return joinLimited(names.stream().limit(limit).toList(), names.size(), limit);
    }

    private String getScore(InMemoryMatch match, UUID uuid) {
        if (match.getSpectatorList().contains(uuid)) {
            if (match.isFFA() || match.getTeamList().isEmpty()) return ZERO;

            return String.valueOf(match.getTeamList().getFirst().getRoundWins());
        }

        InMemoryTeam team = match.getTeamByMember(uuid);

        return team == null ? ZERO : String.valueOf(team.getRoundWins());
    }

    @SuppressWarnings("null")
    private String getOpponentScore(InMemoryMatch match, UUID uuid) {
        boolean spectator = match.getSpectatorList().contains(uuid);

        if (match.isFFA()) {
            InMemoryTeam ownTeam = spectator ? null : match.getTeamByMember(uuid);

            return String.valueOf(match.getTeamList().stream()
                    .filter(team -> ownTeam == null || !team.equals(ownTeam))
                    .mapToInt(InMemoryTeam::getRoundWins)
                    .max()
                    .orElse(0));
        }

        if (spectator) {
            return match.getTeamList().size() < 2
                    ? ZERO
                    : String.valueOf(match.getTeamList().get(1).getRoundWins());
        }

        InMemoryTeam ownTeam = match.getTeamByMember(uuid);

        if (ownTeam == null) return ZERO;

        return match.getTeamList().stream()
                .filter(team -> !team.equals(ownTeam))
                .findFirst()
                .map(team -> String.valueOf(team.getRoundWins()))
                .orElse(ZERO);
    }

    private String handleIsInQueue(UUID uuid, String queue) {
        var queues = Solar.context().queueManager.queueManagerMap;

        if (ALL.equals(queue)) {
            return String.valueOf(queues.values().stream().anyMatch(q -> q.queue.contains(uuid)));
        }

        var queueManager = queues.get(queue);

        return String.valueOf(queueManager != null && queueManager.queue.contains(uuid));
    }

    private String handleInQueue(String queue) {
        var queues = Solar.context().queueManager.queueManagerMap;

        if (ALL.equals(queue)) {
            return String.valueOf(
                    queues.values().stream().mapToInt(q -> q.queue.size()).sum());
        }

        var queueManager = queues.get(queue);

        return queueManager == null ? ZERO : String.valueOf(queueManager.queue.size());
    }

    private int totalWins(UUID uuid, String kit) {
        if (!ALL.equals(kit)) {
            return Solar.context().cache.getWins(uuid, kit);
        }

        int sum = 0;
        for (String kitId : Solar.context().kitManager.getKits().keySet()) {
            sum += Solar.context().cache.getWins(uuid, kitId);
        }
        return sum;
    }

    private int totalLosses(UUID uuid, String kit) {
        if (!ALL.equals(kit)) {
            return Solar.context().cache.getLosses(uuid, kit);
        }

        int sum = 0;
        for (String kitId : Solar.context().kitManager.getKits().keySet()) {
            sum += Solar.context().cache.getLosses(uuid, kitId);
        }
        return sum;
    }

    private String handleElo(UUID uuid, String queue) {
        if (!ALL.equals(queue)) {
            return String.valueOf(Solar.context().cache.getElo(uuid, queue));
        }

        var queueIds = Solar.context().queueManager.queueManagerMap.keySet();

        if (queueIds.isEmpty()) {
            return ZERO;
        }

        int sum = 0;
        for (String queueId : queueIds) {
            sum += Solar.context().cache.getElo(uuid, queueId);
        }

        return String.valueOf(sum / queueIds.size());
    }

    private String handleWinrate(UUID uuid, String kit) {
        int wins = totalWins(uuid, kit);
        int games = wins + totalLosses(uuid, kit);

        if (games == 0) {
            return NO_WINRATE;
        }

        return String.format(Locale.ROOT, "%.2f%%", (double) wins / games * 100);
    }
}
