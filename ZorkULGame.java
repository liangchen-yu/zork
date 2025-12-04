import java.util.Random;
import java.util.Collections;
import java.util.List;
import java.util.Arrays;
import java.io.*;

public class ZorkULGame {
    private Parser parser;
    private Character player;
    private GameState gameState;
    private String generatedCode;
    private boolean ratHasShownCloset;
    private boolean debugMode = false;

    // Rooms stored as instance variables for save/load
    private Room hallway, basement, garage, office, bathroom, bedroom, attic, stairs, upstairs, exit;

    public ZorkULGame() {
        generateRandomCode();
        createRooms();
        parser = new Parser();
        gameState = GameState.PLAYING;
        ratHasShownCloset = false;
    }

    private void generateRandomCode() {
        Random rand = new Random();
        int code = rand.nextInt(900) + 100; // 100-999
        generatedCode = String.valueOf(code);
        System.out.println("DEBUG: Generated code is " + generatedCode); // For testing
    }

    public String getGeneratedCode() {
        return generatedCode;
    }

    /**
     * CHEAT/DEBUG MODE
     * Gives player all essential items instantly
     */
    public void activateDebugMode() {
        if (debugMode) {
            return; // Already activated
        }

        debugMode = true;

        // Give all essential items
        player.addItem(new Tool("rope", "a long, frayed rope. Debug mode item.", "attic_trapdoor"));
        player.addItem(new Tool("wrench", "a heavy steel wrench. Debug mode item.", "drawer"));
        player.addItem(new Clue("notebook", "a weathered leather notebook",
                "DEBUG: The code is: " + generatedCode));
        player.addItem(new Key("key", "a tarnished brass exit key. Debug mode item.", "exit"));

        System.out.println("Debug mode on - All items added to player inventory!");
    }

    private void createRooms() {
        // Create rooms with atmospheric descriptions
        basement = new Room("in the cold, damp basement. Water drips from rusty pipes overhead");
        hallway = new Room("in the narrow, shadowy hallway. Peeling wallpaper hangs from the walls");
        garage = new Room("in the dusty garage. Old tools and forgotten furniture litter the floor");
        office = new Room("in the cluttered work office. Papers are scattered across a worn desk");
        bathroom = new Room("in the grimy bathroom. The mirror is cracked and the faucet drips steadily");
        bedroom = new Room("in your abandoned bedroom. The bed sheets are stained and moth-eaten");
        stairs = new Room("on the creaky wooden stairs. Each step groans under your weight");
        attic = new Room("in the dark, suffocating attic. Cobwebs hang from every corner");
        upstairs = new Room("upstairs in the dim corridor. Moonlight filters through a broken window");
        exit = new Room("at the heavy exit door. Freedom lies beyond");

        // Connect rooms
        basement.setExit(Direction.NORTH, hallway);
        hallway.setExit(Direction.SOUTH, basement);
        hallway.setExit(Direction.EAST, stairs);
        hallway.setExit(Direction.WEST, garage);
        hallway.setExit(Direction.NORTH, exit);
        garage.setExit(Direction.EAST, hallway);
        stairs.setExit(Direction.WEST, hallway);
        stairs.setExit(Direction.UP, upstairs);
        upstairs.setExit(Direction.DOWN, stairs);
        upstairs.setExit(Direction.EAST, bedroom);
        bedroom.setExit(Direction.WEST, upstairs);
        bedroom.setExit(Direction.NORTH, bathroom);
        bathroom.setExit(Direction.SOUTH, bedroom);
        upstairs.setExit(Direction.UP, attic);
        attic.setExit(Direction.DOWN, upstairs);
        upstairs.setExit(Direction.WEST, office);
        office.setExit(Direction.EAST, upstairs);

        // Lock critical doors
        hallway.lockExit(Direction.NORTH, "key");
        upstairs.lockExit(Direction.UP, "rope");

        // ===== ATTIC SETUP =====
        NPC rat = new NPC("rat", "a small gray rat with beady eyes");
        rat.addDialogue("The rat squeaks and scurries behind the closet!");
        rat.addDialogue("The rat scratches at something behind the closet...");
        rat.addDialogue("The rat stares at you, then looks toward the closet.");
        rat.setHintLocation("closet");
        attic.addNPC(rat);

        Furniture closet = new Furniture("closet", "a tall, dusty wooden closet");
        closet.setVisible(false);
        attic.addFurniture(closet);

        CodeBox lockedBox = new CodeBox("box", "a small metallic lockbox with a three digit combination", generatedCode);
        Key finalKey = new Key("key", "a tarnished brass key labeled EXIT", "exit");
        lockedBox.setContainedItem(finalKey);

        // ===== OFFICE SETUP =====
        Furniture drawer = new Furniture("drawer", "a heavy metal drawer attached to the desk");
        Clue notebook = new Clue("notebook", "a weathered leather notebook",
                "The notebook's pages are yellowed and brittle. On the last page, three numbers are circled in red ink: " + generatedCode);
        drawer.setHiddenItem(notebook, "You pry open the drawer with the wrench. Inside you find a leather notebook!");
        drawer.setLocked(true, "wrench");
        office.addFurniture(drawer);

        // ===== RANDOM ITEM PLACEMENT =====
        List<Room> randomRooms = Arrays.asList(basement, hallway, garage, bathroom, bedroom, stairs, upstairs);
        Collections.shuffle(randomRooms);

        Tool rope = new Tool("rope", "a long, frayed rope. It looks strong enough to climb.", "attic_trapdoor");
        Tool wrench = new Tool("wrench", "a heavy steel wrench covered in rust. It could pry things open.", "drawer");

        randomRooms.get(0).addItem(rope);
        randomRooms.get(1).addItem(wrench);

        Clue eeriNote = new Clue("note", "a torn piece of paper",
                "Scrawled in shaky handwriting: The attic holds secrets. Climb carefully.");
        randomRooms.get(2).addItem(eeriNote);

        player = new Character("player", basement);
    }

