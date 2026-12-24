package dragon.me.solar.hooks.api;

import dragon.me.solar.Solar;
import dragon.me.solar.api.SolarAPI;
import dragon.me.solar.api.arena.ArenaAPI;
import dragon.me.solar.api.flags.FlagRegistry;
import dragon.me.solar.api.gates.animation.GateAnimationRegistry;
import dragon.me.solar.api.kit.KitAPI;
import dragon.me.solar.api.match.MatchAPI;
import dragon.me.solar.api.party.PartyAPI;
import dragon.me.solar.api.queue.QueueAPI;
import dragon.me.solar.api.stats.PlayerStatsAPI;
import dragon.me.solar.hooks.api.arena.ArenaApiImpl;
import dragon.me.solar.hooks.api.kit.KitApiImpl;
import dragon.me.solar.hooks.api.match.MatchApiImpl;
import dragon.me.solar.hooks.api.party.PartyApiImpl;
import dragon.me.solar.hooks.api.queue.QueueApiImpl;
import dragon.me.solar.hooks.api.stats.PlayerStatsApiImpl;

public final class SolarApiImpl implements SolarAPI {

    private static final String API_VERSION = SolarAPI.API_VERSION;
    private final FlagRegistry flagRegistry;
    private final MatchAPI matches;
    private final QueueAPI queues;
    private final PlayerStatsAPI statistics;
    private final KitAPI kits;
    private final PartyAPI parties;
    private final ArenaAPI arenas;

    @Override
    public GateAnimationRegistry getGateAnimations() {
        return Solar.context().gateService;
    }

    public SolarApiImpl() {
        this.flagRegistry = Solar.context().flagRegistry;
        this.kits = new KitApiImpl(Solar.context().kitManager, Solar.context().kitService);
        this.matches = new MatchApiImpl(Solar.context().matchManager);
        this.queues = new QueueApiImpl(Solar.context().queueManager, Solar.context().queueService);
        this.statistics = new PlayerStatsApiImpl(Solar.context().cache);
        this.parties = new PartyApiImpl(Solar.context().partyManager);
        this.arenas = new ArenaApiImpl(Solar.context().arenaManager);
    }

    @Override
    public String getApiVersion() {
        return API_VERSION;
    }

    @Override
    public FlagRegistry getFlagRegistry() {
        return flagRegistry;
    }

    @Override
    public MatchAPI getMatches() {
        return matches;
    }

    @Override
    public QueueAPI getQueues() {
        return queues;
    }

    @Override
    public PlayerStatsAPI getStatistics() {
        return statistics;
    }

    @Override
    public KitAPI getKits() {
        return kits;
    }

    @Override
    public PartyAPI getParties() {
        return parties;
    }

    @Override
    public ArenaAPI getArenas() {
        return arenas;
    }
}
