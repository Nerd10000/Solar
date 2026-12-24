package dragon.me.solar.gate.model;

import dragon.me.solar.api.gates.GateBlock;
import java.util.List;

/** Coordinates are relative to the arena paste origin. */
public record GateDefinition(
        String id,
        List<GateBlock> blocks,
        String animation,
        int durationTicks,
        int delayTicks,
        String direction,
        String openBlock,
        boolean enabled) {
    public GateDefinition {
        blocks = List.copyOf(blocks);
        if (durationTicks < 1 || delayTicks < 0) throw new IllegalArgumentException("Invalid gate timing");
    }
}
