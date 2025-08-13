package game;


import java.util.*;

/**
 * Board for the Dots&Boxes game.
 */
public class Board {
    // If for example the DIM is 6 then there are 6x6 dots which means there are 5x5 boxes
    public static final int DIM = 6;
    public static final int TOTAL_EDGES = 2 * (DIM - 1) * ((DIM - 1) + 1);

    private final Dot[][] dots = new Dot[DIM][DIM];
    private final Set<Box> boxes = new HashSet<>();

    /**
     * Creates an empty board.
     */
    public Board() {
        for (int i = 0; i < DIM; i++) {
            for (int j = 0; j < DIM; j++) {
                dots[i][j] = new Dot(i, j);
            }
        }
    }

    /**
     * Creates a copy of the board, copying every aspect of the board.
     *
     * @return a copy of the board.
     */
    public Board deepCopy() {
        Board copy = new Board();

        for (int i = 0; i < DIM; i++) {
            for (int j = 0; j < DIM; j++) {
                Dot originalDot = dots[i][j];
                Dot clonedDot = new Dot(originalDot.row, originalDot.col);
                clonedDot.setColorForDirection(DirectionOfLine.UP, originalDot.getColorForDirection(
                        DirectionOfLine.UP));
                clonedDot.setColorForDirection(DirectionOfLine.DOWN,
                        originalDot.getColorForDirection(
                                DirectionOfLine.DOWN));
                clonedDot.setColorForDirection(DirectionOfLine.LEFT,
                        originalDot.getColorForDirection(
                                DirectionOfLine.LEFT));
                clonedDot.setColorForDirection(DirectionOfLine.RIGHT,
                        originalDot.getColorForDirection(
                                DirectionOfLine.RIGHT));

                copy.dots[i][j] = clonedDot;
            }
        }
        return copy;
    }

    /**
     * Gives the String representation of the board.
     *
     * @return the board in a String format.
     */
    @Override
    public String toString() {
        String s = "";
        for (int i = 0; i < Board.DIM; i++) {
            for (int j = 0; j < Board.DIM; j++) {
                Dot dot = dots[i][j];
                if (j != DIM - 1) {
                    s += (dot.plus + dot.right.toString());
                } else {
                    s += (dot.plus) + "\n";
                }
            }
            if (i != DIM - 1) {
                for (int j = 0; j < DIM; j++) {
                    Dot dot = dots[i][j];
                    if (j < DIM - 1) {

                        Box box1 = new Box(dots[i][j], dots[i + 1][j + 1], Color.Blue);
                        Box box2 = new Box(dots[i][j], dots[i + 1][j + 1], Color.Red);
                        if (boxes.contains(box2)) {
                            s += (dot.down.toString() + box2.color.toString());
                        } else if (boxes.contains(box1)) {
                            s += (dot.down.toString() + box1.color.toString());
                        } else {
                            s += (dot.down.toString() + " ");
                        }

                    } else {
                        s += (dot.down.toString() + " ");
                    }
                }
                s += "\n";
            }
        }

        return s;
    }

    /**
     * This method checks for boxes.
     *
     * @param upLeft      dot
     * @param bottomRight dot
     * @return true if there is a box or false otherwise
     */
    boolean checkForBox(Dot upLeft, Dot bottomRight) {
        return !(upLeft.down.equals(Color.EMPTY) || upLeft.right.equals(
                Color.EMPTY) || bottomRight.left.equals(Color.EMPTY) || bottomRight.up.equals(
                Color.EMPTY));
    }

    /**
     * Tests if the whole board is full.
     *
     * @return true if all fields are occupied
     */
    public boolean isFull() {
        if (findAllValidMoves().isEmpty())
            return true;
        else
            return false;
    }

    /**
     * Finds all possible moves and checks if they are valid moves.
     *
     * @return a set of all valid moves remained.
     */
    public Set<DotsAndBoxesMove> findAllValidMoves() {
        Set<DotsAndBoxesMove> validMoves = new HashSet<>();
        for (int i = 0; i < DIM; i++) {
            for (int j = 0; j < DIM; j++) {
                if (isValidMove(i, j, DirectionOfLine.RIGHT)) {
                    validMoves.add(new DotsAndBoxesMove(i, j, DirectionOfLine.RIGHT));
                }
                if (isValidMove(i, j, DirectionOfLine.LEFT)) {
                    validMoves.add(new DotsAndBoxesMove(i, j, DirectionOfLine.LEFT));
                }
                if (isValidMove(i, j, DirectionOfLine.DOWN)) {
                    validMoves.add(new DotsAndBoxesMove(i, j, DirectionOfLine.DOWN));
                }
                if (isValidMove(i, j, DirectionOfLine.UP)) {
                    validMoves.add(new DotsAndBoxesMove(i, j, DirectionOfLine.UP));
                }
            }
        }

        return validMoves;
    }

