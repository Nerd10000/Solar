package dragon.me.solar.queue;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class QueueRecoveryTests {

    @Test
    void requeuesFailedMatchParticipantsInTheirOriginalOrder() {
        InMemoryQueue queue = new InMemoryQueue("ranked", "classic");
        UUID first = UUID.randomUUID();
        UUID second = UUID.randomUUID();
        UUID waiting = UUID.randomUUID();
        queue.join(first);
        queue.join(second);
        queue.join(waiting);
        queue.getNextParticipants(2);

        queue.requeueAtFront(List.of(first, second));

        assertThat(queue.queue).containsExactly(first, second, waiting);
    }
}
