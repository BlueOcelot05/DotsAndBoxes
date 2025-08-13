package ai;

import game.DotsAndBoxesMove;
import game.Game;
import game.Move;

import java.util.Random;
import java.util.Set;

/**
 * The easy strategy of the computer player.
 */
public class EasyStrategy implements Strategy {
    private final String name;

    public EasyStrategy() {
        name = "Easy Bot";
    }

    /**
     * Gets the name of the current strategy.
     * @return name of the strategy
     */
    @Override
    public String getName() {
        return name;
    }

    /**
     * Chooses a random move from the available moves.
     * @param game currently being played
     * @return the move to be played.
     */
    @Override
    public Move determineMove(Game game) {
        Set<DotsAndBoxesMove> validMoves = game.getValidMoves();
        int randomIndex = new Random().nextInt(validMoves.size());
        return validMoves.toArray(new DotsAndBoxesMove[0])[randomIndex];
    }
}
