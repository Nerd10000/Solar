package dragon.me.solar.arena;

import com.sk89q.worldedit.math.BlockVector3;
import dragon.me.solar.configs.records.ArenaRecord;

public class InMemoryArena {

    public String name;
    public int minX, minY, minZ, maxX, maxY, maxZ;
    public ArenaSpawn spawn1, spawn2, center;
    public boolean isMinBorderSet, isMaxBorderSet, isSpawns1Set, isSpawn2Set;

    public InMemoryArena(String name) {
        this.name = name;
    }

    public boolean canBeFinalized() {

        return isMinBorderSet && isMaxBorderSet && isSpawn2Set && isSpawns1Set;
    }

    /** Both edge-selection orders are accepted by gate validation. */
    public boolean containsBlock(long x, long y, long z) {
        return x >= Math.min(minX, maxX)
                && x <= Math.max(minX, maxX)
                && y >= Math.min(minY, maxY)
                && y <= Math.max(minY, maxY)
                && z >= Math.min(minZ, maxZ)
                && z <= Math.max(minZ, maxZ);
    }

    public String boundsDescription() {
        return "(" + Math.min(minX, maxX) + ", " + Math.min(minY, maxY) + ", " + Math.min(minZ, maxZ) + ") to ("
                + Math.max(minX, maxX) + ", " + Math.max(minY, maxY) + ", " + Math.max(minZ, maxZ) + ")";
    }

    public BlockVector3 getPasteOrigin() {
        return BlockVector3.at((minX + maxX) / 2, minY, (minZ + maxZ) / 2);
    }

    public ArenaRecord toRecord() {

        return new ArenaRecord(
                name, minX, minY, minZ, maxX, maxY, maxZ, center, spawn1, spawn2, "schem/" + name + ".schem");
    }
}
