// С наступающим вас!
package task2;

import javax.swing.JFrame;
import javax.swing.SwingUtilities;
import java.awt.Dimension;
import java.awt.GraphicsEnvironment;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        var options = new ArrayList<>(List.of(args));
        if (options.remove("--console") || GraphicsEnvironment.isHeadless()) {
            Opponent opponent;
            try {
                if (options.size() > 1) throw new IllegalArgumentException();
                opponent = options.isEmpty() ? Opponent.HUMAN
                        : Opponent.valueOf(options.getFirst().toUpperCase(Locale.ROOT));
            } catch (IllegalArgumentException e) {
                System.out.println("Запуск: --console [easy | medium | hard]");
                return;
            }
            playConsole(opponent);
        } else {
            SwingUtilities.invokeLater(Main::openWindow);
        }
    }

    private static void openWindow() {
        JFrame window = new JFrame("Китайские шашки");
        window.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        window.setContentPane(new GamePanel(new Board()));
        window.pack();
        window.setMinimumSize(new Dimension(764, 600));
        window.setLocationRelativeTo(null);
        window.setVisible(true);
    }

    private static void playConsole(Opponent opponent) {
        Board board = new Board();
        Game game = new Game(board);
        Scanner scanner = new Scanner(System.in);
        System.out.println("Китайские шашки. X идут вниз, O — вверх.");
        if (opponent.bot != null) System.out.println("Вы играете за X. Соперник: " + opponent + " (O).");
        System.out.println("Займите все 10 клеток противоположного луча.");
        System.out.println("Введите ряд и столбец старта и каждой остановки. Пример: 3 9 4 10");
        System.out.println("За ход разрешен один шаг или серия прыжков через шашки любого цвета.");
        System.out.println("Выход: exit");
        printBoard(board);

        while (game.result() == Game.Result.PLAYING) {
            List<Position> path;
            if (opponent.isBotTurn(game)) {
                path = opponent.bot.chooseMove(board, game.currentPlayer());
                if (path.isEmpty()) {
                    System.out.println("У бота нет доступных ходов.");
                    return;
                }
                System.out.print("Ход бота:");
                for (Position p : path) System.out.print(" " + p.row() + " " + p.col());
                System.out.println();
            } else {
                System.out.print("Ход " + game.currentPlayer() + ": ");
                if (!scanner.hasNextLine()) return;
                String line = scanner.nextLine().trim();
                if (line.equalsIgnoreCase("exit")) return;
                path = parse(line);
            }
            if (path.isEmpty()) {
                System.out.println("Нужны хотя бы две пары целых чисел.");
            } else if (!game.play(path)) {
                System.out.println("Так ходить нельзя. Проверьте маршрут и повторите ход.");
            } else {
                printBoard(board);
                if (game.isLastReply()) {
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
        return List.copyOf(path);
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
