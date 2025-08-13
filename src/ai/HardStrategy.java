package ai;

import game.DotsAndBoxesGame;
import game.DotsAndBoxesMove;
import game.Game;
import game.Move;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.Set;

/**
 * The hard strategy of the computer player.
 */
public class HardStrategy implements Strategy {
    private final String name;

    public HardStrategy() {
        name = "Hard Bot";
    }

    /**
     * Gets the name of the current strategy.
     *
     * @return name of the strategy
     */
    @Override
    public String getName() {
        return name;
    }

    /**
     * This method determines the next move to be played.
     * This checks if there is a move available that will allow the AI to score a box.
     * If there isn't such a move then a random one will be chosen.
     *
     * @param game currently being played
     * @return the move to be played.
     */
    @Override
    public Move determineMove(Game game) {
        DotsAndBoxesGame existingGame = (DotsAndBoxesGame) game;
        DotsAndBoxesGame gameClone = new DotsAndBoxesGame(existingGame.getBoardCopy(), existingGame.getIsPlayer1());
        gameClone.setPlayer1(existingGame.getPlayer1());
        gameClone.setPlayer2(existingGame.getPlayer2());

        Move winningMove = findScoringMove(gameClone);
        if (winningMove != null) {
            return winningMove;
        }

        return findStrategicMove(gameClone);
    }

    /**
     * This method tries to find a move that will allow the current player to score a box.
     *
     * @param game that is being played
     * @return the move that will score a box or null if there isn't such a move
     */
    private Move findScoringMove(DotsAndBoxesGame game) {
        Set<DotsAndBoxesMove> validMoves = game.getValidMoves();

        for (DotsAndBoxesMove move : validMoves) {
            DotsAndBoxesGame clonedGame = new DotsAndBoxesGame(game.getBoardCopy(), game.getIsPlayer1());
            clonedGame.setPlayer1(game.getPlayer1());
            clonedGame.setPlayer2(game.getPlayer2());
            clonedGame.doMove(move);

            if (clonedGame.getScore(game.getTurn()) > game.getScore(game.getTurn())) {
                return move;
            }
        }

        return null;
    }

    private Move findStrategicMove(DotsAndBoxesGame game) {
        Set<DotsAndBoxesMove> validMoves = game.getValidMoves();
        List<DotsAndBoxesMove> movesList = new ArrayList<>(validMoves);
        return movesList.get(new Random().nextInt(movesList.size()));
    }
}
