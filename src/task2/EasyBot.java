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
        if (from < Board.CAMP_ROWS && to > from) return 1;
        return to < Board.CAMP_ROWS ? -1 : 0;
    }
}
