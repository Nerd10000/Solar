package dragon.me.solar.arena;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class GridManagerTests {

    @Test
    void freeingASlotTwiceDoesNotAllocateItToTwoMatches() {
        GridManager gridManager = new GridManager(null);

        int firstSlot = gridManager.allocate();
        gridManager.free(firstSlot);
        gridManager.free(firstSlot);

        assertThat(gridManager.allocate()).isEqualTo(firstSlot);
        assertThat(gridManager.allocate()).isNotEqualTo(firstSlot);
    }
}
