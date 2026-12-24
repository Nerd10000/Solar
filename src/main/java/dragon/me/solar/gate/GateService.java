package dragon.me.solar.gate;

import com.sk89q.worldedit.math.BlockVector3;
import dragon.me.solar.Solar;
import dragon.me.solar.api.arena.Arena;
import dragon.me.solar.api.gates.Gate;
import dragon.me.solar.api.gates.GateBlock;
import dragon.me.solar.api.gates.animation.GateAnimation;
import dragon.me.solar.api.gates.animation.GateAnimationRegistry;
import dragon.me.solar.api.gates.animation.GateAnimationSession;
import dragon.me.solar.gate.animation.GateAnimationContextImpl;
import dragon.me.solar.gate.animation.LayerAnimation;
import dragon.me.solar.gate.model.GateDefinition;
import dragon.me.solar.gate.model.GateDirection;
import dragon.me.solar.gate.renderer.GateRenderer;
import dragon.me.solar.gate.renderer.impl.WorldGateRenderer;
import dragon.me.solar.match.InMemoryMatch;
import java.io.File;
import java.io.IOException;
import java.util.*;
import java.util.function.Function;
import java.util.logging.Level;
import org.bukkit.Bukkit;
import org.bukkit.World;
import org.bukkit.scheduler.BukkitTask;
import org.spongepowered.configurate.ConfigurationNode;
import org.spongepowered.configurate.yaml.NodeStyle;
import org.spongepowered.configurate.yaml.YamlConfigurationLoader;

/** Owns gate definitions and all per-match animation tasks. Server-thread only. */
public final class GateService implements GateAnimationRegistry {
    private final Solar plugin;
    private final File file;
    private final GateRenderer renderer = new WorldGateRenderer();
    private final Map<String, Function<GateDefinition, GateAnimation>> animations = new HashMap<>();
    private final Map<String, GateAnimation> addons = new HashMap<>();
    private Map<String, Map<String, GateDefinition>> definitions = new LinkedHashMap<>();
    private final Map<UUID, Playback> playbacks = new HashMap<>();

    private static final class Playback {
        final World world;
        final BlockVector3 origin;
        final List<Gate> gates;
        final List<GateDefinition> definitions;
        final Set<Integer> finished = new HashSet<>();
        final List<GateAnimationContextImpl> contexts = new ArrayList<>();
        final List<GateAnimationSession> sessions = new ArrayList<>();
        BukkitTask task;

        Playback(World world, BlockVector3 origin, List<Gate> gates, List<GateDefinition> definitions) {
            this.world = world;
            this.origin = origin;
            this.gates = gates;
            this.definitions = definitions;
        }
    }

    public GateService(Solar plugin) {
        this.plugin = plugin;
        this.file = new File(plugin.getDataFolder(), "gates.yml");
        registerFactory(
                "layer",
                definition -> new LayerAnimation(
                        GateDirection.valueOf(definition.direction()), Bukkit.createBlockData(definition.openBlock())));
        registerFactory("lift", definition -> new dragon.me.solar.gate.animation.LiftAnimation());
        reload();
    }

    private void registerFactory(String id, Function<GateDefinition, GateAnimation> factory) {
        requireThread();
        if (animations.putIfAbsent(id, factory) != null)
            throw new IllegalArgumentException("Animation already registered: " + id);
    }

    @Override
    public void register(GateAnimation animation) {
        requireThread();
        Objects.requireNonNull(animation, "animation");
        String id = Objects.requireNonNull(animation.getId(), "animation ID");
        if (!id.matches("[a-z0-9_-]+")) throw new IllegalArgumentException("Invalid animation ID: " + id);
        registerFactory(id, definition -> animation);
        addons.put(id, animation);
    }

    @Override
    public boolean unregister(GateAnimation animation) {
        requireThread();
        Objects.requireNonNull(animation, "animation");
        String id = animation.getId();
        if (addons.get(id) != animation) return false;
        addons.remove(id);
        animations.remove(id);
        return true;
    }

