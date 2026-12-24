package dragon.me.solar.database;

import com.j256.ormlite.dao.Dao;
import com.j256.ormlite.dao.DaoManager;
import com.j256.ormlite.jdbc.JdbcConnectionSource;
import com.j256.ormlite.support.ConnectionSource;
import com.j256.ormlite.table.TableUtils;
import dragon.me.solar.Solar;
import dragon.me.solar.configs.records.DatabaseConfig;
import dragon.me.solar.database.models.PlayerStat;
import dragon.me.solar.database.models.PlayerStore;
import dragon.me.solar.database.models.kits.KitLayout;
import dragon.me.solar.database.models.queue.QueueStat;
import java.sql.SQLException;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import org.jetbrains.annotations.Nullable;

public class DatabaseManager {

    private String url;
    private ConnectionSource source;
    private Dao<PlayerStat, String> statsDao;
    private Dao<PlayerStore, String> storeDao;
    private Dao<QueueStat, String> queueDao;

    private Dao<KitLayout, String> kitLayoutDao;
    private final ExecutorService thread = Executors.newVirtualThreadPerTaskExecutor();

    public DatabaseManager(String filename, DatabaseConfig databaseConfig) {

        if (databaseConfig == null) {
            databaseConfig = DatabaseConfig.DEFAULTS;
        }

        switch (databaseConfig.type()) {
            case "sqlite":
                this.url = "jdbc:sqlite:" + Solar.instance().getDataPath() + "/" + filename;
                break;
            case "mysql":
                this.url = "jdbc:mysql://" + databaseConfig.host() + ":" + databaseConfig.port() + "/"
                        + databaseConfig.tableName() + "?useSSL=" + databaseConfig.useSSL()
                        + "&autoReconnect=true&serverTimezone=UTC";
                break;
            default:
                throw new IllegalArgumentException(
                        "Unknown database type: " + databaseConfig.type() + " (expected sqlite or mysql)");
        }

        try {
            switch (databaseConfig.type()) {
                case "sqlite":
                    this.source = new JdbcConnectionSource(this.url);
                    break;
                case "mysql":
                    this.source =
                            new JdbcConnectionSource(this.url, databaseConfig.username(), databaseConfig.password());
                    break;
                default:
                    throw new IllegalArgumentException(
                            "Unknown database type: " + databaseConfig.type() + " (expected sqlite or mysql)");
            }

            this.statsDao = DaoManager.createDao(source, PlayerStat.class);
            this.queueDao = DaoManager.createDao(source, QueueStat.class);
            this.kitLayoutDao = DaoManager.createDao(source, KitLayout.class);

            TableUtils.createTableIfNotExists(source, PlayerStat.class);

            TableUtils.createTableIfNotExists(source, QueueStat.class);

            TableUtils.createTableIfNotExists(source, KitLayout.class);

        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    /*
     *
     * Queue stat related DB operations
     *
     */

    public @Nullable CompletableFuture<QueueStat> getQueueStat(UUID uuid, String queueId) {

        return CompletableFuture.supplyAsync(
                () -> {
                    try {
                        return queueDao.queryBuilder()
                                .where()
                                .eq("uuid", uuid.toString())
                                .and()
                                .eq("queueId", queueId)
                                .queryForFirst();
                    } catch (SQLException e) {
                        throw new RuntimeException(e);
                    }
                },
                thread);
    }

    public CompletableFuture<Void> updateQueueStat(UUID uuid, String queueId, QueueStat queueStat) {

        return CompletableFuture.runAsync(() -> {
            try {

                queueDao.createOrUpdate(queueStat);

            } catch (SQLException e) {
                throw new RuntimeException(e);
            }
        });
    }

    /*
     *
     * Stat related DB operations
     *
     */
    public @Nullable CompletableFuture<PlayerStat> getStatById(UUID uuid, String kit) {

        return CompletableFuture.supplyAsync(
                () -> {
                    try {
                        return statsDao.queryBuilder()
                                .where()
                                .eq("uuid", uuid.toString())
                                .and()
                                .eq("kit", kit)
                                .queryForFirst();
                    } catch (SQLException e) {
                        throw new RuntimeException(e);
                    }
                },
                thread);
    }

    public CompletableFuture<List<PlayerStat>> getStatsById(UUID uuid) {

        return CompletableFuture.supplyAsync(
                () -> {
                    try {
                        return statsDao.queryBuilder()
                                .where()
                                .eq("uuid", uuid.toString())
                                .query();
                    } catch (SQLException e) {
                        throw new RuntimeException(e);
                    }
                },
                thread);
    }

    public CompletableFuture<Void> updateStats(PlayerStat stat) {

        return CompletableFuture.supplyAsync(
                () -> {
                    try {

                        statsDao.createOrUpdate(stat).isCreated();

                    } catch (SQLException e) {
                        throw new RuntimeException(e);
                    }
                    return null;
                },
                thread);
    }

    /*
     *
     * Store related DB operations (deprecated)
     *
     */

    public CompletableFuture<Void> updateStore(PlayerStore store) {

        return CompletableFuture.supplyAsync(
                () -> {
                    try {
                        storeDao.createOrUpdate(store);
                    } catch (SQLException e) {
                        throw new RuntimeException(e);
                    }

                    return null;
                },
                thread);
    }

    public CompletableFuture<PlayerStore> getStoreById(UUID uuid) {

        return CompletableFuture.supplyAsync(
                () -> {
                    try {
                        return storeDao.queryBuilder()
                                .where()
                                .eq("uuid", uuid.toString())
                                .queryForFirst();

                    } catch (SQLException e) {
                        throw new RuntimeException(e);
                    }
                },
                thread);
    }

    public CompletableFuture<Void> removeStoreById(UUID uuid) {

        return CompletableFuture.supplyAsync(
                () -> {
                    getStoreById(uuid).thenAccept(store -> {
                        try {
                            storeDao.delete(store);
                        } catch (SQLException e) {
                            throw new RuntimeException(e);
                        }
                    });

                    return null;
                },
                thread);
    }

    /*
    Kit layouts
     */

    public CompletableFuture<Void> updateLayout(KitLayout layout) {
        return CompletableFuture.runAsync(
                () -> {
                    try {
                        var status = kitLayoutDao.createOrUpdate(layout);

                        Solar.instance()
                                .getLogger()
                                .info("Kit layout save: created=" + status.isCreated() + ", updated="
                                        + status.isUpdated());

                    } catch (SQLException e) {
                        throw new CompletionException(e);
                    }
                },
                thread);
    }

    public CompletableFuture<Void> removeLayout(UUID uuid, String kit) {
        return CompletableFuture.runAsync(
                () -> {
                    getLayoutById(uuid, kit).thenAccept(layout -> {
                        try {
                            kitLayoutDao.delete(layout);
                        } catch (SQLException e) {
                        }
                    });
                },
                thread);
    }

    public CompletableFuture<KitLayout> getLayoutById(UUID uuid, String kit) {

        return CompletableFuture.supplyAsync(
                () -> {
                    try {
                        return kitLayoutDao
                                .queryBuilder()
                                .where()
                                .eq("playerId", uuid.toString())
                                .and()
                                .eq("kitId", kit)
                                .queryForFirst();

                    } catch (SQLException e) {
                        throw new RuntimeException(e);
                    }
                },
                thread);
    }
}
