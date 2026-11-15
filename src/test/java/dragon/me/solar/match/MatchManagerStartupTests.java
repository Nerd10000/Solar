package dragon.me.solar.match;

import static org.assertj.core.api.Assertions.assertThat;

import dragon.me.solar.match.player.TeamPlayer;
import dragon.me.solar.match.teams.InMemoryTeam;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class MatchManagerStartupTests {

    @Test
    void startingMembersAreReservedAndReservationIsReleasedWhenMatchIsAdded() {
        MatchManager matchManager = new MatchManager();
        UUID playerId = UUID.randomUUID();
        InMemoryMatch match = match(playerId);

        assertThat(matchManager.reserveStartingMembers(match)).isTrue();
        assertThat(matchManager.isPlayerInAMatch(playerId)).isTrue();

        matchManager.add(match);

        assertThat(matchManager.isPlayerInAMatch(playerId)).isTrue();
        assertThat(matchManager.reserveStartingMembers(match(UUID.randomUUID())))
                .isTrue();
        assertThat(matchManager.reserveStartingMembers(match(playerId))).isFalse();
    }

    private InMemoryMatch match(UUID playerId) {
        InMemoryTeam team = new InMemoryTeam(List.of(TeamPlayer.fromUuid(playerId)), true);
        return new InMemoryMatch(List.of(team), "classic");
    }
}
