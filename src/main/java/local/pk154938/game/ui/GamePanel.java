package local.pk154938.game.ui;

import local.pk154938.game.audio.Audio;
import local.pk154938.game.engine.GameEngine;
import local.pk154938.game.engine.GameState;
import local.pk154938.game.engine.InputState;
import local.pk154938.game.engine.TickEvents;
import local.pk154938.game.model.Bullet;
import local.pk154938.game.model.DiagonalShooter;
import local.pk154938.game.model.Enemy;
import local.pk154938.game.model.Player;

import javax.swing.AbstractAction;
import javax.swing.ActionMap;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.InputMap;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.KeyStroke;
import javax.swing.Timer;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagLayout;
import java.awt.RenderingHints;
import java.awt.event.ActionEvent;
import java.awt.geom.Path2D;
import java.util.Random;

import static local.pk154938.game.config.GameConstants.FPS;
import static local.pk154938.game.config.GameConstants.VIRTUAL_HEIGHT;
import static local.pk154938.game.config.GameConstants.VIRTUAL_WIDTH;

/**
 * Renders and drives a single run. The game loop is a Swing {@link Timer} on the
 * EDT; each tick advances the {@link GameEngine} and repaints. All drawing is
 * done in the fixed virtual resolution and scaled to the panel with a preserved
 * aspect ratio (letterboxed), so every element scales automatically.
 */
public class GamePanel extends JPanel {

    private static final double SCROLL_SPEED = 1.4;
    private static final int STAR_COUNT = 70;
    private static final int FLASH_TICKS = 26;

    private final App app;
    private final GameEngine engine = new GameEngine();
    private final InputState input = new InputState();
    private final Timer timer;

    private final int[] starX = new int[STAR_COUNT];
    private final int[] starY = new int[STAR_COUNT];
    private double scroll = 0;
    private int frame = 0;
    private int flashTimer = 0;
    private boolean paused = false;
    private final JPanel pauseOverlay;

    public GamePanel(App app) {
        this.app = app;
        setBackground(Color.BLACK);
        setFocusable(true);
        setLayout(new BorderLayout());

        Random r = new Random(12345);
        for (int i = 0; i < STAR_COUNT; i++) {
            starX[i] = r.nextInt(VIRTUAL_WIDTH);
            starY[i] = r.nextInt(VIRTUAL_HEIGHT);
        }

        pauseOverlay = buildPauseOverlay();
        add(pauseOverlay, BorderLayout.CENTER);

        bindKeys();
        timer = new Timer(1000 / FPS, e -> onTick());
    }

    public void start() {
        timer.start();
        requestFocusInWindow();
    }

    public void stop() {
        timer.stop();
    }

    private void onTick() {
        engine.tick(input);

        TickEvents ev = engine.events();
        if (ev.playerFired) Audio.shoot();
        if (ev.enemiesDestroyed > 0) Audio.enemyDestroyed();
        if (ev.playerDestroyed) Audio.playerDestroyed();
        else if (ev.playerHit) Audio.playerHit();
        if (ev.playerHealed) Audio.lifeUp();
        if (ev.specialGained) Audio.bombReady();
        if (ev.specialUsed) {
            flashTimer = FLASH_TICKS;
            Audio.special();
        }

        scroll = (scroll + SCROLL_SPEED) % VIRTUAL_HEIGHT;
        frame++;
        if (flashTimer > 0) flashTimer--;
        repaint();
        if (engine.getState().isGameOver()) {
            timer.stop();
            app.finishRun(engine.getState().getFinalScore());
        }
    }

    // ---------- pause ----------

    private void togglePause() {
        if (engine.getState().isGameOver()) return;
        if (paused) resume();
        else pause();
    }

    private void pause() {
        paused = true;
        input.clear();
        timer.stop();
        pauseOverlay.setVisible(true);
        repaint();
    }

    private void resume() {
        paused = false;
        pauseOverlay.setVisible(false);
        timer.start();
        requestFocusInWindow();
    }

