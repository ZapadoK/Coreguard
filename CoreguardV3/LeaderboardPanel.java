import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;

/** RANKS tab: the saved top-10 scores in a JTable. */
public class LeaderboardPanel extends JPanel {
    private final DefaultTableModel model = new DefaultTableModel(
            new String[]{"RANK", "NAME", "SCORE", "WAVE"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) { return false; }
    };
    private final Navigator nav;

    public LeaderboardPanel(Navigator nav) {
        super(new BorderLayout(0, 10));
        this.nav = nav;
        setBackground(Theme.BG);
        setBorder(BorderFactory.createEmptyBorder(14, 16, 12, 16));
        setPreferredSize(new Dimension(480, 612));

        JLabel title = new JLabel("RANKS", SwingConstants.CENTER);
        title.setFont(Theme.TITLE);
        title.setForeground(Theme.TEXT);
        add(title, BorderLayout.NORTH);

        JTable table = new JTable(model);
        table.setRowHeight(34);
        table.setShowGrid(false);
        table.setIntercellSpacing(new Dimension(0, 0));
        table.setBackground(Theme.SURFACE);
        table.setSelectionBackground(Theme.SURFACE2);
        table.setFocusable(false);
        table.setDefaultRenderer(Object.class, new Cell(false));
        table.getTableHeader().setDefaultRenderer(new Cell(true));
        table.getTableHeader().setReorderingAllowed(false);

        table.setFillsViewportHeight(true);
        JScrollPane scroll = new JScrollPane(table);
        scroll.setColumnHeaderView(table.getTableHeader());
        Theme.styleScroll(scroll);
        scroll.setBorder(BorderFactory.createLineBorder(Theme.BORDER));
        scroll.getViewport().setBackground(Theme.SURFACE);
        add(scroll, BorderLayout.CENTER);
    }

    public void refresh() {
        model.setRowCount(0);
        List<ScoreEntry> list = nav.getScores().load();
        int rank = 1;
        for (ScoreEntry e : list) {
            model.addRow(new Object[]{rank++, e.getName(), e.getScore(), e.getWave()});
        }
        if (list.isEmpty()) {
            model.addRow(new Object[]{"-", "No scores yet", "-", "-"});
        }
    }

    /** Dark, centered cells; the top rank is highlighted. */
    private static class Cell extends DefaultTableCellRenderer {
        private final boolean header;

        Cell(boolean header) {
            this.header = header;
            setHorizontalAlignment(SwingConstants.CENTER);
        }

        @Override
        public Component getTableCellRendererComponent(JTable t, Object v, boolean sel, boolean focus, int row, int col) {
            super.getTableCellRendererComponent(t, v, false, false, row, col);
            if (header) {
                setFont(Theme.MONO);
                setBackground(Theme.SURFACE2);
                setForeground(Theme.MUTED);
            } else {
                setFont(Theme.BOLD);
                setBackground(row % 2 == 0 ? Theme.SURFACE : new Color(26, 26, 33));
                setForeground(row == 0 && col != 0 ? Theme.AMBER : Theme.TEXT);
            }
            return this;
        }
    }
}
