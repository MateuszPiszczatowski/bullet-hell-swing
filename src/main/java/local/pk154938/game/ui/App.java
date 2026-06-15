package local.pk154938.game.ui;

import local.pk154938.game.config.GameConstants;

import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import java.awt.CardLayout;
import java.awt.Dimension;

/**
 * The single top-level window. Hosts swappable panels (menu / game /
 * leaderboard / score entry) via a {@link CardLayout}. Navigation methods are
 * called by the panels; concrete screens are added as the project grows.
 */
public class App extends JFrame {

    public static final String CARD_MENU = "menu";
    public static final String CARD_GAME = "game";

    private final CardLayout cards = new CardLayout();
    private final JPanel root = new JPanel(cards);
    private GamePanel gamePanel;

    public App() {
        super(GameConstants.TITLE);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(GameConstants.VIRTUAL_WIDTH / 2,
                GameConstants.VIRTUAL_HEIGHT / 2));
        setPreferredSize(new Dimension(GameConstants.VIRTUAL_WIDTH,
                GameConstants.VIRTUAL_HEIGHT));

        root.add(new MainMenuPanel(this), CARD_MENU);
        setContentPane(root);
        cards.show(root, CARD_MENU);

        pack();
        setLocationRelativeTo(null);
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
        // TODO: swap in the leaderboard panel.
        JOptionPane.showMessageDialog(this, "Leaderboards — w przygotowaniu.");
    }

    void exitGame() {
        dispose();
        System.exit(0);
    }
}
