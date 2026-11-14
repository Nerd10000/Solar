package dragon.me.solar.match.player;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Set;
import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;
import org.junit.jupiter.api.Test;

class PlayerSnapshotTests {

    @Test
    void restoresZeroLevelAndExperienceProgressAfterFailedMatchStart() {
        Player player = mock(Player.class);
        PlayerInventory inventory = mock(PlayerInventory.class);
        Location location = new Location(null, 1, 2, 3);
        when(player.getInventory()).thenReturn(inventory);
        when(inventory.getStorageContents()).thenReturn(new ItemStack[0]);
        when(inventory.getArmorContents()).thenReturn(new ItemStack[0]);
        when(player.getActivePotionEffects()).thenReturn(Set.of());
        when(player.getLevel()).thenReturn(0);
        when(player.getTotalExperience()).thenReturn(9);
        when(player.getExp()).thenReturn(0.75f);
        when(player.getHealth()).thenReturn(20.0);
        when(player.getMaxHealth()).thenReturn(20.0);
        when(player.getGameMode()).thenReturn(GameMode.SURVIVAL);
        when(player.getLocation()).thenReturn(location);
        when(player.teleport(location)).thenReturn(true);

        PlayerSnapshot.capture(player).restoreBeforeFailedMatch(player);

        verify(player).setLevel(0);
        verify(player).setExp(0.75f);
        verify(player).setTotalExperience(9);
        verify(player).teleport(location);
    }
}
