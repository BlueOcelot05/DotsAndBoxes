package game;

/**
 * Exception thrown when there is an invalid color used.
 */
public class InvalidPlayerColor extends RuntimeException {
    public InvalidPlayerColor(Color c) {
        super("Can't search for color " + c);
    }
}
