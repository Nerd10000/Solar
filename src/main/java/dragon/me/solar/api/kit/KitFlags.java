package dragon.me.solar.api.kit;

import java.util.List;

public interface KitFlags {

    float getMaxHealth();

    boolean hasNaturalRegeneration();

    boolean hasNaturalSaturation();

    boolean hasHungerLoss();

    int getPearlCooldown();

    int getGoldenAppleCooldown();

    int getWindChargeCooldown();

    boolean hasBlockPlace();

    boolean hasBlockBreak();

    boolean hasItemDrop();

    boolean hasPreventMovementBeforeStart();

    List<String> getMaps();
}
