package task2;

import java.util.Collections;
import java.util.Comparator;
import java.util.List;

public final class EasyBot implements Bot {
    @Override
    public List<Position> chooseMove(Board board, char player) {
        var moves = board.moves(player);
        Collections.shuffle(moves);
        return moves.stream().max(Comparator.comparingInt(move -> priority(move, player))).orElse(List.of());
    }

    private int priority(List<Position> move, char player) {
        int from = move.getFirst().rowFromStart(player);
        int to = move.getLast().rowFromStart(player);
        // Сначала освобождаем стартовый луч, чтобы не запереть там шашку
        if (to > from) return from < Board.CAMP_ROWS ? 2 : 1;
        return to == from ? 0 : -1;
    }
}
