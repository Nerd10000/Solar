package dragon.me.solar.kit;

import dragon.me.solar.api.flags.FlagRegistry;
import dragon.me.solar.api.kit.KitFlagKeys;
import dragon.me.solar.api.kit.KitFlags;
import dragon.me.solar.configs.records.KitFlagsRecord;
import java.util.LinkedHashMap;
import java.util.Map;

/** Bridges Solar's legacy YAML fields to the extensible API flag container. */
public final class KitFlagValues {

    private KitFlagValues() {}

    public static KitFlags fromRecord(KitFlagsRecord record, FlagRegistry registry) {
        KitFlags flags = KitFlags.deserialize(registry, record.customFlags());
        updateBuiltIns(flags, record);
        return flags;
    }

    public static void updateBuiltIns(KitFlags flags, KitFlagsRecord record) {
        flags.set(KitFlagKeys.MAX_HEALTH, (double) record.maxHealth());
        flags.set(KitFlagKeys.NATURAL_REGENERATION, record.naturalRegeneration());
        flags.set(KitFlagKeys.NATURAL_SATURATION, record.naturalSaturation());
        flags.set(KitFlagKeys.HUNGER_LOSS, record.hungerLoss());
        flags.set(KitFlagKeys.PEARL_COOLDOWN, record.pearlCooldown());
        flags.set(KitFlagKeys.GOLDEN_APPLE_COOLDOWN, record.goldenAppleCooldown());
        flags.set(KitFlagKeys.WIND_CHARGE_COOLDOWN, record.windChargeCooldown());
        flags.set(KitFlagKeys.PREVENT_BLOCK_PLACE, record.preventBlockPlace());
        flags.set(KitFlagKeys.PREVENT_BLOCK_BREAK, record.preventBlockBreak());
        flags.set(KitFlagKeys.PREVENT_ITEM_DROP, record.preventItemDrop());
        flags.set(KitFlagKeys.PREVENT_MOVEMENT_BEFORE_START, record.preventMovementBeforeStart());
        flags.set(KitFlagKeys.ALLOW_ITEM_PICKUP, record.allowItemPickup());
        flags.set(KitFlagKeys.COUNTDOWN, record.countdown());
        flags.set(KitFlagKeys.MAPS, record.maps());
    }

    public static KitFlagsRecord toRecord(KitFlags flags) {
        Map<String, String> customFlags = new LinkedHashMap<>(flags.serialize());
        KitFlagKeys.all().forEach(key -> customFlags.remove(key.getId()));

        return new KitFlagsRecord(
                flags.get(KitFlagKeys.MAX_HEALTH).floatValue(),
                flags.get(KitFlagKeys.NATURAL_REGENERATION),
                flags.get(KitFlagKeys.NATURAL_SATURATION),
                flags.get(KitFlagKeys.HUNGER_LOSS),
                flags.get(KitFlagKeys.PEARL_COOLDOWN),
                flags.get(KitFlagKeys.GOLDEN_APPLE_COOLDOWN),
                flags.get(KitFlagKeys.WIND_CHARGE_COOLDOWN),
                flags.get(KitFlagKeys.PREVENT_BLOCK_PLACE),
                flags.get(KitFlagKeys.PREVENT_BLOCK_BREAK),
                flags.get(KitFlagKeys.PREVENT_ITEM_DROP),
                flags.get(KitFlagKeys.PREVENT_MOVEMENT_BEFORE_START),
                flags.get(KitFlagKeys.ALLOW_ITEM_PICKUP),
                flags.get(KitFlagKeys.COUNTDOWN),
                flags.get(KitFlagKeys.MAPS),
                customFlags);
    }
}
