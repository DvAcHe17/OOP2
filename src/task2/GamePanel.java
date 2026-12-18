package task2;

import javax.swing.*;
import javax.swing.plaf.basic.BasicArrowButton;
import javax.swing.plaf.basic.BasicComboBoxUI;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;

@SuppressWarnings("serial")
final class GamePanel extends JPanel {
    private static final Color SIDE = new Color(0x102E30);
    private static final Color PAPER = new Color(0xFFFAEA);
    private static final Color MUTED = new Color(0xC0D4CE);
    private static final Color BUTTON = new Color(0x285050);
    private static final Font BODY = new Font("SansSerif", Font.PLAIN, 15);
    private static final Font BOLD = BODY.deriveFont(Font.BOLD);
    private static final String DUEL = "Бот против бота";
    private final JLabel status = label("", BOLD.deriveFont(23f), BoardPainter.GOLD, 37);
    private final JLabel hint = label("", BODY, PAPER, 66);
    private final Score red = new Score('X');
    private final Score blue = new Score('O');
    private final JButton finish = button("Завершить ход", true, this::finish);
    private final JButton back = button("Отменить выбор", false, this::undo);
    private final JButton pause = button("Пауза", true, this::togglePause);
    private final JButton speedButton = button("Скорость: 1×", false, this::changeSpeed);
    private final JComboBox<Object> opponents = new JComboBox<>();
    private Opponent redPlayer = Opponent.HUMAN;
    private Opponent bluePlayer = Opponent.HUMAN;
    private Board board;
    private BoardView view;
    private TurnSelection turn;
    private int moves;
    private boolean paused;
    private int speed = 1;
    private final Timer reply = new Timer(900, e -> {
        if (!paused && turn.finishBot()) afterMove();
    });

    GamePanel(Board board) {
        super(new BorderLayout());
        setPreferredSize(new Dimension(954, 706));
        JPanel side = new JPanel();
        side.setLayout(new BoxLayout(side, BoxLayout.Y_AXIS));
        side.setPreferredSize(new Dimension(304, 0));
        side.setBorder(BorderFactory.createEmptyBorder(26, 24, 24, 24));
        side.setBackground(SIDE);
        Font title = new Font("Serif", Font.BOLD, 26);
        side.add(label("Китайские шашки", title, PAPER, 38));
        side.add(Box.createVerticalStrut(10));
        setupOpponents();
        side.add(opponents);
        side.add(Box.createVerticalStrut(6));
        side.add(Box.createVerticalGlue());
        side.add(label("В противоположном луче", BODY, MUTED, 32));
        side.add(red);
        side.add(blue);
        side.add(Box.createVerticalGlue());
        side.add(status);
        side.add(hint);
        side.add(Box.createVerticalStrut(12));
        side.add(finish);
        side.add(pause);
        side.add(Box.createVerticalStrut(8));
        side.add(back);
        side.add(speedButton);
        side.add(Box.createVerticalStrut(10));
        side.add(Box.createVerticalGlue());
        side.add(button("Новая партия", false, this::restart));
        side.add(Box.createVerticalStrut(8));
        side.add(button("Правила", false, this::rules));
        add(side, BorderLayout.EAST);
        bind(KeyEvent.VK_ESCAPE, () -> {
            turn.cancel();
            refresh();
        });
        bind(KeyEvent.VK_BACK_SPACE, this::undo);
        bind(KeyEvent.VK_ENTER, this::finish);
        reply.setRepeats(false);
        start(board);
    }

