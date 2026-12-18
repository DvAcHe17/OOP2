package task2;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class GameTest {
    public static void main(String[] args) {
        if (!GameTest.class.desiredAssertionStatus()) {
            throw new IllegalStateException("Запустите тесты с ключом -ea");
        }
        testBoard();
        testMoves();
        testGame();
        testChain();
        testInput();
        testCustomRules();
        testInvalidPaths();
        testPreview();
        testSelection();
        testBotTurn();
        testBotMatch();
        testRoutes();
        testBot(new EasyBot());
        testStartCamp();
        testEasyFinish();
        testBot(new MediumBot());
        testBot(new HardBot());
        testLastReply();
        testProgress();
        System.out.println("Все проверки пройдены");
    }

    private static void testBot(Bot bot) {
        Board board = new Board();
        var before = board.positions().stream().map(board::at).toList();
        for (char player : new char[]{'X', 'O'}) {
            var move = bot.chooseMove(board, player);
            assert board.canMove(player, move);
            assert before.equals(board.positions().stream().map(board::at).toList());
        }
        assert bot.chooseMove(new Board(List.of()), 'O').isEmpty();
    }

    private static void testStartCamp() {
        Board board = new Board();
        // Передняя шашка может прыгнуть на четыре ряда
        Position p = new Position(3, 11);
        for (int row = 4; row <= 10; row++) {
            Position next = new Position(row, 10 + row % 2);
            assert board.move('X', List.of(p, next));
            p = next;
        }
        assert board.move('O', List.of(new Position(14, 14), new Position(12, 12)));
        assert board.move('O', List.of(new Position(12, 12), new Position(11, 11)));
        for (Bot bot : List.of(new EasyBot(), new MediumBot(), new HardBot())) {
            var move = bot.chooseMove(board, 'X');
            assert move.getFirst().row() < Board.CAMP_ROWS : bot;
            assert move.getLast().row() > move.getFirst().row();
        }
    }

    private static void testEasyFinish() {
        Board board = nearFinishBoard();
        Bot bot = new EasyBot();
        for (char player : new char[]{'X', 'O'}) {
            assert board.move(player, bot.chooseMove(board, player));
            assert board.hasFinished(player);
        }
    }

    private static void testLastReply() {
        Board board = nearFinishBoard();
        var red = List.of(new Position(12, 10), new Position(13, 9));
        Bot bot = new HardBot();
        Game game = new Game(board);
        assert bot.chooseMove(board, 'X').equals(red);
        assert game.play(red) && game.isLastReply();
        assert game.play(bot.chooseMove(board, 'O'));
        assert game.result() == Game.Result.DRAW;
    }

    private static void testProgress() {
        Board board = new Board();
        Bot bot = new MediumBot();
        var red = bot.chooseMove(board, 'X');
        var blue = bot.chooseMove(board, 'O');
        assert red.getLast().row() - red.getFirst().row() == 2;
        assert blue.getFirst().row() - blue.getLast().row() == 2;
    }

    private static void testRoutes() {
        Board board = new Board();
        for (char player : new char[]{'X', 'O'}) {
            var moves = board.moves(player);
            assert moves.size() == 14;
            assert moves.stream().allMatch(move -> board.canMove(player, move));
        }
        assert new Board(List.of(new Step())).moves('X').size() == 8;
        assert new Board(List.of(new JumpChain())).moves('O').size() == 6;
        assert new Board(List.of()).moves('X').isEmpty();
    }

    private static void testBotTurn() {
        for (Opponent opponent : List.of(Opponent.EASY, Opponent.MEDIUM, Opponent.HARD)) {
            Board board = new Board();
            var turn = new TurnSelection(board, opponent);
            assert !turn.isBotTurn() && !turn.finishBot();
            assert turn.select(new Position(3, 9)) && turn.select(new Position(4, 10));
            assert turn.finish() && turn.isBotTurn();
            var reply = turn.path();
            assert board.canMove('O', reply) && turn.pieceAt(reply.getLast()) == 'O';
            assert !turn.select(new Position(13, 9)) && !turn.finish();
            turn.undo();
            turn.cancel();
            assert turn.path().equals(reply);
            assert turn.finishBot() && !turn.finishBot();
            assert turn.game().currentPlayer() == 'X' && turn.path().isEmpty();
            assert board.at(reply.getLast()) == 'O';
        }

        var turn = new TurnSelection(nearFinishBoard(), Opponent.HARD);
        assert turn.select(new Position(12, 10)) && turn.select(new Position(13, 9));
        assert turn.finish() && turn.game().isLastReply();
        assert turn.finishBot() && turn.game().result() == Game.Result.DRAW;
        assert !turn.isBotTurn() && !turn.finishBot();
    }

    private static void testBotMatch() {
        var levels = List.of(Opponent.EASY, Opponent.MEDIUM, Opponent.HARD);
        for (Opponent red : levels) {
            for (Opponent blue : levels) {
                Board board = new Board();
                var turn = new TurnSelection(board, red, blue);
                for (char player : new char[]{'X', 'O', 'X'}) {
                    var move = turn.path();
                    assert turn.isBotTurn() && turn.game().currentPlayer() == player;
                    assert board.canMove(player, move);
                    assert !turn.select(move.getFirst()) && !turn.finish();
                    turn.undo();
                    turn.cancel();
                    assert turn.path().equals(move) && turn.finishBot();
                    assert board.at(move.getLast()) == player;
                }
            }
        }

        var end = new TurnSelection(nearFinishBoard(), Opponent.HARD, Opponent.HARD);
        assert end.finishBot() && end.game().isLastReply();
        assert end.finishBot() && end.game().result() == Game.Result.DRAW;
        assert end.path().isEmpty() && !end.isBotTurn() && !end.finishBot();
        var blocked = new TurnSelection(new Board(List.of()), Opponent.EASY, Opponent.MEDIUM);
        assert blocked.path().isEmpty() && !blocked.finishBot();
    }

    private static void testSelection() {
        Board board = new Board();
        TurnSelection turn = new TurnSelection(board);
        Position start = new Position(3, 9);
        Position step = new Position(4, 10);
        assert !turn.select(new Position(13, 9)) && !turn.finish();
        assert turn.select(start) && turn.targets().contains(step);
        assert turn.select(step) && turn.targets().isEmpty();
        assert board.at(start) == 'X' && turn.pieceAt(start) == '.' && turn.pieceAt(step) == 'X';
        assert !turn.select(new Position(4, 12));
        turn.undo();
        assert turn.path().equals(List.of(start)) && !turn.finish();
        assert turn.select(step) && turn.finish();
        assert board.at(start) == '.' && board.at(step) == 'X' && turn.game().currentPlayer() == 'O';
        assert turn.path().isEmpty() && !turn.finish();
        assert turn.select(new Position(14, 10));
        turn.cancel();
        assert turn.targets().isEmpty() && turn.path().isEmpty();
    }

    private static void testPreview() {
        Board board = new Board();
        Position start = new Position(3, 9);
        Position end = new Position(4, 10);
        List<Position> step = List.of(start, end);
        assert board.positions().size() == 121;
        assert board.canMove('X', step);
        assert !board.canMove('O', step);
        assert !board.canMove('X', List.of(start, end, new Position(4, 12)));
        assert board.at(start) == 'X' && board.at(end) == '.';
        assert board.atGoal('X') == 0 && board.atGoal('O') == 0;
        Board almost = new Board('O', 'X');
        assert almost.atGoal('X') == 10 && almost.atGoal('O') == 10;
        assert almost.move('O', step);
        assert almost.atGoal('O') == 9 && !almost.hasFinished('O');
    }

    private static void testCustomRules() {
        List<MoveRule> rules = new ArrayList<>();
        rules.add((path, occupied) -> path.size() == 2 && path.getLast().row() == 8);
        Board board = new Board(rules);
        rules.clear();
        Position start = new Position(3, 9);
        Position target = new Position(8, 12);
        assert !board.move('X', List.of(start, new Position(4, 10)));
        assert !new Board().move('X', List.of(start, target));
        assert board.move('X', List.of(start, target));
        assert !board.move('O', List.of(new Position(13, 9), target));
        assert board.at(target) == 'X';
    }

    private static void testInvalidPaths() {
        Board board = new Board();
        Position start = new Position(3, 9);
        Position step = new Position(4, 10);
        assert !board.move('X', null);
        assert !board.move('X', Arrays.asList(start, null));
        assert !board.move('X', List.of(start, step, new Position(4, 12)));
        assert !board.move('X', List.of(start, step, new Position(2, 8)));
        assert !board.move('X', List.of(start, new Position(4, 9)));
        assert !board.move('X', List.of(start, new Position(4, Integer.MAX_VALUE)));
        assert board.at(start) == 'X' && board.at(step) == '.';
    }

    private static void testChain() {
        Board board = new Board();
        Position p = new Position(13, 9);
        for (int row = 12; row >= 5; row--) {
            Position next = new Position(row, row % 2 == 0 ? 10 : 11);
            assert board.move('O', List.of(p, next));
            p = next;
        }
        Position start = new Position(2, 10);
        Position middle = new Position(4, 12);
        Position end = new Position(6, 10);
        assert !board.move('X', List.of(new Position(3, 11), middle, end));
        assert !board.move('X', List.of(start, middle, start));
        assert board.moves('X').contains(List.of(start, middle, end));
        var jump = new MediumBot().chooseMove(board, 'X');
        assert jump.getLast().row() - jump.getFirst().row() == 4;
        TurnSelection turn = new TurnSelection(board);
        assert turn.select(start) && turn.select(middle);
        assert turn.targets().contains(end) && turn.select(end);
        assert turn.finish();
        assert board.at(start) == '.' && board.at(middle) == '.' && board.at(end) == 'X';
        assert board.at(new Position(3, 11)) == 'X' && board.at(p) == 'O';
    }

    private static void testInput() {
        assert Main.parse("  3  9 4 10 ").equals(List.of(new Position(3, 9), new Position(4, 10)));
        assert Main.parse("3 9 4").isEmpty();
        assert Main.parse("abc 9 4 10").isEmpty();
        assert Main.parse("3 9 4 2147483648").isEmpty();
        assert Main.parse("2 10 4 12 6 10").equals(List.of(
                new Position(2, 10), new Position(4, 12), new Position(6, 10)));
        assert Main.parse("").isEmpty();
    }

    private static void testGame() {
        List<Position> finishX = List.of(new Position(12, 10), new Position(13, 9));
        List<Position> finishO = List.of(new Position(4, 10), new Position(3, 9));
        Game game = new Game(nearFinishBoard());
        assert !game.isLastReply();
        assert !game.play(finishO) && game.currentPlayer() == 'X';
        assert game.play(finishX) && game.currentPlayer() == 'O';
        assert game.isLastReply();
        assert !game.play(finishX) && game.currentPlayer() == 'O';
        assert game.isLastReply();
        assert game.result() == Game.Result.PLAYING;
        assert game.play(finishO) && game.result() == Game.Result.DRAW;
        assert !game.isLastReply();
        assert !game.play(finishX.reversed());

        game = new Game(nearFinishBoard());
        assert game.play(finishX);
        assert game.play(List.of(new Position(4, 10), new Position(4, 12)));
        assert game.result() == Game.Result.X_WINS;

        game = new Game(nearFinishBoard());
        assert game.play(List.of(new Position(12, 10), new Position(12, 12)));
        assert game.play(finishO) && game.result() == Game.Result.O_WINS;
    }

    private static Board nearFinishBoard() {
        Board board = new Board('O', 'X');
        assert board.move('X', List.of(new Position(13, 9), new Position(12, 10)));
        assert board.move('O', List.of(new Position(3, 9), new Position(4, 10)));
        return board;
    }

    private static void testMoves() {
        Board board = new Board();
        Position start = new Position(2, 10);
        Position end = new Position(4, 12);
        assert !board.move('X', List.of(start, end, new Position(4, 14)));
        assert board.at(start) == 'X' && board.at(end) == '.';
        assert !board.move('X', List.of(start, new Position(3, 11)));
        assert !board.move('O', List.of(start, end));
        assert board.move('X', List.of(start, end));
        assert board.at(start) == '.' && board.at(end) == 'X';
        assert board.at(new Position(3, 11)) == 'X';
        assert !board.move('X', List.of(end, new Position(6, 14)));
        assert !board.move('X', List.of(end, new Position(-1, 0)));
        assert board.move('X', List.of(new Position(3, 9), new Position(4, 10)));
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
        assert !board.hasFinished('.');
        assert board.at(new Position(0, 12)) == 'X';
        assert board.at(new Position(16, 12)) == 'O';
        assert board.at(new Position(8, 12)) == '.';
    }
}