    public void play() {
        printWelcome();

        boolean finished = false;
        while (!finished) {
            Command command = parser.getCommand();
            finished = processCommand(command);
        }
        System.out.println("Thank you for playing. Goodbye.");
    }

    private void printWelcome() {
        System.out.println();
        System.out.println("Welcome to House Escape: Survival Edition.");
        System.out.println("You awaken in darkness. Your head throbs. You must escape.");
        System.out.println("Type 'help' if you need help.");
        System.out.println();
        System.out.println(player.getCurrentRoom().getBaseDescription());
    }

    private boolean processCommand(Command command) {
        try {
            String commandWord = command.getCommandWord();

            if (commandWord == null) {
                throw new InvalidCommandException("unknown");
            }

            CommandType cmdType = CommandType.fromString(commandWord);

            switch (cmdType) {
                case HELP:
                    printHelp();
                    break;
                case GO:
                    goRoom(command);
                    break;
                case TAKE:
                    takeItem(command);
                    break;
                case DROP:
                    dropItem(command);
                    break;
                case INVENTORY:
                    showInventory();
                    break;
                case SAVE:
                    saveGame();
                    break;
                case LOAD:
                    loadGame();
                    break;
                case LOOK:
                    System.out.println(player.getCurrentRoom().getLongDescription());
                    break;
                case QUIT:
                    if (command.hasSecondWord()) {
                        System.out.println("Quit what?");
                        return false;
                    } else {
                        return true;
                    }
                default:
                    if (commandWord.equalsIgnoreCase("interact")) {
                        interactWith(command);
                    } else if (commandWord.equalsIgnoreCase("unlock") || commandWord.equalsIgnoreCase("code")) {
                        enterCode(command);
                    } else {
                        throw new InvalidCommandException(commandWord);
                    }
                    break;
            }
        } catch (InvalidCommandException e) {
            System.out.println("I don't understand that command. Type 'help' for commands.");
        } catch (GameException e) {
            System.out.println("Error: " + e.getMessage());
        } catch (Exception e) {
            System.out.println("An unexpected error occurred: " + e.getMessage());
        }
        return false;
    }

