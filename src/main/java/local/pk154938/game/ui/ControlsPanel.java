package local.pk154938.game.ui;

import local.pk154938.game.audio.Audio;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import java.awt.BorderLayout;
import java.awt.Font;

/**
 * Static help screen describing the controls and the basic rules. Reached from
 * the main menu's "Sterowanie" button; a back button returns to the menu.
 */
public class ControlsPanel extends JPanel {

    private static final String HTML =
            "<html><div style='text-align:center; font-size:13px;'>"
            + "<h2>STEROWANIE</h2>"
            + "<p><b>Ruch:</b> W / S / A / D &nbsp; (góra / dół / lewo / prawo,"
            + " kombinacje = skosy)</p>"
            + "<p><b>Strzał:</b> Spacja &nbsp; (przytrzymaj = ogień ciągły)</p>"
            + "<p><b>Zdolność specjalna:</b> Enter &nbsp; (niszczy wszystkich wrogów"
            + " i pociski, dając 10% należnych za nich punktów; ładuje się co 10 000 pkt, max 1 użycie)</p>"
            + "<p><b>Pauza:</b> Esc &nbsp; (Wznów / Wyjdź)</p>"
            + "<br>"
            + "<h2>ZASADY</h2>"
            + "<p>Przetrwaj jak najdłużej i niszcz nadlatujących wrogów.</p>"
            + "<p><b>Punkty:</b> kwadrat = 50, gwiazda = 150;"
            + " za przeżyte sekundy doliczany jest bonus (gdy masz punkty).</p>"
            + "<p><b>Życie:</b> start 3 HP, +1 co 1000 pkt (maks. 10).</p>"
            + "</div></html>";

    public ControlsPanel(App app) {
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel topBar = new JPanel(new BorderLayout());
        JButton back = new JButton("← Powrót do menu");
        back.addActionListener(e -> app.showCard(App.CARD_MENU));
        Audio.attachHover(back);
        topBar.add(back, BorderLayout.WEST);
        add(topBar, BorderLayout.NORTH);

        JLabel body = new JLabel(HTML, SwingConstants.CENTER);
        body.setFont(body.getFont().deriveFont(Font.PLAIN, 14f));
        add(body, BorderLayout.CENTER);
    }
}
