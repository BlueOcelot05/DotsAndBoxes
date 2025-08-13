package game;

/**
 * The move a player can make inside a DotsAndBoxesGame.
 */
public class DotsAndBoxesMove implements Move, Comparable<DotsAndBoxesMove> {
    private int row;
    private int col;
    private DirectionOfLine direction;

    private final int index;

    /**
     * Constructor for the move using the grid system.
     *
     * @param row       of the dot on the grid
     * @param col       of the dot on the grid
     * @param direction of the edge on the grid
     */
    public DotsAndBoxesMove(int row, int col, DirectionOfLine direction) {
        this.row = row;
        this.col = col;
        this.direction = direction;
        index = calculateIndex();
    }

    /**
     * Constructor for the move using the linear index of the edge.
     *
     * @param index of the edge
     */
    public DotsAndBoxesMove(int index) {
        this.index = index;
        int dim = Board.DIM - 1;
        int totalRows = (dim * 2) + 1;
        int currentIndex = 0;

        for (int r = 0; r < totalRows; r++) {
            if (r % 2 == 0) {
                //Horizontal lines
                for (int c = 0; c < dim; c++) {
                    if (currentIndex == index) {
                        this.col = c;
                        this.row = r / 2;
                        this.direction = DirectionOfLine.RIGHT;
                        return;
                    }

                    currentIndex++;
                }
            } else {
                //Vertical lines
                for (int c = 0; c < dim + 1; c++) {
                    if (currentIndex == index) {
                        this.col = c;
                        this.row = r / 2;
                        this.direction = DirectionOfLine.DOWN;
                        return;
                    }

                    currentIndex++;
                }
            }
        }
    }

    /**
     * This method calculates the linear index based on the predefined row, col, direction of the move.
     *
     * @return int representing the linear index
     */
    private int calculateIndex() {
        int newIndex = 0;
        int dim = Board.DIM - 1;
        int trueRow = row * 2;
        if (direction.equals(DirectionOfLine.UP)) {
            trueRow -= 1;
        } else if (direction.equals(DirectionOfLine.DOWN)) {
            trueRow += 1;
        }

        int trueCol = col;
        if (direction.equals(DirectionOfLine.LEFT)) {
            trueCol -= 1;
        }

        for (int r = 0; r <= trueRow; r++) {
            if (r == trueRow) {
                for (int i = 0; i < trueCol; i++) {
                    newIndex++;
                }
                return newIndex;
            }

            if (r % 2 == 0) {
                //Horizontal lines
                for (int c = 0; c < dim; c++) {

                    newIndex++;
                }
            } else {
                //Vertical lines
                for (int c = 0; c < dim + 1; c++) {

                    newIndex++;
                }
            }
        }

        return newIndex;
    }

    /**
     * Get the liner index of the move.
     * @return the linear index
     */
    public int getIndex() {
        return index;
    }

    /**
     * Gets the row of the move.
     *
     * @return the row of the move.
     */
    public int getRow() {
        return row;
    }

    /**
     * Gets the col of the move.
     *
     * @return the col of the move.
     */
    public int getCol() {
        return col;
    }

    /**
     * Gets the direction of the move.
     *
     * @return the direction of the move.
     */
    public DirectionOfLine getDirection() {
        return direction;
    }

    @Override
    public String toString() {
        return "{" +
                "row=" + row +
                ", col=" + col +
                ", direction=" + direction +
                '}';
    }

    /**
     * Allows for moves to be compared accurately.
     *
     * @param o the object to be compared.
     * @return 0 if the objects are equal
     */
    @Override
    public int compareTo(DotsAndBoxesMove o) {
        int rowComparison = Integer.compare(this.row, o.row);
        if (rowComparison != 0) {
            return rowComparison;
        }

        int colComparison = Integer.compare(this.col, o.col);
        if (colComparison != 0) {
            return colComparison;
        }

        return this.direction.compareTo(o.direction);
    }
}