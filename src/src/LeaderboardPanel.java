import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableModel;

/** Shows the saved top-10 scores in a JTable. */
public class LeaderboardPanel extends JPanel {
    private final DefaultTableModel model = new DefaultTableModel(
            new String[]{"Rank", "Name", "Score", "Wave"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) { return false; }
    };
    private final ScoreManager scores;

    public LeaderboardPanel(MainFrame frame, ScoreManager scores) {
        super(new BorderLayout(0, 12));
        this.scores = scores;
        setBackground(Theme.BG);
        setBorder(BorderFactory.createEmptyBorder(30, 80, 30, 80));
        setPreferredSize(new Dimension(960, 700));

        JLabel title = new JLabel("LEADERBOARD", SwingConstants.CENTER);
        title.setFont(Theme.TITLE.deriveFont(36f));
        title.setForeground(Theme.ACCENT);
        add(title, BorderLayout.NORTH);

        JTable table = new JTable(model);
        table.setRowHeight(30);
        table.setFont(Theme.BODY);
        table.setBackground(Theme.PANEL);
        table.setForeground(Theme.TEXT);
        table.setGridColor(new Color(40, 55, 95));
        table.getTableHeader().setFont(Theme.BOLD);
        JScrollPane scroll = new JScrollPane(table);
        scroll.getViewport().setBackground(Theme.PANEL);
        add(scroll, BorderLayout.CENTER);

        JButton back = new JButton("BACK");
        Theme.styleButton(back);
        back.setPreferredSize(new Dimension(160, 38));
        back.addActionListener(e -> frame.showMenu());
        JPanel south = new JPanel(new FlowLayout());
        south.setOpaque(false);
        south.add(back);
        add(south, BorderLayout.SOUTH);
    }

    public void refresh() {
        model.setRowCount(0);
        List<ScoreEntry> list = scores.load();
        int rank = 1;
        for (ScoreEntry e : list) {
            model.addRow(new Object[]{rank++, e.getName(), e.getScore(), e.getWave()});
        }
        if (list.isEmpty()) {
            model.addRow(new Object[]{"-", "No scores yet. Go defend the core!", "-", "-"});
        }
    }
}
