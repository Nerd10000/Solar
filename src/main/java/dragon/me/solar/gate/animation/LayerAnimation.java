package dragon.me.solar.gate.animation;

import dragon.me.solar.api.gates.GateBlock;
import dragon.me.solar.api.gates.animation.GateAnimation;
import dragon.me.solar.api.gates.animation.GateAnimationCtx;
import dragon.me.solar.api.gates.animation.GateAnimationSession;
import dragon.me.solar.gate.model.GateDirection;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Random;
import org.bukkit.block.data.BlockData;

/** Opens blocks in directional layers, in a repeatable random order, or all at once. */
public final class LayerAnimation implements GateAnimation {
    private final GateDirection direction;
    private final BlockData openData;

    public LayerAnimation(GateDirection direction, BlockData openData) {
        this.direction = direction;
        this.openData = openData.clone();
    }

    @Override
    public String getId() {
        return "layer";
    }

    @Override
    public GateAnimationSession create(GateAnimationCtx ctx) {
        List<GateBlock> blocks = new ArrayList<>(ctx.getBlocks());
        if (direction == GateDirection.RANDOM) {
            java.util.Collections.shuffle(
                    blocks, new Random(ctx.getGate().getId().hashCode()));
        } else if (direction != GateDirection.ALL) {
            blocks.sort(Comparator.comparingInt(this::coordinate)
                    .thenComparingInt(GateBlock::getX)
                    .thenComparingInt(GateBlock::getY)
                    .thenComparingInt(GateBlock::getZ));
        }
        List<Integer> ranks = new ArrayList<>(blocks.size());
        int rank = -1;
        Integer previous = null;
        for (GateBlock block : blocks) {
            int value = coordinate(block);
            if (direction == GateDirection.RANDOM || previous == null || value != previous) rank++;
            ranks.add(rank);
            previous = value;
        }
        int groups = rank + 1;
        return new GateAnimationSession() {
            private int next;

            @Override
            public void tick(int elapsedTicks) {
                int visible = direction == GateDirection.ALL
                        ? groups
                        : (int) Math.min(groups, (long) Math.max(0, elapsedTicks) * groups / ctx.getDuration() + 1);
                while (next < blocks.size() && ranks.get(next) < visible) {
                    ctx.setBlock(blocks.get(next++), openData);
                }
            }

            @Override
            public void finish() {
                while (next < blocks.size()) ctx.setBlock(blocks.get(next++), openData);
            }
        };
    }

    private int coordinate(GateBlock block) {
        return direction.coordinate(block.getX(), block.getY(), block.getZ());
    }
}
