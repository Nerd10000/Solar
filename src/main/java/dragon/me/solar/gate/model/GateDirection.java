package dragon.me.solar.gate.model;

public enum GateDirection {
    UP,
    DOWN,
    NORTH,
    SOUTH,
    EAST,
    WEST,
    ALL,
    RANDOM;

    public int coordinate(int x, int y, int z) {
        return switch (this) {
            case UP -> y;
            case DOWN -> -y;
            case NORTH -> -z;
            case SOUTH -> z;
            case EAST -> x;
            case WEST -> -x;
            default -> 0;
        };
    }
}
