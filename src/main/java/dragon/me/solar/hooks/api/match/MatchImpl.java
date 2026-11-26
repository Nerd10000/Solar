package dragon.me.solar.hooks.api.match;

import dragon.me.solar.api.match.Match;
import dragon.me.solar.api.match.MatchState;
import dragon.me.solar.api.team.Team;
import dragon.me.solar.match.InMemoryMatch;
import dragon.me.solar.match.player.TeamPlayer;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

public class MatchImpl implements Match {

    private final UUID id;
    private final MatchState state;
    private final List<UUID> players;
    private final String kit;
    private final String arena;
    private final List<UUID> spectators;
    private final int roundsToWin;
    private final int currentRound;
    private final boolean freeForAll;
    private final long startTimeMillis;
    private final List<Team> teams;

    public MatchImpl(InMemoryMatch handle) {
        this.id = handle.getUuid();
        this.state = switch (handle.getStage()) {
            case STARTING -> MatchState.STARTING;
            case ONGOING -> MatchState.ONGOING;
            case ENDED -> MatchState.ENDED;
        };
        this.players = handle.getMembers().stream().map(TeamPlayer::uuid).toList();
        this.kit = Objects.requireNonNull(handle.getKit(), "Match kit");
        this.arena = Objects.requireNonNull(handle.getArenaName(), "Match arena");
        this.spectators = List.copyOf(handle.getSpectatorList());
        this.roundsToWin = handle.getRounds();
        this.currentRound = handle.getCurrentRound();
        this.freeForAll = handle.isFFA();
        this.startTimeMillis = handle.getStartMillis();
        this.teams = handle.getTeamList().stream().<Team>map(TeamImpl::new).toList();
    }

    @Override
    public UUID getId() {
        return id;
    }

    @Override
    public MatchState getState() {
        return state;
    }

    @Override
    public List<UUID> getPlayers() {
        return players;
    }

    @Override
    public String getKit() {
        return kit;
    }

    @Override
    public String getArena() {
        return arena;
    }

    @Override
    public List<UUID> getSpectators() {
        return spectators;
    }

    @Override
    public int getRoundsToWin() {
        return roundsToWin;
    }

    @Override
    public int getCurrentRound() {
        return currentRound;
    }

    @Override
    public boolean getFreeForAll() {
        return freeForAll;
    }

    @Override
    public long getStartTimeMillis() {
        return startTimeMillis;
    }

    @Override
    public List<Team> getTeams() {
        return teams;
    }
}
