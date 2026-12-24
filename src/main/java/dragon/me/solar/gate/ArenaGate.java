package dragon.me.solar.gate;

import dragon.me.solar.api.arena.Arena;
import dragon.me.solar.api.gates.Gate;
import dragon.me.solar.api.gates.GateBlock;
import dragon.me.solar.api.gates.GateRenderMode;
import dragon.me.solar.gate.model.GateDefinition;
import java.util.List;

public record ArenaGate(String id, Arena arena, List<GateBlock> blocks) implements Gate {
    public ArenaGate {
        blocks = blocks.stream()
                .map(b -> new GateBlock(
                        b.getX(), b.getY(), b.getZ(), b.getOriginalData().clone()))
                .toList();
    }

    public ArenaGate(GateDefinition definition, Arena arena) {
        this(definition.id(), arena, definition.blocks());
    }

    @Override
    public String getId() {
        return id;
    }

    @Override
    public Arena getArena() {
        return arena;
    }

    @Override
    public List<GateBlock> getBlocks() {
        return blocks;
    }

    @Override
    public GateRenderMode getRenderMode() {
        return GateRenderMode.WORLD;
    }
}
