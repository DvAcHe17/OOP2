package task2;

import java.util.Comparator;
import java.util.List;

public final class EasyBot implements Bot {
    @Override
    public List<Position> chooseMove(Board board, char player) {
        var moves = Bot.candidates(board, player);
        return moves.stream().max(Comparator.comparingInt(move -> priority(move, player))).orElse(List.of());
    }

    private int priority(List<Position> move, char player) {
        int from = move.getFirst().rowFromStart(player);
        int to = move.getLast().rowFromStart(player);
        // Любой ход вперед лучше хода вбок или назад
        return Integer.compare(to, from);
    }
}
