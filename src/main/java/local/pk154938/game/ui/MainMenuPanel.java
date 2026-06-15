package local.pk154938.game.ui;

import local.pk154938.game.audio.Audio;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.event.ActionListener;
import java.awt.geom.AffineTransform;
import java.awt.geom.Path2D;
import java.util.Random;

/**
 * Main menu. Paints a stylised "box-art" space-shooter scene as the background —
 * the player's fighter large in the lower-left (seen from behind, diving toward
 * the upper-right) and enemies at varying depths in the distance firing back —
 * with three buttons (Nowa gra / Leaderboards / Wyjście) centered on top.
 */
public class MainMenuPanel extends JPanel {

    private static final Dimension BUTTON_SIZE = new Dimension(220, 48);

    // Enemy markers: fractional position + fractional size + whether it is a star.
    private static final double[][] ENEMIES = {
            // {fx, fy, sizeFraction, isStar}
            {0.80, 0.30, 0.075, 0},
            {0.90, 0.15, 0.050, 1},
            {0.66, 0.17, 0.045, 0},
            {0.55, 0.28, 0.034, 1},
            {0.74, 0.45, 0.030, 0},
            {0.84, 0.38, 0.024, 1},
    };

    private final float[] starX;
    private final float[] starY;
    private final float[] starSize;
    private JComponent buttonColumn;

