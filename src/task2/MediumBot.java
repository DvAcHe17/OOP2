package task2;

import java.util.Collections;
import java.util.Comparator;
import java.util.List;

public final class MediumBot implements Bot {
    @Override
    public List<Position> chooseMove(Board board, char player) {
        var moves = board.moves(player);
        // При одинаковом продвижении выбираем случайный ход
        Collections.shuffle(moves);
        int direction = player == 'X' ? 1 : -1;
        return moves.stream().max(Comparator.comparingInt(move ->
                direction * (move.getLast().row() - move.getFirst().row()))).orElse(List.of());
    }
}
