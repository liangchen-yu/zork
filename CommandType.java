public enum CommandType {
    GO("go", "Move to another room"),
    TAKE("take", "Pick up an item"),
    DROP("drop", "Drop an item"),
    INVENTORY("inventory", "Show your inventory"),
    LOOK("look", "Look around the room"),
    HELP("help", "Show available commands"),
    SAVE("save", "Save your game"),
    LOAD("load", "Load your game"),
    QUIT("quit", "Exit the game"),
    UNKNOWN("", "Unknown command");

    private final String command;
    private final String description;

    CommandType(String command, String description) {
        this.command = command;
        this.description = description;
    }

    public String getCommand() {
        return command;
    }

    public String getDescription() {
        return description;
    }

    // Convert string to CommandType
    public static CommandType fromString(String text) {
        for (CommandType type : CommandType.values()) {
            if (type.command.equalsIgnoreCase(text)) {
                return type;
            }
        }
        return UNKNOWN;
    }

    @Override
    public String toString() {
        return command;
    }
}
