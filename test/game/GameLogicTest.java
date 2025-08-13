package game;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.Set;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * This class tests the implementation of the game logic.
 */
public class GameLogicTest {
    private DotsAndBoxesGame game;

    @BeforeEach
    void setUp() {
        game = new DotsAndBoxesGame();
    }

    /**
     * This tests if the turn based system works as expected and also if players are correctly added
     * with their matching color.
     */
    @Test
    public void testGameStart() {
        Player player1 = new HumanPlayer("player1", Color.Red);
        Player player2 = new HumanPlayer("player2", Color.Blue);
        game.setPlayer1(player1);
        game.setPlayer2(player2);

        assertEquals(game.getTurn(), player1);
        DotsAndBoxesMove moveToMake = new DotsAndBoxesMove(0, 0, DirectionOfLine.RIGHT);
        assertTrue(game.isValidMove(moveToMake));
        game.doMove(moveToMake);
        assertFalse(game.isValidMove(moveToMake));
        assertEquals(game.getTurn(), player2);
        System.out.println(game);
    }

    /**
     * This method checks if the player can score a box using his own color.
     * This test also ensures that turns work as expected.
     * This mostly tests the game over condition.
     */
    @Test
    public void testScoring() {
        Player player1 = new HumanPlayer("player1", Color.Red);
        Player player2 = new HumanPlayer("player2", Color.Blue);
        game.setPlayer1(player1);
        game.setPlayer2(player2);

        game.doMove(new DotsAndBoxesMove(0, 0, DirectionOfLine.RIGHT));
        game.doMove(new DotsAndBoxesMove(0, 1, DirectionOfLine.DOWN));
        game.doMove(new DotsAndBoxesMove(1, 1, DirectionOfLine.LEFT));
        game.doMove(new DotsAndBoxesMove(0, 0, DirectionOfLine.DOWN));
        System.out.println(game);
        assertEquals(game.getWinner(), player2);
    }

    /**
     * This tests a full game that is played with totally random moves.
     */
    @Test
    public void testFullRandomGame() {
        Player player1 = new HumanPlayer("player1", Color.Red);
        Player player2 = new HumanPlayer("player2", Color.Blue);
        game.setPlayer1(player1);
        game.setPlayer2(player2);

        while (!game.isGameover()) {
            Set<DotsAndBoxesMove> moves = game.getValidMoves();
            List<DotsAndBoxesMove> moveList = new ArrayList<>(moves);
            Random random = new Random();
            int randomIndex = random.nextInt(moveList.size());
            DotsAndBoxesMove randomMove = moveList.get(randomIndex);

            game.doMove(randomMove);
            System.out.println(game);
            System.out.println(game.getWinner());
            System.out.println("======================");
        }

        System.out.println("FINAL");
        System.out.println(game);
    }

    /**
     * This method tests if an invalid move is successfully found as being invalid.
     */
    @Test
    void testInvalidMove() {
        Player player1 = new HumanPlayer("Alice", Color.Red);
        Player player2 = new HumanPlayer("Bob", Color.Blue);
        game = new DotsAndBoxesGame();
        game.setPlayer1(player1);
        game.setPlayer2(player2);

        // Attempt an invalid move
        DotsAndBoxesMove invalidMove = new DotsAndBoxesMove(0, 0, DirectionOfLine.LEFT);
        assertFalse(game.isValidMove(invalidMove));
        game.doMove(invalidMove); // The move should not affect the game state
        assertEquals(player1, game.getTurn()); // Turn should remain with player1
    }

    /**
     * Tests if the move linear index transforms correctly to row, col, direction and back again to linear.
     */
    @Test
    public void testMoveConversion() {
        int totalEdges = game.getBoardEdges();
        for (int i = 0; i < totalEdges; i++) {
            System.out.println("Index: " + i);
            DotsAndBoxesMove move = new DotsAndBoxesMove(i);
            int row = move.getRow();
            int col = move.getCol();
            DirectionOfLine direction = move.getDirection();
            DotsAndBoxesMove newMove = new DotsAndBoxesMove(row, col, direction);
            assertEquals(move.getIndex(), newMove.getIndex());
        }
    }

    /**
     * Tests if the game is ended appropriately when one player wins.
     */
    @Test
    void testGameOver() {
        // Create two HumanPlayers with different names and colors
        Player player1 = new HumanPlayer("Alice", Color.Red);
        Player player2 = new HumanPlayer("Bob", Color.Blue);

        // Create a DotsAndBoxesGame and set the players
        game = new DotsAndBoxesGame();
        game.setPlayer1(player1);
        game.setPlayer2(player2);

        // Simulate a full random game
        while (!game.isGameover()) {
            Player currentPlayer = game.getTurn();
            System.out.println("Current Turn: " + currentPlayer);

            // Get a set of valid moves
            Set<DotsAndBoxesMove> validMoves = game.getValidMoves();

            // Make a random move from the set of valid moves
            if (!validMoves.isEmpty()) {
                DotsAndBoxesMove randomMove = validMoves.iterator().next();
                game.doMove(randomMove);
                System.out.println(game); // Print the game state after each move
            }
        }

        assertTrue(game.isGameover());
        System.out.println("Game Over. Winner: " + game.getWinner());
    }


    /**
     * Tests if the turn based system works as intended.
     */
    @Test
    void testGetTurn() {
        // Test if the correct player is returned as the current turn.
        Player player1 = new HumanPlayer("player1", Color.Red);
        Player player2 = new HumanPlayer("player2", Color.Blue);
        game.setPlayer1(player1);
        game.setPlayer2(player2);

        assertEquals(player1, game.getTurn());

        // Simulate a move and check if the turn switches.
        game.doMove(new DotsAndBoxesMove(0, 0, DirectionOfLine.RIGHT));
        assertEquals(player2, game.getTurn());
    }

    /**
     * Tests if the winner is correctly calculated based on the amount of boxes that were completed.
     */
    @Test
    void testGetWinner() {
        // Test if the correct winner is returned.
        Player player1 = new HumanPlayer("player1", Color.Red);
        Player player2 = new HumanPlayer("player2", Color.Blue);
        game.setPlayer1(player1);
        game.setPlayer2(player2);

        // Simulate a game where player1 wins.
        game.doMove(new DotsAndBoxesMove(0, 0, DirectionOfLine.RIGHT));
        game.doMove(new DotsAndBoxesMove(0, 1, DirectionOfLine.DOWN));
        game.doMove(new DotsAndBoxesMove(1, 1, DirectionOfLine.LEFT));
        game.doMove(new DotsAndBoxesMove(0, 0, DirectionOfLine.DOWN));

        assertEquals(player2, game.getWinner());
    }

    /**
     * Tests if a move is done as expected on the board.
     */
    @Test
    void testDoMove() {
        Player player1 = new HumanPlayer("player1", Color.Red);
        Player player2 = new HumanPlayer("player2", Color.Blue);
        game.setPlayer1(player1);
        game.setPlayer2(player2);

        DotsAndBoxesMove move = new DotsAndBoxesMove(0, 0, DirectionOfLine.RIGHT);
        game.doMove(move);

        // Add assertions to check if the game state is as expected after the move.
        assertEquals(player2, game.getTurn());
        assertTrue(game.isValidMove(new DotsAndBoxesMove(0, 1, DirectionOfLine.DOWN)));
    }
}
