// С наступающим вас!
package task2;

import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        Board board = new Board();
        Game game = new Game(board);
        Scanner scanner = new Scanner(System.in);
        System.out.println("Китайские шашки. X идут вниз, O — вверх.");
        System.out.println("Введите ряд и столбец для старта и каждой остановки. Пример: 3 9 4 10");
        System.out.println("Выход: exit");
        printBoard(board);

        while (game.result() == Game.Result.PLAYING) {
            System.out.print("Ход " + game.currentPlayer() + ": ");
            if (!scanner.hasNextLine()) return;
            String line = scanner.nextLine().trim();
            if (line.equalsIgnoreCase("exit")) return;
            List<Position> path = parse(line);
            if (path.isEmpty()) {
                System.out.println("Нужны хотя бы две пары целых чисел.");
            } else if (!game.play(path)) {
                System.out.println("Так ходить нельзя. Попробуйте ещё раз.");
            } else {
                printBoard(board);
                if (game.currentPlayer() == 'O' && board.hasFinished('X')
                        && game.result() == Game.Result.PLAYING) {
                    System.out.println("X закончил. У O остался один ход для ничьей.");
                }
            }
        }
        switch (game.result()) {
            case X_WINS -> System.out.println("Победил X!");
            case O_WINS -> System.out.println("Победил O!");
            case DRAW -> System.out.println("Ничья!");
        }
    }

    static List<Position> parse(String line) {
        String[] parts = line.trim().split("\\s+");
        if (parts.length < 4 || parts.length % 2 != 0) return List.of();
        List<Position> path = new ArrayList<>();
        try {
            for (int i = 0; i < parts.length; i += 2) {
                path.add(new Position(Integer.parseInt(parts[i]), Integer.parseInt(parts[i + 1])));
            }
        } catch (NumberFormatException e) {
            return List.of();
        }
        return path;
    }

    private static void printBoard(Board board) {
        System.out.print("   ");
        for (int col = 0; col < Board.COLS; col++) {
            System.out.printf("%2d ", col);
        }
        System.out.println();
        for (int row = 0; row < Board.ROWS; row++) {
            System.out.printf("%2d ", row);
            for (int col = 0; col < Board.COLS; col++) {
                Position p = new Position(row, col);
                System.out.print(board.contains(p) ? " " + board.at(p) + " " : "   ");
            }
            System.out.println();
        }
    }
}
