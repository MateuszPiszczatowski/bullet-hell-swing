package local.pk154938.game.ui;

import local.pk154938.game.audio.Audio;
import local.pk154938.game.config.GameConstants;
import local.pk154938.game.persistence.DbConnection;
import local.pk154938.game.persistence.JdbcScoreRepository;
import local.pk154938.game.persistence.ScoreRepository;

import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import java.awt.CardLayout;
import java.awt.Dimension;
import java.sql.SQLException;

/**
 * The single top-level window. Hosts swappable panels (menu / game /
 * leaderboard / score entry) via a {@link CardLayout}. Also owns the optional
 * leaderboard database: if the connection fails at startup the game still runs,
 * but saving and the leaderboard are disabled (offline mode).
 */
public class App extends JFrame {

    public static final String CARD_MENU = "menu";
    public static final String CARD_GAME = "game";
    public static final String CARD_LEADERBOARD = "leaderboard";
    public static final String CARD_SCORE = "score";
    public static final String CARD_CONTROLS = "controls";

    private final CardLayout cards = new CardLayout();
    private final JPanel root = new JPanel(cards);
    private GamePanel gamePanel;
    private LeaderboardPanel leaderboardPanel;
    private ScoreEntryPanel scoreEntryPanel;
    private ControlsPanel controlsPanel;

    private DbConnection db;
    private ScoreRepository scoreRepository; // null when the DB is unavailable
    private boolean dbUnavailable;

    public App() {
        super(GameConstants.TITLE);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(GameConstants.VIRTUAL_WIDTH / 2,
                GameConstants.VIRTUAL_HEIGHT / 2));
        setPreferredSize(new Dimension(GameConstants.VIRTUAL_WIDTH,
                GameConstants.VIRTUAL_HEIGHT));

        connectDatabase();

        root.add(new MainMenuPanel(this), CARD_MENU);
        setContentPane(root);
        cards.show(root, CARD_MENU);

        pack();
        setLocationRelativeTo(null);

        Audio.playMenuMusic();
    }

    private void connectDatabase() {
        try {
            db = new DbConnection();
            db.initSchema();
            scoreRepository = new JdbcScoreRepository(db.getConnection());
        } catch (SQLException e) {
            scoreRepository = null;
            dbUnavailable = true;
        }
    }

    /** Shown once after the window is visible, if the leaderboard DB is down. */
    public void notifyIfDbUnavailable() {
        if (dbUnavailable) {
            JOptionPane.showMessageDialog(this,
                    "Baza danych jest niedostępna.\n"
                            + "Gra działa normalnie, ale wyniki nie będą zapisywane "
                            + "ani wyświetlane na liście najlepszych.",
                    "Uwaga", JOptionPane.WARNING_MESSAGE);
        }
    }

    public ScoreRepository getScoreRepository() {
        return scoreRepository;
    }

    public void showCard(String name) {
        cards.show(root, name);
    }

    void startNewGame() {
        if (gamePanel != null) {
            gamePanel.stop();
            root.remove(gamePanel);
        }
        gamePanel = new GamePanel(this);
        root.add(gamePanel, CARD_GAME);
        cards.show(root, CARD_GAME);
        gamePanel.start();
        Audio.playGameMusic();
    }

    public void returnToMenu() {
        if (gamePanel != null) gamePanel.stop();
        Audio.playMenuMusic();
        cards.show(root, CARD_MENU);
    }

    /**
     * Ends a run. With no score there is nothing to save (straight to menu);
     * with a score but no database, a notice (offline); otherwise the score-entry
     * screen.
     */
    public void finishRun(int finalScore) {
        if (gamePanel != null) gamePanel.stop();
        Audio.playMenuMusic();
        if (finalScore <= 0) {
            cards.show(root, CARD_MENU);
            return;
        }
        if (getScoreRepository() == null) {
            JOptionPane.showMessageDialog(this,
                    "Baza danych jest niedostępna — wynik (" + finalScore
                            + ") nie został zapisany.",
                    "Koniec gry", JOptionPane.INFORMATION_MESSAGE);
            cards.show(root, CARD_MENU);
            return;
        }
        if (scoreEntryPanel != null) root.remove(scoreEntryPanel);
        scoreEntryPanel = new ScoreEntryPanel(this, finalScore);
        root.add(scoreEntryPanel, CARD_SCORE);
        cards.show(root, CARD_SCORE);
    }

    /** Saves a score, then shows the leaderboard at that entry's page. */
    public void saveScore(String code, int finalScore) {
        try {
            long id = getScoreRepository().save(code, finalScore);
            int rank = getScoreRepository().globalRankOf(id);
            openLeaderboard().showForRank(rank, id);
        } catch (RuntimeException e) {
            JOptionPane.showMessageDialog(this,
                    "Nie udało się zapisać wyniku: " + e.getMessage(),
                    "Baza danych", JOptionPane.ERROR_MESSAGE);
            cards.show(root, CARD_MENU);
        }
    }

    void showLeaderboard() {
        if (getScoreRepository() == null) {
            JOptionPane.showMessageDialog(this,
                    "Baza danych jest niedostępna — lista najlepszych nie jest dostępna.",
                    "Leaderboards", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        openLeaderboard().showPage1();
    }

    void showControls() {
        if (controlsPanel == null) {
            controlsPanel = new ControlsPanel(this);
            root.add(controlsPanel, CARD_CONTROLS);
        }
        cards.show(root, CARD_CONTROLS);
    }

    private LeaderboardPanel openLeaderboard() {
        if (leaderboardPanel != null) root.remove(leaderboardPanel);
        leaderboardPanel = new LeaderboardPanel(this, getScoreRepository());
        root.add(leaderboardPanel, CARD_LEADERBOARD);
        cards.show(root, CARD_LEADERBOARD);
        return leaderboardPanel;
    }

    void exitGame() {
        Audio.stopMusic();
        if (db != null) db.close();
        dispose();
        System.exit(0);
    }
}
