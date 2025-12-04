import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class NPC implements Interactable, Serializable {
    private static final long serialVersionUID = 1L;

    private String name;
    private String description;
    private List<String> dialogue;
    private int dialogueIndex;
    private String hintLocation;
    private boolean hasBeenInteracted;

    public NPC(String name, String description) {
        this.name = name;
        this.description = description;
        this.dialogue = new ArrayList<>();
        this.dialogueIndex = 0;
        this.hasBeenInteracted = false;
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public String getDescription() {
        return description;
    }

    public void addDialogue(String line) {
        dialogue.add(line);
    }

    public void setHintLocation(String location) {
        this.hintLocation = location;
    }

    public String getHintLocation() {
        return hintLocation;
    }

    @Override
    public String interact() {
        hasBeenInteracted = true;

        if (dialogue.isEmpty()) {
            return name + " does not respond.";
        }

        String response = dialogue.get(dialogueIndex);
        dialogueIndex = (dialogueIndex + 1) % dialogue.size();

        return response;
    }

    public boolean hasBeenInteracted() {
        return hasBeenInteracted;
    }

    @Override
    public String toString() {
        return name + ": " + description;
    }
}