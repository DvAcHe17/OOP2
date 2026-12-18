package task2;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.GradientPaint;
import java.awt.Graphics2D;
import java.awt.RadialGradientPaint;
import java.awt.RenderingHints;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Line2D;
import java.awt.geom.Path2D;
import java.awt.geom.Point2D;
import java.util.List;

final class BoardPainter {
    static final Color RED = new Color(0xBE382C);
    static final Color BLUE = new Color(0x155FB0);
    static final Color GOLD = new Color(0xF5C979);
    private static final Color INK = new Color(0x352421);
    private static final double ROW_HEIGHT = Math.sqrt(3) / 2;
    private static final Path2D STAR = star();

    static double scale(int width, int height) {
        return Math.min(width / 14.5, height / (16 * ROW_HEIGHT + 2.4));
    }

    static double x(Position p) {
        return (p.col() - 12) / 2.0;
    }

    static double y(Position p) {
        return (p.row() - 8) * ROW_HEIGHT;
    }

    private static Path2D star() {
        var shape = new Path2D.Double();
        shape.moveTo(0, -8 * ROW_HEIGHT);
        for (int i = 1; i < 12; i++) {
            double radius = i % 2 == 0 ? 8 * ROW_HEIGHT : 4;
            double angle = i * Math.PI / 6;
            shape.lineTo(radius * Math.sin(angle), -radius * Math.cos(angle));
        }
        shape.closePath();
        return shape;
    }

    static void paint(Graphics2D g, Board board, TurnSelection turn, Position hover, Position focus) {
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        drawWood(g);
        g.setStroke(new BasicStroke(.032f));
        g.setColor(new Color(0xAF8354));
        for (Position p : board.positions()) {
            join(g, board, p, 0, 2);
            join(g, board, p, 1, -1);
            join(g, board, p, 1, 1);
        }
        for (Position p : board.positions()) {
            circle(g, x(p), y(p) + .04, .232, new Color(0xFFE0A7));
            circle(g, x(p), y(p), .226, new Color(0x855937));
            circle(g, x(p), y(p) - .025, .201, new Color(0x563922));
        }

        drawPath(g, turn.path());
        for (Position p : board.positions()) {
            if (turn.targets().contains(p)) {
                circle(g, x(p), y(p), .32, new Color(0x12574F));
                circle(g, x(p), y(p), .205, new Color(0x8EFFCB));
            }
            if (!turn.path().isEmpty() && p.equals(turn.path().getLast())) {
                circle(g, x(p), y(p), .485, INK);
                circle(g, x(p), y(p), .45, Color.WHITE);
            }
            char player = turn.pieceAt(p);
            if (player != '.') marble(g, x(p), y(p), player);
            if (p.equals(hover) || p.equals(focus)) {
                g.setColor(p.equals(focus) ? INK : Color.WHITE);
                g.setStroke(new BasicStroke(.062f));
                g.draw(new Ellipse2D.Double(x(p) - .47, y(p) - .47, .94, .94));
            }
        }
    }

    private static void drawWood(Graphics2D g) {
        g.translate(0, .17);
        rim(g, 1.48f, new Color(0, 0, 0, 55));
        rim(g, 1.30f, new Color(0x583421));
        g.translate(0, -.17);
        rim(g, 1.30f, new Color(0xA57242));
        rim(g, 1.20f, new Color(0xFFE4AB));
        rim(g, 1.08f, new Color(0xAE7944));
        g.setPaint(new GradientPaint(-5, -5, new Color(0xFCE3AB), 4, 6, new Color(0xDFA967)));
        g.setStroke(new BasicStroke(.99f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.draw(STAR);
        g.fill(STAR);
        // Легкие волокна дерева
        Graphics2D grain = (Graphics2D) g.create();
        grain.clip(STAR);
        grain.setStroke(new BasicStroke(.018f));
        grain.setColor(new Color(126, 67, 25, 16));
        for (int i = -72; i <= 72; i++) {
            double h = i * .10;
            Path2D line = new Path2D.Double();
            line.moveTo(-7, h);
            line.curveTo(-2, h + Math.sin(i * .15), 3, h - .3, 7, h);
            grain.draw(line);
        }
        grain.dispose();
    }

    private static void rim(Graphics2D g, float width, Color color) {
        g.setColor(color);
        g.setStroke(new BasicStroke(width, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.draw(STAR);
    }

    private static void join(Graphics2D g, Board board, Position from, int dr, int dc) {
        Position to = new Position(from.row() + dr, from.col() + dc);
        if (board.contains(to)) g.draw(new Line2D.Double(x(from), y(from), x(to), y(to)));
    }

    private static void drawPath(Graphics2D g, List<Position> path) {
        if (path.size() < 2) return;
        g.setColor(new Color(0x155E53));
        g.setStroke(new BasicStroke(.105f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        Position from = path.getFirst();
        for (Position to : path) {
            g.draw(new Line2D.Double(x(from), y(from), x(to), y(to)));
            circle(g, x(to), y(to), .13, new Color(0x8EFFCB));
            from = to;
        }
    }

    static void marble(Graphics2D g, double x, double y, char player) {
        Color base = player == 'X' ? RED : BLUE;
        Color shine = player == 'X' ? new Color(0xFF9276) : new Color(0x77C9FF);
        circle(g, x, y + .065, .378, new Color(0, 0, 0, 90));
        g.setPaint(new RadialGradientPaint(new Point2D.Double(x - .13, y - .18), .57f,
                new float[]{0f, .55f, 1f}, new Color[]{shine, base, base.darker().darker()}));
        g.fill(new Ellipse2D.Double(x - .37, y - .37, .74, .74));
        g.setColor(Color.WHITE);
        g.setStroke(new BasicStroke(.067f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        if (player == 'X') {
            g.draw(new Line2D.Double(x - .115, y - .115, x + .115, y + .115));
            g.draw(new Line2D.Double(x + .115, y - .115, x - .115, y + .115));
        } else {
            g.draw(new Ellipse2D.Double(x - .15, y - .15, .30, .30));
        }
    }

    private static void circle(Graphics2D g, double x, double y, double radius, Color color) {
        g.setColor(color);
        g.fill(new Ellipse2D.Double(x - radius, y - radius, 2 * radius, 2 * radius));
    }
}
