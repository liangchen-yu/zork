import java.io.Serializable;

/**
 * CodeBox - A lockable container requiring a 3-digit code
 * Contains the final exit key
 */
public class CodeBox implements Interactable, Serializable {
    private static final long serialVersionUID = 1L;

    private String name;
    private String description;
    private String correctCode;
    private boolean isUnlocked;
    private int attempts;
    private Item containedItem;

    public CodeBox(String name, String description, String correctCode) {
        this.name = name;
        this.description = description;
        this.correctCode = correctCode;
        this.isUnlocked = false;
        this.attempts = 0;
        this.containedItem = null;
    }

    public void setContainedItem(Item item) {
        this.containedItem = item;
    }

    public Item getContainedItem() {
        return containedItem;
    }

    public boolean isUnlocked() {
        return isUnlocked;
    }

    @Override
    public String interact() {
        if (isUnlocked) {
            return "The box is already open. The key has been taken.";
        }

        return "This seems to be a three digit combination lock. You hear the rattling of a metallic item when you lift it up.";
    }

    /**
     * Attempt to unlock with a code
     * Returns feedback message
     */
    public String tryCode(String inputCode) {
        if (isUnlocked) {
            return "The box is already unlocked.";
        }

        // Validate input
        if (inputCode == null || inputCode.length() != 3) {
            return "Code must be three digits.";
        }

        if (!inputCode.matches("\\d{3}")) {
            return "Code must be three digits.";
        }

        attempts++;

        if (inputCode.equals(correctCode)) {
            isUnlocked = true;
            return "Correct! The box clicks open. You found the Final Key inside!";
        } else {
            if (attempts >= 3) {
                return "Incorrect code. Hint: Find a notebook in one of the rooms.";
            } else {
                return "Incorrect code. Try again.";
            }
        }
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public String getDescription() {
        return description;
    }

    public String getCorrectCode() {
        return correctCode;
    }
}