public interface Unlockable {
    String getUnlockTarget();
    boolean canUnlock(String target);
}
