import java.io.Serializable;

public class Furniture implements Interactable, Serializable {
    private static final long serialVersionUID = 1L;

    private String name;
    private String description;
    private Item hiddenItem;
    private boolean hasBeenSearched;
    private String searchMessage;
    private boolean isLocked;
    private String requiredTool;
    private boolean isVisible;

    public Furniture(String name, String description) {
        this.name = name;
        this.description = description;
        this.hasBeenSearched = false;
        this.isLocked = false;
        this.isVisible = true;
        this.searchMessage = "You search the " + name + " but find nothing.";
    }

    public void setHiddenItem(Item item, String searchMessage) {
        this.hiddenItem = item;
        this.searchMessage = searchMessage;
    }

    public void setLocked(boolean locked, String requiredTool) {
        this.isLocked = locked;
        this.requiredTool = requiredTool;
    }

    public boolean isLocked() {
        return isLocked;
    }

    public void unlock() {
        isLocked = false;
    }

    public String getRequiredTool() {
        return requiredTool;
    }

    public void setVisible(boolean visible) {
        this.isVisible = visible;
    }

    public boolean isVisible() {
        return isVisible;
    }

    @Override
    public String interact() {
        if (!isVisible) {
            return "There's nothing here by that name.";
        }

        if (isLocked) {
            return "The " + name + " is bolted shut. It requires a " + requiredTool + " to open.";
        }

        if (hasBeenSearched) {
            return "You already searched the " + name + ".";
        }

        hasBeenSearched = true;

        if (hiddenItem != null) {
            return searchMessage;
        } else {
            return "You search the " + name + " but find nothing interesting.";
        }
    }

    public Item getHiddenItem() {
        return hiddenItem;
    }

    public boolean hasBeenSearched() {
        return hasBeenSearched;
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public String getDescription() {
        return description;
    }

    public boolean hasHiddenItem() {
        return hiddenItem != null;
    }
    public void clearHiddenItem() {
        this.hiddenItem = null;
    }

}