package virtuallab;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.File;
import java.util.List;
import java.util.Map;

/**
 * Admin UI: View students & history ONLY.
 * Upload Module / Uploaded Modules / Refresh History moved to MODULE TAB.
 */
public class AdminPanel extends JPanel {

    private final DefaultTableModel historyModel;

    public AdminPanel() {
        setLayout(new BorderLayout(8,8));
        setBorder(BorderFactory.createEmptyBorder(10,10,10,10));

        // *** ADMIN TAB SHOULD NOT HAVE UPLOAD OR MODULE LIST ***
        JLabel title = new JLabel("Admin Dashboard", SwingConstants.CENTER);
        title.setFont(new Font("Segoe UI", Font.BOLD, 20));
        add(title, BorderLayout.NORTH);

        // Right: history table
        String[] cols = {"Student", "Experiment", "Score", "Timestamp"};
        historyModel = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int row, int column) { return false; }
        };

        JTable table = new JTable(historyModel);
        table.setAutoCreateRowSorter(true);
        add(new JScrollPane(table), BorderLayout.CENTER);

        refreshHistory();
    }

    /**
     * Refreshes the table from DataStore records.
     */
    public void refreshHistory() {
        historyModel.setRowCount(0);
        var ds = DataStore.getInstance();

        for (Map.Entry<String, StudentRecord> e : ds.records.entrySet()) {
            String student = e.getKey();
            List<ScoreEntry> hist = e.getValue().history;

            for (ScoreEntry se : hist) {
                historyModel.addRow(new Object[]{
                        student,
                        se.experiment,
                        se.score,
                        se.formattedTimestamp()
                });
            }
        }
    }
}