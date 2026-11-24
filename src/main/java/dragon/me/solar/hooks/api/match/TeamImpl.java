package dragon.me.solar.hooks.api.match;

import dragon.me.solar.Solar;
import dragon.me.solar.api.team.Team;
import dragon.me.solar.api.team.TeamPlayer;
import dragon.me.solar.match.teams.InMemoryTeam;
import java.util.List;
import java.util.UUID;

public class TeamImpl implements Team {

    private final List<TeamPlayer> players;
    private final List<UUID> playerIds;
    private final int roundWins;
    private final boolean alive;

    public TeamImpl(InMemoryTeam handle) {
        this.players = handle.getMembers().stream()
                .<TeamPlayer>map(TeamPlayerImpl::new)
                .toList();
        this.playerIds = handle.getMembers().stream()
                .map(dragon.me.solar.match.player.TeamPlayer::uuid)
                .toList();
        this.roundWins = handle.getRoundWins();
        this.alive = handle.isTeamAlive();
    }

    @Override
    public List<TeamPlayer> getPlayers() {
        return players;
    }

    @Override
    public int getRoundWins() {
        return roundWins;
    }

    @Override
    public boolean getAlive() {
        return alive;
    }

    @Override
    public int ratingFor(String queue) {
        var target = Solar.context().queueManager.get(queue);
        if (target == null) {
            throw new IllegalArgumentException("Unknown queue: " + queue);
        }
        if (target.flags.weight().equalsIgnoreCase("None")) {
            return 0;
        }

        int defaultElo = Solar.context()
                .configManager
                .settingsRecord()
                .ratingSettings()
                .defaultElo();
        int total = playerIds.stream()
                .mapToInt(playerId -> {
                    int elo = Solar.context().cache.getElo(playerId, target.name);
                    return elo == 0 ? defaultElo : elo;
                })
                .sum();
        return playerIds.isEmpty() ? 0 : total / playerIds.size();
    }
}
