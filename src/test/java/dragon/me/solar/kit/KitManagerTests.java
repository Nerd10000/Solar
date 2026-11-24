package dragon.me.solar.kit;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;

import dragon.me.solar.api.kit.KitFlagKeys;
import dragon.me.solar.configs.records.KitFlagsRecord;
import dragon.me.solar.configs.records.KitRecord;
import dragon.me.solar.configs.records.KitsRecord;
import java.util.List;
import java.util.Map;
import org.bukkit.inventory.ItemStack;
import org.junit.jupiter.api.Test;

class KitManagerTests {

    @Test
    void createRejectsDuplicateKitIdsWithoutReplacingExistingKit() {
        KitManager manager = new KitManager();
        InMemoryKit original = kit("pvp");
        InMemoryKit duplicate = kit("pvp");

        assertThat(manager.create(original)).isTrue();
        assertThat(manager.create(duplicate)).isFalse();
        assertThat(manager.getKit("pvp")).isSameAs(original);
    }

    @Test
    void createAndGetReturnNullForUnknownKit() {
        KitManager manager = new KitManager();
        InMemoryKit kit = kit("pvp");

        assertThat(manager.getKit("missing")).isNull();
        manager.create(kit);
        assertThat(manager.getKit("pvp")).isSameAs(kit);
    }

    @Test
    void loadCreatesKitsFromRecords() {
        ItemStack item = mock(ItemStack.class);
        ItemStack boot = mock(ItemStack.class);
        ItemStack offhand = mock(ItemStack.class);
        ItemStack[] items = {item};
        ItemStack[] armor = {boot};
        KitRecord record = new KitRecord("pvp", List.of(), items, armor, offhand, KitFlagsRecord.DEFAULT);
        KitManager manager = new KitManager();

        manager.load(new KitsRecord(Map.of("pvp", record)));

        InMemoryKit loaded = manager.getKit("pvp");
        assertThat(loaded).isNotNull();
        assertThat(loaded.kitId).isEqualTo("pvp");
        assertThat(loaded.items).containsExactly(item);
        assertThat(loaded.armor).containsExactly(boot);
        assertThat(loaded.offhand).isSameAs(offhand);
        assertThat(loaded.flags.get(KitFlagKeys.MAX_HEALTH)).isEqualTo(20.0);
        assertThat(loaded.flags.get(KitFlagKeys.NATURAL_REGENERATION)).isTrue();
    }

    @Test
    void getKitsReturnsAnImmutableSnapshot() {
        KitManager manager = new KitManager();
        InMemoryKit kit = kit("pvp");
        manager.create(kit);

        Map<String, InMemoryKit> kits = manager.getKits();

        assertThat(kits).containsEntry("pvp", kit);
        assertThatThrownBy(() -> kits.put("other", kit)).isInstanceOf(UnsupportedOperationException.class);
        assertThat(manager.getKit("other")).isNull();
    }

    private InMemoryKit kit(String id) {
        return new InMemoryKit(
                id, new ItemStack[0], List.of(), new ItemStack[0], mock(ItemStack.class), KitFlagsRecord.DEFAULT);
    }
}
