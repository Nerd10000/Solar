package dragon.me.solar.configs.records;

import org.spongepowered.configurate.objectmapping.ConfigSerializable;

@ConfigSerializable
public record DatabaseConfig(
        String type, String host, int port, String tableName, String username, String password, boolean useSSL) {

    public static final DatabaseConfig DEFAULTS =
            new DatabaseConfig("sqlite", "localhost", 3306, "solar", "root", "", false);

    public DatabaseConfig {
        if (type == null || type.isBlank()) {
            type = "sqlite";
        } else {
            type = type.trim().toLowerCase(java.util.Locale.ROOT);
        }
    }
}
