package game;

/**
 * Enum that represents the color a player has during a dots and boxes game.
 */
public enum Color {
    /**
     * Represents a color in the Dots and Boxes game. There three possible values:
     * Color.Blue, Color.Red and Color.EMPTY.
     */
    EMPTY, Blue, Red;

    /**
     * Returns the other color.
     *
     * @return the other color is this spot if is not EMPTY
     */
    @Override
    public String toString() {
        if (this.equals(Color.EMPTY)) {
            return " ";
        } else if (this.equals(Color.Blue)) {
            return "B";
        } else {
            return "R";
        }
    }

    Color reverse() {
        return switch (this) {
            case Blue -> Red;
            case Red -> Blue;
            case EMPTY -> throw new IllegalArgumentException();
        };
    }
}