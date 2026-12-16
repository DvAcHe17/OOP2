package task2;

public class GameTest {
    public static void main(String[] args) {
        if (!GameTest.class.desiredAssertionStatus()) {
            throw new IllegalStateException("Запустите тесты с ключом -ea");
        }
        testBoard();
        System.out.println("Все проверки пройдены");
    }

    private static void testBoard() {
        Board board = new Board();
        int cells = 0, top = 0, bottom = 0;
        for (int row = 0; row <= 16; row++) {
            for (int col = 0; col <= 24; col++) {
                Position p = new Position(row, col);
                if (!board.contains(p)) continue;
                cells++;
                if (board.at(p) == 'X') top++;
                if (board.at(p) == 'O') bottom++;
            }
        }
        assert cells == 121 && top == 10 && bottom == 10;
        assert !board.contains(new Position(0, 0));
        assert board.at(new Position(0, 12)) == 'X';
        assert board.at(new Position(16, 12)) == 'O';
        assert board.at(new Position(8, 12)) == '.';
    }
}
