import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

/**
 * Issue / Return tab — split into two halves:
 *   LEFT  : Issue a book (pick book + user from dropdowns, click Issue)
 *   RIGHT : Return a book (see active issues in a table, select one, click Return)
 *
 * Fine calculation is automatic:  Rs. 5 per day beyond the 14-day due date.
 */
public class TransactionPanel extends JPanel {

    // --- Issue side ---
    private JComboBox<String> bookCombo;
    private JComboBox<String> userCombo;

    // --- Return side ---
    private DefaultTableModel activeTableModel;
    private JTable            activeTable;
    private JLabel            fineResultLabel;
    private int               selectedTxnId = -1;

    public TransactionPanel() {
        setLayout(new GridLayout(1, 2, 15, 0));   // two equal columns
        setBackground(MainFrame.COLOR_BG);
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        add(buildIssuePanel());
        add(buildReturnPanel());
    }

    // ================================================================
    //  LEFT PANEL — Issue a Book
    // ================================================================
    private JPanel buildIssuePanel() {
        JPanel panel = new JPanel(new BorderLayout(0, 10));
        panel.setBackground(MainFrame.COLOR_WHITE);
        panel.setBorder(BorderFactory.createTitledBorder("  Issue a Book"));

        // --- Form ---
        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(MainFrame.COLOR_WHITE);
        form.setBorder(BorderFactory.createEmptyBorder(15, 15, 10, 15));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets   = new Insets(8, 8, 8, 8);
        gbc.fill     = GridBagConstraints.HORIZONTAL;
        gbc.weightx  = 1;
        gbc.gridwidth = 1;

        bookCombo = new JComboBox<>();
        userCombo = new JComboBox<>();
        bookCombo.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        userCombo.setFont(new Font("Segoe UI", Font.PLAIN, 13));

        loadBooksIntoCombo();
        loadUsersIntoCombo();

        JButton refreshBtn = new JButton("Refresh Lists");
        refreshBtn.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        refreshBtn.addActionListener(e -> { loadBooksIntoCombo(); loadUsersIntoCombo(); });

        gbc.gridx = 0; gbc.gridy = 0; form.add(new JLabel("Select Book:"),  gbc);
        gbc.gridy = 1;                 form.add(bookCombo,                   gbc);
        gbc.gridy = 2;                 form.add(new JLabel("Select User:"),  gbc);
        gbc.gridy = 3;                 form.add(userCombo,                   gbc);
        gbc.gridy = 4;                 form.add(refreshBtn,                  gbc);

        // Loan info label
        JLabel infoLabel = new JLabel(
            "<html><center>Loan period: <b>14 days</b><br>"
            + "Fine for late return: <b>Rs. 5 / day</b></center></html>",
            SwingConstants.CENTER);
        infoLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        infoLabel.setForeground(new Color(100, 120, 150));
        infoLabel.setBorder(BorderFactory.createEmptyBorder(10, 0, 0, 0));
        gbc.gridy = 5; form.add(infoLabel, gbc);

        // --- Issue Button ---
        JButton issueBtn = makeBtn("Issue Book", MainFrame.COLOR_SUCCESS);
        issueBtn.setPreferredSize(new Dimension(200, 42));
        issueBtn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        issueBtn.addActionListener(e -> issueBook());

        JPanel btnWrapper = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 10));
        btnWrapper.setBackground(MainFrame.COLOR_WHITE);
        btnWrapper.add(issueBtn);

        panel.add(form,       BorderLayout.CENTER);
        panel.add(btnWrapper, BorderLayout.SOUTH);
        return panel;
    }

    private void loadBooksIntoCombo() {
        bookCombo.removeAllItems();
        for (Book b : LibraryData.getAllBooks()) {
            bookCombo.addItem("[" + b.getId() + "] " + b.getTitle()
                    + "  (Available: " + b.getAvailableQuantity() + ")");
        }
    }

    private void loadUsersIntoCombo() {
        userCombo.removeAllItems();
        for (User u : LibraryData.getAllUsers()) {
            userCombo.addItem("[" + u.getId() + "] " + u.getName());
        }
    }

    private void issueBook() {
        int bookIdx = bookCombo.getSelectedIndex();
        int userIdx = userCombo.getSelectedIndex();

        if (bookIdx < 0 || userIdx < 0) {
            showError("Please select a book and a user."); return;
        }

        Book selectedBook = LibraryData.getAllBooks().get(bookIdx);
        User selectedUser = LibraryData.getAllUsers().get(userIdx);

        String result = LibraryData.issueBook(selectedBook.getId(), selectedUser.getId());

        if ("SUCCESS".equals(result)) {
            loadBooksIntoCombo();   // refresh available count in dropdown
            // Get the due date of the just-created transaction
            List<Transaction> active = LibraryData.getActiveTransactions();
            String dueDate = active.isEmpty() ? "N/A"
                    : active.get(active.size() - 1).getDueDate().toString();
            JOptionPane.showMessageDialog(this,
                    "Book issued successfully!\n\nDue Date: " + dueDate,
                    "Book Issued", JOptionPane.INFORMATION_MESSAGE);
        } else {
            showError(result.replace("ERROR: ", ""));
        }
    }

    // ================================================================
    //  RIGHT PANEL — Return a Book
    // ================================================================
    private JPanel buildReturnPanel() {
        JPanel panel = new JPanel(new BorderLayout(0, 10));
        panel.setBackground(MainFrame.COLOR_WHITE);
        panel.setBorder(BorderFactory.createTitledBorder("  Return a Book"));

        // Active transactions table
        String[] cols = {"Txn #", "Book Title", "User Name", "Issue Date", "Due Date"};
        activeTableModel = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };

        activeTable = new JTable(activeTableModel);
        styleTable(activeTable);

        // Select a row → store its transaction ID
        activeTable.getSelectionModel().addListSelectionListener(e -> {
            int row = activeTable.getSelectedRow();
            if (row >= 0) {
                selectedTxnId = (int) activeTableModel.getValueAt(row, 0);
            }
        });

        JScrollPane sp = new JScrollPane(activeTable);
        sp.setBorder(BorderFactory.createTitledBorder("Currently Issued  (select row to return)"));

        // Fine display label
        fineResultLabel = new JLabel(" ", SwingConstants.CENTER);
        fineResultLabel.setFont(new Font("Segoe UI", Font.BOLD, 15));
        fineResultLabel.setBorder(BorderFactory.createEmptyBorder(4, 0, 4, 0));

        // Buttons
        JButton refreshBtn = makeBtn("Refresh",      MainFrame.COLOR_SECONDARY);
        JButton returnBtn  = makeBtn("Return Book",  MainFrame.COLOR_WARNING);
        returnBtn.setPreferredSize(new Dimension(130, 36));
        returnBtn.setFont(new Font("Segoe UI", Font.BOLD, 13));

        refreshBtn.addActionListener(e -> refreshActiveTable());
        returnBtn.addActionListener(e  -> returnBook());

        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 5));
        btnRow.setBackground(MainFrame.COLOR_WHITE);
        btnRow.add(refreshBtn);
        btnRow.add(returnBtn);

        JPanel bottomPanel = new JPanel(new BorderLayout(0, 4));
        bottomPanel.setBackground(MainFrame.COLOR_WHITE);
        bottomPanel.add(fineResultLabel, BorderLayout.NORTH);
        bottomPanel.add(btnRow,          BorderLayout.CENTER);

        panel.add(sp,          BorderLayout.CENTER);
        panel.add(bottomPanel, BorderLayout.SOUTH);

        refreshActiveTable();
        return panel;
    }

    private void returnBook() {
        if (selectedTxnId == -1) {
            showError("Select a transaction row from the table first."); return;
        }

        double fine = LibraryData.returnBook(selectedTxnId);

        if (fine == -1) {
            showError("Transaction not found or already returned!"); return;
        }

        selectedTxnId = -1;
        refreshActiveTable();

        if (fine > 0) {
            fineResultLabel.setText(String.format("Late return  —  Fine charged: Rs. %.2f", fine));
            fineResultLabel.setForeground(MainFrame.COLOR_DANGER);
            JOptionPane.showMessageDialog(this,
                    String.format("Book returned with a late fine of Rs. %.2f", fine),
                    "Returned — Fine Applied", JOptionPane.WARNING_MESSAGE);
        } else {
            fineResultLabel.setText("Returned on time — No fine!");
            fineResultLabel.setForeground(MainFrame.COLOR_SUCCESS);
            JOptionPane.showMessageDialog(this,
                    "Book returned on time. No fine charged.",
                    "Returned", JOptionPane.INFORMATION_MESSAGE);
        }
    }

    private void refreshActiveTable() {
        activeTableModel.setRowCount(0);
        for (Transaction t : LibraryData.getActiveTransactions()) {
            activeTableModel.addRow(new Object[]{
                t.getId(), t.getBookTitle(), t.getUserName(),
                t.getIssueDate(), t.getDueDate()
            });
        }
        selectedTxnId = -1;
        activeTable.clearSelection();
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
        btn.setPreferredSize(new Dimension(120, 32));
        return btn;
    }

    private void showError(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Error", JOptionPane.ERROR_MESSAGE);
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
