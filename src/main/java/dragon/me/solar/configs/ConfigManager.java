package dragon.me.solar.configs;

import dragon.me.solar.Solar;
import dragon.me.solar.configs.records.*;
import java.nio.file.Path;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.spongepowered.configurate.ConfigurateException;

public class ConfigManager {

    private LanguageRecord languageRecord;
    private SettingsRecord settingsRecord;
    private ArenasRecord arenasRecord;
    private KitsRecord kitsRecord;
    private QueuesRecord queuesRecord;

    private ConfigLoader<LanguageRecord> languageLoader;
    private ConfigLoader<ArenasRecord> arenaLoader;
    private ConfigLoader<KitsRecord> kitLoader;
    private ConfigLoader<SettingsRecord> settingsLoader;
    private ConfigLoader<QueuesRecord> queuesLoader;

    public ConfigManager(Solar solar) {

        Path folder = solar.getDataPath();

        try {
            languageLoader = new ConfigLoader<>(
                    folder.resolve("language.yml"),
                    LanguageRecord.class,
                    Solar.instance().getLogger());
            languageRecord = languageLoader.load(LanguageRecord.DEFAULTS);
        } catch (ConfigurateException e) {
            throw new RuntimeException(e);
        }

        settingsLoader = new ConfigLoader<>(
                folder.resolve("config.yml"),
                SettingsRecord.class,
                Solar.instance().getLogger());

        try {
            settingsRecord = settingsLoader.load(SettingsRecord.DEFAULTS);
        } catch (ConfigurateException e) {
            throw new RuntimeException(e);
        }

        try {
            arenaLoader = new ConfigLoader<>(
                    folder.resolve("arenas.yml"),
                    ArenasRecord.class,
                    Solar.instance().getLogger());

            arenasRecord = arenaLoader.load(ArenasRecord.DEFAULTS);
        } catch (ConfigurateException e) {
            throw new RuntimeException(e);
        }

        try {
            kitLoader = new ConfigLoader<>(
                    folder.resolve("kits.yml"),
                    KitsRecord.class,
                    Solar.instance().getLogger());

            kitsRecord = kitLoader.load(KitsRecord.DEFAULTS);

        } catch (ConfigurateException e) {
            throw new RuntimeException(e);
        }

        try {

            queuesLoader = new ConfigLoader<>(
                    folder.resolve("queues.yml"),
                    QueuesRecord.class,
                    Solar.instance().getLogger());
            queuesRecord = queuesLoader.load(QueuesRecord.DEFAULTS);

        } catch (ConfigurateException e) {
            throw new RuntimeException(e);
        }
    }

    public void reloadAll() {
        try {
            if (languageLoader != null) {
                languageRecord = languageLoader.load(LanguageRecord.DEFAULTS);
            }
            if (settingsLoader != null) {
                settingsRecord = settingsLoader.load(SettingsRecord.DEFAULTS);
            }
            if (arenaLoader != null) {
                arenasRecord = arenaLoader.load(ArenasRecord.DEFAULTS);
                Solar.context().arenaManager.load(arenasRecord);
            }

            if (kitLoader != null) {
                kitsRecord = kitLoader.load(KitsRecord.DEFAULTS);
                Solar.context().kitManager.load(kitsRecord);
            }
            if (queuesLoader != null) {
                queuesRecord = queuesLoader.load(QueuesRecord.DEFAULTS);
                Solar.context().queueManager.load(queuesRecord);
            }
        } catch (ConfigurateException e) {
            throw new RuntimeException("Failed to reload configs", e);
        }
    }

    public LanguageRecord languageRecord() {
        return languageRecord;
    }

    public SettingsRecord settingsRecord() {
        return settingsRecord;
    }

    public ArenasRecord arenasRecord() {
        return arenasRecord;
    }

    public KitsRecord kitsRecord() {
        return kitsRecord;
    }

    public QueuesRecord queuesRecord() {
        return queuesRecord;
    }

    public void registerArena(ArenaRecord record) {

        arenasRecord = arenasRecord.addArena(record);
        try {
            arenaLoader.save(arenasRecord);
        } catch (ConfigurateException e) {
            throw new RuntimeException(e);
        }
    }

    public void registerKit(KitRecord record) {
        kitsRecord = kitsRecord.addKit(record);
        try {
            kitLoader.save(kitsRecord);
        } catch (ConfigurateException e) {
            throw new RuntimeException(e);
        }
    }

    public void setLobbyLocation(LobbyRecord record) {
        settingsRecord = settingsRecord.updateLobbyLocation(record);
        try {
            settingsLoader.save(settingsRecord);
        } catch (ConfigurateException e) {
            throw new RuntimeException(e);
        }
    }

    public void setKitEditorLocation(KitEditorLocationRecord record) {
        settingsRecord = settingsRecord.updateKitEditorLocation(record);
        try {
            settingsLoader.save(settingsRecord);
        } catch (ConfigurateException e) {
            throw new RuntimeException(e);
        }
    }

    public void registerQueue(QueueRecord queue) {

        queuesRecord = queuesRecord.addQueue(queue);

        try {
            queuesLoader.save(queuesRecord);
        } catch (ConfigurateException e) {
            throw new RuntimeException(e);
        }
    }

    public void deleteArena(ArenaRecord record) {

        arenasRecord = arenasRecord.removeArena(record);

        try {
            arenaLoader.save(arenasRecord);
        } catch (ConfigurateException e) {
            throw new RuntimeException(e);
        }
    }

    public void deleteKit(KitRecord record) {

        kitsRecord = kitsRecord.removeKit(record);

        try {
            kitLoader.save(kitsRecord);
        } catch (ConfigurateException e) {
            throw new RuntimeException(e);
        }
    }

    public void deleteQueue(QueueRecord record) {

        queuesRecord = queuesRecord.removeQueue(record);

        try {
            queuesLoader.save(queuesRecord);
        } catch (ConfigurateException e) {
            throw new RuntimeException(e);
        }
    }

    public Location getLobbyLocation() {
        LobbyRecord lobby = settingsRecord.lobbyRecord();
        if (lobby == null || lobby.name() == null) {
            return null;
        }

        World world = Bukkit.getWorld(lobby.name());
        if (world == null) {
            return null;
        }

        return new Location(world, lobby.x(), lobby.y(), lobby.z(), lobby.yaw(), lobby.pitch());
    }

    public Location getKitEditorLocation() {
        KitEditorLocationRecord loc = settingsRecord.kiteditorLocation();
        if (loc == null || loc.world() == null) {
            return null;
        }

        World world = Bukkit.getWorld(loc.world());
        if (world == null) {
            return null;
        }

        return new Location(world, loc.x(), loc.y(), loc.z(), loc.yaw(), loc.pitch());
    }
}
