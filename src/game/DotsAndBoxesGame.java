package game;

import java.util.Set;

/**
 * Main Dots and boxes game implemented using the Game interface and the Board which hold the functionality.
 */
public class DotsAndBoxesGame implements Game {
    private final Board board;
    private Player player1;
    private Player player2;
    private boolean isPlayer1;

    /**
     * Default constructor for the game.
     */
    public DotsAndBoxesGame() {
        this.board = new Board();
        isPlayer1 = true;
    }

    /**
     * Constructor indended for when copying an existing game.
     *
     * @param existingBoard the currently exsiting board
     * @param isPlayer1 isPlayerr1
     */
    public DotsAndBoxesGame(Board existingBoard, boolean isPlayer1) {
        this.board = existingBoard;
        this.isPlayer1 = isPlayer1;
    }

    /**
     * Setting player1.
     *
     * @param player1 player to set
     */
    public void setPlayer1(Player player1) {
        this.player1 = player1;
    }

    /**
     * Setting player2.
     *
     * @param player2 player to set
     */
    public void setPlayer2(Player player2) {
        this.player2 = player2;
    }

    /**
     * Get player 1.
     *
     * @return player representing the player1 spot
     */
    public Player getPlayer1() {
        return player1;
    }

    /**
     * Get player 2.
     *
     * @return player represetning the player2 spot
     */
    public Player getPlayer2() {
        return player2;
    }

    /**
     * This method gets the score of a player. Meaning how many boxes they have scored.
     *
     * @param player to get the score for
     * @return int representing the number of boxes the player has scored.
     */
    public int getScore(Player player) {
        Color currentColor = ((AbstractPlayer) player).getColor();
        return board.getBoxCount(currentColor);
    }

    /**
     * Checks if the game is over.
     *
     * @return true if the game is over or false otherwise
     */
    @Override
    public boolean isGameover() {
        return board.gameOver();
    }

    /**
     * Gets the current turn in the game.
     *
     * @return the player whose turn it is
     */
    @Override
    public Player getTurn() {
        return isPlayer1 ? player1 : player2;
    }

    /**
     * Gets the winner.
     *
     * @return the player that has the highest score, or null if its a draw
     */
    @Override
    public Player getWinner() {
        if (board.isWinner(Color.Red)) {
            return player1;
        }

        if (board.isWinner(Color.Blue)) {
            return player2;
        }

        return null;
    }

    /**
     * Perform the move, it makes sure that it is a valid move.
     * This method also switches the turn if the move is done successfully.
     *
     * @param move the move to play
     */
    @Override
    public void doMove(Move move) {
        Color currentColor = isPlayer1 ? ((AbstractPlayer) player1).getColor() :
                ((AbstractPlayer) player2).getColor();
        boolean madeBox = false;
        int prevBoxCount = board.getBoxCount(currentColor);
        if (!isValidMove(move)) {
            return;
        }

        DotsAndBoxesMove dotsAndBoxesMove = (DotsAndBoxesMove) move;
        board.doMove(dotsAndBoxesMove, currentColor);
        if (prevBoxCount < board.getBoxCount(currentColor)) {
            madeBox = true;
        }

        if (!madeBox) {
            isPlayer1 = !isPlayer1;
        }
    }

    /**
     * This method returns a set of all the current valid moves in the game.
     *
     * @return a set of moves
     */
    @Override
    public Set<DotsAndBoxesMove> getValidMoves() {
        return board.findAllValidMoves();
    }

    /**
     * Check if a move is a valid move.
     *
     * @param move the move to check
     * @return true if the move is a valid move
     */
    @Override
    public boolean isValidMove(Move move) {
        DotsAndBoxesMove m = (DotsAndBoxesMove) move;
        return board.isValidMove(m.getRow(), m.getCol(), m.getDirection());
    }

    /**
     * Prints the current state of the board and also whose turn it is.
     *
     * @return string representing the current game
     */
    @Override
    public String toString() {
        AbstractPlayer currentPlayer = (AbstractPlayer) (isPlayer1 ? player1 : player2);
        return String.format("Current Turn: %s (%s)\n%s", currentPlayer, currentPlayer.getColor(),
                board);
    }

    /**
     * Gets the total number of possible edges on the board depending on the board dimensions.
     *
     * @return int representing the number of edges.
     */
    public int getBoardEdges() {
        return Board.TOTAL_EDGES;
    }

    /**
     * Creates a copy of the pre-existing board object.
     *
     * @return the board copy
     */
    public Board getBoardCopy() {
        return board.deepCopy();
    }

    /**
     * Gets the isPlayer1 boolean.
     *
     * @return true if it is player1's turn
     */
    public boolean getIsPlayer1() {
        return isPlayer1;
    }
}