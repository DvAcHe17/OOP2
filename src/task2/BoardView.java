package task2;

import javax.swing.JPanel;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RadialGradientPaint;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.Point2D;

@SuppressWarnings("serial")
final class BoardView extends JPanel {
    private final Board board;
    private final TurnSelection turn;
    private final Runnable refresh;
    private Position hover;
    private Position focus = new Position(3, 9);
    private boolean keyboard = true;

    BoardView(Board board, TurnSelection turn, Runnable refresh) {
        this.board = board;
        this.turn = turn;
        this.refresh = refresh;
        setFocusable(true);
        getAccessibleContext().setAccessibleName("Поле. Стрелки для перемещения, пробел для выбора");
        MouseAdapter mouse = new MouseAdapter() {
            @Override
            public void mouseMoved(MouseEvent e) {
                Position p = positionAt(e.getX(), e.getY());
                if (p == hover) return;
                hover = p;
                setCursor(Cursor.getPredefinedCursor(p == null ? Cursor.DEFAULT_CURSOR : Cursor.HAND_CURSOR));
                repaint();
            }

            @Override
            public void mouseExited(MouseEvent e) {
                hover = null;
                repaint();
            }

            @Override
            public void mousePressed(MouseEvent e) {
                keyboard = false;
                requestFocusInWindow();
                if (e.getButton() == MouseEvent.BUTTON3) {
                    turn.undo();
                    refresh.run();
                } else if (e.getButton() == MouseEvent.BUTTON1) {
                    choose(positionAt(e.getX(), e.getY()));
                }
            }
        };
        addMouseListener(mouse);
        addMouseMotionListener(mouse);
        addFocusListener(new FocusAdapter() {
            @Override public void focusGained(FocusEvent e) { repaint(); }
            @Override public void focusLost(FocusEvent e) { keyboard = true; repaint(); }
        });
        addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                keyboard = true;
                switch (e.getKeyCode()) {
                    case KeyEvent.VK_LEFT -> moveFocus(0, -2);
                    case KeyEvent.VK_RIGHT -> moveFocus(0, 2);
                    case KeyEvent.VK_UP -> moveFocus(-1, 0);
                    case KeyEvent.VK_DOWN -> moveFocus(1, 0);
                    case KeyEvent.VK_SPACE -> choose(focus);
                    default -> { return; }
                }
                e.consume();
                repaint();
            }
        });
    }

    private void choose(Position p) {
        if (p != null && turn.select(p)) {
            focus = p;
            refresh.run();
        }
    }

    private void moveFocus(int dr, int dc) {
        int row = focus.row() + dr;
        int col = focus.col() + dc;
        if (dr == 0) {
            Position next = new Position(row, col);
            if (board.contains(next)) focus = next;
            return;
        }
        int distance = Board.COLS;
        for (Position p : board.positions()) {
            if (p.row() == row && Math.abs(p.col() - col) < distance) {
                distance = Math.abs(p.col() - col);
                focus = p;
            }
        }
    }

    Position positionAt(int x, int y) {
        double unit = BoardPainter.scale(getWidth(), getHeight());
        if (unit <= 0) return null;
        double px = (x - getWidth() / 2.0) / unit;
        double py = (y - getHeight() / 2.0) / unit;
        for (Position p : board.positions()) {
            if (Point2D.distanceSq(px, py, BoardPainter.x(p), BoardPainter.y(p)) <= .25) return p;
        }
        return null;
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        Graphics2D g = (Graphics2D) graphics.create();
        int width = getWidth(), height = getHeight();
        double unit = BoardPainter.scale(width, height);
        if (unit > 0) {
            g.setPaint(new RadialGradientPaint(width / 2f, height / 2f, Math.max(width, height) * .75f,
                    new float[]{0, 1}, new Color[]{new Color(0x316762), new Color(0x123C3B)}));
            g.fillRect(0, 0, width, height);
            g.translate(width / 2.0, height / 2.0);
            g.scale(unit, unit);
            BoardPainter.paint(g, board, turn, hover, keyboard && hasFocus() ? focus : null);
        }
        g.dispose();
    }
}
