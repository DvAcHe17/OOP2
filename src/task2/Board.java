package task2;

public class Board {
    private static final int[] WIDTHS = {1, 2, 3, 4, 13, 12, 11, 10, 9, 10, 11, 12, 13, 4, 3, 2, 1};
    public static final int ROWS = WIDTHS.length;
    public static final int COLS = 25;
    private final char[][] cells = new char[ROWS][COLS];

    public Board() {
        for (int row = 0; row < ROWS; row++) {
            // Между соседними клетками оставляем место для смещения следующего ряда.
            int start = COLS / 2 - WIDTHS[row] + 1;
            for (int col = start; col < COLS - start; col += 2) {
                cells[row][col] = row < 4 ? 'X' : row > 12 ? 'O' : '.';
            }
        }
    }

    public boolean contains(Position p) {
        return p.row() >= 0 && p.row() < ROWS && p.col() >= 0 && p.col() < COLS
                && cells[p.row()][p.col()] != 0;
    }

    public char at(Position p) {
        return cells[p.row()][p.col()];
    }
}
