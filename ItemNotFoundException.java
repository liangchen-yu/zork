public class ItemNotFoundException extends GameException {
    public ItemNotFoundException(String itemName) {
        super("Item not found: " + itemName);
    }
}
