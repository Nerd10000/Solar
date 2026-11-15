package dragon.me.solar.arena;

import com.sk89q.worldedit.math.BlockVector3;
import dragon.me.solar.configs.ConfigManager;
import java.util.ArrayDeque;
import java.util.HashSet;
import java.util.Queue;
import java.util.Set;

public class GridManager {

    private final Queue<Integer> freeSlots = new ArrayDeque<>();
    private final Set<Integer> allocatedSlots = new HashSet<>();
    private final ConfigManager configManager;
    private int nextSlot = 0;

    public GridManager(ConfigManager configManager) {
        this.configManager = configManager;
    }

    public BlockVector3 getCenter(int i) {
        int row = i / configManager.settingsRecord().arena().column();
        int column = i % configManager.settingsRecord().arena().column();

        return BlockVector3.at(
                column * configManager.settingsRecord().arena().offset(),
                configManager.settingsRecord().arena().y(),
                row * configManager.settingsRecord().arena().offset());
    }

    public int allocate() {
        int slot;
        if (!freeSlots.isEmpty()) {
            slot = freeSlots.poll();
        } else {
            slot = nextSlot++;
        }
        allocatedSlots.add(slot);
        return slot;
    }

    public void free(int slot) {
        if (allocatedSlots.remove(slot)) {
            freeSlots.offer(slot);
        }
    }
}
