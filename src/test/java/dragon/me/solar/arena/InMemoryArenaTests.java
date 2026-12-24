package dragon.me.solar.arena;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class InMemoryArenaTests {

    @Test
    void arenaCanBeFinalizedOnlyWhenBothBordersAndSpawnsAreSet() {
        InMemoryArena arena = new InMemoryArena("arena");

        assertThat(arena.canBeFinalized()).isFalse();

        arena.isMinBorderSet = true;
        arena.isMaxBorderSet = true;
        arena.isSpawns1Set = true;
        assertThat(arena.canBeFinalized()).isFalse();

        arena.isSpawn2Set = true;
        assertThat(arena.canBeFinalized()).isTrue();
    }

    @Test
    void recordContainsArenaBoundsSpawnsAndSchematicPath() {
        InMemoryArena arena = new InMemoryArena("duel");
        arena.minX = 1;
        arena.minY = 2;
        arena.minZ = 3;
        arena.maxX = 4;
        arena.maxY = 5;
        arena.maxZ = 6;
        ArenaSpawn spawn1 = new ArenaSpawn(1, 2, 3, 0, 0);
        ArenaSpawn spawn2 = new ArenaSpawn(4, 5, 6, 90, 0);
        ArenaSpawn center = new ArenaSpawn(2.5, 3.5, 4.5, 0, 0);
        arena.spawn1 = spawn1;
        arena.spawn2 = spawn2;
        arena.center = center;

        var record = arena.toRecord();

        assertThat(record.name()).isEqualTo("duel");
        assertThat(record.minX()).isEqualTo(1);
        assertThat(record.maxZ()).isEqualTo(6);
        assertThat(record.spawn1()).isSameAs(spawn1);
        assertThat(record.spawn2()).isSameAs(spawn2);
        assertThat(record.center()).isSameAs(center);
        assertThat(record.schematicPath()).isEqualTo("schem/duel.schem");
    }

    @Test
    void gateBoundsAcceptEitherCornerOrder() {
        InMemoryArena arena = new InMemoryArena("duel");
        arena.minX = 12;
        arena.minY = 80;
        arena.minZ = -4;
        arena.maxX = -8;
        arena.maxY = 60;
        arena.maxZ = 10;

        assertThat(arena.containsBlock(-8, 60, -4)).isTrue();
        assertThat(arena.containsBlock(12, 80, 10)).isTrue();
        assertThat(arena.containsBlock(13, 70, 0)).isFalse();
        assertThat(arena.containsBlock(0, 59, 0)).isFalse();
    }
}
