package game;

/**
 * Enum representing the direction in which to draw the line starting from a dot.
 */
public enum DirectionOfLine {
    UP, DOWN, LEFT, RIGHT;

    /**
     * Gives the reversed direction of the four directions.
     *
     * @return the reversed direction of the four.
     */
    DirectionOfLine reverse() {
        return switch (this) {
            case RIGHT -> LEFT;
            case DOWN -> UP;
            case LEFT -> RIGHT;
            case UP -> DOWN;
        };
    }
}