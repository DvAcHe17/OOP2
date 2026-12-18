package task2;

import java.util.Collections;
import java.util.List;

public final class HardBot implements Bot {
    @Override
    public List<Position> chooseMove(Board board, char player) {
        char opponent = player == 'X' ? 'O' : 'X';
        var moves = board.moves(player);
        Collections.shuffle(moves);
        List<Position> best = List.of();
        int bestScore = Integer.MIN_VALUE;
        for (var move : moves) {
            Board next = new Board(board);
            next.move(player, move);
            if (next.hasFinished(player)) return move;

            int score = score(move, player) - bestReply(next, opponent) / 2;
            if (score > bestScore) {
                bestScore = score;
                best = move;
            }
        }
        return best;
    }

    private int bestReply(Board board, char opponent) {
        int best = 0;
        boolean oneLeft = board.atGoal(opponent) == Board.PIECES - 1;
        for (var reply : board.moves(opponent)) {
            if (oneLeft && reply.getFirst().rowFromStart(opponent) < Board.GOAL_ROW
                    && reply.getLast().rowFromStart(opponent) >= Board.GOAL_ROW) {
                return 1000;
            }
            best = Math.max(best, score(reply, opponent));
        }
        return best;
    }

    private int score(List<Position> move, char player) {
        Position from = move.getFirst();
        Position to = move.getLast();
        int start = from.rowFromStart(player);
        int end = to.rowFromStart(player);
        int center = Board.COLS / 2;
        int closer = Math.abs(from.col() - center) - Math.abs(to.col() - center);
        // Подтягиваем отстающие шашки и стараемся не уходить на края
        int points = 12 * (end - start) + 2 * closer + (Board.ROWS - 1 - start) / 2;
        if (start < Board.GOAL_ROW && end >= Board.GOAL_ROW) points += 10;
        if (start >= Board.GOAL_ROW && end < Board.GOAL_ROW) points -= 10;
        return points;
    }
}
