package game;

/**
 * This class was used to develop the game logic.
 * The class can also be adapted to transform the game into a single player game.
 */
public class DotsAndBoxesTUI {

    public static void main(String[] args) {
        DotsAndBoxesTUI tui = new DotsAndBoxesTUI();
        tui.runTUI();
    }

    private final DotsAndBoxesGame game;

    public DotsAndBoxesTUI() {
        game = new DotsAndBoxesGame();
    }

    public void runTUI() {
        while (!game.isGameover()) {
            System.out.println(game);
            AbstractPlayer player = (AbstractPlayer) game.getTurn();
            Move move = player.determineMove(game);
            game.doMove(move);
        }

        System.out.println("The winner is: " + game.getWinner());
    }

    public void setUp(AbstractPlayer player1, AbstractPlayer player2) {
        game.setPlayer1(player1);
        game.setPlayer2(player2);
    }
}
