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
    private static Clip lifeUp;
    private static Clip bombReady;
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
            lifeUp = clip(sweep(520, 1040, 150, 0.30, Wave.SQUARE));        // smooth rising glide
            bombReady = clip(twoTone(392, 70, 587, 130, 0.30, Wave.SQUARE)); // two rising beeps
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
    public static void lifeUp() { play(lifeUp); }
    public static void bombReady() { play(bombReady); }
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

    /** Two notes back-to-back (e.g. a rising "charge ready" motif). */
    private static byte[] twoTone(double f1, int ms1, double f2, int ms2, double vol, Wave wave) {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        appendNote(out, f1, f1, (int) (SR * ms1 / 1000.0), vol, wave);
        appendNote(out, f2, f2, (int) (SR * ms2 / 1000.0), vol, wave);
        return out.toByteArray();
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

    // Plain Western chiptune scale (C major / A minor).
    private static final double C4 = 261.63, D4 = 293.66, E4 = 329.63, G4 = 392.00,
            A4 = 440.00, B4 = 493.88, C5 = 523.25, D5 = 587.33, E5 = 659.25, REST = 0;

    /**
     * Calm space-shooter loop in C major: five sections, soft triangle. <em>Every</em>
     * section deliberately ends off the tonic (C) — on the 2nd/5th/6th — so no
     * segment ever resolves; the whole loop feels perpetually "open".
     */
    private static byte[] menuTune() {
        double[][] sections = {
                {E4, G4, A4, G4, E4, D4, C4, REST, D4, E4, G4, E4, G4, D4, REST, REST},
                {G4, A4, C5, A4, G4, E4, D4, REST, E4, G4, A4, C5, A4, G4, REST, REST},
                {C5, B4, A4, G4, E4, G4, A4, REST, G4, E4, D4, E4, G4, REST, REST, REST},
                {A4, C5, D5, C5, A4, G4, E4, REST, G4, A4, C5, D5, C5, A4, REST, REST},
                {E4, G4, C5, B4, A4, G4, E4, REST, D4, E4, G4, A4, G4, REST, REST, REST},
        };
        return buildTune(sections, 280, 0.16);
    }

    /**
     * Livelier loop in A minor: five sections. <em>Every</em> section ends off the
     * tonic (A) — on the 2nd/3rd/5th — for the same unresolved, perpetual feel.
     */
    private static byte[] gameTune() {
        double[][] sections = {
                {A4, C5, B4, A4, G4, A4, E4, REST, A4, C5, D5, C5, B4, E4, REST, REST},
                {E4, G4, A4, C5, B4, A4, G4, REST, A4, B4, C5, D5, C5, B4, REST, REST},
                {D5, C5, B4, A4, G4, A4, B4, REST, A4, G4, E4, G4, B4, REST, REST, REST},
                {C5, D5, E5, D5, C5, B4, A4, REST, B4, C5, D5, E5, D5, C5, REST, REST},
                {A4, C5, E5, D5, C5, B4, A4, REST, G4, A4, B4, D5, E5, REST, REST, REST},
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
