package dragon.me.solar.configs.records;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import org.spongepowered.configurate.objectmapping.ConfigSerializable;
import org.spongepowered.configurate.objectmapping.meta.Setting;

@ConfigSerializable
public record KitFlagsRecord(
        @Setting("max-health") float maxHealth,
        @Setting("natural-regeneration") boolean naturalRegeneration,
        @Setting("natural-saturation") boolean naturalSaturation,
        @Setting("hunger-loss") boolean hungerLoss,
        @Setting("pearl-cooldown") int pearlCooldown,
        @Setting("golden-apple-cooldown") int goldenAppleCooldown,
        @Setting("windcharge-cooldown") int windChargeCooldown,
        @Setting("prevent-block-place") boolean preventBlockPlace,
        @Setting("prevent-block-break") boolean preventBlockBreak,
        @Setting("prevent-item-drop") boolean preventItemDrop,
        @Setting("prevent-movement-before-start") boolean preventMovementBeforeStart,
        @Setting("allow-item-pickup") boolean allowItemPickup,
        @Setting("countdown") int countdown,

        @Setting("maps") List<String> maps,
        @Setting("custom-flags") Map<String, String> customFlags) {

    public KitFlagsRecord {
        maps = maps == null ? List.of("*") : List.copyOf(maps);
        customFlags = customFlags == null ? Map.of() : Map.copyOf(customFlags);
    }

    public KitFlagsRecord(
            float maxHealth,
            boolean naturalRegeneration,
            boolean naturalSaturation,
            boolean hungerLoss,
            int pearlCooldown,
            int goldenAppleCooldown,
            int windChargeCooldown,
            boolean preventBlockPlace,
            boolean preventBlockBreak,
            boolean preventItemDrop,
            boolean preventMovementBeforeStart,
            boolean allowItemPickup,
            int countdown,
            List<String> maps) {
        this(
                maxHealth,
                naturalRegeneration,
                naturalSaturation,
                hungerLoss,
                pearlCooldown,
                goldenAppleCooldown,
                windChargeCooldown,
                preventBlockPlace,
                preventBlockBreak,
                preventItemDrop,
                preventMovementBeforeStart,
                allowItemPickup,
                countdown,
                maps,
                Map.of());
    }

    public static final KitFlagsRecord DEFAULT = new KitFlagsRecord(
            20, true, true, true, -1, -1, -1, false, false, false, false, true, 3, new ArrayList<>(List.of("*")));
}
