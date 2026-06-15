package local.pk154938.game.ui;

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

    private final CardLayout cards = new CardLayout();
    private final JPanel root = new JPanel(cards);
    private GamePanel gamePanel;
    private LeaderboardPanel leaderboardPanel;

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
    }

    public void returnToMenu() {
        if (gamePanel != null) gamePanel.stop();
        cards.show(root, CARD_MENU);
    }

    void showLeaderboard() {
        if (scoreRepository == null) {
            JOptionPane.showMessageDialog(this,
                    "Baza danych jest niedostępna — lista najlepszych nie jest dostępna.",
                    "Leaderboards", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        openLeaderboard().showPage1();
    }

    private LeaderboardPanel openLeaderboard() {
        if (leaderboardPanel != null) root.remove(leaderboardPanel);
        leaderboardPanel = new LeaderboardPanel(this, scoreRepository);
        root.add(leaderboardPanel, CARD_LEADERBOARD);
        cards.show(root, CARD_LEADERBOARD);
        return leaderboardPanel;
    }

    void exitGame() {
        if (db != null) db.close();
        dispose();
        System.exit(0);
    }
}
