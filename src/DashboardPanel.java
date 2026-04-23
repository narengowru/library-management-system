import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

/**
 * Dashboard tab — shows summary stats (cards) and a full transaction log.
 * Call refresh() to reload data (automatically done when tab is selected).
 */
public class DashboardPanel extends JPanel {

    private JLabel            totalBooksValue;
    private JLabel            totalUsersValue;
    private JLabel            issuedBooksValue;
    private DefaultTableModel tableModel;

    public DashboardPanel() {
        setLayout(new BorderLayout(0, 15));
        setBackground(MainFrame.COLOR_BG);
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        add(buildStatsRow(),       BorderLayout.NORTH);
        add(buildTransactionLog(), BorderLayout.CENTER);

        refresh();
    }

    // ----------------------------------------------------------------
    // Build the three summary stat cards at the top
    // ----------------------------------------------------------------
    private JPanel buildStatsRow() {
        JPanel row = new JPanel(new GridLayout(1, 3, 15, 0));
        row.setBackground(MainFrame.COLOR_BG);
        row.setPreferredSize(new Dimension(0, 130));

        totalBooksValue  = new JLabel("0", SwingConstants.CENTER);
        totalUsersValue  = new JLabel("0", SwingConstants.CENTER);
        issuedBooksValue = new JLabel("0", SwingConstants.CENTER);

        row.add(createCard("Total Books",      totalBooksValue,  new Color(41, 128, 185)));
        row.add(createCard("Registered Users", totalUsersValue,  new Color(39, 174,  96)));
        row.add(createCard("Books Issued",     issuedBooksValue, new Color(211, 84,   0)));
        return row;
    }

    private JPanel createCard(String title, JLabel valueLabel, Color bg) {
        JPanel card = new JPanel(new BorderLayout(5, 5));
        card.setBackground(bg);
        card.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JLabel titleLbl = new JLabel(title, SwingConstants.CENTER);
        titleLbl.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        titleLbl.setForeground(new Color(220, 235, 250));

        valueLabel.setFont(new Font("Segoe UI", Font.BOLD, 48));
        valueLabel.setForeground(Color.WHITE);

        card.add(titleLbl,   BorderLayout.NORTH);
        card.add(valueLabel, BorderLayout.CENTER);
        return card;
    }

    // ----------------------------------------------------------------
    // Transaction log table
    // ----------------------------------------------------------------
    private JScrollPane buildTransactionLog() {
        String[] cols = {"Txn #", "Book Title", "User Name", "Issue Date", "Due Date", "Status"};
        tableModel = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };

        JTable table = new JTable(tableModel);
        styleTable(table);

        JScrollPane sp = new JScrollPane(table);
        sp.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(new Color(200, 210, 220)),
            "  Transaction History"));
        return sp;
    }

    // ----------------------------------------------------------------
    // Reload all data (called when tab is switched back to dashboard)
    // ----------------------------------------------------------------
    public void refresh() {
        totalBooksValue.setText(String.valueOf(LibraryData.getTotalBooks()));
        totalUsersValue.setText(String.valueOf(LibraryData.getTotalUsers()));
        issuedBooksValue.setText(String.valueOf(LibraryData.getIssuedBookCount()));

        tableModel.setRowCount(0);
        for (Transaction t : LibraryData.getAllTransactions()) {
            tableModel.addRow(new Object[]{
                t.getId(),
                t.getBookTitle(),
                t.getUserName(),
                t.getIssueDate(),
                t.getDueDate(),
                t.getStatus()
            });
        }
    }

    private void styleTable(JTable t) {
        t.setRowHeight(26);
        t.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        t.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 13));
        t.getTableHeader().setBackground(MainFrame.COLOR_PRIMARY);
        t.getTableHeader().setForeground(Color.BLACK);
        t.setSelectionBackground(MainFrame.COLOR_ACCENT);
        t.setGridColor(new Color(220, 225, 230));
    }
}