    private void exitFromPause() {
        int score = engine.getState().getScore();
        if (score > 0) {
            int choice = JOptionPane.showConfirmDialog(this,
                    "Masz " + score + " pkt. Na pewno wyjść?",
                    "Wyjście z gry", JOptionPane.YES_NO_OPTION);
            if (choice != JOptionPane.YES_OPTION) return;
        }
        app.finishRun(engine.getState().getFinalScore());
    }

    private JPanel buildPauseOverlay() {
        JPanel overlay = new JPanel(new GridBagLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                g.setColor(new Color(0, 0, 0, 170));
                g.fillRect(0, 0, getWidth(), getHeight());
            }
        };
        overlay.setOpaque(false);

        JPanel column = new JPanel();
        column.setOpaque(false);
        column.setLayout(new BoxLayout(column, BoxLayout.Y_AXIS));

        JButton resume = overlayButton("Wznów");
        resume.addActionListener(e -> resume());
        JButton quit = overlayButton("Wyjdź");
        quit.addActionListener(e -> exitFromPause());

        column.add(resume);
        column.add(Box.createVerticalStrut(16));
        column.add(quit);
        overlay.add(column);

        overlay.setVisible(false);
        return overlay;
    }

    private static JButton overlayButton(String label) {
        JButton button = new JButton(label);
        button.setAlignmentX(CENTER_ALIGNMENT);
        button.setPreferredSize(new Dimension(200, 44));
        button.setMaximumSize(new Dimension(200, 44));
        button.setFocusable(false);
        Audio.attachHover(button);
        return button;
    }

    // ---------- input ----------

    private void bindKeys() {
        bindHold("W", () -> input.up = true, () -> input.up = false);
        bindHold("S", () -> input.down = true, () -> input.down = false);
        bindHold("A", () -> input.left = true, () -> input.left = false);
        bindHold("D", () -> input.right = true, () -> input.right = false);
        bindHold("SPACE", () -> input.firing = true, () -> input.firing = false);
        bindPress("ESCAPE", this::togglePause);
        bindPress("ENTER", () -> {
            if (!paused) input.special = true;
        });
    }

    private void bindHold(String key, Runnable onPress, Runnable onRelease) {
        InputMap im = getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW);
        ActionMap am = getActionMap();
        im.put(KeyStroke.getKeyStroke("pressed " + key), key + "_press");
        im.put(KeyStroke.getKeyStroke("released " + key), key + "_release");
        am.put(key + "_press", action(onPress));
        am.put(key + "_release", action(onRelease));
    }

    private void bindPress(String key, Runnable onPress) {
        InputMap im = getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW);
        getActionMap().put(key + "_press", action(onPress));
        im.put(KeyStroke.getKeyStroke("pressed " + key), key + "_press");
    }

    private static AbstractAction action(Runnable r) {
        return new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                r.run();
            }
        };
    }

    // ---------- rendering ----------

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        g2.setColor(Color.BLACK);
        g2.fillRect(0, 0, getWidth(), getHeight());

        double scale = Math.min(getWidth() / (double) VIRTUAL_WIDTH,
                getHeight() / (double) VIRTUAL_HEIGHT);
        double offX = (getWidth() - VIRTUAL_WIDTH * scale) / 2.0;
        double offY = (getHeight() - VIRTUAL_HEIGHT * scale) / 2.0;
        g2.translate(offX, offY);
        g2.scale(scale, scale);
        g2.setClip(0, 0, VIRTUAL_WIDTH, VIRTUAL_HEIGHT);

        drawBackground(g2);
        GameState state = engine.getState();
        drawEntities(g2, state);
        drawHud(g2, state);

        if (flashTimer > 0) {
            // Two whitish pulses; alpha stays above zero during the effect and
            // never reaches full white.
            double progress = 1.0 - flashTimer / (double) FLASH_TICKS;
            double pulse = 0.5 - 0.5 * Math.cos(progress * 4 * Math.PI);
            float alpha = (float) (0.12 + (0.55 - 0.12) * pulse);
            g2.setColor(new Color(1f, 1f, 1f, alpha));
            g2.fillRect(0, 0, VIRTUAL_WIDTH, VIRTUAL_HEIGHT);
        }

        g2.dispose();
    }

    private void drawBackground(Graphics2D g2) {
        g2.setColor(new Color(30, 30, 45));
        g2.fillRect(0, 0, VIRTUAL_WIDTH, VIRTUAL_HEIGHT);
        g2.setColor(new Color(90, 90, 120));
        for (int i = 0; i < STAR_COUNT; i++) {
            int y = (int) ((starY[i] + scroll) % VIRTUAL_HEIGHT);
            g2.fillRect(starX[i], y, 2, 2);
        }
    }

    private void drawEntities(Graphics2D g2, GameState state) {
        // bullets
        for (Bullet b : state.getBullets()) {
            g2.setColor(b.isFromPlayer() ? Color.WHITE : new Color(255, 140, 0));
            double r = b.getRadius();
            g2.fillOval((int) (b.getX() - r), (int) (b.getY() - r), (int) (2 * r), (int) (2 * r));
        }
        // enemies
        for (Enemy e : state.getEnemies()) {
            if (e instanceof DiagonalShooter) {
                g2.setColor(new Color(255, 215, 0));
                g2.fill(star(e.getX(), e.getY(), e.getRadius()));
            } else {
                g2.setColor(new Color(220, 60, 60));
                double r = e.getRadius();
                g2.fillRect((int) (e.getX() - r), (int) (e.getY() - r), (int) (2 * r), (int) (2 * r));
            }
        }
        // player (triangle), blinking while invulnerable
        Player p = state.getPlayer();
        boolean blinkHidden = p.isInvulnerable() && (frame / 4) % 2 == 0;
        if (!blinkHidden) {
            g2.setColor(new Color(0, 220, 220));
            g2.fill(triangle(p.getX(), p.getY(), p.getRadius()));
        }
    }

    private void drawHud(Graphics2D g2, GameState state) {
        // Slightly translucent so enemies stay faintly visible behind the HUD.
        Color hudText = new Color(255, 255, 255, 185);
        g2.setColor(hudText);
        g2.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 18));
        g2.drawString("Wynik: " + state.getScore(), 12, 26);
        g2.drawString("Czas: " + state.getElapsedSeconds() + " s", 12, 48);
        g2.drawString("HP: " + state.getPlayer().getHp(), 12, 70);

        // Special-ability indicator: empty box, filled when a charge is held.
        g2.drawString("Specjał:", 12, 92);
        int ix = 92, iy = 80, is = 14;
        g2.setColor(hudText);
        g2.drawRect(ix, iy, is, is);
        if (state.isSpecialAvailable()) {
            g2.setColor(new Color(0, 220, 220, 185));
            g2.fillRect(ix + 3, iy + 3, is - 5, is - 5);
        }
    }

    private static Path2D triangle(double cx, double cy, double r) {
        Path2D p = new Path2D.Double();
        p.moveTo(cx, cy - r);
        p.lineTo(cx - r, cy + r);
        p.lineTo(cx + r, cy + r);
        p.closePath();
        return p;
    }

    private static Path2D star(double cx, double cy, double rOuter) {
        double rInner = rOuter * 0.45;
        Path2D p = new Path2D.Double();
        for (int i = 0; i < 10; i++) {
            double rr = (i % 2 == 0) ? rOuter : rInner;
            double ang = -Math.PI / 2 + i * Math.PI / 5;
            double px = cx + rr * Math.cos(ang);
            double py = cy + rr * Math.sin(ang);
            if (i == 0) p.moveTo(px, py);
            else p.lineTo(px, py);
        }
        p.closePath();
        return p;
    }
}
