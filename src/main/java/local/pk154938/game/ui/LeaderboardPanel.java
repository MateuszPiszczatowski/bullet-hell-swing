package local.pk154938.game.ui;

import local.pk154938.game.audio.Audio;
import local.pk154938.game.model.ScoreEntry;
import local.pk154938.game.persistence.ScoreRepository;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.Font;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * Leaderboard view: a paginated, optionally code-filtered table of scores.
 * 10 rows per page, ranks are the global position (computed by the repository),
 * and an optional row can be highlighted (used to spotlight a just-saved score).
 */
public class LeaderboardPanel extends JPanel {

    private static final int PAGE_SIZE = 10;
    private static final DateTimeFormatter TS = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
    private static final Color HIGHLIGHT = new Color(255, 245, 150);

    private final App app;
    private final ScoreRepository repository;

    private final DefaultTableModel model;
    private final JTable table;
    private final JLabel pageLabel = new JLabel("", SwingConstants.CENTER);
    private final JTextField pageField = new JTextField(4);
    private final JTextField filterField = new JTextField(8);

    private final List<ScoreEntry> current = new ArrayList<>();
    private String filter = "";
    private int page = 0;       // 0-based
    private int maxPage = 0;
    private long highlightId = -1;

    public LeaderboardPanel(App app, ScoreRepository repository) {
        this.app = app;
        this.repository = repository;
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        add(buildHeader(), BorderLayout.NORTH);

        model = new DefaultTableModel(new Object[]{"Miejsce", "Kod", "Wynik", "Data"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        table = new JTable(model);
        table.setRowHeight(24);
        table.setDefaultRenderer(Object.class, new RowRenderer());
        add(new JScrollPane(table), BorderLayout.CENTER);

        add(buildControls(), BorderLayout.SOUTH);
    }

    private JComponent buildHeader() {
        JPanel header = new JPanel(new BorderLayout());

        JPanel topBar = new JPanel(new BorderLayout());
        JButton back = new JButton("← Powrót do menu");
        back.addActionListener(e -> app.showCard(App.CARD_MENU));
        Audio.attachHover(back);
        topBar.add(back, BorderLayout.WEST);
        JLabel title = new JLabel("LEADERBOARDS", SwingConstants.CENTER);
        title.setFont(title.getFont().deriveFont(Font.BOLD, 22f));
        topBar.add(title, BorderLayout.CENTER);
        header.add(topBar, BorderLayout.NORTH);

        JPanel filterRow = new JPanel(new FlowLayout(FlowLayout.CENTER));
        filterRow.add(new JLabel("Filtr kodu:"));
        filterRow.add(filterField);
        JButton apply = new JButton("Filtruj");
        apply.addActionListener(e -> applyFilter());
        JButton clear = new JButton("Wyczyść");
        clear.addActionListener(e -> {
            filterField.setText("");
            applyFilter();
        });
        filterField.addActionListener(e -> applyFilter());
        filterRow.add(apply);
        filterRow.add(clear);
        header.add(filterRow, BorderLayout.SOUTH);
        return header;
    }

    private JComponent buildControls() {
        JPanel controls = new JPanel(new FlowLayout(FlowLayout.CENTER));

        JButton first = new JButton("|< Pierwsza");
        first.addActionListener(e -> goTo(0));
        JButton prev = new JButton("< Poprzednia");
        prev.addActionListener(e -> goTo(page - 1));
        JButton next = new JButton("Następna >");
        next.addActionListener(e -> goTo(page + 1));
        JButton last = new JButton("Ostatnia >|");
        last.addActionListener(e -> goTo(maxPage));

        JButton go = new JButton("Idź");
        go.addActionListener(e -> goToTypedPage());
        pageField.addActionListener(e -> goToTypedPage());

        controls.add(first);
        controls.add(prev);
        controls.add(pageLabel);
        controls.add(next);
        controls.add(last);
        controls.add(new JLabel("Strona:"));
        controls.add(pageField);
        controls.add(go);
        return controls;
    }

    /** Opens the leaderboard at page 1 with no filter or highlight (menu entry). */
    public void showPage1() {
        filter = "";
        filterField.setText("");
        highlightId = -1;
        page = 0;
        reload();
    }

    /** Opens at the page holding {@code rank}, highlighting entry {@code id}. */
    public void showForRank(int rank, long id) {
        filter = "";
        filterField.setText("");
        highlightId = id;
        page = Math.max(0, (rank - 1) / PAGE_SIZE);
        reload();
    }

    private void applyFilter() {
        filter = filterField.getText().trim();
        highlightId = -1;
        page = 0;
        reload();
    }

    private void goTo(int target) {
        page = Math.max(0, Math.min(maxPage, target));
        reload();
    }

    private void goToTypedPage() {
        try {
            int p = Integer.parseInt(pageField.getText().trim()) - 1; // shown 1-based
            goTo(p);
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Podaj numer strony.");
        }
    }

    private void reload() {
        try {
            int total = repository.count(filter);
            maxPage = total == 0 ? 0 : (total - 1) / PAGE_SIZE;
            if (page > maxPage) page = maxPage;

            current.clear();
            current.addAll(repository.page(filter, page * PAGE_SIZE, PAGE_SIZE));

            model.setRowCount(0);
            for (ScoreEntry e : current) {
                model.addRow(new Object[]{
                        e.getRank(), e.getCode(), e.getScore(), TS.format(e.getAchievedAt())});
            }
            pageLabel.setText(" " + (page + 1) + " / " + (maxPage + 1)
                    + "  (" + total + " wyników) ");
        } catch (RuntimeException ex) {
            JOptionPane.showMessageDialog(this,
                    "Błąd odczytu listy wyników: " + ex.getMessage(),
                    "Baza danych", JOptionPane.ERROR_MESSAGE);
        }
    }

    /** Highlights the row whose entry id matches {@link #highlightId}. */
    private class RowRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable t, Object value, boolean selected,
                                                       boolean focused, int row, int column) {
            Component c = super.getTableCellRendererComponent(t, value, selected, focused, row, column);
            boolean highlight = row < current.size() && current.get(row).getId() == highlightId;
            if (highlight && !selected) {
                c.setBackground(HIGHLIGHT);
            } else if (!selected) {
                c.setBackground(Color.WHITE);
            }
            return c;
        }
    }
}
