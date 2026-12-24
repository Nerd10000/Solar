package dragon.me.solar.gate;

import static org.junit.jupiter.api.Assertions.*;

import dragon.me.solar.api.gates.Gate;
import dragon.me.solar.api.gates.GateBlock;
import dragon.me.solar.api.gates.animation.GateAnimationCtx;
import dragon.me.solar.gate.animation.LayerAnimation;
import dragon.me.solar.gate.model.GateDirection;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.List;
import org.bukkit.block.data.BlockData;
import org.junit.jupiter.api.Test;

class LayerAnimationTests {
    private static BlockData data() {
        return (BlockData) Proxy.newProxyInstance(
                BlockData.class.getClassLoader(),
                new Class<?>[] {BlockData.class},
                (proxy, method, args) -> switch (method.getName()) {
                    case "clone" -> proxy;
                    case "hashCode" -> System.identityHashCode(proxy);
                    case "equals" -> proxy == args[0];
                    default -> throw new UnsupportedOperationException(method.getName());
                });
    }

    private static final class Context implements GateAnimationCtx {
        final List<GateBlock> blocks;
        final List<GateBlock> changed = new ArrayList<>();

        Context(List<GateBlock> blocks) {
            this.blocks = blocks;
        }

        @Override
        public Gate getGate() {
            return null;
        }

        @Override
        public List<GateBlock> getBlocks() {
            return blocks;
        }

        @Override
        public int getDuration() {
            return 10;
        }

        @Override
        public BlockData getOpenBlock() {
            return data();
        }

        @Override
        public org.bukkit.entity.BlockDisplay spawnBlockDisplay(GateBlock block) {
            throw new UnsupportedOperationException();
        }

        @Override
        public void setBlock(GateBlock block, BlockData data) {
            changed.add(block);
        }
    }

    @Test
    void opensBottomLayersFirstAndFinishesRemainingBlocks() {
        BlockData data = data();
        GateBlock bottom = new GateBlock(0, 0, 0, data);
        GateBlock top = new GateBlock(0, 2, 0, data);
        Context ctx = new Context(List.of(top, bottom));
        var session = new LayerAnimation(GateDirection.UP, data).create(ctx);
        session.tick(0);
        assertEquals(List.of(bottom), ctx.changed);
        session.finish();
        session.finish();
        assertEquals(List.of(bottom, top), ctx.changed);
    }

    @Test
    void allOpensImmediately() {
        BlockData data = data();
        GateBlock a = new GateBlock(0, 0, 0, data);
        GateBlock b = new GateBlock(1, 0, 0, data);
        Context ctx = new Context(List.of(a, b));
        new LayerAnimation(GateDirection.ALL, data).create(ctx).tick(0);
        assertEquals(List.of(a, b), ctx.changed);
    }

    @Test
    void opensCompleteRowsInOrder() {
        BlockData data = data();
        List<GateBlock> blocks = new ArrayList<>();
        for (int y = 0; y < 3; y++) for (int x = 0; x < 5; x++) blocks.add(new GateBlock(x, y, 0, data));
        Context ctx = new Context(blocks);
        var session = new LayerAnimation(GateDirection.UP, data).create(ctx);
        session.tick(0);
        assertEquals(blocks.subList(0, 5), ctx.changed);
        session.tick(4);
        assertEquals(blocks.subList(0, 10), ctx.changed);
        session.finish();
        assertEquals(blocks, ctx.changed);
    }
}