    private void printHelp() {
        System.out.println("You are trapped in this cursed house.");
        System.out.println("Find items, solve puzzles, interact with objects, and escape!");
        System.out.println("\nCommands:");
        System.out.println("  go [direction] - Move to another room");
        System.out.println("  take [item] - Pick up an item");
        System.out.println("  drop [item] - Drop an item");
        System.out.println("  interact [object/npc] - Interact with objects or NPCs");
        System.out.println("  code [3-digit] - Enter code into a lockbox");
        System.out.println("  inventory - Show your items");
        System.out.println("  look - Look around the room");
        System.out.println("  save - Save your game");
        System.out.println("  load - Load your game");
        System.out.println("  help - Show this help");
        System.out.println("  quit - Exit the game");
    }

    private void interactWith(Command command) throws GameException {
        if (!command.hasSecondWord()) {
            throw new GameException("Interact with what?");
        }

        String target = command.getSecondWord();
        Room current = player.getCurrentRoom();

        // Try NPC
        NPC npc = current.findNPC(target);
        if (npc != null) {
            String response = npc.interact();
            System.out.println(response);

            if (npc.getName().equalsIgnoreCase("rat") && !ratHasShownCloset) {
                Furniture closet = current.findFurniture("closet");
                if (closet != null) {
                    closet.setVisible(true);
                    ratHasShownCloset = true;
                    System.out.println("\nThe closet is now visible!");
                }
            }
            return;
        }

        // Try Furniture
        Furniture furn = current.findFurniture(target);
        if (furn != null && furn.isVisible()) {
            if (furn.isLocked()) {
                String tool = furn.getRequiredTool();
                if (playerHasItem(tool)) {
                    furn.unlock();
                    System.out.println("You use the " + tool + " to unlock the " + furn.getName() + ".");
                    String response = furn.interact();
                    System.out.println(response);

                    if (furn.hasHiddenItem()) {
                        Item hiddenItem = furn.getHiddenItem();
                        current.addItem(hiddenItem);
                        furn.clearHiddenItem();
                        System.out.println("The " + hiddenItem.getName() + " is now available to take.");
                    }
                } else {
                    System.out.println(furn.interact());
                }
            } else {
                String response = furn.interact();
                System.out.println(response);

                if (furn.getName().equalsIgnoreCase("closet") && furn.hasBeenSearched()) {
                    CodeBox box = current.findCodeBox("box");
                    if (box == null) {
                        CodeBox lockedBox = new CodeBox("box", "a small metallic lockbox", generatedCode);
                        Key finalKey = new Key("key", "a tarnished brass key labeled EXIT", "exit");
                        lockedBox.setContainedItem(finalKey);
                        current.addCodeBox(lockedBox);
                        System.out.println("\nYou find a locked box hidden behind the closet!");
                    }
                }

                if (furn.hasHiddenItem() && furn.hasBeenSearched()) {
                    Item hiddenItem = furn.getHiddenItem();
                    current.addItem(hiddenItem);
                    furn.clearHiddenItem();
                }
            }
            return;
        }

        // Try CodeBox
        CodeBox box = current.findCodeBox(target);
        if (box != null) {
            System.out.println(box.interact());
            System.out.println("Use 'code [3-digit]' to attempt unlocking.");
            return;
        }

        throw new GameException("There's nothing here called '" + target + "' to interact with.");
    }

    private void enterCode(Command command) throws GameException {
        if (!command.hasSecondWord()) {
            throw new GameException("Enter what code? Use: code [3-digit]");
        }

        Room current = player.getCurrentRoom();
        CodeBox box = current.findCodeBox("box");

        if (box == null) {
            throw new GameException("There's no lockbox here to enter a code into.");
        }

        String inputCode = command.getSecondWord();
        String result = box.tryCode(inputCode);
        System.out.println(result);

        if (box.isUnlocked()) {
            Item key = box.getContainedItem();
            current.addItem(key);
            System.out.println("The " + key.getName() + " is now available to take!");
        }
    }

