package game;

import java.util.Objects;

/**
 * Class for defining the boxes each player has scored during the game.
 */
public class Box {
    Dot upLeft;
    Dot bottomRight;
    Color color;

    /**
     * Constructor for the Box.
     *
     * @param upLeft      dot
     * @param bottomRight dot
     * @param color       of the box
     */
    public Box(Dot upLeft, Dot bottomRight, Color color) {
        this.upLeft = upLeft;
        this.bottomRight = bottomRight;
        this.color = color;
    }

    @Override
    public int hashCode() {
        return Objects.hash(upLeft, bottomRight, color);
    }

    /**
     * This allows us to compare boxes based on the fields inside the object rather than the hashCode.
     *
     * @param o to compare
     * @return true if boxes are equal, false otherwise
     */
    @Override
    public boolean equals(Object o) {
        if (o instanceof Box) {
            Box other = (Box) o;
            return this.upLeft.equals(other.upLeft) &&
                    this.bottomRight.equals(other.bottomRight) &&
                    this.color.equals(other.color);
        }
        return false;
    }
}