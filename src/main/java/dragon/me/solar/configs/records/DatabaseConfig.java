package dragon.me.solar.configs.records;

import org.spongepowered.configurate.objectmapping.ConfigSerializable;

@ConfigSerializable
public record DatabaseConfig(
        String type, String host, int port, String tableName, String username, String password, boolean useSSL) {}
