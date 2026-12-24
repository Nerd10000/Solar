package dragon.me.solar.config;

import static org.junit.jupiter.api.Assertions.*;

import dragon.me.solar.configs.ConfigLoader;
import dragon.me.solar.configs.records.DatabaseConfig;
import dragon.me.solar.configs.records.SettingsRecord;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.logging.Logger;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class DatabaseConfigTests {
    @TempDir
    Path directory;

    @Test
    void missingDatabaseSectionDefaultsToSqlite() throws Exception {
        Path config = directory.resolve("config.yml");
        Files.writeString(config, "round-delay: 7\n");
        SettingsRecord settings = new ConfigLoader<>(config, SettingsRecord.class, Logger.getAnonymousLogger())
                .load(SettingsRecord.DEFAULTS);
        assertEquals("sqlite", settings.databaseConfig().type());
        assertEquals(7, settings.roundDelay());
    }

    @Test
    void missingAndMixedCaseTypesAreNormalized() {
        assertEquals("sqlite", new DatabaseConfig(null, null, 0, null, null, null, false).type());
        assertEquals("mysql", new DatabaseConfig(" MySQL ", null, 0, null, null, null, false).type());
    }
}
