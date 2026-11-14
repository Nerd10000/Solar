package dragon.me.solar.match;

import static org.assertj.core.api.Assertions.assertThat;

import dragon.me.solar.match.player.TeamPlayer;
import dragon.me.solar.match.teams.InMemoryTeam;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class InMemoryMatchTests {

    @Test
    void endsWhenAtMostOneTeamIsAlive() {
        InMemoryTeam aliveTeam = team(UUID.randomUUID(), true);
        InMemoryTeam deadTeam = team(UUID.randomUUID(), false);
        InMemoryMatch match = new InMemoryMatch(List.of(aliveTeam, deadTeam), "classic");

        assertThat(match.shouldEndMatch()).isTrue();

        aliveTeam.setTeamAlive(false);
        assertThat(match.shouldEndMatch()).isTrue();

        InMemoryMatch ongoingMatch =
                new InMemoryMatch(List.of(team(UUID.randomUUID(), true), team(UUID.randomUUID(), true)), "classic");
        assertThat(ongoingMatch.shouldEndMatch()).isFalse();
    }

    @Test
    void identifiesSharedTeamAndMemberTeam() {
        UUID firstMember = UUID.randomUUID();
        UUID teammate = UUID.randomUUID();
        UUID opponent = UUID.randomUUID();
        InMemoryTeam firstTeam =
                new InMemoryTeam(List.of(TeamPlayer.fromUuid(firstMember), TeamPlayer.fromUuid(teammate)), true);
        InMemoryTeam secondTeam = new InMemoryTeam(List.of(TeamPlayer.fromUuid(opponent)), true);
        InMemoryMatch match = new InMemoryMatch(List.of(firstTeam, secondTeam), "classic");

        assertThat(match.onTheSameTeam(firstMember, teammate)).isTrue();
        assertThat(match.onTheSameTeam(firstMember, opponent)).isFalse();
        assertThat(match.getTeamByMember(teammate)).isSameAs(firstTeam);
        assertThat(match.getTeamByMember(UUID.randomUUID())).isNull();
    }

    @Test
    void teamStatusChangesMemberStateAndUpdatesAliveState() {
        UUID firstMember = UUID.randomUUID();
        UUID secondMember = UUID.randomUUID();
        InMemoryTeam team = new InMemoryTeam(
                new ArrayList<>(List.of(TeamPlayer.fromUuid(firstMember), TeamPlayer.fromUuid(secondMember))), true);

        team.setMemberStateTo(false, firstMember);
        team.updateTeamStatus();
        assertThat(team.isTeamAlive()).isTrue();
        assertThat(team.getMembers()).contains(new TeamPlayer(firstMember, false));

        team.setMemberStateTo(false, secondMember);
        team.updateTeamStatus();
        assertThat(team.isTeamAlive()).isFalse();
    }

    private InMemoryTeam team(UUID memberId, boolean isAlive) {
        return new InMemoryTeam(List.of(new TeamPlayer(memberId, isAlive)), isAlive);
    }
}
