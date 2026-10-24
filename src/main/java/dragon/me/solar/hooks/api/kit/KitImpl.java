package dragon.me.solar.hooks.api.kit;

import dragon.me.solar.api.kit.Kit;
import dragon.me.solar.api.kit.KitFlags;
import dragon.me.solar.kit.InMemoryKit;
import java.util.List;
import org.bukkit.inventory.ItemStack;
import org.bukkit.potion.PotionEffect;

public class KitImpl implements Kit {

    private final InMemoryKit handle;

    public KitImpl(InMemoryKit handle) {
        this.handle = handle;
    }

    @Override
    public String getName() {
        return handle.kitId;
    }

    @Override
    public ItemStack[] getItems() {
        return handle.items;
    }

    @Override
    public ItemStack[] getArmor() {
        return handle.armor;
    }

    @Override
    public ItemStack getOffhand() {
        return handle.offhand;
    }

    @Override
    public List<PotionEffect> getPotionEffects() {
        return handle.effectList;
    }

    @Override
    public KitFlags getKitFlags() {
        return new KitFlagsImpl(handle.flags);
    }
}
