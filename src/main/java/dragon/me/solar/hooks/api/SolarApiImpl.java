package dragon.me.solar.hooks.api;

import dragon.me.solar.Solar;
import dragon.me.solar.api.SolarAPI;
import dragon.me.solar.api.kit.KitAPI;
import dragon.me.solar.api.match.MatchAPI;
import dragon.me.solar.api.queue.QueueAPI;
import dragon.me.solar.api.stats.PlayerStatsAPI;
import dragon.me.solar.hooks.api.kit.KitApiImpl;
import dragon.me.solar.hooks.api.match.MatchApiImpl;
import dragon.me.solar.hooks.api.queue.QueueApiImpl;
import dragon.me.solar.hooks.api.stats.PlayerStatsApiImpl;

public final class SolarApiImpl implements SolarAPI {

    private final MatchAPI matchAPI;
    private final QueueAPI queueAPI;
    private final PlayerStatsAPI playerStatsAPI;
    private final KitAPI kitAPI;

    public SolarApiImpl() {
        this.kitAPI = new KitApiImpl(Solar.context().kitManager, Solar.context().kitService);
        this.matchAPI = new MatchApiImpl(Solar.context().matchManager);
        this.queueAPI = new QueueApiImpl(Solar.context().queueManager);
        this.playerStatsAPI = new PlayerStatsApiImpl(Solar.context().cache);
    }

    @Override
    public MatchAPI getMatchAPI() {
        return matchAPI;
    }

    @Override
    public QueueAPI getQueueAPI() {
        return queueAPI;
    }

    @Override
    public PlayerStatsAPI getPlayerStatsAPI() {
        return playerStatsAPI;
    }

    @Override
    public KitAPI getKitAPI() {
        return kitAPI;
    }
}
