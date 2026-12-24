package dragon.me.solar;

import dragon.me.solar.api.SolarAPI;
import dragon.me.solar.api.events.KitLoadEvent;
import dragon.me.solar.application.SolarContext;
import dragon.me.solar.application.UpdateChecker;
import dragon.me.solar.arena.DupeArenaGenerator;
import dragon.me.solar.commands.*;
import dragon.me.solar.commands.args.arena.*;
import dragon.me.solar.commands.args.duel.DuelAcceptArg;
import dragon.me.solar.commands.args.duel.DuelDeclineArg;
import dragon.me.solar.commands.args.duel.DuelRequestArg;
import dragon.me.solar.commands.args.duel.FfCommand;
import dragon.me.solar.commands.args.kit.*;
import dragon.me.solar.commands.args.party.*;
import dragon.me.solar.commands.args.queues.*;
import dragon.me.solar.configs.records.ArenaRecord;
import dragon.me.solar.configs.records.KitRecord;
import dragon.me.solar.configs.records.QueueRecord;
import dragon.me.solar.hooks.Compatibilities;
import dragon.me.solar.hooks.api.SolarApiImpl;
import dragon.me.solar.hooks.api.SolarApiService;
import dragon.me.solar.hooks.intave.IntavePunishmentListener;
import dragon.me.solar.hooks.papi.SolarExpansion;
import dragon.me.solar.listeners.*;
import dragon.me.solar.match.InMemoryMatch;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import java.io.File;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import org.bukkit.*;
import org.bukkit.plugin.java.JavaPlugin;
import org.incendo.cloud.annotations.AnnotationParser;
import org.incendo.cloud.execution.ExecutionCoordinator;
import org.incendo.cloud.paper.PaperCommandManager;
import org.jetbrains.annotations.Nullable;

public class Solar extends JavaPlugin {

    private static Solar instance;

    private SolarContext context;
    private PaperCommandManager<CommandSourceStack> commandManager;
    private SolarApiService solarApiService;
    public static boolean MAINTENANCE_MODE = false;

    public static Solar instance() {
        return instance;
    }

    public static SolarContext context() {
        if (instance == null || instance.context == null) {
            throw new IllegalStateException("Solar has not been initialized yet.");
        }

        return instance.context;
    }

    @Override
    public void onEnable() {
        instance = this;
        context = SolarContext.create(this);

        commandManager = PaperCommandManager.builder()
                .executionCoordinator(ExecutionCoordinator.simpleCoordinator())
                .buildOnEnable(this);

        context.duelInviteManager.expireTimer();
        context.partyInviteManager.expireTimer();

        setupDupeWorld();
        setupSchemFolder();
        loadComponents();

        registerCommands();
        registerListeners();

        if (context.compatibilityChecker.isCompatibleWith(Compatibilities.PAPI)) {
            new SolarExpansion(this).register();
        }

        context.queueActionbarService.tick();

        solarApiService = new SolarApiService(this);

        solarApiService.register(new SolarApiImpl());

        Bukkit.getScheduler().runTask(this, () -> Bukkit.getPluginManager()
                .callEvent(new KitLoadEvent(context.kitManager.getKits().keySet())));

        new UpdateChecker(this).check(); // Check for updates
    }

    @Override
    public void onDisable() {
        if (context == null) {
            return;
        }

        if (solarApiService != null) {
            solarApiService.unregister();
        }

        List<InMemoryMatch> matches = context.matchManager.getMatchList();

        if (!matches.isEmpty()) {
            getLogger().warning("The server is shutting down while " + matches.size() + " match(es) are active.");
            getLogger().warning("Active matches will be terminated.");
            getLogger()
                    .warning("For planned maintenance, use '/solar maintenance' to prevent new matches from starting.");
            getLogger().warning("Allow ongoing matches to finish before restarting the server.");
            getLogger().warning("Maintenance mode is disabled by default after a server restart.");
        }

        for (InMemoryMatch match : matches) {
            context.matchService.terminate(match);
        }

        context.gateService.shutdown();
        cleanup();

        instance = null;
    }

