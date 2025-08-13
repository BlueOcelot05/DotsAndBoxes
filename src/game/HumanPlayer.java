package game;

import java.util.Scanner;

/**
 * The human player implementation of the abstract player.
 */
public class HumanPlayer extends AbstractPlayer {
    private final Color color;

    /**
     * Default constructor for the human player.
     * @param name of the player
     * @param color of the player
     */
    public HumanPlayer(String name, Color color) {
        super(name);
        this.color = color;
    }

    /**
     * Gets the color of the player.
     * @return the color
     */
    //@ pure;
    public Color getColor() {
        return color;
    }

    /**
     * Determines the move a human player wants to make.
     * @param game the current game
     * @return the move
     */
    //@ ensures game.isValidMove(\result);
    @Override
    public Move determineMove(Game game) {
        Scanner input = new Scanner(System.in);
        DotsAndBoxesMove move;
        do {
            System.out.println("Give me a number from 0 to 59 representing the line to draw: ");
            int index = input.nextInt();
            move = new DotsAndBoxesMove(index);
        } while (!game.isValidMove(move));


        return move;
    }
}
