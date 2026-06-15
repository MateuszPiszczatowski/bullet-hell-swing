package local.pk154938.game.audio;

import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import javax.swing.AbstractButton;
import java.io.ByteArrayOutputStream;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

/**
 * Tiny procedural sound engine — no asset files. All effects and the two
 * looping background tunes are synthesised as 16-bit PCM at load time (square
 * waves for the chip-tune feel, soft triangle waves for the music). If no audio
 * device is available everything degrades silently (the game stays playable).
 *
 * <p>All methods are called from the EDT, so no synchronisation is needed.
 */
public final class Audio {

    private Audio() {}

    private static final float SR = 44100f;

    private enum Wave { SQUARE, TRIANGLE, SINE }

    private static boolean enabled = true;

    private static Clip shoot;
    private static Clip playerHit;
    private static Clip playerDead;
    private static Clip enemyDead;
    private static Clip special;
    private static Clip hover;
    private static Clip menuMusic;
    private static Clip gameMusic;
    private static Clip currentMusic;

    static {
        try {
            shoot = clip(sweep(720, 480, 70, 0.18, Wave.SQUARE));
            playerHit = clip(tone(190, 140, 0.45, Wave.SQUARE));
            playerDead = clip(sweep(420, 70, 480, 0.50, Wave.SQUARE));
            enemyDead = clip(tone(1180, 50, 0.18, Wave.SQUARE));
            special = clip(noise(300, 0.42));
            hover = clip(tone(1500, 24, 0.22, Wave.TRIANGLE));
            menuMusic = clip(menuTune());
            gameMusic = clip(gameTune());
        } catch (Throwable t) {
            enabled = false; // no mixer / headless — run silently
        }
    }

    // ---------- sound effects ----------

    public static void shoot() { play(shoot); }
    public static void playerHit() { play(playerHit); }
    public static void playerDestroyed() { play(playerDead); }
    public static void enemyDestroyed() { play(enemyDead); }
    public static void special() { play(special); }
    public static void hover() { play(hover); }

