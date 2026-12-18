package task2;

import java.util.List;
import java.util.Objects;
import java.util.function.Predicate;

public final class Board {
    private static final int[] WIDTHS = {1, 2, 3, 4, 13, 12, 11, 10, 9, 10, 11, 12, 13, 4, 3, 2, 1};
    public static final int ROWS = WIDTHS.length;
    public static final int COLS = 25;
    private final char[][] cells = new char[ROWS][COLS];
    private static final List<MoveRule> STANDARD_RULES = List.of(new Step(), new JumpChain());
    private final List<MoveRule> rules;

    public Board() {
        this(STANDARD_RULES);
    }

    public Board(List<? extends MoveRule> rules) {
        this('X', 'O', rules);
    }

    Board(char top, char bottom) {
        this(top, bottom, STANDARD_RULES);
    }

    private Board(char top, char bottom, List<? extends MoveRule> rules) {
        this.rules = List.copyOf(rules);
        for (int row = 0; row < ROWS; row++) {
            // Соседние ряды сдвинуты на один столбец
            int start = COLS / 2 - WIDTHS[row] + 1;
            for (int col = start; col < COLS - start; col += 2) {
                cells[row][col] = row < 4 ? top : row > 12 ? bottom : '.';
            }
        }
    }

    public boolean contains(Position p) {
        return p != null && p.row() >= 0 && p.row() < ROWS && p.col() >= 0 && p.col() < COLS
                && cells[p.row()][p.col()] != 0;
    }

    public char at(Position p) {
        return cells[p.row()][p.col()];
    }

    public boolean hasFinished(char player) {
        if (player != 'X' && player != 'O') return false;
        int firstRow = player == 'X' ? 13 : 0;
        for (int row = firstRow; row < firstRow + 4; row++) {
            for (char cell : cells[row]) {
                if (cell != 0 && cell != player) return false;
            }
        }
        return true;
    }

    public boolean move(char player, List<Position> path) {
        if (player != 'X' && player != 'O') return false;
        if (path == null || path.size() < 2 || path.stream().anyMatch(Objects::isNull)) return false;
        List<Position> route = List.copyOf(path);
        Position start = route.getFirst();
        Position end = route.getLast();
        if (!contains(start) || at(start) != player || start.equals(end)) return false;

        // После первого прыжка стартовая клетка свободна
        Predicate<Position> occupied = p -> contains(p) && !p.equals(start) && at(p) != '.';
        for (int i = 1; i < route.size(); i++) {
            Position to = route.get(i);
            if (!contains(to) || occupied.test(to)) return false;
        }
        if (rules.stream().noneMatch(rule -> rule.allows(route, occupied))) return false;

        cells[start.row()][start.col()] = '.';
        cells[end.row()][end.col()] = player;
        return true;
    }
}
