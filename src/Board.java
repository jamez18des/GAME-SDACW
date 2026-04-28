

public class Board {

    private final int rows;
    private final int columns;

    public Board(int rows, int columns) {
        this.rows = rows;
        this.columns = columns;
    }

    public int getTotalPositions() {
        return rows * columns; // 25 for small, 36 for large
    }

    public int getRows() {
        return rows;
    }

    public int getColumns() {
        return columns;
    }

    public boolean isValidPosition(int position) {
        return position >= 1 && position <= getTotalPositions();
    }

    @Override
    public String toString() {
        return "Board rows=" + rows + "columns" + columns + " (" + getTotalPositions() + " positions)";
    }
}