package dragon.me.solar.application;

import dragon.me.solar.Solar;
import dragon.me.solar.api.flags.FlagRegistry;
import dragon.me.solar.api.kit.KitFlagKeys;
import dragon.me.solar.arena.ArenaManager;
import dragon.me.solar.arena.GridManager;
import dragon.me.solar.configs.ConfigManager;
import dragon.me.solar.database.DatabaseManager;
import dragon.me.solar.database.PlayerCache;
import dragon.me.solar.duel.DuelInviteManager;
import dragon.me.solar.hooks.Compatibilities;
import dragon.me.solar.hooks.CompatibilityChecker;
import dragon.me.solar.hooks.replays.BetterReplayHook;
import dragon.me.solar.kit.KitManager;
import dragon.me.solar.kit.KitService;
import dragon.me.solar.match.MatchAnnouncementService;
import dragon.me.solar.match.MatchCountdownService;
import dragon.me.solar.match.MatchManager;
import dragon.me.solar.match.MatchPlayerStateService;
import dragon.me.solar.match.MatchService;
import dragon.me.solar.messages.MessageService;
import dragon.me.solar.party.PartyManager;
import dragon.me.solar.party.PartyService;
import dragon.me.solar.party.invite.PartyInviteManager;
import dragon.me.solar.queue.QueueActionbarService;
import dragon.me.solar.queue.QueueManager;
import dragon.me.solar.queue.QueueService;
import net.kyori.adventure.text.minimessage.MiniMessage;

public final class SolarContext {

    public final MiniMessage miniMessage;

    // Configuration
    public final ConfigManager configManager;

    // Arena
    public final ArenaManager arenaManager;
    public final GridManager gridManager;
    public final dragon.me.solar.gate.GateService gateService;

    // Kits
    public final FlagRegistry flagRegistry;
    public final KitManager kitManager;
    public final KitService kitService;

    // Matches
    public final MatchManager matchManager;
    public final MatchService matchService;

    // Queues
    public final QueueManager queueManager;
    public final QueueService queueService;
    public final QueueActionbarService queueActionbarService;

    // Parties
    public final PartyInviteManager partyInviteManager;
    public final PartyManager partyManager;
    public final PartyService partyService;

    // Duels
    public final DuelInviteManager duelInviteManager;

    // Database
    public final DatabaseManager databaseManager;
    public final PlayerCache cache;

    // Other services
    public final MessageService messageService;
    public final CompatibilityChecker compatibilityChecker;

    public final BetterReplayHook betterReplayHook;

    private SolarContext(Solar plugin) {
        this.miniMessage = MiniMessage.miniMessage();

        // Configuration
        this.configManager = new ConfigManager(plugin);
        this.messageService = new MessageService(configManager, miniMessage);

        // Arena
        this.gridManager = new GridManager(configManager);
        this.arenaManager = new ArenaManager();
        this.gateService = new dragon.me.solar.gate.GateService(plugin);

        // Kits
        this.flagRegistry = KitFlagKeys.createRegistry();
        this.kitManager = new KitManager(flagRegistry);
        this.kitService = new KitService(kitManager);

        // Duels
        this.duelInviteManager = new DuelInviteManager();

        // Matches
        this.matchManager = new MatchManager();

        MatchPlayerStateService playerStateService = new MatchPlayerStateService(plugin, configManager);

        MatchAnnouncementService announcementService = new MatchAnnouncementService(configManager, messageService);

        MatchCountdownService countdownService = new MatchCountdownService(plugin, configManager, messageService);

        this.matchService = new MatchService(
                matchManager,
                gridManager,
                configManager,
                kitManager,
                kitService,
                playerStateService,
                announcementService,
                countdownService,
                arenaManager);

        // Queues
        this.queueManager = new QueueManager();
        this.queueService = new QueueService(queueManager, matchService);
        this.queueActionbarService = new QueueActionbarService(queueService, configManager, messageService);

        // Parties
        this.partyInviteManager = new PartyInviteManager();
        this.partyManager = new PartyManager();
        this.partyService = new PartyService(partyManager);

        // Database
        this.databaseManager =
                new DatabaseManager("solar.db", configManager.settingsRecord().databaseConfig());
        this.cache = new PlayerCache();

        // Compatibility
        this.compatibilityChecker = new CompatibilityChecker(plugin);

        if (!compatibilityChecker.isCompatibleWith(Compatibilities.BETTER_REPLAY)) {
            betterReplayHook = null;
        } else {

            betterReplayHook = new BetterReplayHook();
        }
    }

    public static SolarContext create(Solar plugin) {
        return new SolarContext(plugin);
    }
}
