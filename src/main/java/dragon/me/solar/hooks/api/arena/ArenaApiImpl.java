package dragon.me.solar.hooks.api.arena;

import dragon.me.solar.api.arena.Arena;
import dragon.me.solar.api.arena.ArenaAPI;
import dragon.me.solar.arena.ArenaManager;
import dragon.me.solar.hooks.api.ApiThreadGuard;
import java.util.List;
import java.util.Optional;

public final class ArenaApiImpl implements ArenaAPI {

    private final ArenaManager arenaManager;

    public ArenaApiImpl(ArenaManager arenaManager) {
        this.arenaManager = arenaManager;
    }

    @Override
    public Optional<Arena> getArena(String name) {
        ApiThreadGuard.requireServerThread("Arena lookup");
        return Optional.ofNullable(arenaManager.getArena(name))
                .map(arena -> dragon.me.solar.Solar.context().gateService.snapshot(arena.name));
    }

    @Override
    public List<Arena> getArenas() {
        ApiThreadGuard.requireServerThread("Arena lookup");
        return arenaManager.getArenas().values().stream()
                .map(arena -> dragon.me.solar.Solar.context().gateService.snapshot(arena.name))
                .toList();
    }
}
