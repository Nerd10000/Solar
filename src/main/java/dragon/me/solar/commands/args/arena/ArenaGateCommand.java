package dragon.me.solar.commands.args.arena;

import dragon.me.solar.Solar;
import dragon.me.solar.api.gates.GateBlock;
import dragon.me.solar.arena.InMemoryArena;
import dragon.me.solar.gate.GateService;
import dragon.me.solar.gate.model.GateDefinition;
import dragon.me.solar.gate.model.GateDirection;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import java.util.*;
import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.block.Block;
import org.bukkit.block.TileState;
import org.bukkit.entity.Player;
import org.incendo.cloud.annotations.Argument;
import org.incendo.cloud.annotations.Command;
import org.incendo.cloud.annotations.Permission;

/** Select blocks by looking at them in the original arena world. */
@Permission("solar.arena.manage.gates")
public final class ArenaGateCommand {
    private record Point(UUID world, int x, int y, int z) {
        static Point of(Block b) {
            return new Point(b.getWorld().getUID(), b.getX(), b.getY(), b.getZ());
        }
    }

    private final Map<UUID, Point> first = new HashMap<>();
    private final Map<UUID, Point> second = new HashMap<>();

    private GateService gates() {
        return Solar.context().gateService;
    }

    private static void reply(CommandSourceStack stack, String message) {
        stack.getSender().sendMessage(Component.text(message));
    }

    private void select(CommandSourceStack stack, boolean one) {
        if (!(stack.getSender() instanceof Player p)) {
            reply(stack, "Players only.");
            return;
        }
        Block block = p.getTargetBlockExact(8);
        if (block == null) {
            reply(stack, "Look at a block within 8 blocks.");
            return;
        }
        (one ? first : second).put(p.getUniqueId(), Point.of(block));
        reply(stack, "Gate position " + (one ? "1" : "2") + " selected.");
    }

    @Command("arenas gate pos1")
    public void pos1(CommandSourceStack stack) {
        select(stack, true);
    }

    @Command("arenas gate pos2")
    public void pos2(CommandSourceStack stack) {
        select(stack, false);
    }

    @Command("arenas gate create <arena> <id>")
    public void create(
            CommandSourceStack stack,
            @Argument(value = "arena", suggestions = "arenas") String name,
            @Argument("id") String id) {
        if (!(stack.getSender() instanceof Player p)) {
            reply(stack, "Players only.");
            return;
        }
        InMemoryArena arena = Solar.context().arenaManager.getArena(name);
        Point a = first.get(p.getUniqueId()), b = second.get(p.getUniqueId());
        if (arena == null || !arena.canBeFinalized()) {
            reply(stack, "Configure the arena bounds and spawns first.");
            return;
        }
        if (a == null
                || b == null
                || !a.world.equals(b.world)
                || !a.world.equals(p.getWorld().getUID())) {
            reply(stack, "Select both positions in the arena editor world.");
            return;
        }
        if (gates().definitions(name).stream().anyMatch(g -> g.id().equals(id))) {
            reply(stack, "Gate already exists.");
            return;
        }
        int minX = Math.min(a.x, b.x), maxX = Math.max(a.x, b.x);
        int minY = Math.min(a.y, b.y), maxY = Math.max(a.y, b.y);
        int minZ = Math.min(a.z, b.z), maxZ = Math.max(a.z, b.z);
        if (!arena.containsBlock(minX, minY, minZ) || !arena.containsBlock(maxX, maxY, maxZ)) {
            reply(
                    stack,
                    "Selection is outside arena " + name + ". Arena bounds "
                            + arena.boundsDescription() + "; selection (" + minX + ", " + minY + ", " + minZ
                            + ") to (" + maxX + ", " + maxY + ", " + maxZ + ").");
            return;
        }
        double volume = ((double) maxX - minX + 1) * ((double) maxY - minY + 1) * ((double) maxZ - minZ + 1);
        if (volume > 10000) {
            reply(
                    stack,
                    "Selection contains " + String.format(Locale.ROOT, "%.0f", volume)
                            + " positions. Select at most 10000 positions per gate.");
            return;
        }
        var origin = arena.getPasteOrigin();
        List<GateBlock> blocks = new ArrayList<>();
        Set<String> occupied = new HashSet<>();
        gates().definitions(name)
                .forEach(g -> g.blocks().forEach(bk -> occupied.add(bk.getX() + "," + bk.getY() + "," + bk.getZ())));
        for (int x = minX; x <= maxX; x++)
            for (int y = minY; y <= maxY; y++)
                for (int z = minZ; z <= maxZ; z++) {
                    Block block = p.getWorld().getBlockAt(x, y, z);
                    if (block.getType().isAir()) continue;
                    if (block.getState() instanceof TileState) {
                        reply(stack, "Gate blocks cannot contain block entities.");
                        return;
                    }
                    int dx = x - origin.x(), dy = y - origin.y(), dz = z - origin.z();
                    if (occupied.contains(dx + "," + dy + "," + dz)) {
                        reply(stack, "Gate overlaps an existing gate.");
                        return;
                    }
                    blocks.add(new GateBlock(dx, dy, dz, block.getBlockData().clone()));
                }
        if (blocks.isEmpty()) {
            reply(stack, "Selection contains no solid blocks.");
            return;
        }
        try {
            gates().put(name, new GateDefinition(id, blocks, "layer", 20, 0, "UP", "minecraft:air", true));
            first.remove(p.getUniqueId());
            second.remove(p.getUniqueId());
            reply(
                    stack,
                    "Gate created with " + blocks.size()
                            + " blocks. Finalize the arena to save the matching schematic.");
        } catch (RuntimeException e) {
            reply(stack, e.getMessage());
        }
    }

