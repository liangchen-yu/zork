import java.io.Serializable;

public class Key extends Item implements Unlockable, Serializable {
    private static final long serialVersionUID = 1L;
    private String unlockTarget;

    public Key(String name, String description, String unlockTarget) {
        super(name, description, ItemType.KEY);
        this.unlockTarget = unlockTarget;
    }

    @Override
    public String getUnlockTarget() {
        return unlockTarget;
    }

    @Override
    public boolean canUnlock(String target) {
        return unlockTarget.equalsIgnoreCase(target);
    }
}
