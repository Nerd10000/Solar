package dragon.me.solar.gate.renderer.impl;
/*
import com.sk89q.worldedit.math.BlockVector3;
import dragon.me.solar.api.gates.Gate;
import dragon.me.solar.api.gates.GateBlock;
import dragon.me.solar.arena.InMemoryArena;
import dragon.me.solar.gate.renderer.GateRenderer;
import org.bukkit.Bukkit;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.block.data.BlockData;

public class WorldGateRenderer implements GateRenderer {

    @Override
    public void setBlock(InMemoryArena arena, GateBlock block, BlockData blockData) {

        BlockVector3 origin = arena.getPasteOrigin();

        World world = Bukkit.getWorld("arenas");

        if (world == null) {
            return;
        }

        Block bukkitBlock = world.getBlockAt(origin.x() + block.getX(), origin.y() + block.getY(), origin.z() + block.getZ());

        if (bukkitBlock.getBlockData() != blockData) {
            bukkitBlock.setBlockData(blockData.clone(), false);
        }



    }

    @Override
    public void reset(InMemoryArena arena,Gate gate) {

        gate.getBlocks().forEach(b -> {

            setBlock(arena, b, b.getOriginalData());

        });

    }

}
*/