    @Command("arenas gate set <arena> <id> <option> <value>")
    public void set(
            CommandSourceStack stack,
            @Argument("arena") String arena,
            @Argument("id") String id,
            @Argument("option") String option,
            @Argument("value") String value) {
        GateDefinition g = gates().definitions(arena).stream()
                .filter(d -> d.id().equals(id))
                .findFirst()
                .orElse(null);
        if (g == null) {
            reply(stack, "Gate not found.");
            return;
        }
        String animation = g.animation(), direction = g.direction(), open = g.openBlock();
        int duration = g.durationTicks(), delay = g.delayTicks();
        boolean enabled = g.enabled();
        try {
            switch (option.toLowerCase(Locale.ROOT)) {
                case "animation" -> animation = value.toLowerCase(Locale.ROOT);
                case "direction" ->
                    direction = GateDirection.valueOf(value.toUpperCase(Locale.ROOT))
                            .name();
                case "duration-ticks" -> duration = Integer.parseInt(value);
                case "delay-ticks" -> delay = Integer.parseInt(value);
                case "open-block" -> open = Bukkit.createBlockData(value).getAsString();
                case "enabled" -> {
                    if (!value.equalsIgnoreCase("true") && !value.equalsIgnoreCase("false"))
                        throw new IllegalArgumentException("Expected true or false");
                    enabled = Boolean.parseBoolean(value);
                }
                default ->
                    throw new IllegalArgumentException(
                            "Options: animation, direction, duration-ticks, delay-ticks, open-block, enabled");
            }
            gates().put(
                            arena,
                            new GateDefinition(id, g.blocks(), animation, duration, delay, direction, open, enabled));
            reply(stack, "Gate updated.");
        } catch (RuntimeException e) {
            reply(stack, "Invalid gate setting: " + e.getMessage());
        }
    }

    @Command("arenas gate list <arena>")
    public void list(CommandSourceStack stack, @Argument("arena") String arena) {
        var definitions = gates().definitions(arena);
        if (definitions.isEmpty()) reply(stack, "No gates configured.");
        for (GateDefinition g : definitions)
            reply(
                    stack,
                    g.id() + " | " + g.animation() + " | " + g.direction()
                            + " | duration=" + g.durationTicks() + " delay=" + g.delayTicks() + " open=" + g.openBlock()
                            + " enabled=" + g.enabled());
    }

    @Command("arenas gate delete <arena> <id>")
    public void delete(CommandSourceStack stack, @Argument("arena") String arena, @Argument("id") String id) {
        try {
            reply(stack, gates().delete(arena, id) ? "Gate deleted." : "Gate not found.");
        } catch (RuntimeException e) {
            reply(stack, "Could not delete gate: " + e.getMessage());
        }
    }
}
