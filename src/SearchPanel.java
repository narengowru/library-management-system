import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.util.List;

/**
 * Search tab — search books by title, author, or genre.
 * Results display in a table. Pressing Enter or clicking Search both work.
 * "Show All" button clears the query and displays every book.
 */
public class SearchPanel extends JPanel {

    private JTextField searchField;
    private DefaultTableModel tableModel;
    private JLabel resultLabel;

    public SearchPanel() {
        setLayout(new BorderLayout(10, 10));
        setBackground(MainFrame.COLOR_BG);
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        add(buildSearchBar(), BorderLayout.NORTH);
        add(buildResultTable(), BorderLayout.CENTER);

        // Show all books by default on load
        doSearch("");
    }

    // ----------------------------------------------------------------
    // Search bar
    // ----------------------------------------------------------------
    private JPanel buildSearchBar() {
        JPanel panel = new JPanel(new BorderLayout(10, 6));
        panel.setBackground(MainFrame.COLOR_WHITE);
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createTitledBorder("  Search Books"),
                BorderFactory.createEmptyBorder(8, 10, 10, 10)));

        searchField = new JTextField();
        searchField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        searchField.setPreferredSize(new Dimension(0, 36));
        searchField.setToolTipText("Type title, author, or genre and press Enter");

        // Press Enter to search
        searchField.addKeyListener(new KeyAdapter() {
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ENTER)
                    doSearch(searchField.getText());
            }
        });

        JButton searchBtn = makeBtn("Search", MainFrame.COLOR_PRIMARY);
        JButton showAllBtn = makeBtn("Show All", Color.GRAY);
        searchBtn.setPreferredSize(new Dimension(95, 36));
        showAllBtn.setPreferredSize(new Dimension(95, 36));

        searchBtn.addActionListener(e -> doSearch(searchField.getText()));
        showAllBtn.addActionListener(e -> {
            searchField.setText("");
            doSearch("");
        });

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));
        btnPanel.setBackground(MainFrame.COLOR_WHITE);
        btnPanel.add(searchBtn);
        btnPanel.add(showAllBtn);

        JPanel inputRow = new JPanel(new BorderLayout(5, 0));
        inputRow.setBackground(MainFrame.COLOR_WHITE);
        inputRow.add(searchField, BorderLayout.CENTER);
        inputRow.add(btnPanel, BorderLayout.EAST);

        resultLabel = new JLabel("All books are shown below");
        resultLabel.setFont(new Font("Segoe UI", Font.ITALIC, 12));
        resultLabel.setForeground(Color.GRAY);

        panel.add(inputRow, BorderLayout.CENTER);
        panel.add(resultLabel, BorderLayout.SOUTH);
        return panel;
    }

    // ----------------------------------------------------------------
    // Results table
    // ----------------------------------------------------------------
    private JScrollPane buildResultTable() {
        String[] cols = { "ID", "Title", "Author", "Genre", "Total Copies", "Available" };
        tableModel = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };

        JTable table = new JTable(tableModel);
        styleTable(table);

        JScrollPane sp = new JScrollPane(table);
        sp.setBorder(BorderFactory.createTitledBorder("  Results"));
        return sp;
    }

    // ----------------------------------------------------------------
    // Search logic
    // ----------------------------------------------------------------
    private void doSearch(String query) {
        List<Book> results = LibraryData.searchBooks(query);
        tableModel.setRowCount(0);
        for (Book b : results) {
            tableModel.addRow(new Object[] {
                    b.getId(), b.getTitle(), b.getAuthor(),
                    b.getGenre(), b.getTotalQuantity(), b.getAvailableQuantity()
            });
        }
        if (query.trim().isEmpty()) {
            resultLabel.setText("All books are shown below  (" + results.size() + " total)");
        } else {
            resultLabel.setText(results.size() + " result(s) found for:  \"" + query.trim() + "\"");
        }
    }

    // ----------------------------------------------------------------
    // Helpers
    // ----------------------------------------------------------------
    private JButton makeBtn(String text, Color color) {
        JButton btn = new JButton(text);
        btn.setBackground(color);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return btn;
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
