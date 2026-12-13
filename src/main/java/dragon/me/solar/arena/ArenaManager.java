package dragon.me.solar.arena;

import dragon.me.solar.api.kit.KitFlagKeys;
import dragon.me.solar.configs.records.ArenaRecord;
import dragon.me.solar.configs.records.ArenasRecord;
import dragon.me.solar.kit.InMemoryKit;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;

public class ArenaManager {
    private final Map<String, InMemoryArena> ARENAS = new HashMap<>();

    public void create(InMemoryArena arena) {
        if (ARENAS.containsKey(arena.name)) {
            throw new RuntimeException("Arena already exists!");
        }
        ARENAS.put(arena.name, arena);
    }

    public InMemoryArena getArena(String name) {
        return ARENAS.get(name);
    }

    public Map<String, InMemoryArena> getArenas() {
        return Map.copyOf(ARENAS);
    }

    public void load(ArenasRecord record) {
        // Drop arenas that are no longer in the file.
        ARENAS.keySet().retainAll(record.arenas().keySet());

        for (Map.Entry<String, ArenaRecord> entry : record.arenas().entrySet()) {
            ArenaRecord saved = entry.getValue();
            // Reuse the existing instance so references to it stay valid.
            InMemoryArena arena = ARENAS.computeIfAbsent(entry.getKey(), InMemoryArena::new);

            arena.minX = saved.minX();
            arena.minY = saved.minY();
            arena.minZ = saved.minZ();
            arena.maxX = saved.maxX();
            arena.maxY = saved.maxY();
            arena.maxZ = saved.maxZ();
            arena.spawn1 = saved.spawn1();
            arena.spawn2 = saved.spawn2();
            arena.center = saved.center();

            arena.isSpawns1Set = saved.spawn1() != null;
            arena.isSpawn2Set = saved.spawn2() != null;
            arena.isMinBorderSet = true;
            arena.isMaxBorderSet = true;
        }
    }

    public String resolveArenaName(String map, InMemoryKit kit) {
        var arenas = getArenas();

        String recoverableMap = "random";

        if (map != null) {
            recoverableMap = map;
        }

        if (recoverableMap.equalsIgnoreCase("random")) {
            var eligibleArenas = arenas.values().stream()
                    .filter(arena -> kit.flags.get(KitFlagKeys.MAPS).contains("*")
                            || kit.flags.get(KitFlagKeys.MAPS).stream()
                                    .anyMatch(allowedMap -> allowedMap.equalsIgnoreCase(arena.name)))
                    .toList();

            if (eligibleArenas.isEmpty()) {
                return null;
            }

            return eligibleArenas.get(ThreadLocalRandom.current().nextInt(eligibleArenas.size())).name;
        }

        String requestedMap = recoverableMap;
        var arena = arenas.values().stream()
                .filter(candidate -> candidate.name.equalsIgnoreCase(requestedMap))
                .findFirst()
                .orElse(null);
        if (arena == null) {
            return null;
        }

        boolean allowed = kit.flags.get(KitFlagKeys.MAPS).contains("*")
                || kit.flags.get(KitFlagKeys.MAPS).stream()
                        .anyMatch(allowedMap -> allowedMap.equalsIgnoreCase(arena.name));
        return allowed ? arena.name : null;
    }

    public void deleteArena(InMemoryArena arena) {
        ARENAS.remove(arena.name);
    }
}