    /** Plays the hover blip whenever the pointer enters the button. */
    public static void attachHover(AbstractButton button) {
        button.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                hover();
            }
        });
    }

    // ---------- music ----------

    public static void playMenuMusic() { switchMusic(menuMusic); }
    public static void playGameMusic() { switchMusic(gameMusic); }

    public static void stopMusic() {
        if (currentMusic != null) currentMusic.stop();
        currentMusic = null;
    }

    private static void switchMusic(Clip music) {
        if (!enabled || music == null) return;
        if (currentMusic == music && music.isRunning()) return;
        if (currentMusic != null) currentMusic.stop();
        currentMusic = music;
        music.setFramePosition(0);
        music.loop(Clip.LOOP_CONTINUOUSLY);
    }

    private static void play(Clip c) {
        if (!enabled || c == null) return;
        try {
            c.stop();
            c.setFramePosition(0);
            c.start();
        } catch (RuntimeException ignored) {
            // never let audio break gameplay
        }
    }

    // ---------- synthesis ----------

    private static Clip clip(byte[] pcm) throws Exception {
        AudioFormat fmt = new AudioFormat(SR, 16, 1, true, false);
        Clip c = AudioSystem.getClip();
        c.open(fmt, pcm, 0, pcm.length);
        return c;
    }

    private static byte[] tone(double freq, int ms, double vol, Wave wave) {
        return sweep(freq, freq, ms, vol, wave);
    }

    /** White-noise burst with a fast decay — a "crackle/hiss" for the bomb. */
    private static byte[] noise(int ms, double vol) {
        int n = (int) (SR * ms / 1000.0);
        ByteArrayOutputStream out = new ByteArrayOutputStream(n * 2);
        java.util.Random r = new java.util.Random(1);
        for (int i = 0; i < n; i++) {
            double decay = (1.0 - i / (double) n);
            double env = decay * decay; // quadratic fade to silence
            int v = (int) ((r.nextDouble() * 2 - 1) * vol * env * 32767);
            if (v > 32767) v = 32767;
            if (v < -32767) v = -32767;
            out.write(v & 0xff);
            out.write((v >> 8) & 0xff);
        }
        return out.toByteArray();
    }

    /** A note (optionally pitch-sweeping) with a short attack/release envelope. */
    private static byte[] sweep(double f0, double f1, int ms, double vol, Wave wave) {
        int n = (int) (SR * ms / 1000.0);
        ByteArrayOutputStream out = new ByteArrayOutputStream(n * 2);
        appendNote(out, f0, f1, n, vol, wave);
        return out.toByteArray();
    }

    private static void appendNote(ByteArrayOutputStream out, double f0, double f1,
                                   int n, double vol, Wave wave) {
        int attack = (int) (SR * 0.005);
        int release = (int) (n * 0.30);
        double phase = 0;
        for (int i = 0; i < n; i++) {
            double freq = f0 + (f1 - f0) * (i / (double) n);
            phase += freq / SR;
            double ph = phase - Math.floor(phase);
            double s;
            switch (wave) {
                case SQUARE:   s = ph < 0.5 ? 1 : -1; break;
                case TRIANGLE: s = 4 * Math.abs(ph - 0.5) - 1; break;
                default:       s = Math.sin(2 * Math.PI * ph); break;
            }
            double env = 1;
            if (i < attack) env = i / (double) attack;
            else if (i > n - release) env = (n - i) / (double) release;
            int v = (int) (s * vol * env * 32767);
            if (v > 32767) v = 32767;
            if (v < -32767) v = -32767;
            out.write(v & 0xff);
            out.write((v >> 8) & 0xff);
        }
    }

    // Japanese "In" (miyako-bushi) scale on A: A, B♭, D, E, F — across two octaves.
    private static final double D4 = 293.66, E4 = 329.63, F4 = 349.23,
            A4 = 440.00, AS4 = 466.16, D5 = 587.33, E5 = 659.25, F5 = 698.46, REST = 0;

    /**
     * Calm "endless journey" loop in the In scale: five sections, soft triangle.
     * The fifth section deliberately ends on the 5th (E), not the tonic (A), so
     * each loop feels like an almost-resolution that never truly closes.
     */
    private static byte[] menuTune() {
        double[][] sections = {
                {A4, F4, E4, F4, A4, AS4, A4, REST, F4, E4, D4, E4, F4, A4, REST, REST},
                {D5, A4, AS4, A4, F4, E4, F4, REST, A4, D5, E5, D5, A4, F4, REST, REST},
                {E4, F4, A4, AS4, A4, F4, E4, REST, D4, E4, F4, A4, F4, E4, REST, REST},
                {F5, E5, D5, A4, AS4, A4, F4, REST, E4, F4, A4, D5, A4, AS4, REST, REST},
                {A4, AS4, A4, F4, E4, D4, E4, REST, F4, A4, F4, E4, D4, E4, REST, REST},
        };
        return buildTune(sections, 280, 0.16);
    }

    /**
     * Livelier In-scale loop (still soft): five sections, ending on the 5th (E5)
     * for the same unresolved, perpetual feel.
     */
    private static byte[] gameTune() {
        double[][] sections = {
                {A4, D5, E5, D5, F5, E5, D5, REST, A4, AS4, D5, E5, D5, A4, REST, REST},
                {E5, F5, E5, D5, A4, AS4, A4, REST, D5, E5, F5, E5, D5, A4, REST, REST},
                {F5, E5, D5, AS4, A4, D5, E5, REST, F5, E5, D5, A4, AS4, A4, REST, REST},
                {A4, AS4, D5, F5, E5, D5, A4, REST, F5, E5, F5, E5, D5, AS4, REST, REST},
                {D5, E5, F5, E5, D5, A4, AS4, REST, A4, D5, E5, D5, A4, E5, REST, REST},
        };
        return buildTune(sections, 175, 0.26);
    }

    private static byte[] buildTune(double[][] sections, int noteMs, double vol) {
        int n = (int) (SR * noteMs / 1000.0);
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        for (double[] section : sections) {
            for (double f : section) {
                appendNote(out, f, f, n, vol, Wave.TRIANGLE);
            }
        }
        return out.toByteArray();
    }
}
