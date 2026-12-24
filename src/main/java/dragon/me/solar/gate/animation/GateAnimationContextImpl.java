package dragon.me.solar.gate.animation;

import com.sk89q.worldedit.math.BlockVector3;
import dragon.me.solar.api.gates.Gate;
import dragon.me.solar.api.gates.GateBlock;
import dragon.me.solar.api.gates.animation.GateAnimationCtx;
import dragon.me.solar.gate.renderer.GateRenderer;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.block.data.BlockData;
import org.bukkit.entity.BlockDisplay;

public final class GateAnimationContextImpl implements GateAnimationCtx {
    private final Gate gate;
    private final int duration;
    private final World world;
    private final BlockVector3 origin;
    private final GateRenderer renderer;
    private final BlockData openBlock;
    private final Set<GateBlock> allowed;
    private final List<BlockDisplay> displays = new ArrayList<>();
    private boolean active = true;

    public GateAnimationContextImpl(
            Gate gate, int duration, World world, BlockVector3 origin, GateRenderer renderer, BlockData openBlock) {
        this.gate = gate;
        this.duration = duration;
        this.world = world;
        this.origin = origin;
        this.renderer = renderer;
        this.openBlock = openBlock.clone();
        this.allowed = Set.copyOf(gate.getBlocks());
    }

    @Override
    public Gate getGate() {
        return gate;
    }

    @Override
    public List<GateBlock> getBlocks() {
        return gate.getBlocks();
    }

    @Override
    public int getDuration() {
        return duration;
    }

    @Override
    public BlockData getOpenBlock() {
        return openBlock.clone();
    }

    private void checkBlock(GateBlock block) {
        if (!org.bukkit.Bukkit.isPrimaryThread())
            throw new IllegalStateException("Gate changes require the server thread");
        if (!active) throw new IllegalStateException("Gate animation has ended");
        if (!allowed.contains(block)) throw new IllegalArgumentException("Block does not belong to this gate");
    }

    @Override
    public BlockDisplay spawnBlockDisplay(GateBlock block) {
        checkBlock(block);
        Location location =
                new Location(world, origin.x() + block.getX(), origin.y() + block.getY(), origin.z() + block.getZ());
        BlockDisplay display = world.spawn(location, BlockDisplay.class, entity -> {
            entity.setBlock(block.getOriginalData().clone());
            entity.setPersistent(false);
        });
        displays.add(display);
        return display;
    }

    @Override
    public void setBlock(GateBlock block, BlockData data) {
        checkBlock(block);
        renderer.setBlock(world, origin, block, data);
    }

    public void deactivate() {
        active = false;
        displays.forEach(BlockDisplay::remove);
        displays.clear();
    }
}
