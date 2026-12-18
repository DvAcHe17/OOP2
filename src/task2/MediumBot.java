package task2;

import java.util.Comparator;
import java.util.List;

public final class MediumBot implements Bot {
    @Override
    public List<Position> chooseMove(Board board, char player) {
        var moves = Bot.candidates(board, player);
        return moves.stream().max(Comparator.comparingInt(move ->
                move.getLast().rowFromStart(player) - move.getFirst().rowFromStart(player))).orElse(List.of());
    }
}