    private void loadComponents() {
        context.arenaManager.load(context.configManager.arenasRecord());

        getLogger()
                .info("Loaded in "
                        + context.configManager.arenasRecord().arenas().size()
                        + " arena(s)!");
        for (Map.Entry<String, ArenaRecord> entry :
                context.configManager.arenasRecord().arenas().entrySet()) {
            getLogger().info(" - " + entry.getKey());
        }

        context.kitManager.load(context.configManager.kitsRecord());

        getLogger()
                .info("Loaded in " + context.configManager.kitsRecord().kits().size() + " kit(s)!");
        for (Map.Entry<String, KitRecord> entry :
                context.configManager.kitsRecord().kits().entrySet()) {
            getLogger().info(" - " + entry.getKey());
        }

        context.queueManager.load(context.configManager.queuesRecord());

        getLogger()
                .info("Loaded in "
                        + context.configManager.queuesRecord().queues().size()
                        + " queue(s)!");
        for (Map.Entry<String, QueueRecord> entry :
                context.configManager.queuesRecord().queues().entrySet()) {
            getLogger().info(" - " + entry.getKey());
        }
    }

    private void registerCommands() {
        AnnotationParser<CommandSourceStack> parser = new AnnotationParser<>(commandManager, CommandSourceStack.class);

        PartyCommandContext partyCommandContext = new PartyCommandContext(
                context.partyManager,
                context.partyInviteManager,
                context.configManager,
                context.miniMessage,
                context.messageService);

        KitCommandContext kitCommandContext = new KitCommandContext(
                context.kitManager, context.kitService, context.configManager, context.messageService);

        QueueCommandContext queueCommandContext = new QueueCommandContext(
                context.queueManager,
                context.kitService,
                context.configManager,
                context.messageService,
                context.queueService);

        parser.parse(
                new PingCommand(),
                new ArenaCommand(context.arenaManager, context.configManager, context.miniMessage),
                new ArenaGateCommand(),
                new ArenaCreateArg(context.messageService),
                new ArenaEdgeArg(context.messageService),
                new ArenaSpawnArg(context.messageService),
                new ArenaFinalizeArg(context.messageService),
                new ArenaSetCenterArg(context.messageService),
                new KitCommand(context.kitManager),
                new KitCreateArg(kitCommandContext),
                new KitSetItemsArg(kitCommandContext),
                new KitSetEffectsArg(kitCommandContext),
                new KitFinalizeArg(kitCommandContext),
                new KitGiveArg(kitCommandContext),
                new KitSetFlagsArg(kitCommandContext),
                new DuelCommand(context.arenaManager, context.kitManager),
                new DuelRequestArg(context.kitManager, context.duelInviteManager, context.messageService),
                new DuelAcceptArg(
                        context.arenaManager,
                        context.gridManager,
                        context.duelInviteManager,
                        context.matchService,
                        context.messageService),
                new DuelDeclineArg(context.duelInviteManager, context.messageService),
                new SolarCommand(context.configManager, context.miniMessage),
                new SpectateCommand(),
                new PartyCommand(context.configManager, context.miniMessage),
                new PartyCreateArg(partyCommandContext),
                new PartyLeaveArg(partyCommandContext),
                new PartyDisbandArg(partyCommandContext),
                new PartyInviteArg(partyCommandContext),
                new PartyAcceptArg(partyCommandContext),
                new PartyTransferArg(partyCommandContext),
                new PartyDenyArg(partyCommandContext),
                new PartyInfoArg(partyCommandContext),
                new PartyKickArg(partyCommandContext),
                new PartyBroadcastArg(partyCommandContext),
                new PartyStartArg(
                        context.partyManager,
                        context.partyService,
                        context.kitManager,
                        context.arenaManager,
                        context.gridManager,
                        context.matchService,
                        context.messageService),
                new QueueCommand(queueCommandContext),
                new QueueCreateArg(queueCommandContext),
                new QueueSetFlags(queueCommandContext),
                new QueueFinalizeArg(queueCommandContext),
                new QueueJoinArg(queueCommandContext),
                new QueueLeaveArg(queueCommandContext),
                new QueueToggleArg(queueCommandContext),
                new KitEditArg(kitCommandContext),
                new KitSaveArg(kitCommandContext),
                new KitResetArg(kitCommandContext),
                new ArenaDeleteArg(context),
                new KitDeleteArg(context),
                new QueueDeleteArg(context),
                new FfCommand(context.messageService, context.matchService, context.matchManager));
    }

