package dragon.me.solar.gate.renderer;

import com.sk89q.worldedit.math.BlockVector3;
import dragon.me.solar.api.gates.GateBlock;
import org.bukkit.World;
import org.bukkit.block.data.BlockData;

public interface GateRenderer {
    void setBlock(World world, BlockVector3 origin, GateBlock block, BlockData data);

    default void reset(World world, BlockVector3 origin, Iterable<GateBlock> blocks) {
        blocks.forEach(block -> setBlock(world, origin, block, block.getOriginalData()));
    }
}
