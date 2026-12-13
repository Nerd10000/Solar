package dragon.me.solar.kit;

import static org.assertj.core.api.Assertions.assertThat;

import dragon.me.solar.api.flags.FlagCodec;
import dragon.me.solar.api.flags.FlagKey;
import dragon.me.solar.api.flags.FlagRegistry;
import dragon.me.solar.api.kit.KitFlagKeys;
import dragon.me.solar.api.kit.KitFlags;
import dragon.me.solar.configs.records.KitFlagsRecord;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

class KitFlagValuesTests {

    @Test
    void preservesLegacySettingsAndAddonDataAcrossPersistenceConversion() {
        FlagRegistry registry = KitFlagKeys.createRegistry();
        FlagKey<Double> customKey = FlagKey.of("test-addon:custom-number", Double.class, 0.0, new FlagCodec<>() {
            @Override
            public String encode(Double value) {
                return value.toString();
            }

            @Override
            public Double decode(String encoded) {
                return Double.valueOf(encoded);
            }
        });
        registry.register(customKey);

        KitFlagsRecord persisted = new KitFlagsRecord(
                18.5f,
                false,
                true,
                false,
                4,
                7,
                2,
                true,
                false,
                true,
                false,
                false,
                3,
                List.of("Desert"),
                Map.of(customKey.getId(), "2.75", "future-addon:opaque", "future-value"));

        KitFlags flags = KitFlagValues.fromRecord(persisted, registry);
        KitFlagsRecord saved = KitFlagValues.toRecord(flags);

        assertThat(saved.maxHealth()).isEqualTo(18.5f);
        assertThat(saved.naturalRegeneration()).isFalse();
        assertThat(saved.pearlCooldown()).isEqualTo(4);
        assertThat(saved.maps()).containsExactly("Desert");
        assertThat(saved.customFlags())
                .containsEntry(customKey.getId(), "2.75")
                .containsEntry("future-addon:opaque", "future-value");
    }

    @Test
    void legacyConstructorStillUsesTheExistingConfigurationFields() {
        KitFlagsRecord record =
                new KitFlagsRecord(20, true, true, true, -1, -1, -1, false, false, false, false, true, 3, List.of("*"));

        assertThat(record.customFlags()).isEmpty();
        assertThat(record.naturalRegeneration()).isTrue();
        assertThat(record.maps()).containsExactly("*");
    }
}
