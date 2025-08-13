package ai;

import game.Game;
import game.Move;

/**
 * Basis for the AI strategy implementations.
 */
public interface Strategy {
    /**
     * This method returns the name of the strategy.
     * @return string name of strategy
     */
    //@ ensures \result != null && \result != "";
    String getName();

    /**
     * This function returns the next legal move, given the current state of the game.
     * @param game in which it plays
     * @return move
     */
    //@ requires game != null;
    //@ ensures game.isValidMove(\result);
    Move determineMove(Game game);
}
