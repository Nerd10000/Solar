package dragon.me.solar.gate.animation;

import dragon.me.solar.api.gates.GateBlock;
import dragon.me.solar.api.gates.animation.GateAnimation;
import dragon.me.solar.api.gates.animation.GateAnimationCtx;
import dragon.me.solar.api.gates.animation.GateAnimationSession;
import java.util.ArrayList;
import java.util.List;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.entity.BlockDisplay;

/** Lifts the entire gate as display entities, using client teleport interpolation. */
public final class LiftAnimation implements GateAnimation {
    @Override
    public String getId() {
        return "lift";
    }

    @Override
    public GateAnimationSession create(GateAnimationCtx ctx) {
        var air = Bukkit.createBlockData("minecraft:air");
        List<BlockDisplay> displays = new ArrayList<>();
        List<Location> starts = new ArrayList<>();
        int minY = ctx.getBlocks().stream().mapToInt(GateBlock::getY).min().orElse(0);
        int maxY = ctx.getBlocks().stream().mapToInt(GateBlock::getY).max().orElse(0);
        double height = (double) maxY - minY + 1;
        for (GateBlock block : ctx.getBlocks()) {
            BlockDisplay display = ctx.spawnBlockDisplay(block);
            display.setTeleportDuration(2);
            displays.add(display);
            starts.add(display.getLocation());
            ctx.setBlock(block, air);
        }
        return new GateAnimationSession() {
            @Override
            public void tick(int elapsedTicks) {
                if (elapsedTicks % 2 != 0) return;
                double t = Math.min(1.0, (elapsedTicks + 1.0) / ctx.getDuration());
                double eased = t * t * (3 - 2 * t);
                for (int i = 0; i < displays.size(); i++) {
                    displays.get(i).teleport(starts.get(i).clone().add(0, height * eased, 0));
                }
            }

            @Override
            public void finish() {
                for (GateBlock block : ctx.getBlocks()) ctx.setBlock(block, ctx.getOpenBlock());
                displays.forEach(BlockDisplay::remove);
            }
        };
    }
}
