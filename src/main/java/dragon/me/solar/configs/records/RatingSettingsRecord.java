package dragon.me.solar.configs.records;

import org.spongepowered.configurate.objectmapping.ConfigSerializable;
import org.spongepowered.configurate.objectmapping.meta.Setting;

@ConfigSerializable
public record RatingSettingsRecord(
        @Setting("default-elo") int defaultElo,
        @Setting("k-factor") int kFactor,
        @Setting("enable-skill-based-matchmaking") boolean enableSkillBasedMatchMaking) {

    public static final RatingSettingsRecord DEFAULT = new RatingSettingsRecord(1000, 32, false);
}
