package local.pk154938.game.ui;

import local.pk154938.game.audio.Audio;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.text.AbstractDocument;
import javax.swing.text.AttributeSet;
import javax.swing.text.BadLocationException;
import javax.swing.text.DocumentFilter;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagLayout;

/**
 * End-of-run screen shown when the player scored. Lets them enter an
 * 8-character identification code (alphanumeric, auto-uppercased — not required
 * to be unique) and either save the score or leave without saving.
 */
public class ScoreEntryPanel extends JPanel {

    private static final int CODE_LENGTH = 8;

    public ScoreEntryPanel(App app, int finalScore) {
        setLayout(new GridBagLayout());
        setBackground(Color.BLACK);

        JPanel column = new JPanel();
        column.setOpaque(false);
        column.setLayout(new BoxLayout(column, BoxLayout.Y_AXIS));

        column.add(label("KONIEC GRY", 34, Color.WHITE));
        column.add(Box.createVerticalStrut(10));
        column.add(label("Twój wynik: " + finalScore, 22, Color.WHITE));
        column.add(Box.createVerticalStrut(24));
        column.add(label("Podaj 8-znakowy kod:", 16, Color.LIGHT_GRAY));
        column.add(Box.createVerticalStrut(8));

        JTextField codeField = new JTextField(CODE_LENGTH);
        codeField.setMaximumSize(new Dimension(200, 36));
        codeField.setAlignmentX(CENTER_ALIGNMENT);
        codeField.setHorizontalAlignment(JTextField.CENTER);
        codeField.setFont(new Font(Font.MONOSPACED, Font.BOLD, 22));
        ((AbstractDocument) codeField.getDocument()).setDocumentFilter(new CodeFilter());
        column.add(codeField);
        column.add(Box.createVerticalStrut(20));

        JButton save = button("Zapisz");
        save.addActionListener(e -> {
            String code = codeField.getText().trim().toUpperCase();
            if (code.length() != CODE_LENGTH) {
                JOptionPane.showMessageDialog(this,
                        "Kod musi mieć dokładnie " + CODE_LENGTH + " znaków (litery/cyfry).");
                return;
            }
            app.saveScore(code, finalScore);
        });

        JButton skip = button("Wyjdź bez zapisu");
        skip.addActionListener(e -> app.returnToMenu());

        column.add(save);
        column.add(Box.createVerticalStrut(12));
        column.add(skip);

        add(column);
    }

    private static JLabel label(String text, int size, Color color) {
        JLabel l = new JLabel(text);
        l.setAlignmentX(CENTER_ALIGNMENT);
        l.setForeground(color);
        l.setFont(new Font(Font.SANS_SERIF, Font.BOLD, size));
        return l;
    }

    private static JButton button(String text) {
        JButton b = new JButton(text);
        b.setAlignmentX(CENTER_ALIGNMENT);
        b.setMaximumSize(new Dimension(220, 44));
        b.setPreferredSize(new Dimension(220, 44));
        b.setFocusable(false);
        Audio.attachHover(b);
        return b;
    }

    /** Restricts the code field to at most 8 uppercased alphanumeric characters. */
    private static class CodeFilter extends DocumentFilter {
        @Override
        public void insertString(FilterBypass fb, int off, String s, AttributeSet a)
                throws BadLocationException {
            replace(fb, off, 0, s, a);
        }

        @Override
        public void replace(FilterBypass fb, int off, int len, String s, AttributeSet a)
                throws BadLocationException {
            if (s == null) return;
            String cleaned = s.toUpperCase().replaceAll("[^A-Z0-9]", "");
            int room = CODE_LENGTH - (fb.getDocument().getLength() - len);
            if (room <= 0) return;
            if (cleaned.length() > room) cleaned = cleaned.substring(0, room);
            super.replace(fb, off, len, cleaned, a);
        }
    }
}
