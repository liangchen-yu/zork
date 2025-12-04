public class InvalidCommandException extends GameException {
    public InvalidCommandException(String command) {
        super("Invalid command: " + command);
    }
}