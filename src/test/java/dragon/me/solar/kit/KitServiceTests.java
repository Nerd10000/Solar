package dragon.me.solar.kit;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import dragon.me.solar.commands.args.kit.PlayerInventorySnapshot;
import dragon.me.solar.configs.records.KitFlagsRecord;
import dragon.me.solar.database.models.kits.KitEditingSession;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class KitServiceTests {

    private Player player;
    private PlayerInventory inventory;
    private KitManager kitManager;
    private KitService kitService;

    @BeforeEach
    void setUp() {
        player = mock(Player.class);
        inventory = mock(PlayerInventory.class);
        when(player.getInventory()).thenReturn(inventory);
        kitManager = new KitManager();
        kitService = new KitService(kitManager);
    }

    @Test
    void applyKitClearsInventoryAndAppliesKitItemsArmorOffhandAndEffects() {
        PotionEffect existingEffect = mock(PotionEffect.class);
        PotionEffectType existingEffectType = mock(PotionEffectType.class);
        when(existingEffect.getType()).thenReturn(existingEffectType);
        when(player.getActivePotionEffects()).thenReturn(Set.of(existingEffect));
        ItemStack[] contents = new ItemStack[36];
        contents[8] = mock(ItemStack.class);
        contents[27] = mock(ItemStack.class);
        ItemStack[] armor = new ItemStack[4];
        armor[2] = mock(ItemStack.class);
        ItemStack offhand = mock(ItemStack.class);
        PotionEffect kitEffect = mock(PotionEffect.class);
        InMemoryKit kit = new InMemoryKit("pvp", contents, List.of(kitEffect), armor, offhand, KitFlagsRecord.DEFAULT);

        kitService.applyKit(player, kit);

        verify(inventory).clear();
        verify(inventory).setStorageContents(contents);
        verify(inventory).setArmorContents(armor);
        verify(inventory).setItemInOffHand(offhand);
        verify(player).removePotionEffect(existingEffectType);
        verify(player).addPotionEffect(kitEffect);
    }

    @Test
    void applyKitWithNullKitLeavesPlayerStateUnchanged() {
        kitService.applyKit(player, null);

        verifyNoInteractions(player, inventory);
    }

    @Test
    void editingSessionCanBeAddedRetrievedAndRemoved() {
        UUID playerId = UUID.randomUUID();
        PlayerInventorySnapshot snapshot = new PlayerInventorySnapshot(new ItemStack[0], new ItemStack[0], null);
        KitEditingSession session = new KitEditingSession(playerId, "pvp", snapshot);

        kitService.addEditingSession(playerId, session);

        assertThat(kitService.getEditingSession(playerId)).isSameAs(session);

        kitService.removeEditingSession(playerId);

        assertThat(kitService.getEditingSession(playerId)).isNull();
    }

    @Test
    void getKitDelegatesToKitManager() {
        InMemoryKit kit = new InMemoryKit(
                "pvp", new ItemStack[0], List.of(), new ItemStack[0], mock(ItemStack.class), KitFlagsRecord.DEFAULT);
        kitManager.create(kit);

        assertThat(kitService.getKit("pvp")).isSameAs(kit);
        assertThat(kitService.getKit("missing")).isNull();
    }
}
