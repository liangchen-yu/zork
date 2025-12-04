public enum Direction {
    NORTH("north"),
    SOUTH("south"),
    EAST("east"),
    WEST("west"),
    UP("up"),
    DOWN("down");

    private final String text;

    Direction(String text) {
        this.text = text;
    }

    public String getText() {
        return text;
    }

    // Convert string to enum
    public static Direction fromString(String text) {
        for (Direction d : Direction.values()) {
            if (d.text.equalsIgnoreCase(text)) {
                return d;
            }
        }
        return null;
    }

    @Override
    public String toString() {
        return text;
    }
}
