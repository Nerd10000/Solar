package dragon.me.solar.gate.renderer.impl;

import com.sk89q.worldedit.math.BlockVector3;
import dragon.me.solar.api.gates.GateBlock;
import dragon.me.solar.gate.renderer.GateRenderer;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.block.data.BlockData;

public final class WorldGateRenderer implements GateRenderer {
    @Override
    public void setBlock(World world, BlockVector3 origin, GateBlock block, BlockData data) {
        Block target =
                world.getBlockAt(origin.x() + block.getX(), origin.y() + block.getY(), origin.z() + block.getZ());
        if (!target.getBlockData().matches(data) || !data.matches(target.getBlockData())) {
            target.setBlockData(data.clone(), false);
        }
    }
}
