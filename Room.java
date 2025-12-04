import java.util.HashMap;
import java.util.Map;
import java.io.Serializable;

public class Room implements Serializable {
    private static final long serialVersionUID = 1L;

    private String description;
    private Map<Direction, Room> exits;
    private Map<Direction, Boolean> lockedExits = new HashMap<>();
    private Map<Direction, String> requiredItems = new HashMap<>();

    // Using Generics for better type safety
    private Generics<Item> items = new Generics<>();
    private Generics<NPC> npcs = new Generics<>();
    private Generics<Furniture> furniture = new Generics<>();
    private Generics<CodeBox> codeBoxes = new Generics<>();

    public Room(String description) {
        this.description = description;
        exits = new HashMap<>();
    }

    public String getDescription() {
        return description;
    }

    public void setExit(Direction direction, Room neighbor) {
        exits.put(direction, neighbor);
        lockedExits.put(direction, false);
    }

    public void lockExit(Direction direction, String requiredItem) {
        lockedExits.put(direction, true);
        requiredItems.put(direction, requiredItem.toLowerCase());
    }

    public void unlockExit(Direction direction) {
        lockedExits.put(direction, false);
    }

    public boolean isLocked(Direction direction) {
        return lockedExits.getOrDefault(direction, false);
    }

    public String getRequiredItem(Direction direction) {
        return requiredItems.get(direction);
    }

    public Room getExit(Direction direction) {
        return exits.get(direction);
    }

    public Room getExit(String directionStr) {
        Direction dir = Direction.fromString(directionStr);
        return dir != null ? exits.get(dir) : null;
    }

    public String getExitString() {
        StringBuilder sb = new StringBuilder();
        for (Direction direction : exits.keySet()) {
            sb.append(direction.getText()).append(" ");
        }
        return sb.toString().trim();
    }

    /*public String getLongDescription() {
        StringBuilder sb = new StringBuilder();
        sb.append("You are ").append(description).append(".\n");
        sb.append(getItemString()).append("\n");

        if (!npcs.isEmpty()) {
            sb.append(getNPCString()).append("\n");
        }

        if (!furniture.isEmpty()) {
            sb.append(getFurnitureString()).append("\n");
        }

        if (!codeBoxes.isEmpty()) {
            sb.append(getCodeBoxString()).append("\n");
        }

        sb.append("Exits: ").append(getExitString());
        return sb.toString();
    }

     @Override
    public String toString() {
        return getLongDescription();
    }
    */
    // Short text used when you first enter a room
    public String getBasicDescription() {
        return "You are " + description + ".\n"
                + "Exits: " + getExitString();
    }

    // Full text used for LOOK (items, NPCs, furniture, etc.)
    public String getLongDescription() {
        StringBuilder sb = new StringBuilder();
        sb.append("You are ").append(description).append(".\n");

        // Items
        String itemText = getItemString();
        if (!itemText.isEmpty()) {
            sb.append(itemText).append("\n");
        }

        // NPCs (if you’re using them)
        if (getNPCs() != null && !getNPCs().isEmpty()) {
            String npcText = getNPCString();
            if (!npcText.isEmpty()) {
                sb.append(npcText).append("\n");
            }
        }

        // Furniture
        if (getFurniture() != null && !getFurniture().isEmpty()) {
            String furnText = getFurnitureString();
            if (!furnText.isEmpty()) {
                sb.append(furnText).append("\n");
            }
        }

        // Code boxes
        if (getCodeBoxes() != null && !getCodeBoxes().isEmpty()) {
            String boxText = getCodeBoxString();
            if (!boxText.isEmpty()) {
                sb.append(boxText).append("\n");
            }
        }

        sb.append("Exits: ").append(getExitString());
        return sb.toString();
    }

    @Override
    public String toString() {
        // Whenever the game prints a Room directly, use the *basic* version
        return getBasicDescription();
    }


    // Item Management with Generics
    public void addItem(Item item) {
        items.add(item);
    }

    public void removeItem(Item item) {
        items.remove(item);
    }

    public Generics<Item> getItems() {
        return items;
    }

    public Item findItem(String itemName) {
        for (Item i : items.getAll()) {
            if (i.getName().equalsIgnoreCase(itemName)) {
                return i;
            }
        }
        return null;
    }

    public String getItemString() {
        if (items.isEmpty()) {
            return "No items here.";
        }
        StringBuilder sb = new StringBuilder("Items: ");
        for (Item i : items.getAll()) {
            sb.append(i.getName()).append(" ");
        }
        return sb.toString().trim();
    }

    // NPC Management
    public void addNPC(NPC npc) {
        npcs.add(npc);
    }

    public void removeNPC(NPC npc) {
        npcs.remove(npc);
    }

    public Generics<NPC> getNPCs() {
        return npcs;
    }

    public NPC findNPC(String npcName) {
        for (NPC npc : npcs.getAll()) {
            if (npc.getName().equalsIgnoreCase(npcName)) {
                return npc;
            }
        }
        return null;
    }

    public String getNPCString() {
        if (npcs.isEmpty()) {
            return "";
        }
        StringBuilder sb = new StringBuilder("You notice: ");
        for (NPC npc : npcs.getAll()) {
            sb.append(npc.getName()).append(" (").append(npc.getDescription()).append(") ");
        }
        return sb.toString().trim();
    }

    // Furniture Management
    public void addFurniture(Furniture furn) {
        furniture.add(furn);
    }

    public Generics<Furniture> getFurniture() {
        return furniture;
    }

    public Furniture findFurniture(String furnName) {
        for (Furniture furn : furniture.getAll()) {
            if (furn.getName().equalsIgnoreCase(furnName)) {
                return furn;
            }
        }
        return null;
    }

    public String getFurnitureString() {
        if (furniture.isEmpty()) {
            return "";
        }
        StringBuilder sb = new StringBuilder("You see: ");
        for (Furniture furn : furniture.getAll()) {
            sb.append(furn.getName()).append(" ");
        }
        return sb.toString().trim();
    }

    // CodeBox Management
    public void addCodeBox(CodeBox box) {
        codeBoxes.add(box);
    }

    public Generics<CodeBox> getCodeBoxes() {
        return codeBoxes;
    }

    public CodeBox findCodeBox(String boxName) {
        for (CodeBox box : codeBoxes.getAll()) {
            if (box.getName().equalsIgnoreCase(boxName)) {
                return box;
            }
        }
        return null;
    }

    public String getCodeBoxString() {
        if (codeBoxes.isEmpty()) {
            return "";
        }
        StringBuilder sb = new StringBuilder("There is: ");
        for (CodeBox box : codeBoxes.getAll()) {
            sb.append(box.getName()).append(" ");
        }
        return sb.toString().trim();
    }
    public String getBaseDescription() {
        return "You are " + description + ".\n"
                + "Exits: " + getExitString();
    }

}