    private void setupOpponents() {
        for (Opponent opponent : Opponent.values()) opponents.addItem(opponent);
        opponents.addItem(DUEL);
        sizeRow(opponents, 38);
        opponents.getAccessibleContext().setAccessibleName("Соперник");
        opponents.setFont(BOLD);
        opponents.setBackground(BUTTON);
        opponents.setForeground(PAPER);
        opponents.setUI(new BasicComboBoxUI() {
            @Override
            protected JButton createArrowButton() {
                var arrow = new BasicArrowButton(SwingConstants.SOUTH, BUTTON, BUTTON, BoardPainter.GOLD, BUTTON);
                arrow.setBorder(BorderFactory.createEmptyBorder());
                return arrow;
            }
        });
        opponents.setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 0));
        opponents.addActionListener(e -> {
            if (!currentMode().equals(opponents.getSelectedItem())) restart();
        });
    }

    private boolean duel() {
        return redPlayer != Opponent.HUMAN;
    }

    private Object currentMode() {
        return duel() ? DUEL : bluePlayer;
    }

    private void start(Board newBoard) {
        reply.stop();
        if (view != null) remove(view);
        board = newBoard;
        turn = new TurnSelection(board, redPlayer, bluePlayer);
        moves = 0;
        paused = false;
        finish.setVisible(!duel());
        back.setVisible(!duel());
        pause.setVisible(duel());
        speedButton.setVisible(duel());
        view = new BoardView(board, turn, this::refresh);
        view.setFocusable(!duel());
        add(view, BorderLayout.CENTER);
        revalidate();
        refresh();
        if (duel()) pause.requestFocusInWindow();
        else view.requestFocusInWindow();
        scheduleBot();
    }

    private void restart() {
        reply.stop();
        if (choosePlayers()) {
            start(new Board());
        } else {
            opponents.setSelectedItem(currentMode());
            scheduleBot();
        }
    }

    private boolean choosePlayers() {
        boolean playing = moves > 0 && turn.game().result() == Game.Result.PLAYING;
        if (opponents.getSelectedItem() instanceof Opponent selected) {
            if (playing && JOptionPane.showConfirmDialog(this, "Начать новую партию? Текущая игра закончится.",
                    "Новая партия", JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) return false;
            redPlayer = Opponent.HUMAN;
            bluePlayer = selected;
        } else {
            Opponent[] levels = {Opponent.EASY, Opponent.MEDIUM, Opponent.HARD};
            var x = new JComboBox<>(levels);
            var o = new JComboBox<>(levels);
            x.setSelectedItem(duel() ? redPlayer : Opponent.MEDIUM);
            o.setSelectedItem(duel() ? bluePlayer : Opponent.HARD);
            Object[] fields = {"Красные (X)", x, "Синие (O)", o, playing ? "Текущая партия закончится." : null};
            if (JOptionPane.showOptionDialog(this, fields, DUEL, JOptionPane.OK_CANCEL_OPTION,
                    JOptionPane.PLAIN_MESSAGE, null, new String[]{"Начать", "Отмена"}, "Начать") != 0) return false;
            redPlayer = (Opponent) x.getSelectedItem();
            bluePlayer = (Opponent) o.getSelectedItem();
        }
        return true;
    }

    private void rules() {
        reply.stop();
        JOptionPane.showMessageDialog(this, """
                Переведите 10 шашек в противоположный луч звезды.
                Красные начинают сверху, синие — снизу.
                При игре с ботом вы ходите за красных.
                В режиме «Бот против бота» выберите уровень каждой стороны.
                Во время партии можно менять скорость и ставить игру на паузу.

                Выберите шашку и одну из подсвеченных клеток.
                За ход можно сделать один шаг или серию прыжков.
                Прыгайте через одну свою или чужую шашку на свободное
                место сразу за ней. Перепрыгнутые шашки остаются на поле.
                Нельзя смешивать шаг и прыжки за один ход.

                Если красные финишировали, у синих есть ответный ход.
                При финише за одинаковое число ходов будет ничья.

                Стрелки — перемещение по полю, пробел — выбор.
                Enter — завершить ход, Esc — сбросить весь маршрут.
                Правая кнопка мыши или Backspace — на шаг назад.""",
                "Правила игры", JOptionPane.PLAIN_MESSAGE);
        scheduleBot();
    }

    private void finish() {
        if (turn.finish()) {
            afterMove();
            view.requestFocusInWindow();
        }
    }

    private void afterMove() {
        moves++;
        refresh();
        scheduleBot();
    }

    private void scheduleBot() {
        reply.stop();
        if (paused || !turn.isBotTurn() || turn.path().isEmpty()) return;
        reply.setInitialDelay(duel() ? 900 / speed : 900);
        reply.start();
    }

    private void togglePause() {
        paused = !paused;
        refresh();
        scheduleBot();
    }

    private void changeSpeed() {
        speed = speed == 8 ? 1 : speed * 2;
        speedButton.setText("Скорость: " + speed + "×");
        scheduleBot();
    }

    @Override
    public void removeNotify() {
        reply.stop();
        super.removeNotify();
    }

    private void undo() {
        turn.undo();
        refresh();
        view.requestFocusInWindow();
    }

    private void refresh() {
        Game game = turn.game();
        boolean playing = game.result() == Game.Result.PLAYING;
        status.setText(switch (game.result()) {
            case X_WINS -> "Красные победили!";
            case O_WINS -> "Синие победили!";
            case DRAW -> "Ничья!";
            case PLAYING -> turn.isBotTurn() && !duel() ? "Ход бота"
                    : game.currentPlayer() == 'X' ? "Ход красных" : "Ход синих";
        });
        String text;
        if (!playing) text = "Партия окончена. Всего ходов: " + moves;
        else if (turn.isBotTurn() && turn.path().isEmpty()) text = "У бота нет ходов. Начните новую партию.";
        else if (duel()) text = (paused ? "Пауза. " : "") + "Ход № " + (moves + 1);
        else if (turn.isBotTurn()) text = "Зеленым показан ход синих.";
        else if (turn.path().isEmpty()) text = "Выберите свою шашку на поле.";
        else if (turn.canFinish()) text = turn.targets().isEmpty()
                ? "Подтвердите ход или вернитесь на шаг назад."
                : "Можно прыгнуть дальше или завершить ход.";
        else text = turn.targets().isEmpty() ? "Нет ходов. Выберите другую шашку."
                : "Выберите подсвеченную клетку.";
        hint.setText("<html>" + (game.isLastReply() ? "Последний ход для ничьей.<br>" : "") + text + "</html>");
        finish.setEnabled(turn.canFinish());
        pause.setText(paused ? "Продолжить" : "Пауза");
        pause.setEnabled(playing && !turn.path().isEmpty());
        speedButton.setEnabled(pause.isEnabled());
        back.setEnabled(!turn.isBotTurn() && !turn.path().isEmpty());
        back.setText(turn.canFinish() ? "На шаг назад" : "Отменить выбор");
        repaint();
    }

    private void bind(int key, Runnable action) {
        getInputMap(WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke(key, 0), key);
        getActionMap().put(key, new AbstractAction() {
            @Override public void actionPerformed(ActionEvent event) { action.run(); }
        });
    }

    private static JLabel label(String text, Font font, Color color, int height) {
        JLabel label = new JLabel(text);
        label.setForeground(color);
        label.setFont(font);
        sizeRow(label, height);
        return label;
    }

    private static void sizeRow(JComponent component, int height) {
        component.setAlignmentX(LEFT_ALIGNMENT);
        int minimum = component instanceof Score ? 49 : height - 6;
        component.setMinimumSize(new Dimension(0, minimum));
        component.setPreferredSize(new Dimension(256, height));
        component.setMaximumSize(new Dimension(Integer.MAX_VALUE, height));
    }

    @Override
    protected void paintChildren(Graphics graphics) {
        Graphics2D g = (Graphics2D) graphics.create();
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        super.paintChildren(g);
        g.dispose();
    }

    private static JButton button(String text, boolean primary, Runnable action) {
        JButton button = new JButton(text) {
            @Override
            protected void paintComponent(Graphics graphics) {
                Graphics2D g = (Graphics2D) graphics.create();
                g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                Color fill = primary && isEnabled() ? BoardPainter.GOLD : BUTTON;
                if (getModel().isPressed()) fill = fill.darker();
                else if (getModel().isRollover() && isEnabled()) fill = fill.brighter();
                g.setColor(fill);
                g.fillRoundRect(0, 0, getWidth(), getHeight(), 14, 14);
                if (isFocusOwner()) {
                    g.setColor(primary ? SIDE : PAPER);
                    g.setStroke(new BasicStroke(2));
                    g.drawRoundRect(3, 3, getWidth() - 7, getHeight() - 7, 11, 11);
                }
                g.setColor(!isEnabled() ? new Color(0xA7C0BB) : primary ? SIDE : PAPER);
                g.setFont(BOLD);
                FontMetrics fm = g.getFontMetrics();
                g.drawString(getText(), (getWidth() - fm.stringWidth(getText())) / 2,
                        (getHeight() - fm.getHeight()) / 2 + fm.getAscent());
                g.dispose();
            }
        };
        sizeRow(button, 46);
        button.setContentAreaFilled(false);
        button.setBorderPainted(false);
        button.setRolloverEnabled(true);
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        button.addActionListener(e -> action.run());
        return button;
    }

    private final class Score extends JComponent {
        private final char player;

        Score(char player) {
            this.player = player;
            sizeRow(this, 61);
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            Graphics2D g = (Graphics2D) graphics.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int count = board.atGoal(player);
            boolean active = turn.game().currentPlayer() == player && turn.game().result() == Game.Result.PLAYING;
            Graphics2D icon = (Graphics2D) g.create();
            icon.translate(19, 28);
            icon.scale(43, 43);
            BoardPainter.marble(icon, 0, 0, player);
            icon.dispose();
            g.setColor(active ? BoardPainter.GOLD : PAPER);
            g.setFont(BOLD);
            String name = player == 'X' ? "Красные" : "Синие";
            if (duel()) name = (player == 'X' ? redPlayer : bluePlayer).toString();
            else if (bluePlayer.bot != null) name += player == 'X' ? " (вы)" : " (бот)";
            g.drawString(name, 49, 25);
            String score = count + " / " + Board.PIECES;
            g.drawString(score, getWidth() - g.getFontMetrics().stringWidth(score), 25);
            for (int i = 0; i < Board.PIECES; i++) {
                g.setColor(i < count ? BoardPainter.GOLD : new Color(0x456462));
                g.fillRoundRect(49 + 21 * i, 36, 17, 6, 6, 6);
            }
            g.dispose();
        }
    }
}
