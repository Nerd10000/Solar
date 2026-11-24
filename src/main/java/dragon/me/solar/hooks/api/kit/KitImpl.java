package dragon.me.solar.hooks.api.kit;

import dragon.me.solar.api.kit.Kit;
import dragon.me.solar.api.kit.KitFlags;
import dragon.me.solar.kit.InMemoryKit;
import java.util.Arrays;
import java.util.List;
import java.util.Collections;
import org.bukkit.inventory.ItemStack;
import org.bukkit.potion.PotionEffect;

public class KitImpl implements Kit {

    private final String name;
    private final List<ItemStack> items;
    private final List<ItemStack> armor;
    private final ItemStack offhand;
    private final List<PotionEffect> effects;
    private final KitFlags flags;

    public KitImpl(InMemoryKit handle) {
        this.name = handle.kitId;
        this.items = copyItems(handle.items);
        this.armor = copyItems(handle.armor);
        this.offhand = handle.offhand == null ? null : handle.offhand.clone();
        this.effects = List.copyOf(handle.effectList);
        this.flags = handle.flags.copy();
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public List<ItemStack> getItems() {
        return copyItems(items);
    }

    @Override
    public List<ItemStack> getArmor() {
        return copyItems(armor);
    }

    @Override
    public ItemStack getOffhand() {
        return offhand == null ? null : offhand.clone();
    }

    @Override
    public List<PotionEffect> getPotionEffects() {
        return effects;
    }

    @Override
    public KitFlags getFlags() {
        return flags.copy();
    }

    private static List<ItemStack> copyItems(ItemStack[] items) {
        return Collections.unmodifiableList(Arrays.stream(items)
                .map(item -> item == null ? null : item.clone())
                .toList());
    }

    private static List<ItemStack> copyItems(List<ItemStack> items) {
        return Collections.unmodifiableList(items.stream()
                .map(item -> item == null ? null : item.clone())
                .toList());
    }
}
