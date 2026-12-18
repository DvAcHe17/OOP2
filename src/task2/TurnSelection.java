package task2;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

final class TurnSelection {
    private final Board board;
    private final Game game;
    private final Opponent opponent;
    private List<Position> path = List.of();
    private Set<Position> targets = Set.of();

    TurnSelection(Board board) {
        this(board, Opponent.HUMAN);
    }

    TurnSelection(Board board, Opponent opponent) {
        this.board = board;
        this.opponent = opponent;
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

    boolean isBotTurn() {
        return opponent.isBotTurn(game);
    }

    boolean canFinish() {
        return !isBotTurn() && path.size() >= 2;
    }

    char pieceAt(Position p) {
        if (path.size() >= 2) {
            if (p.equals(path.getFirst())) return '.';
            if (p.equals(path.getLast())) return game.currentPlayer();
        }
        return board.at(p);
    }

    boolean select(Position p) {
        if (isBotTurn() || game.result() != Game.Result.PLAYING || !board.contains(p)) return false;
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
        if (!isBotTurn() && !path.isEmpty()) setPath(path.subList(0, path.size() - 1));
    }

    void cancel() {
        if (!isBotTurn()) setPath(List.of());
    }

    boolean finish() {
        if (!canFinish() || !game.play(path)) return false;
        setPath(List.of());
        // Сначала показываем маршрут бота на доске
        if (isBotTurn()) path = opponent.bot.chooseMove(board, game.currentPlayer());
        return true;
    }

    boolean finishBot() {
        if (!isBotTurn() || !game.play(path)) return false;
        setPath(List.of());
        return true;
    }

    private void setPath(List<Position> next) {
        path = List.copyOf(next);
        if (path.isEmpty()) {
            targets = Set.of();
            return;
        }
        Set<Position> choices = new HashSet<>();
        for (var route : board.continuations(game.currentPlayer(), path)) {
            choices.add(route.getLast());
        }
        targets = Set.copyOf(choices);
    }
}
