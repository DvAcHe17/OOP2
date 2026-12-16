package task2;

import java.util.List;

public class Game {
    public enum Result { PLAYING, X_WINS, O_WINS, DRAW }

    private final Board board;
    private char currentPlayer = 'X';
    private Result result = Result.PLAYING;

    public Game(Board board) {
        this.board = board;
    }

    public char currentPlayer() {
        return currentPlayer;
    }

    public Result result() {
        return result;
    }

    public boolean play(List<Position> path) {
        if (result != Result.PLAYING || !board.move(currentPlayer, path)) return false;

        if (currentPlayer == 'X') {
            currentPlayer = 'O';
        } else {
            // Только после ответа O у игроков одинаковое число ходов.
            boolean x = board.hasFinished('X');
            boolean o = board.hasFinished('O');
            if (x && o) result = Result.DRAW;
            else if (x) result = Result.X_WINS;
            else if (o) result = Result.O_WINS;
            else currentPlayer = 'X';
        }
        return true;
    }
}
