package dragon.me.solar.api.kit;

import java.util.List;
import org.bukkit.inventory.ItemStack;
import org.bukkit.potion.PotionEffect;

public interface Kit {

    String getName();

    ItemStack[] getItems();

    ItemStack[] getArmor();

    ItemStack getOffhand();

    List<PotionEffect> getPotionEffects();

    KitFlags getKitFlags();
}
