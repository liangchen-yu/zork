import java.io.Serializable;

public class Tool extends Item implements Unlockable, Serializable {
    private static final long serialVersionUID = 1L;
    private String unlockTarget;

    public Tool(String name, String description, String unlockTarget) {
        super(name, description, ItemType.TOOL);
        this.unlockTarget = unlockTarget;
    }

    @Override
    public String getUnlockTarget() {
        return unlockTarget;
    }

    @Override
    public boolean canUnlock(String target) {
        return unlockTarget != null && unlockTarget.equalsIgnoreCase(target);
    }
}