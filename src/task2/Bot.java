package task2;

import java.util.List;

public interface Bot {
    // Бот выбирает маршрут, сам ход выполняет Game
    List<Position> chooseMove(Board board, char player);
}