    @Override
    public Set<String> ids() {
        requireThread();
        return Set.copyOf(animations.keySet());
    }

    public void reload() {
        requireThread();
        ConfigurationNode root;
        try {
            root = file.exists()
                    ? loader(file.toPath()).load()
                    : loader(file.toPath()).createNode();
        } catch (IOException e) {
            throw new IllegalStateException("Cannot read gates.yml", e);
        }
        Map<String, Map<String, GateDefinition>> loaded = new LinkedHashMap<>();
        for (var arenaEntry : root.node("arenas").childrenMap().entrySet()) {
            String arena = String.valueOf(arenaEntry.getKey());
            Map<String, GateDefinition> entries = new LinkedHashMap<>();
            for (var gateEntry : arenaEntry.getValue().childrenMap().entrySet()) {
                String id = String.valueOf(gateEntry.getKey());
                ConfigurationNode node = gateEntry.getValue();
                List<GateBlock> blocks = new ArrayList<>();
                Set<String> positions = new HashSet<>();
                for (ConfigurationNode row : node.node("blocks").childrenList()) {
                    int x = number(row.node("x"));
                    int y = number(row.node("y"));
                    int z = number(row.node("z"));
                    if (!positions.add(x + "," + y + "," + z))
                        throw new IllegalArgumentException("Duplicate gate block");
                    blocks.add(new GateBlock(
                            x, y, z, Bukkit.createBlockData(row.node("data").getString())));
                }
                if (blocks.isEmpty()) throw new IllegalArgumentException("Empty gate " + id);
                GateDefinition definition = new GateDefinition(
                        id,
                        blocks,
                        node.node("animation").getString("layer"),
                        node.node("duration-ticks").getInt(20),
                        node.node("delay-ticks").getInt(0),
                        node.node("direction").getString("UP").toUpperCase(Locale.ROOT),
                        node.node("open-block").getString("minecraft:air"),
                        node.node("enabled").getBoolean(true));
                validate(definition, true);
                entries.put(id, definition);
            }
            loaded.put(arena, entries);
        }
        definitions = loaded;
    }

    private static int number(ConfigurationNode node) {
        try {
            return Integer.parseInt(node.getString());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Gate coordinate must be an integer", e);
        }
    }

    private void validate(GateDefinition definition) {
        validate(definition, false);
    }

    private void validate(GateDefinition definition, boolean loading) {
        if (definition.durationTicks() > 72000 || definition.delayTicks() > 72000)
            throw new IllegalArgumentException("Gate timing exceeds 72000 ticks");
        GateDirection.valueOf(definition.direction());
        Bukkit.createBlockData(definition.openBlock());
        if (!loading && !animations.containsKey(definition.animation().toLowerCase(Locale.ROOT)))
            throw new IllegalArgumentException("Unknown animation " + definition.animation());
    }

    public List<GateDefinition> definitions(String arena) {
        return List.copyOf(definitions.getOrDefault(arena, Map.of()).values());
    }

    public void put(String arena, GateDefinition definition) {
        requireThread();
        if (!arena.matches("[A-Za-z0-9_-]+") || !definition.id().matches("[A-Za-z0-9_-]+"))
            throw new IllegalArgumentException("Arena and gate IDs must use letters, numbers, underscores or hyphens");
        validate(definition);
        Map<String, Map<String, GateDefinition>> previous = copyDefinitions();
        definitions.computeIfAbsent(arena, ignored -> new LinkedHashMap<>()).put(definition.id(), definition);
        try {
            save();
        } catch (RuntimeException e) {
            definitions = previous;
            throw e;
        }
    }

