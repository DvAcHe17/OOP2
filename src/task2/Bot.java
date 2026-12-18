package task2;

import java.util.Collections;
import java.util.List;

public interface Bot {
    // Бот выбирает маршрут, сам ход выполняет Game
    List<Position> chooseMove(Board board, char player);

    static List<List<Position>> candidates(Board board, char player) {
        var moves = board.moves(player);
        Collections.shuffle(moves);
        // Сначала освобождаем стартовый луч, пока соперник не закрыл выход
        var opening = moves.stream().filter(move -> {
            int from = move.getFirst().rowFromStart(player);
            return from < Board.CAMP_ROWS && move.getLast().rowFromStart(player) > from;
        }).toList();
        return opening.isEmpty() ? moves : opening;
    }
}
