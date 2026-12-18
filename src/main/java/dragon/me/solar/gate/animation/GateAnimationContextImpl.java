/*package dragon.me.solar.gate.animation;

import dragon.me.solar.api.gates.Gate;
import dragon.me.solar.api.gates.GateBlock;
import dragon.me.solar.api.gates.animation.GateAnimationCtx;
import dragon.me.solar.arena.InMemoryArena;
import dragon.me.solar.gate.renderer.GateRenderer;
import org.bukkit.block.data.BlockData;

import java.util.List;

public class GateAnimationContextImpl implements GateAnimationCtx {

    private  final Gate gate;
    private  final InMemoryArena arena;
    private  final GateRenderer renderer;
    private  final int duration;

    public GateAnimationContextImpl(Gate gate, InMemoryArena arena, GateRenderer renderer, int duration) {
        this.gate = gate;
        this.arena = arena;
        this.renderer = renderer;
        this.duration = duration;
    }


    @Override
    public List<GateBlock> getBlocks() {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'getBlocks'");
    }

    @Override
    public int getDuration() {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'getDuration'");
    }

    @Override
    public Gate getGate() {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'getGate'");
    }

    @Override
    public void setBlock(GateBlock arg0, BlockData arg1) {
        renderer.setBlock(arena, arg0, arg1);
    }

}
*/
