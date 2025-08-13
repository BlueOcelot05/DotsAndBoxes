package game;

/**
 * A player of a game.
 */
public abstract class AbstractPlayer implements Player {
    private final String name;

    /**
     * Creates a new Player object.
     */
    /*@
        requires name != null;
    @*/
    public AbstractPlayer(String name) {
        this.name = name;
    }

    /**
     * Determines the next move, if the game still has available moves.
     * @param game the current game
     * @return the player's choice
     */
    //@ requires !game.isGameover();
    //@ ensures game.isValidMove(\result);
    public abstract Move determineMove(Game game);

    /**
     * Gets the current color assigned to the player.
     * @return the color
     */
    public abstract Color getColor();

    /**
     * Returns a representation of a player, i.e., their name
     * @return the String representation of this object
     */
    @Override
    public String toString() {
        return "Player with name: " + name;
    }
}
