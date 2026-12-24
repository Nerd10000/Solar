package dragon.me.solar.hooks;

import com.sk89q.worldedit.EditSession;
import com.sk89q.worldedit.WorldEdit;
import com.sk89q.worldedit.WorldEditException;
import com.sk89q.worldedit.bukkit.BukkitAdapter;
import com.sk89q.worldedit.extent.clipboard.BlockArrayClipboard;
import com.sk89q.worldedit.extent.clipboard.Clipboard;
import com.sk89q.worldedit.extent.clipboard.io.ClipboardFormat;
import com.sk89q.worldedit.extent.clipboard.io.ClipboardFormats;
import com.sk89q.worldedit.extent.clipboard.io.ClipboardReader;
import com.sk89q.worldedit.extent.clipboard.io.ClipboardWriter;
import com.sk89q.worldedit.function.operation.ForwardExtentCopy;
import com.sk89q.worldedit.function.operation.Operations;
import com.sk89q.worldedit.math.BlockVector3;
import com.sk89q.worldedit.regions.CuboidRegion;
import com.sk89q.worldedit.regions.Region;
import com.sk89q.worldedit.session.ClipboardHolder;
import com.sk89q.worldedit.world.block.BlockState;
import com.sk89q.worldedit.world.block.BlockTypes;
import dragon.me.solar.Solar;
import dragon.me.solar.arena.InMemoryArena;
import dragon.me.solar.configs.records.ArenaRecord;
import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.logging.Level;
import org.bukkit.Bukkit;
import org.bukkit.World;

public class FaweHook {

    private static final String ARENA_WORLD = "arenas";

    private static final String SCHEMATIC_FORMAT = "sponge.3";

    private static final String SCHEMATIC_FOLDER = "schem/";

    /** File extension for saved arena schematics. */
    private static final String SCHEMATIC_EXTENSION = ".schem";

    private static final Map<String, byte[]> SCHEMATIC_BYTES = new ConcurrentHashMap<>();

    public static void invalidateCache() {
        SCHEMATIC_BYTES.clear();
    }

    public static CompletableFuture<Void> createArenaSchematic(InMemoryArena arena, World world) {
        return CompletableFuture.runAsync(() -> {
            BlockVector3 pos1 = BlockVector3.at(arena.minX, arena.minY, arena.minZ);
            BlockVector3 pos2 = BlockVector3.at(arena.maxX, arena.maxY, arena.maxZ);
            com.sk89q.worldedit.world.World weWorld = BukkitAdapter.adapt(world);
            CuboidRegion region = new CuboidRegion(weWorld, pos1, pos2);
            BlockVector3 origin =
                    BlockVector3.at((arena.minX + arena.maxX) / 2, arena.minY, (arena.minZ + arena.maxZ) / 2);

            try (EditSession editSession = newSession(weWorld);
                    BlockArrayClipboard clipboard = new BlockArrayClipboard(region)) {
                clipboard.setOrigin(origin);

                ForwardExtentCopy copy =
                        new ForwardExtentCopy(editSession, region, clipboard, region.getMinimumPoint());
                copy.setCopyingEntities(true);
                copy.setCopyingBiomes(false);
                Operations.complete(copy);

                File file =
                        new File(Solar.instance().getDataFolder(), SCHEMATIC_FOLDER + arena.name + SCHEMATIC_EXTENSION);
                file.getParentFile().mkdirs();

                try (ClipboardWriter writer = format().getWriter(new FileOutputStream(file))) {
                    writer.write(clipboard);
                }

                SCHEMATIC_BYTES.remove(arena.name);
            } catch (Exception e) {
                Solar.instance().getLogger().log(Level.SEVERE, "Failed to save arena " + arena.name, e);
            }
        });
    }

    public static CompletableFuture<Boolean> pasteArena(String arenaName, BlockVector3 center, boolean slotIsEmpty) {
        ArenaRecord arena =
                Solar.context().configManager.arenasRecord().arenas().get(arenaName);
        World world = Bukkit.getWorld(ARENA_WORLD);
        if (arena == null || world == null) {
            Solar.instance().getLogger().warning("Cannot paste arena, missing arena or world: " + arenaName);
            return CompletableFuture.completedFuture(false);
        }

        return CompletableFuture.supplyAsync(() -> {
            try (Clipboard clipboard = readClipboard(arenaName, arena);
                    EditSession editSession = newSession(BukkitAdapter.adapt(world));
                    ClipboardHolder holder = new ClipboardHolder(clipboard)) {
                Operations.complete(holder.createPaste(editSession)
                        .to(center)
                        .ignoreAirBlocks(slotIsEmpty)
                        .copyEntities(false)
                        .build());
                return true;
            } catch (WorldEditException e) {
                Solar.instance().getLogger().log(Level.SEVERE, "Failed to paste arena " + arenaName, e);
                return false;
            }
        });
    }

    public static CompletableFuture<Void> clearArena(String arenaName, BlockVector3 center) {
        ArenaRecord arena =
                Solar.context().configManager.arenasRecord().arenas().get(arenaName);
        World world = Bukkit.getWorld(ARENA_WORLD);
        if (arena == null || world == null) {
            return CompletableFuture.failedFuture(new IllegalStateException("Cannot clear arena: " + arenaName));
        }

        int originX = (arena.minX() + arena.maxX()) / 2;
        int originZ = (arena.minZ() + arena.maxZ()) / 2;
        BlockVector3 min =
                BlockVector3.at(center.x() + arena.minX() - originX, center.y(), center.z() + arena.minZ() - originZ);
        BlockVector3 max = BlockVector3.at(
                center.x() + arena.maxX() - originX,
                center.y() + arena.maxY() - arena.minY(),
                center.z() + arena.maxZ() - originZ);

        return CompletableFuture.runAsync(() -> {
            com.sk89q.worldedit.world.World weWorld = BukkitAdapter.adapt(world);
            try (EditSession editSession = newSession(weWorld)) {
                BlockState air = BlockTypes.AIR.getDefaultState();
                editSession.setBlocks((Region) new CuboidRegion(weWorld, min, max), air);
            } catch (WorldEditException e) {
                throw new IllegalStateException("Failed to clear arena " + arenaName, e);
            }
        });
    }

    private static EditSession newSession(com.sk89q.worldedit.world.World world) {
        return WorldEdit.getInstance()
                .newEditSessionBuilder()
                .world(world)
                .fastMode(true)
                .changeSetNull()
                .limitUnlimited()
                .checkMemory(false)
                .build();
    }

    private static ClipboardFormat format() {
        ClipboardFormat format = ClipboardFormats.findByAlias(SCHEMATIC_FORMAT);
        if (format == null) {
            throw new IllegalStateException("Sponge schematic format not found");
        }
        return format;
    }

    /**
     * Builds a brand-new clipboard from the cached schematic bytes. The caller must
     * close it.
     */
    private static Clipboard readClipboard(String arenaName, ArenaRecord arena) {
        byte[] bytes = SCHEMATIC_BYTES.computeIfAbsent(arenaName, name -> readSchematicBytes(arena));
        try (ClipboardReader reader = format().getReader(new ByteArrayInputStream(bytes))) {
            return reader.read();
        } catch (IOException e) {
            throw new UncheckedIOException("Failed to parse schematic for " + arenaName, e);
        }
    }

    private static byte[] readSchematicBytes(ArenaRecord arena) {
        File file = new File(Solar.instance().getDataFolder(), arena.schematicPath());
        try {
            return Files.readAllBytes(file.toPath());
        } catch (IOException e) {
            throw new UncheckedIOException("Failed to read " + file, e);
        }
    }
}
