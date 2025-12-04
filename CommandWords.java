import java.util.HashMap;
import java.util.Map;

public class CommandWords {
    private Map<String, String> validCommands;

    public CommandWords() {
        validCommands = new HashMap<>();
        validCommands.put("go", "Move to another room");
        validCommands.put("quit", "End the game");
        validCommands.put("help", "Show help");
        validCommands.put("look", "Look around");
        validCommands.put("take", "Pick up an item");
        validCommands.put("drop", "Drop an item");
        validCommands.put("inventory", "Show your inventory");
        validCommands.put("save", "Save your game");
        validCommands.put("load", "load your game");
    }

    public boolean isCommand(String commandWord) {
        return validCommands.containsKey(commandWord);
    }

    public void showAll() {
        System.out.println("Valid commands are:");
        for (Map.Entry<String, String> entry : validCommands.entrySet()) {
            System.out.println("  " + entry.getKey() + " - " + entry.getValue());

        }
    }

}