    public boolean delete(String arena, String id) {
        requireThread();
        Map<String, Map<String, GateDefinition>> previous = copyDefinitions();
        Map<String, GateDefinition> gates = definitions.get(arena);
        if (gates == null || gates.remove(id) == null) return false;
        try {
            save();
        } catch (RuntimeException e) {
            definitions = previous;
            throw e;
        }
        return true;
    }

    private Map<String, Map<String, GateDefinition>> copyDefinitions() {
        Map<String, Map<String, GateDefinition>> copy = new LinkedHashMap<>();
        definitions.forEach((key, value) -> copy.put(key, new LinkedHashMap<>(value)));
        return copy;
    }

    private static YamlConfigurationLoader loader(java.nio.file.Path path) {
        return YamlConfigurationLoader.builder()
                .path(path)
                .indent(4)
                .nodeStyle(NodeStyle.BLOCK)
                .build();
    }

    private void save() {
        ConfigurationNode root = loader(file.toPath()).createNode();
        try {
            for (var arena : definitions.entrySet()) {
                for (var entry : arena.getValue().entrySet()) {
                    GateDefinition gate = entry.getValue();
                    ConfigurationNode node = root.node("arenas", arena.getKey(), entry.getKey());
                    node.node("animation").set(gate.animation());
                    node.node("duration-ticks").set(gate.durationTicks());
                    node.node("delay-ticks").set(gate.delayTicks());
                    node.node("direction").set(gate.direction());
                    node.node("open-block").set(gate.openBlock());
                    node.node("enabled").set(gate.enabled());
                    List<Map<String, Object>> blocks = new ArrayList<>();
                    for (GateBlock block : gate.blocks()) {
                        blocks.add(Map.of(
                                "x",
                                block.getX(),
                                "y",
                                block.getY(),
                                "z",
                                block.getZ(),
                                "data",
                                block.getOriginalData().getAsString()));
                    }
                    node.node("blocks").raw(blocks);
                }
            }
            java.nio.file.Files.createDirectories(file.toPath().getParent());
            java.nio.file.Path temp =
                    java.nio.file.Files.createTempFile(file.toPath().getParent(), "gates-", ".tmp");
            try {
                loader(temp).save(root);
                java.nio.file.Files.move(temp, file.toPath(), java.nio.file.StandardCopyOption.REPLACE_EXISTING);
            } finally {
                java.nio.file.Files.deleteIfExists(temp);
            }
        } catch (IOException e) {
            throw new IllegalStateException("Cannot save gates.yml", e);
        }
    }

    public Arena snapshot(String name) {
        List<Gate> gates = new ArrayList<>();
        Arena arena = new Arena(name, Collections.unmodifiableList(gates));
        definitions(name).forEach(def -> gates.add(new ArenaGate(def, arena)));
        return arena;
    }

    /** Called after paste completes, before players are teleported. */
    public void prepare(InMemoryMatch match, BlockVector3 origin) {
        requireThread();
        close(match);
        World world = Bukkit.getWorld("arenas");
        if (world == null) throw new IllegalStateException("Arena world is missing");
        List<Gate> gates = snapshot(match.getArenaName()).getGates();
        if (gates.isEmpty()) return;
        var arena = Solar.context().arenaManager.getArena(match.getArenaName());
        if (arena == null) throw new IllegalStateException("Arena is missing");
        var editorOrigin = arena.getPasteOrigin();
        Set<String> occupied = new HashSet<>();
        for (Gate gate : gates)
            for (GateBlock block : gate.getBlocks()) {
                long x = (long) editorOrigin.x() + block.getX();
                long y = (long) editorOrigin.y() + block.getY();
                long z = (long) editorOrigin.z() + block.getZ();
                if (!arena.containsBlock(x, y, z) || !occupied.add(x + "," + y + "," + z))
                    throw new IllegalStateException("Gate blocks overlap or lie outside arena " + arena.name);
            }
        List<GateDefinition> captured = gates.stream()
                .map(g -> definitions(match.getArenaName()).stream()
                        .filter(d -> d.id().equals(g.getId()))
                        .findFirst()
                        .orElseThrow())
                .toList();
        Playback playback = new Playback(world, origin, gates, captured);
        playbacks.put(match.getUuid(), playback);
        for (int i = 0; i < gates.size(); i++) {
            Gate gate = gates.get(i);
            GateDefinition definition = captured.get(i);
            if (definition.enabled()) {
                renderer.reset(world, origin, gate.getBlocks());
            } else {
                var openData = Bukkit.createBlockData(definition.openBlock());
                for (GateBlock block : gate.getBlocks()) renderer.setBlock(world, origin, block, openData);
                playback.finished.add(i);
            }
        }
    }