    private void registerListeners() {
        getServer()
                .getPluginManager()
                .registerEvents(
                        new PlayerDeathEventListener(context.matchService, context.matchManager, context.miniMessage),
                        this);

        getServer()
                .getPluginManager()
                .registerEvents(
                        new PlayerQuitEventListener(
                                context.matchManager,
                                context.matchService,
                                context.partyManager,
                                context.messageService),
                        this);

        getServer()
                .getPluginManager()
                .registerEvents(new BlockBreakAndPlaceListener(context.matchManager, context.kitManager), this);

        getServer().getPluginManager().registerEvents(new PlayerPickupItemListener(context.matchManager), this);

        getServer()
                .getPluginManager()
                .registerEvents(new PlayerDropItemListener(context.matchManager, context.kitManager), this);

        getServer()
                .getPluginManager()
                .registerEvents(new PlayerMovementListener(context.matchManager, context.kitManager), this);

        getServer()
                .getPluginManager()
                .registerEvents(new PlayerJoinListener(context.configManager, context.databaseManager), this);

        getServer()
                .getPluginManager()
                .registerEvents(
                        new PlayerCommandSendEventListener(context.configManager, context.messageService), this);

        getServer().getPluginManager().registerEvents(new PlayerNaturalRegenListener(), this);

        getServer().getPluginManager().registerEvents(new EntityDamageListener(), this);

        if (context.compatibilityChecker.isCompatibleWith(Compatibilities.INTAVE)) {
            getServer().getPluginManager().registerEvents(new IntavePunishmentListener(), this);
        }
    }

    private void setupDupeWorld() {
        World world = Bukkit.getWorld("arenas");

        if (world != null) {
            return;
        }

        WorldCreator creator = new WorldCreator("arenas");
        creator.generator(new DupeArenaGenerator());
        creator.environment(World.Environment.NORMAL);
        creator.generateStructures(false);

        world = Bukkit.createWorld(creator);
        if (world == null) {
            getLogger().severe("Failed to create the 'arenas' world.");
            return;
        }

        world.setGameRule(GameRules.ADVANCE_TIME, false);
        world.setGameRule(GameRules.ADVANCE_WEATHER, false);
        world.setGameRule(GameRules.SHOW_ADVANCEMENT_MESSAGES, false);
        world.setGameRule(GameRules.LOCATOR_BAR, false);
        world.setGameRule(GameRules.SPAWN_MOBS, false);
        world.setGameRule(GameRules.SPAWN_MONSTERS, false);
        world.setGameRule(GameRules.SPAWN_PATROLS, false);
        world.setGameRule(GameRules.SPAWN_PHANTOMS, false);
        world.setGameRule(GameRules.SPAWN_WARDENS, false);
        world.setGameRule(GameRules.SPAWN_WANDERING_TRADERS, false);
        world.setGameRule(GameRules.SPAWNER_BLOCKS_WORK, false);
    }

    private void setupSchemFolder() {
        Path schemPath = getDataPath().resolve("schem");

        if (!schemPath.toFile().exists() && !schemPath.toFile().mkdirs()) {
            getLogger().severe("Failed to create schematic directory: " + schemPath);
        }
    }

    private void cleanup() {
        World world = Bukkit.getWorld("arenas");
        if (world == null) {
            return;
        }

        File folder = world.getWorldFolder();

        Bukkit.unloadWorld(world, false);

        if (deleteRecursively(folder)) {
            getLogger().info("World 'arenas' deleted successfully.");
        } else {
            getLogger().severe("Failed to delete world 'arenas'.");
        }
    }

    private boolean deleteRecursively(File file) {
        if (file.isDirectory()) {
            File[] children = file.listFiles();
            if (children != null) {
                for (File child : children) {
                    if (!deleteRecursively(child)) {
                        return false;
                    }
                }
            }
        }

        return file.delete();
    }

    public static @Nullable SolarAPI solarAPI() {
        return instance == null || instance.solarApiService == null ? null : instance.solarApiService.api();
    }
}
