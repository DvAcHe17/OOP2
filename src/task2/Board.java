package task2;

import java.util.List;

public class Board {
    private static final int[] WIDTHS = {1, 2, 3, 4, 13, 12, 11, 10, 9, 10, 11, 12, 13, 4, 3, 2, 1};
    public static final int ROWS = WIDTHS.length;
    public static final int COLS = 25;
    private final char[][] cells = new char[ROWS][COLS];

    public Board() {
        this('X', 'O');
    }

    Board(char top, char bottom) {
        for (int row = 0; row < ROWS; row++) {
            // Между соседними клетками оставляем место для смещения следующего ряда.
            int start = COLS / 2 - WIDTHS[row] + 1;
            for (int col = start; col < COLS - start; col += 2) {
                cells[row][col] = row < 4 ? top : row > 12 ? bottom : '.';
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

    public boolean hasFinished(char player) {
        int firstRow = player == 'X' ? 13 : 0;
        for (int row = firstRow; row < firstRow + 4; row++) {
            for (char cell : cells[row]) {
                if (cell != 0 && cell != player) return false;
            }
        }
        return true;
    }

    public boolean move(char player, List<Position> path) {
        if (path.size() < 2 || (player != 'X' && player != 'O')) return false;
        Position start = path.getFirst();
        if (!contains(start) || at(start) != player) return false;

        // Проверяем весь ход до изменения поля, чтобы не откатывать неудачную цепочку.
        Position from = start;
        for (int i = 1; i < path.size(); i++) {
            Position to = path.get(i);
            if (!contains(to) || (at(to) != '.' && !to.equals(start))) return false;

            int dr = to.row() - from.row();
            int dc = to.col() - from.col();
            if (isStep(dr, dc)) {
                if (path.size() != 2) return false;
            } else {
                if (dr % 2 != 0 || dc % 2 != 0 || !isStep(dr / 2, dc / 2)) return false;
                Position middle = new Position(from.row() + dr / 2, from.col() + dc / 2);
                if (!contains(middle) || middle.equals(start) || at(middle) == '.') return false;
            }
            from = to;
        }
        if (from.equals(start)) return false;
        cells[start.row()][start.col()] = '.';
        cells[from.row()][from.col()] = player;
        return true;
    }

    private boolean isStep(int dr, int dc) {
        return (dr == 0 && Math.abs(dc) == 2) || (Math.abs(dr) == 1 && Math.abs(dc) == 1);
    }
}
