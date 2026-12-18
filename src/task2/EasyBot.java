package task2;

import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

public final class EasyBot implements Bot {
    @Override
    public List<Position> chooseMove(Board board, char player) {
        var moves = board.moves(player);
        if (moves.isEmpty()) return List.of();
        return moves.get(ThreadLocalRandom.current().nextInt(moves.size()));
    }
}
