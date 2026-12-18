package task2;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

final class TurnSelection {
    private final Board board;
    private final Game game;
    private List<Position> path = List.of();
    private Set<Position> targets = Set.of();

    TurnSelection(Board board) {
        this.board = board;
        game = new Game(board);
    }

    Game game() {
        return game;
    }

    List<Position> path() {
        return path;
    }

    Set<Position> targets() {
        return targets;
    }

    boolean canFinish() {
        return path.size() >= 2;
    }

    char pieceAt(Position p) {
        if (canFinish()) {
            if (p.equals(path.getFirst())) return '.';
            if (p.equals(path.getLast())) return game.currentPlayer();
        }
        return board.at(p);
    }

    boolean select(Position p) {
        if (game.result() != Game.Result.PLAYING || !board.contains(p)) return false;
        if (targets.contains(p)) {
            List<Position> next = new ArrayList<>(path);
            next.add(p);
            setPath(next);
        } else if (!canFinish() && board.at(p) == game.currentPlayer()) {
            setPath(path.contains(p) ? List.of() : List.of(p));
        } else {
            return false;
        }
        return true;
    }

    void undo() {
        if (!path.isEmpty()) setPath(path.subList(0, path.size() - 1));
    }

    void cancel() {
        setPath(List.of());
    }

    boolean finish() {
        if (!canFinish() || !game.play(path)) return false;
        cancel();
        return true;
    }

    private void setPath(List<Position> next) {
        path = List.copyOf(next);
        if (path.isEmpty()) {
            targets = Set.of();
            return;
        }
        // Подсказки проверяем по тем же правилам, что и ход
        Set<Position> choices = new HashSet<>();
        List<Position> candidate = new ArrayList<>(path);
        for (Position p : board.positions()) {
            candidate.add(p);
            if (board.canMove(game.currentPlayer(), candidate)) choices.add(p);
            candidate.removeLast();
        }
        targets = Set.copyOf(choices);
    }
}
