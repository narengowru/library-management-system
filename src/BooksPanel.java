import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

/**
 * Books tab — Add, Update, and Remove books.
 * Click any row in the table to load it into the form for editing.
 */
public class BooksPanel extends JPanel {

    private JTextField    titleField, authorField, genreField, quantityField;
    private DefaultTableModel tableModel;
    private JTable        table;
    private int           selectedBookId = -1; // tracks which book is selected

    public BooksPanel() {
        setLayout(new BorderLayout(10, 10));
        setBackground(MainFrame.COLOR_BG);
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        add(buildFormPanel(),  BorderLayout.NORTH);
        add(buildTablePanel(), BorderLayout.CENTER);

        refreshTable();
    }

    // ----------------------------------------------------------------
    // Form panel: input fields + action buttons
    // ----------------------------------------------------------------
    private JPanel buildFormPanel() {
        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(MainFrame.COLOR_WHITE);
        form.setBorder(BorderFactory.createTitledBorder("  Add / Update Book"));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 10, 6, 10);
        gbc.fill   = GridBagConstraints.HORIZONTAL;

        titleField    = new JTextField(16);
        authorField   = new JTextField(16);
        genreField    = new JTextField(16);
        quantityField = new JTextField(6);

        // Row 0 — title and author
        gbc.gridx = 0; gbc.gridy = 0; form.add(new JLabel("Title:"),    gbc);
        gbc.gridx = 1;                form.add(titleField,               gbc);
        gbc.gridx = 2;                form.add(new JLabel("Author:"),    gbc);
        gbc.gridx = 3;                form.add(authorField,              gbc);

        // Row 1 — genre and quantity
        gbc.gridx = 0; gbc.gridy = 1; form.add(new JLabel("Genre:"),    gbc);
        gbc.gridx = 1;                form.add(genreField,               gbc);
        gbc.gridx = 2;                form.add(new JLabel("Quantity:"),  gbc);
        gbc.gridx = 3;                form.add(quantityField,            gbc);

        // Row 2 — buttons
        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 4));
        btnRow.setBackground(MainFrame.COLOR_WHITE);

        JButton addBtn    = makeBtn("Add Book",    MainFrame.COLOR_SUCCESS);
        JButton updateBtn = makeBtn("Update",      MainFrame.COLOR_SECONDARY);
        JButton removeBtn = makeBtn("Remove",      MainFrame.COLOR_DANGER);
        JButton clearBtn  = makeBtn("Clear Form",  Color.GRAY);

        addBtn.addActionListener(e    -> addBook());
        updateBtn.addActionListener(e -> updateBook());
        removeBtn.addActionListener(e -> removeBook());
        clearBtn.addActionListener(e  -> clearForm());

        btnRow.add(addBtn);
        btnRow.add(updateBtn);
        btnRow.add(removeBtn);
        btnRow.add(clearBtn);

        gbc.gridx = 0; gbc.gridy = 2; gbc.gridwidth = 4;
        form.add(btnRow, gbc);

        return form;
    }

    // ----------------------------------------------------------------
    // Table panel: shows all books; clicking a row fills the form
    // ----------------------------------------------------------------
    private JScrollPane buildTablePanel() {
        String[] cols = {"ID", "Title", "Author", "Genre", "Total Copies", "Available"};
        tableModel = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };

        table = new JTable(tableModel);
        styleTable(table);

        // Click a row → load it into the form for editing
        table.getSelectionModel().addListSelectionListener(e -> {
            int row = table.getSelectedRow();
            if (row >= 0) {
                selectedBookId = (int) tableModel.getValueAt(row, 0);
                titleField.setText((String) tableModel.getValueAt(row, 1));
                authorField.setText((String) tableModel.getValueAt(row, 2));
                genreField.setText((String) tableModel.getValueAt(row, 3));
                quantityField.setText(String.valueOf(tableModel.getValueAt(row, 4)));
            }
        });

        JScrollPane sp = new JScrollPane(table);
        sp.setBorder(BorderFactory.createTitledBorder("  All Books  (click a row to select for edit/remove)"));
        return sp;
    }

    // ----------------------------------------------------------------
    // Actions
    // ----------------------------------------------------------------
    private void addBook() {
        String title  = titleField.getText().trim();
        String author = authorField.getText().trim();
        String genre  = genreField.getText().trim();
        String qtyStr = quantityField.getText().trim();

        if (title.isEmpty() || author.isEmpty() || qtyStr.isEmpty()) {
            showError("Title, Author, and Quantity are required."); return;
        }
        try {
            int qty = Integer.parseInt(qtyStr);
            if (qty <= 0) { showError("Quantity must be > 0."); return; }
            LibraryData.addBook(new Book(title, author, genre, qty));
            clearForm();
            refreshTable();
            showSuccess("Book added successfully!");
        } catch (NumberFormatException ex) {
            showError("Quantity must be a whole number.");
        }
    }

    private void updateBook() {
        if (selectedBookId == -1) { showError("Select a book from the table first."); return; }
        Book book = LibraryData.findBookById(selectedBookId);
        if (book == null) { showError("Book not found!"); return; }

        String title  = titleField.getText().trim();
        String author = authorField.getText().trim();
        String genre  = genreField.getText().trim();
        String qtyStr = quantityField.getText().trim();

        if (title.isEmpty() || author.isEmpty() || qtyStr.isEmpty()) {
            showError("Title, Author, and Quantity are required."); return;
        }
        try {
            int qty = Integer.parseInt(qtyStr);
            book.setTitle(title);
            book.setAuthor(author);
            book.setGenre(genre);
            book.setTotalQuantity(qty);     // simple update — resets total
            book.setAvailableQuantity(qty); // for demo purposes
            clearForm();
            refreshTable();
            showSuccess("Book updated successfully!");
        } catch (NumberFormatException ex) {
            showError("Quantity must be a whole number.");
        }
    }

    private void removeBook() {
        if (selectedBookId == -1) { showError("Select a book from the table first."); return; }
        int confirm = JOptionPane.showConfirmDialog(this,
                "Remove the selected book from the library?", "Confirm Remove",
                JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            LibraryData.removeBook(selectedBookId);
            clearForm();
            refreshTable();
            showSuccess("Book removed.");
        }
    }

    private void clearForm() {
        titleField.setText(""); authorField.setText("");
        genreField.setText(""); quantityField.setText("");
        selectedBookId = -1;
        table.clearSelection();
    }

    // ----------------------------------------------------------------
    // Helpers
    // ----------------------------------------------------------------
    private void refreshTable() {
        tableModel.setRowCount(0);
        for (Book b : LibraryData.getAllBooks()) {
            tableModel.addRow(new Object[]{
                b.getId(), b.getTitle(), b.getAuthor(),
                b.getGenre(), b.getTotalQuantity(), b.getAvailableQuantity()
            });
        }
    }

    private JButton makeBtn(String text, Color color) {
        JButton btn = new JButton(text);
        btn.setBackground(color);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setPreferredSize(new Dimension(110, 32));
        return btn;
    }

    private void showError(String msg)   { JOptionPane.showMessageDialog(this, msg, "Error",   JOptionPane.ERROR_MESSAGE); }
    private void showSuccess(String msg) { JOptionPane.showMessageDialog(this, msg, "Success", JOptionPane.INFORMATION_MESSAGE); }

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
