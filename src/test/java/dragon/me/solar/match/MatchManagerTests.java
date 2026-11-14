package dragon.me.solar.match;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import dragon.me.solar.match.player.TeamPlayer;
import dragon.me.solar.match.teams.InMemoryTeam;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class MatchManagerTests {

    @Test
    void findsMemberInMatchAndReportsMembership() {
        UUID memberId = UUID.randomUUID();
        InMemoryMatch match = matchWith(memberId);
        MatchManager manager = new MatchManager();
        manager.add(match);

        assertThat(manager.getMatchByMember(memberId)).isSameAs(match);
        assertThat(manager.isPlayerInAMatch(memberId)).isTrue();
        assertThat(manager.getMatchByMember(UUID.randomUUID())).isNull();
    }

    @Test
    void detectsSpectatorsAndRemovesMatchById() {
        UUID spectatorId = UUID.randomUUID();
        InMemoryMatch match = matchWith(UUID.randomUUID());
        match.setSpectatorList(List.of(spectatorId));
        MatchManager manager = new MatchManager();
        manager.add(match);

        assertThat(manager.isSpectatingAlready(spectatorId)).isTrue();
        assertThat(manager.isSpectatingAlready(UUID.randomUUID())).isFalse();

        manager.remove(match.getUuid());

        assertThat(manager.getMatchList()).isEmpty();
        assertThat(manager.isSpectatingAlready(spectatorId)).isFalse();
    }

    @Test
    void matchListIsAnImmutableSnapshot() {
        MatchManager manager = new MatchManager();
        InMemoryMatch match = matchWith(UUID.randomUUID());
        manager.add(match);

        List<InMemoryMatch> matches = manager.getMatchList();

        assertThat(matches).containsExactly(match);
        assertThatThrownBy(matches::clear).isInstanceOf(UnsupportedOperationException.class);
        assertThat(manager.getMatchList()).containsExactly(match);
    }

    private InMemoryMatch matchWith(UUID memberId) {
        InMemoryTeam team = new InMemoryTeam(List.of(TeamPlayer.fromUuid(memberId)), true);
        return new InMemoryMatch(List.of(team), "classic");
    }
}
