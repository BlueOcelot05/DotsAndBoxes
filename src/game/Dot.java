package game;

/**
 * A dot that makes a box or from which a line is drawn.
 */
public class Dot {

    int row;
    int col;
    final char plus = '+';
    Color up;
    Color down;
    Color right;
    Color left;

    /**
     * Constructor for the Dot.
     *
     * @param row on the dot grid
     * @param col on the dot grid
     */
    public Dot(int row, int col) {
        this.up = Color.EMPTY;
        this.down = Color.EMPTY;
        this.right = Color.EMPTY;
        this.left = Color.EMPTY;
        this.row = row;
        this.col = col;
    }

    /**
     * Gives the color of the player for the direction.
     */
    void setUp(Color player) {
        up = player;
    }

    /**
     * Gives the color of the player for the direction.
     */
    void setDown(Color player) {
        down = player;
    }

    /**
     * Gives the color of the player for the direction.
     */
    void setLeft(Color player) {
        left = player;
    }

    /**
     * Gives the color of the player for the direction.
     */
    void setRight(Color player) {
        right = player;
    }

    /**
     * Returns the color for the demanded direction.
     *
     * @param direction for the line
     * @return color for the demanded direction
     */
    public Color getColorForDirection(DirectionOfLine direction) {
        return switch (direction) {
            case UP -> up;
            case DOWN -> down;
            case LEFT -> left;
            case RIGHT -> right;
        };
    }

    /**
     * Sets color for the needed direction.
     *
     * @param direction in which the player wants to put its color.
     * @param player    color of the player.
     */
    public void setColorForDirection(DirectionOfLine direction, Color player) {
        switch (direction) {
            case UP -> setUp(player);
            case DOWN -> setDown(player);
            case LEFT -> setLeft(player);
            case RIGHT -> setRight(player);
        }
    }
}