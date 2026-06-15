package local.pk154938.game.ui;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JPanel;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.GridBagLayout;
import java.awt.event.ActionListener;

/**
 * Main menu: three buttons stacked vertically and centered in the window —
 * "Nowa gra", "Leaderboards", "Wyjście".
 */
public class MainMenuPanel extends JPanel {

    private static final Dimension BUTTON_SIZE = new Dimension(220, 48);

    public MainMenuPanel(App app) {
        setLayout(new GridBagLayout()); // centers its single child both ways
        setBackground(Color.BLACK);

        JPanel column = new JPanel();
        column.setOpaque(false);
        column.setLayout(new BoxLayout(column, BoxLayout.Y_AXIS));

        column.add(menuButton("Nowa gra", e -> app.startNewGame()));
        column.add(Box.createVerticalStrut(16));
        column.add(menuButton("Leaderboards", e -> app.showLeaderboard()));
        column.add(Box.createVerticalStrut(16));
        column.add(menuButton("Wyjście", e -> app.exitGame()));

        add(column);
    }

    private static JButton menuButton(String label, ActionListener action) {
        JButton button = new JButton(label);
        button.setAlignmentX(CENTER_ALIGNMENT);
        button.setPreferredSize(BUTTON_SIZE);
        button.setMaximumSize(BUTTON_SIZE);
        button.setFocusable(false);
        button.addActionListener(action);
        return button;
    }
}
