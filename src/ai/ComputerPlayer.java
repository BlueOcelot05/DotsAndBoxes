package ai;

import game.AbstractPlayer;
import game.Color;
import game.Game;
import game.Move;

/**
 * Class that implements the ComputerPlayer using the AbstractPlayer.
 */
public class ComputerPlayer extends AbstractPlayer {
    private Strategy strategy;
    private Color color;

    private final int timeToThink;

    /**
     * Default constructor that is used to create a computer player.
     * This constructor has the default timeToThink of 1 second.
     * @param strategy to use
     */
    public ComputerPlayer(Strategy strategy) {
        super(strategy.getName());
        this.strategy = strategy;

        //Default is 1 second
        timeToThink = 100;
    }

    /**
     * Constructor with timeToThink.
     * @param strategy to use
     * @param timeToThink in milliseconds per turn
     */
    public ComputerPlayer(Strategy strategy, int timeToThink) {
        super(strategy.getName());
        this.strategy = strategy;

        this.timeToThink = timeToThink;
    }

    /**
     * Setting the color of the computer player.
     * @param c
     */
    public void setColor(Color c) {
        color = c;
    }

    /**
     * This determines which move to play based on the strategy that the object was created with.
     * @param game the current game
     * @return the move chosen by the computer player
     */
    @Override
    public Move determineMove(Game game) {
        try {
            Thread.sleep(timeToThink);
        } catch (InterruptedException e) {
            System.out.println("Error while thinking of a move.");
        }
        return strategy.determineMove(game);
    }

    /**
     * Get the color.
     * @return the color of the computer player
     */
    @Override
    public Color getColor() {
        return color;
    }
}