    /**
     * Returns true if the game is over. The game is over when the whole board is full.
     *
     * @return true if the game is over
     */
    //@ ensures isFull() ==> \result == true;
    public boolean gameOver() {
        return isFull();
    }

    /**
     * Checks if the color c has the most boxes in the game.
     *
     * @param c
     * @return true if Color c has the most boxes made or false if not.
     */
    public boolean hasMostBoxes(Color c) {
        int blueCount = 0;
        int redCount = 0;
        for (int i = 0; i < dots.length - 1; i++) {
            for (int j = 0; j < dots[i].length - 1; j++) {
                if (checkForBox(dots[i][j], dots[i + 1][j + 1])) {
                    Box box1 = new Box(dots[i][j], dots[i + 1][j + 1], Color.Blue);
                    Box box2 = new Box(dots[i][j], dots[i + 1][j + 1], Color.Red);
                    if (boxes.contains(box1)) {
                        blueCount++;
                    } else if (boxes.contains(box2)) {
                        redCount++;
                    }
                }
            }
        }
        if (c == Color.Blue) {
            return blueCount > redCount;
        } else if (c == Color.Red) {
            return redCount > blueCount;
        }
        throw new InvalidPlayerColor(c);
    }

    /**
     * This method gets the score of the provided color
     *
     * @param c to get the score for
     * @return int representing the score of that color
     */
    public int getBoxCount(Color c) {
        int blueCount = 0;
        int redCount = 0;
        for (int i = 0; i < dots.length - 1; i++) {
            for (int j = 0; j < dots[i].length - 1; j++) {
                if (checkForBox(dots[i][j], dots[i + 1][j + 1])) {
                    Box box1 = new Box(dots[i][j], dots[i + 1][j + 1], Color.Blue);
                    Box box2 = new Box(dots[i][j], dots[i + 1][j + 1], Color.Red);
                    if (boxes.contains(box1)) {
                        blueCount++;
                    } else if (boxes.contains(box2)) {
                        redCount++;
                    }
                }
            }
        }
        return c.equals(Color.Blue) ? blueCount : redCount;
    }

    /**
     * Checks if the Color c has won. A color wins if it controls
     * the most boxes of its color.
     *
     * @param c the color of interest
     * @return true if the color has won
     */
    /*@
    requires c == Color.Blue || c == Color.Red;
    ensures hasMostBoxes(c) ==> \result == true;
     @*/
    public boolean isWinner(Color c) {
        return hasMostBoxes(c);
    }

    /**
     * Checks all possible and valid directions for a move
     *
     * @param row       must be inside the board dimensions
     * @param col       must be inside the board dimensions
     * @param direction must give one that does not leave the frame of the board.
     * @return true if the move is valid, false if not.
     */
    public boolean isValidMove(int row, int col, DirectionOfLine direction) {
        if (row < 0 || row >= DIM || col < 0 || col >= DIM) {
            return false;
        }
        if (col == 0 && direction.equals(DirectionOfLine.LEFT)) {
            return false;
        }

        if (row == 0 && direction.equals(DirectionOfLine.UP)) {
            return false;
        }

        if (col == DIM - 1 && direction.equals(DirectionOfLine.RIGHT)) {
            return false;
        }

        if (row == DIM - 1 && direction.equals(DirectionOfLine.DOWN)) {
            return false;
        }
        if (!dots[row][col].getColorForDirection(direction).equals(Color.EMPTY)) {
            return false;
        }
        return true;
    }

    /**
     * Gives the dot in the direction you want to make a line on.
     *
     * @param dot       the origin from where you want to make the line
     * @param direction of the line
     * @return the dot in the direction you want to make the line on.
     */
    public Dot findDotInDirection(Dot dot, DirectionOfLine direction) {
        return switch (direction) {
            case UP -> dots[dot.row - 1][dot.col];
            case LEFT -> dots[dot.row][dot.col - 1];
            case DOWN -> dots[dot.row + 1][dot.col];
            case RIGHT -> dots[dot.row][dot.col + 1];
        };
    }

    /**
     * Makes the move for the player/ai.
     *
     * @param move to make
     * @param c    that makes the move
     */
    public void doMove(DotsAndBoxesMove move, Color c) {
        int row = move.getRow();
        int col = move.getCol();
        DirectionOfLine direction = move.getDirection();

        if (isValidMove(row, col, direction)) {
            dots[row][col].setColorForDirection(direction, c);
            findDotInDirection(dots[row][col], direction).setColorForDirection(direction.reverse(),
                    c);
        }
        for (int i = 0; i < dots.length - 1; i++) {
            for (int j = 0; j < dots[i].length - 1; j++) {
                if (checkForBox(dots[i][j], dots[i + 1][j + 1])) {
                    Box box1 = new Box(dots[i][j], dots[i + 1][j + 1], c);
                    Box box2 = new Box(dots[i][j], dots[i + 1][j + 1], c.reverse());
                    if (!boxes.contains(box2)) {
                        boxes.add(box1);
                    }
                }
            }
        }
    }
}