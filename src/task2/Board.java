package task2;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.function.Predicate;

public final class Board {
    private static final int[] WIDTHS = {1, 2, 3, 4, 13, 12, 11, 10, 9, 10, 11, 12, 13, 4, 3, 2, 1};
    public static final int ROWS = WIDTHS.length;
    public static final int COLS = 25;
    public static final int PIECES = 10;
    private final char[][] cells = new char[ROWS][COLS];
    private final List<Position> positions;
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
        List<Position> points = new ArrayList<>();
        for (int row = 0; row < ROWS; row++) {
            // Соседние ряды сдвинуты на один столбец
            int start = COLS / 2 - WIDTHS[row] + 1;
            for (int col = start; col < COLS - start; col += 2) {
                points.add(new Position(row, col));
                cells[row][col] = row < 4 ? top : row > 12 ? bottom : '.';
            }
        }
        positions = List.copyOf(points);
    }

    public List<Position> positions() {
        return positions;
    }

    public boolean contains(Position p) {
        return p != null && p.row() >= 0 && p.row() < ROWS && p.col() >= 0 && p.col() < COLS
                && cells[p.row()][p.col()] != 0;
    }

    public char at(Position p) {
        return cells[p.row()][p.col()];
    }

    public boolean hasFinished(char player) {
        return atGoal(player) == PIECES;
    }

    public int atGoal(char player) {
        if (player != 'X' && player != 'O') return 0;
        int count = 0;
        int firstRow = player == 'X' ? 13 : 0;
        for (int row = firstRow; row < firstRow + 4; row++) {
            for (char cell : cells[row]) {
                if (cell == player) count++;
            }
        }
        return count;
    }

    public boolean move(char player, List<Position> path) {
        List<Position> route = copyPath(path);
        if (!isLegal(player, route)) return false;
        Position start = route.getFirst();
        Position end = route.getLast();
        cells[start.row()][start.col()] = '.';
        cells[end.row()][end.col()] = player;
        return true;
    }

    public boolean canMove(char player, List<Position> path) {
        return isLegal(player, copyPath(path));
    }

    private static List<Position> copyPath(List<Position> path) {
        return path == null || path.stream().anyMatch(Objects::isNull) ? List.of() : List.copyOf(path);
    }

    private boolean isLegal(char player, List<Position> route) {
        if ((player != 'X' && player != 'O') || route.size() < 2) return false;
        Position start = route.getFirst();
        Position end = route.getLast();
        if (!contains(start) || at(start) != player || start.equals(end)) return false;

        // После первого прыжка стартовая клетка свободна
        Predicate<Position> occupied = p -> contains(p) && !p.equals(start) && at(p) != '.';
        for (int i = 1; i < route.size(); i++) {
            Position to = route.get(i);
            if (!contains(to) || occupied.test(to)) return false;
        }
        return rules.stream().anyMatch(rule -> rule.allows(route, occupied));
    }
}