    public MainMenuPanel(App app) {
        setLayout(new GridBagLayout());
        setBackground(Color.BLACK);

        int n = 130;
        starX = new float[n];
        starY = new float[n];
        starSize = new float[n];
        Random r = new Random(777);
        for (int i = 0; i < n; i++) {
            starX[i] = r.nextFloat();
            starY[i] = r.nextFloat();
            starSize[i] = 1f + r.nextFloat() * 2f;
        }

        JPanel column = new JPanel();
        column.setOpaque(false);
        column.setLayout(new BoxLayout(column, BoxLayout.Y_AXIS));

        JLabel title = new JLabel("BULLET HELL", SwingConstants.CENTER);
        title.setAlignmentX(CENTER_ALIGNMENT);
        title.setForeground(Color.WHITE);
        title.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 36));
        column.add(title);
        column.add(Box.createVerticalStrut(28));

        column.add(menuButton("Nowa gra", e -> app.startNewGame()));
        column.add(Box.createVerticalStrut(16));
        column.add(menuButton("Leaderboards", e -> app.showLeaderboard()));
        column.add(Box.createVerticalStrut(16));
        column.add(menuButton("Sterowanie", e -> app.showControls()));
        column.add(Box.createVerticalStrut(16));
        column.add(menuButton("Wyjście", e -> app.exitGame()));

        this.buttonColumn = column;
        add(column, new GridBagConstraints());
    }

    private static JButton menuButton(String label, ActionListener action) {
        JButton button = new JButton(label);
        button.setAlignmentX(CENTER_ALIGNMENT);
        button.setPreferredSize(BUTTON_SIZE);
        button.setMaximumSize(BUTTON_SIZE);
        button.setFocusable(false);
        button.addActionListener(action);
        Audio.attachHover(button);
        return button;
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int w = getWidth();
        int h = getHeight();
        double s = Math.min(w, h);

        // deep-space gradient + stars
        g2.setPaint(new GradientPaint(0, 0, new Color(12, 14, 34),
                0, h, new Color(2, 2, 8)));
        g2.fillRect(0, 0, w, h);
        g2.setColor(new Color(150, 160, 200));
        for (int i = 0; i < starX.length; i++) {
            int sz = Math.round(starSize[i]);
            g2.fillRect(Math.round(starX[i] * w), Math.round(starY[i] * h), sz, sz);
        }

        // distant enemies (far/small first) firing toward the player
        double playerX = 0.20 * w;
        double playerY = 0.80 * h;
        for (double[] e : ENEMIES) {
            double ex = e[0] * w;
            double ey = e[1] * h;
            double size = e[2] * s;
            boolean star = e[3] > 0.5;
            drawEnemyTracer(g2, ex, ey, playerX, playerY);
            // Enemy craft built like the hero ship (wings + flames) but with the
            // in-game body shapes: diagonal shooters are stars, straight ones squares.
            drawShip(g2, ex, ey, size, 225,
                    star ? new Color(255, 205, 60) : new Color(225, 70, 70),
                    new Color(255, 255, 255), true, star ? Body.STAR : Body.SQUARE);
        }

        // hero fighter: large, lower-left, diving toward the upper-right (from behind)
        drawShip(g2, playerX, playerY, 0.17 * s, 45,
                new Color(0, 210, 220), new Color(220, 255, 255), true, Body.TRIANGLE);

        // translucent backdrop behind the buttons for legibility
        if (buttonColumn != null) {
            Rectangle b = buttonColumn.getBounds();
            if (b.width > 0) {
                int pad = 24;
                g2.setColor(new Color(0, 0, 0, 130));
                g2.fillRoundRect(b.x - pad, b.y - pad, b.width + 2 * pad, b.height + 2 * pad, 24, 24);
            }
        }

        g2.dispose();
    }

    /** A faint orange tracer/bullet streak from an enemy toward the player. */
    private void drawEnemyTracer(Graphics2D g2, double ex, double ey, double px, double py) {
        double dx = px - ex;
        double dy = py - ey;
        double len = Math.hypot(dx, dy);
        if (len < 1) return;
        double ux = dx / len;
        double uy = dy / len;
        double perpX = -uy;          // unit vector perpendicular to the path
        double perpY = ux;
        double seed = ex * 0.13 + ey * 0.07; // per-enemy, stable across repaints
        g2.setColor(new Color(255, 150, 40, 160));
        for (int k = 1; k <= 7; k++) {
            double t = 0.07 * k + 0.02 * Math.sin(k * 2.7 + seed);   // uneven spacing
            double spread = 22 * Math.sin(k * 1.9 + seed);           // scatter off the line
            double bx = ex + ux * len * t + perpX * spread;
            double by = ey + uy * len * t + perpY * spread;
            double r = Math.max(2.0, 5.0 - 0.4 * k); // closer to enemy = a touch bigger
            g2.fillOval((int) (bx - r), (int) (by - r), (int) (2 * r), (int) (2 * r));
        }
    }

    private enum Body { TRIANGLE, SQUARE, STAR }

    /** Hull outline in the ship's local frame (nose toward -y, centred at origin). */
    private static Path2D hullFor(Body type, double l, double wdt) {
        Path2D p = new Path2D.Double();
        switch (type) {
            case SQUARE: {
                double h = l * 0.85;
                p.moveTo(-h, -h);
                p.lineTo(h, -h);
                p.lineTo(h, h);
                p.lineTo(-h, h);
                p.closePath();
                return p;
            }
            case STAR: {
                double rInner = l * 0.45;
                for (int i = 0; i < 10; i++) {
                    double rr = (i % 2 == 0) ? l : rInner;
                    double ang = -Math.PI / 2 + i * Math.PI / 5;
                    double px = rr * Math.cos(ang);
                    double py = rr * Math.sin(ang);
                    if (i == 0) p.moveTo(px, py);
                    else p.lineTo(px, py);
                }
                p.closePath();
                return p;
            }
            case TRIANGLE:
            default:
                p.moveTo(0, -l);            // nose
                p.lineTo(-wdt, l * 0.55);   // left tail corner
                p.lineTo(0, l * 0.20);      // tail notch
                p.lineTo(wdt, l * 0.55);    // right tail corner
                p.closePath();
                return p;
        }
    }

    /** Draws a stylised ship centred at (cx,cy), nose rotated to {@code angleDeg}. */
    private void drawShip(Graphics2D g2, double cx, double cy, double size,
                          double angleDeg, Color body, Color accent, boolean flames, Body type) {
        AffineTransform old = g2.getTransform();
        g2.translate(cx, cy);
        g2.rotate(Math.toRadians(angleDeg));

        double l = size;
        double wdt = size * 0.55;

        Path2D hull = hullFor(type, l, wdt);

        // wings — wider on the square body so they read clearly past its corners
        double wingRoot = (type == Body.SQUARE) ? l * 0.85 : wdt;
        double wingSpan = (type == Body.SQUARE) ? l * 1.9 : wdt * 1.9;
        double wingInner = (type == Body.SQUARE) ? l * 0.5 : wdt * 0.5;
        Path2D wings = new Path2D.Double();
        wings.moveTo(-wingRoot, l * 0.10);
        wings.lineTo(-wingSpan, l * 0.55);
        wings.lineTo(-wingInner, l * 0.45);
        wings.closePath();
        wings.moveTo(wingRoot, l * 0.10);
        wings.lineTo(wingSpan, l * 0.55);
        wings.lineTo(wingInner, l * 0.45);
        wings.closePath();

        if (flames) {
            g2.setColor(new Color(255, 170, 40));
            g2.fillOval((int) (-wdt * 0.6), (int) (l * 0.4), (int) (wdt * 0.5), (int) (l * 0.7));
            g2.fillOval((int) (wdt * 0.1), (int) (l * 0.4), (int) (wdt * 0.5), (int) (l * 0.7));
            g2.setColor(new Color(255, 240, 150));
            g2.fillOval((int) (-wdt * 0.5), (int) (l * 0.45), (int) (wdt * 0.3), (int) (l * 0.45));
            g2.fillOval((int) (wdt * 0.2), (int) (l * 0.45), (int) (wdt * 0.3), (int) (l * 0.45));
        }

        g2.setColor(body.darker());
        g2.fill(wings);
        g2.setColor(body);
        g2.fill(hull);
        g2.setColor(accent);
        int cs = (int) (size * 0.22);
        g2.fillOval((int) (-cs / 2.0), (int) (-l * 0.35), cs, cs);

        g2.setTransform(old);
    }
}
