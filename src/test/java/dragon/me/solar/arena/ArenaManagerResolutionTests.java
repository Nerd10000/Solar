package dragon.me.solar.arena;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;

import dragon.me.solar.configs.records.KitFlagsRecord;
import dragon.me.solar.kit.InMemoryKit;
import java.util.List;
import org.bukkit.inventory.ItemStack;
import org.junit.jupiter.api.Test;

class ArenaManagerResolutionTests {

    @Test
    void resolvesRequestedArenaWithoutCaseSensitivity() {
        ArenaManager arenaManager = new ArenaManager();
        arenaManager.create(new InMemoryArena("Desert"));
        InMemoryKit kit = new InMemoryKit(
                "classic",
                new ItemStack[0],
                List.of(),
                new ItemStack[0],
                mock(ItemStack.class),
                new KitFlagsRecord(
                        20, true, true, true, -1, -1, -1, false, false, false, false, true, 3, List.of("desert")));

        assertThat(arenaManager.resolveArenaName("DESERT", kit)).isEqualTo("Desert");
    }
}
