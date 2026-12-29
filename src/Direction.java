public enum Direction {
    NORTH("N", "North", -1, 0),
    SOUTH("S", "South", 1, 0),
    EAST("E", "East", 0, 1),
    WEST("W", "West", 0, -1);

    private final String code;
    private final String displayName;
    private final int rowDelta;
    private final int colDelta;

    Direction(String code, String displayName, int rowDelta, int colDelta) {
        this.code = code;
        this.displayName = displayName;
        this.rowDelta = rowDelta;
        this.colDelta = colDelta;
    }

    public String getCode() {
        return code;
    }

    public String getDisplayName() {
        return displayName;
    }

    public int getRowDelta() {
        return rowDelta;
    }

    public int getColDelta() {
        return colDelta;
    }

    public Direction opposite() {
        return switch (this) {
            case NORTH -> SOUTH;
            case SOUTH -> NORTH;
            case EAST -> WEST;
            case WEST -> EAST;
        };
    }

    public static Direction fromInput(String input) {
        if (input == null) {
            return null;
        }
        return switch (input.trim().toUpperCase()) {
            case "N", "NORTH" -> NORTH;
            case "S", "SOUTH" -> SOUTH;
            case "E", "EAST" -> EAST;
            case "W", "WEST" -> WEST;
            default -> null;
        };
    }
}
