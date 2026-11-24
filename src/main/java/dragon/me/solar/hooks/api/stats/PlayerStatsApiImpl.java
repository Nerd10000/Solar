package dragon.me.solar.hooks.api.stats;

import dragon.me.solar.api.stats.PlayerStats;
import dragon.me.solar.api.stats.PlayerStatsAPI;
import dragon.me.solar.api.stats.QueueStats;
import dragon.me.solar.database.PlayerCache;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

public class PlayerStatsApiImpl implements PlayerStatsAPI {

    private final PlayerCache cache;

    public PlayerStatsApiImpl(PlayerCache cache) {
        this.cache = cache;
    }

    @Override
    public CompletableFuture<PlayerStats> getKitStats(UUID player, String kit) {
        return cache.getPlayer(player, kit)
                .thenApply(stat -> new PlayerStats(player, kit, stat.getWins(), stat.getLosses()));
    }

    @Override
    public CompletableFuture<QueueStats> getQueueStats(UUID player, String queue) {
        return cache.getQueue(player, queue).thenApply(stat -> new QueueStats(player, queue, stat.getElo()));
    }
}
