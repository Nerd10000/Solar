package dragon.me.solar.queue;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.UUID;
import org.junit.jupiter.api.Test;

class InMemoryQueueTests {

    @Test
    void joinDoesNotAddTheSamePlayerTwice() {
        InMemoryQueue queue = new InMemoryQueue("ranked", "classic");
        UUID playerId = UUID.randomUUID();

        queue.join(playerId);
        queue.join(playerId);

        assertThat(queue.queue).containsExactly(playerId);
        assertThat(queue.inQueue(playerId)).isTrue();
    }

    @Test
    void leaveRemovesOnlyTheRequestedPlayer() {
        InMemoryQueue queue = new InMemoryQueue("ranked", "classic");
        UUID first = UUID.randomUUID();
        UUID second = UUID.randomUUID();
        queue.join(first);
        queue.join(second);

        queue.leave(first);

        assertThat(queue.queue).containsExactly(second);
        assertThat(queue.inQueue(first)).isFalse();
        assertThat(queue.inQueue(second)).isTrue();
    }

    @Test
    void getNextParticipantsReturnsFifoPlayersAndRemovesThem() {
        InMemoryQueue queue = new InMemoryQueue("ranked", "classic");
        UUID first = UUID.randomUUID();
        UUID second = UUID.randomUUID();
        UUID third = UUID.randomUUID();
        queue.join(first);
        queue.join(second);
        queue.join(third);

        UUID[] next = queue.getNextParticipants(2);

        assertThat(next).containsExactly(first, second);
        assertThat(queue.queue).containsExactly(third);
    }

    @Test
    void getNextParticipantsLeavesQueueUnchangedWhenNotEnoughPlayers() {
        InMemoryQueue queue = new InMemoryQueue("ranked", "classic");
        UUID waitingPlayer = UUID.randomUUID();
        queue.join(waitingPlayer);

        assertThat(queue.getNextParticipants(2)).isEmpty();
        assertThat(queue.queue).containsExactly(waitingPlayer);
    }

    @Test
    void matchReadinessUsesTwoTeamsOfRequestedSize() {
        InMemoryQueue queue = new InMemoryQueue("ranked", "classic");
        queue.join(UUID.randomUUID());
        queue.join(UUID.randomUUID());

        assertThat(queue.isEnoughForNextMatch(2)).isFalse();

        queue.join(UUID.randomUUID());
        queue.join(UUID.randomUUID());

        assertThat(queue.isEnoughForNextMatch(2)).isTrue();
    }
}
