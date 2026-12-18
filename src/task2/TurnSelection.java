package task2;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

final class TurnSelection {
    private final Board board;
    private final Game game;
    private final Bot red;
    private final Bot blue;
    private List<Position> path = List.of();
    private Set<Position> targets = Set.of();

    TurnSelection(Board board) {
        this(board, Opponent.HUMAN);
    }

    TurnSelection(Board board, Opponent opponent) {
        this(board, Opponent.HUMAN, opponent);
    }

    TurnSelection(Board board, Opponent red, Opponent blue) {
        this.board = board;
        this.red = red.bot;
        this.blue = blue.bot;
        game = new Game(board);
        prepareTurn();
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
        return game.result() == Game.Result.PLAYING && currentBot() != null;
    }

    private Bot currentBot() {
        return game.currentPlayer() == 'X' ? red : blue;
    }

    private void prepareTurn() {
        targets = Set.of();
        path = isBotTurn() ? currentBot().chooseMove(board, game.currentPlayer()) : List.of();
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
        return canFinish() && play();
    }

    boolean finishBot() {
        return isBotTurn() && play();
    }

    private boolean play() {
        if (!game.play(path)) return false;
        prepareTurn();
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
