package local.pk154938.game.config;

import local.pk154938.game.ui.App;

import javax.swing.SwingUtilities;

/**
 * Application entry point. Builds the Swing UI on the Event Dispatch Thread.
 */
public final class Main {

    private Main() {}

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            App app = new App();
            app.setVisible(true);
            app.notifyIfDbUnavailable();
        });
    }
}