    public void open(InMemoryMatch match) {
        requireThread();
        Playback playback = playbacks.get(match.getUuid());
        if (playback == null || playback.task != null || playback.finished.size() == playback.gates.size()) return;
        List<GateDefinition> settings = playback.definitions;
        final int[] elapsed = {0};
        playback.task = Bukkit.getScheduler()
                .runTaskTimer(
                        plugin,
                        () -> {
                            try {
                                boolean complete = true;
                                for (int i = 0; i < playback.gates.size(); i++) {
                                    if (playback.finished.contains(i)) continue;
                                    GateDefinition def = settings.get(i);
                                    if (elapsed[0] < def.delayTicks()) {
                                        complete = false;
                                        continue;
                                    }
                                    int index = i;
                                    if (playback.sessions.size() <= i) {
                                        // Sessions are indexed by gate, including delayed gates.
                                        while (playback.sessions.size() <= index) playback.sessions.add(null);
                                    }
                                    if (playback.sessions.get(i) == null) {
                                        GateAnimationContextImpl ctx = new GateAnimationContextImpl(
                                                playback.gates.get(i),
                                                def.durationTicks(),
                                                playback.world,
                                                playback.origin,
                                                renderer,
                                                Bukkit.createBlockData(def.openBlock()));
                                        playback.contexts.add(ctx);
                                        GateAnimationSession session = animations
                                                .get(def.animation().toLowerCase(Locale.ROOT))
                                                .apply(def)
                                                .create(ctx);
                                        playback.sessions.set(i, session);
                                    }
                                    GateAnimationSession session = playback.sessions.get(i);
                                    int local = elapsed[0] - def.delayTicks();
                                    if (local >= def.durationTicks()) {
                                        session.finish();
                                        // A completed session must not be ticked again while other gates run.
                                        playback.finished.add(i);
                                    } else {
                                        session.tick(local);
                                        complete = false;
                                    }
                                }
                                if (complete) {
                                    playback.task.cancel();
                                    playback.task = null;
                                    playback.contexts.forEach(GateAnimationContextImpl::deactivate);
                                }
                                elapsed[0]++;
                            } catch (RuntimeException e) {
                                plugin.getLogger().log(Level.SEVERE, "Gate animation failed for " + match.getUuid(), e);
                                close(match);
                            }
                        },
                        0L,
                        1L);
    }

    public void close(InMemoryMatch match) {
        requireThread();
        Playback playback = playbacks.remove(match.getUuid());
        if (playback == null) return;
        if (playback.task != null) playback.task.cancel();
        playback.contexts.forEach(GateAnimationContextImpl::deactivate);
        for (Gate gate : playback.gates) renderer.reset(playback.world, playback.origin, gate.getBlocks());
    }

    public void shutdown() {
        requireThread();
        for (Playback playback : playbacks.values()) {
            if (playback.task != null) playback.task.cancel();
            playback.contexts.forEach(GateAnimationContextImpl::deactivate);
            for (Gate gate : playback.gates) renderer.reset(playback.world, playback.origin, gate.getBlocks());
        }
        playbacks.clear();
    }

    private static void requireThread() {
        if (!Bukkit.isPrimaryThread()) throw new IllegalStateException("Gate service requires the server thread");
    }
}