    private void goRoom(Command command) throws GameException {
        if (!command.hasSecondWord()) {
            throw new GameException("Go where?");
        }

        String directionStr = command.getSecondWord();
        Direction direction = Direction.fromString(directionStr);

        if (direction == null) {
            throw new GameException("Invalid direction! Try: north, south, east, west, up, down");
        }

        Room current = player.getCurrentRoom();
        Room nextRoom = current.getExit(direction);

        if (nextRoom == null) {
            throw new GameException("There is no door in that direction!");
        }

        if (current.isLocked(direction)) {
            String required = current.getRequiredItem(direction);

            if (playerHasItem(required)) {
                current.unlockExit(direction);
                System.out.println("You use the " + required + " to unlock the door.");
            } else {
                throw new GameException("The door is locked. You need the " + required + ".");
            }
        }

        player.setCurrentRoom(nextRoom);
        System.out.println(nextRoom.getBaseDescription());

        if (nextRoom.getDescription().contains("exit door")) {
            if (playerHasItem("key")) {
                System.out.println("\nYou insert the key into the exit door...");
                try {
                    Thread.sleep(1000);
                } catch (InterruptedException e) {
                    // Ignore
                }
                System.out.println("The exit key works! You disappear out the door in the middle of the night, escaping the horrible nightmare.");
                System.out.println("\nYOU WIN!\n");
                gameState = GameState.WON;
            } else {
                System.out.println("The exit door is locked tight. You need a key.");
            }
        }
    }

    private void takeItem(Command command) throws ItemNotFoundException {
        if (!command.hasSecondWord()) {
            System.out.println("Take what?");
            return;
        }

        String itemName = command.getSecondWord();
        Room current = player.getCurrentRoom();
        Item item = current.findItem(itemName);

        if (item == null) {
            throw new ItemNotFoundException(itemName);
        }

        player.addItem(item);
        current.removeItem(item);
        System.out.println("You picked up the " + item.getName() + ".");

        if (item instanceof Clue) {
            Clue clue = (Clue) item;
            System.out.println(clue.getUseMessage());
        }
    }

    private void dropItem(Command command) throws ItemNotFoundException {
        if (!command.hasSecondWord()) {
            System.out.println("Drop what?");
            return;
        }

        String itemName = command.getSecondWord();
        Item toDrop = null;

        for (Item i : player.getInventory()) {
            if (i.getName().equalsIgnoreCase(itemName)) {
                toDrop = i;
                break;
            }
        }

        if (toDrop == null) {
            throw new ItemNotFoundException(itemName);
        }

        player.removeItem(toDrop);
        player.getCurrentRoom().addItem(toDrop);
        System.out.println("You dropped the " + itemName + ".");
    }

    private void showInventory() {
        if (player.getInventory().isEmpty()) {
            System.out.println("You are not carrying anything.");
        } else {
            System.out.println("You are carrying:");
            for (Item i : player.getInventory()) {
                System.out.println("  - " + i.getName() + " (" + i.getType() + "): " + i.getDescription());
            }
        }
    }

    private boolean playerHasItem(String itemName) {
        for (Item item : player.getInventory()) {
            if (item.getName().equalsIgnoreCase(itemName)) {
                return true;
            }
        }
        return false;
    }

    private static final String SAVE_FILE = "game_save.ser";

