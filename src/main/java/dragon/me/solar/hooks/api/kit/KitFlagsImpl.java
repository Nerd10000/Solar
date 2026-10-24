package dragon.me.solar.hooks.api.kit;

import dragon.me.solar.api.kit.KitFlags;
import dragon.me.solar.configs.records.KitFlagsRecord;
import java.util.List;

public class KitFlagsImpl implements KitFlags {

    private final KitFlagsRecord handle;

    public KitFlagsImpl(KitFlagsRecord handle) {
        this.handle = handle;
    }

    @Override
    public float getMaxHealth() {
        return handle.maxHealth();
    }

    @Override
    public boolean hasNaturalRegeneration() {
        return handle.naturalRegeneration();
    }

    @Override
    public boolean hasNaturalSaturation() {
        return handle.naturalSaturation();
    }

    @Override
    public boolean hasHungerLoss() {
        return handle.hungerLoss();
    }

    @Override
    public int getPearlCooldown() {
        return handle.pearlCooldown();
    }

    @Override
    public int getGoldenAppleCooldown() {
        return handle.goldenAppleCooldown();
    }

    @Override
    public int getWindChargeCooldown() {
        return handle.windChargeCooldown();
    }

    @Override
    public boolean hasBlockPlace() {
        return handle.preventBlockPlace();
    }

    @Override
    public boolean hasBlockBreak() {
        return handle.preventBlockBreak();
    }

    @Override
    public boolean hasItemDrop() {
        return handle.preventItemDrop();
    }

    @Override
    public boolean hasPreventMovementBeforeStart() {
        return handle.preventMovementBeforeStart();
    }

    @Override
    public List<String> getMaps() {
        return handle.maps();
    }
}
