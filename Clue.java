import java.io.Serializable;

public class Clue extends Item implements Usable, Serializable {
    private static final long serialVersionUID = 1L;
    private String hint;

    public Clue(String name, String description, String hint) {
        super(name, description, ItemType.CLUE);
        this.hint = hint;
    }

    @Override
    public void use(Character player) {
        System.out.println("Clue reads: " + hint);
    }

    @Override
    public String getUseMessage() {
        return "You read the clue: " + hint;
    }

    public String getHint() {
        return hint;
    }
}