    public boolean saveGame() {
        try (ObjectOutputStream out = new ObjectOutputStream(new FileOutputStream(SAVE_FILE))) {
            // Save all rooms
            out.writeObject(basement);
            out.writeObject(hallway);
            out.writeObject(garage);
            out.writeObject(office);
            out.writeObject(bathroom);
            out.writeObject(bedroom);
            out.writeObject(attic);
            out.writeObject(stairs);
            out.writeObject(upstairs);
            out.writeObject(exit);

            // Save player
            out.writeObject(player);

            // Save game state variables
            out.writeObject(generatedCode);
            out.writeBoolean(ratHasShownCloset);
            out.writeBoolean(debugMode);
            out.writeObject(gameState);

            System.out.println("Game saved successfully to " + SAVE_FILE);
            return true;
        } catch (IOException e) {
            System.err.println("Error saving game: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    public boolean loadGame() {
        File saveFile = new File(SAVE_FILE);
        if (!saveFile.exists()) {
            System.err.println("No save file found: " + SAVE_FILE);
            return false;
        }

        try (ObjectInputStream in = new ObjectInputStream(new FileInputStream(SAVE_FILE))) {
            // Load all rooms
            basement = (Room) in.readObject();
            hallway = (Room) in.readObject();
            garage = (Room) in.readObject();
            office = (Room) in.readObject();
            bathroom = (Room) in.readObject();
            bedroom = (Room) in.readObject();
            attic = (Room) in.readObject();
            stairs = (Room) in.readObject();
            upstairs = (Room) in.readObject();
            exit = (Room) in.readObject();

            // Load player
            player = (Character) in.readObject();

            // Load game state variables
            generatedCode = (String) in.readObject();
            ratHasShownCloset = in.readBoolean();
            debugMode = in.readBoolean();
            gameState = (GameState) in.readObject();

            System.out.println("Game loaded successfully from " + SAVE_FILE);
            System.out.println(player.getCurrentRoom().getLongDescription());
            return true;
        } catch (IOException | ClassNotFoundException e) {
            System.err.println("Error loading game: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    // ===== GUI METHODS =====

    public Character getPlayer() {
        return player;
    }

    public GameState getGameState() {
        return gameState;
    }

    public String getWelcomeText() {
        return "Welcome to House Escape: Survival Edition.\n" +
                "You awaken in darkness. Your head throbs. You must escape.\n\n" +
                player.getCurrentRoom().getBaseDescription();
    }

    public String goDirection(String direction) {
        StringBuilder sb = new StringBuilder();
        Direction dir = Direction.fromString(direction);

        if (dir == null) {
            return "Invalid direction!";
        }

        Room current = player.getCurrentRoom();
        Room nextRoom = current.getExit(dir);

        if (nextRoom == null) {
            sb.append("There is no door in that direction!\n");
            return sb.toString();
        }

        if (current.isLocked(dir)) {
            String required = current.getRequiredItem(dir);
            if (playerHasItem(required)) {
                current.unlockExit(dir);
                sb.append("You used the ").append(required).append(" to unlock the door.\n\n");
            } else {
                sb.append("Locked! You need: ").append(required).append("\n\n");
                sb.append(current.getLongDescription());
                return sb.toString();
            }
        }

        player.setCurrentRoom(nextRoom);
        sb.append(nextRoom.getBaseDescription());

        if (nextRoom.getDescription().contains("exit door")) {
            if (playerHasItem("key")) {
                sb.append("\n\nYou insert the key into the exit door...\n");
                sb.append("(...)\n");
                sb.append("The exit key works! You disappear out the door in the middle of the night, escaping the horrible nightmare.\n");
                sb.append("\nYOU WIN!");
                gameState = GameState.WON;
            } else {
                sb.append("\n\nThe exit door is locked tight. You need a key.");
            }
        }

        return sb.toString();
    }

    public String takeItemGUI(String itemName) {
        Room current = player.getCurrentRoom();
        Item item = current.findItem(itemName);

        if (item == null) {
            return "That item is not here.\n\n" + current.getLongDescription();
        }

        player.addItem(item);
        current.removeItem(item);

        StringBuilder sb = new StringBuilder();
        sb.append("You picked up the ").append(item.getName()).append(".\n");

        if (item instanceof Clue) {
            Clue clue = (Clue) item;
            sb.append("\n").append(clue.getUseMessage()).append("\n");
        }

        sb.append("\n").append(current.getLongDescription());
        return sb.toString();
    }

    public String dropItemGUI(String itemName) {
        Item toDrop = null;
        for (Item i : player.getInventory()) {
            if (i.getName().equalsIgnoreCase(itemName)) {
                toDrop = i;
                break;
            }
        }

        if (toDrop == null) {
            return "You do not have that item.";
        }

        player.removeItem(toDrop);
        player.getCurrentRoom().addItem(toDrop);
        return "You dropped " + itemName + ".\n\n" + player.getCurrentRoom().getLongDescription();
    }

    public String getInventoryGUI() {
        if (player.getInventory().isEmpty()) {
            return "Your inventory is empty.";
        }

        StringBuilder sb = new StringBuilder("INVENTORY\n\n");
        for (Item i : player.getInventory()) {
            sb.append("• ").append(i.getName()).append(" (").append(i.getType()).append(")\n");
            sb.append("  ").append(i.getDescription()).append("\n\n");
        }
        return sb.toString();
    }

    public String interactGUI(String target) {
        Room current = player.getCurrentRoom();

        // ===== DEBUG MODE CHECK =====
        if (target.equalsIgnoreCase("debug") || target.equalsIgnoreCase("x")) {
            activateDebugMode();
            return "Debugging mode on!\n\n" +
                    "All essential items have been added to your inventory:\n" +
                    "• Rope (for attic access)\n" +
                    "• Wrench (for drawer)\n" +
                    "• Notebook (with code: " + generatedCode + ")\n" +
                    "• Exit Key (final key)\n\n" +
                    "You can now complete the game instantly!\n\n" +
                    current.getLongDescription();
        }

        // Try NPC
        NPC npc = current.findNPC(target);
        if (npc != null) {
            String response = npc.interact();

            if (npc.getName().equalsIgnoreCase("rat") && !ratHasShownCloset) {
                Furniture closet = current.findFurniture("closet");
                if (closet != null) {
                    closet.setVisible(true);
                    ratHasShownCloset = true;
                    response += "\n\n The closet is now visible!";
                }
            }
            return response + "\n\n" + current.getLongDescription();
        }

        // Try Furniture
        Furniture furn = current.findFurniture(target);
        if (furn != null && furn.isVisible()) {
            if (furn.isLocked()) {
                String tool = furn.getRequiredTool();
                if (playerHasItem(tool)) {
                    furn.unlock();
                    String response = "You use the " + tool + " to unlock the " + furn.getName() + ".\n";
                    response += furn.interact();

                    if (furn.hasHiddenItem()) {
                        Item hiddenItem = furn.getHiddenItem();
                        current.addItem(hiddenItem);
                        furn.clearHiddenItem();
                        response += "\n The " + hiddenItem.getName() + " is now available to take.";
                    }
                    return response + "\n\n" + current.getLongDescription();
                } else {
                    return furn.interact();
                }
            } else {
                String response = furn.interact();

                if (furn.getName().equalsIgnoreCase("closet") && furn.hasBeenSearched()) {
                    CodeBox box = current.findCodeBox("box");
                    if (box == null) {
                        CodeBox lockedBox = new CodeBox("box", "a small metallic lockbox", generatedCode);
                        Key finalKey = new Key("key", "a tarnished brass key labeled EXIT", "exit");
                        lockedBox.setContainedItem(finalKey);
                        current.addCodeBox(lockedBox);
                        response += "\n\nYou find a locked box hidden behind the closet!";
                    }
                }

                if (furn.hasHiddenItem() && furn.hasBeenSearched()) {
                    Item hiddenItem = furn.getHiddenItem();
                    current.addItem(hiddenItem);
                    furn.clearHiddenItem();
                }

                return response + "\n\n" + current.getLongDescription();
            }
        }

        // Try CodeBox
        CodeBox box = current.findCodeBox(target);
        if (box != null) {
            return box.interact() + "\n\nUse the code entry field below to unlock.";
        }

        return "There's nothing here called '" + target + "' to interact with.";
    }

    public String enterCodeGUI(String inputCode) {
        Room current = player.getCurrentRoom();
        CodeBox box = current.findCodeBox("box");

        if (box == null) {
            return "There's no lockbox here to enter a code into.";
        }

        String result = box.tryCode(inputCode);

        if (box.isUnlocked()) {
            Item key = box.getContainedItem();
            current.addItem(key);
            result += "\n\n The " + key.getName() + " is now available to take!";
        }

        return result + "\n\n" + current.getLongDescription();
    }

    public static void main(String[] args) {
        ZorkULGame game = new ZorkULGame();
        game.play();
    }
}