import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

/**
 * Users tab — Register new users and remove existing ones.
 * Click a row in the table to load it into the form.
 */
public class UsersPanel extends JPanel {

    private JTextField    nameField, emailField, phoneField;
    private DefaultTableModel tableModel;
    private JTable        table;
    private int           selectedUserId = -1;

    public UsersPanel() {
        setLayout(new BorderLayout(10, 10));
        setBackground(MainFrame.COLOR_BG);
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        add(buildFormPanel(),  BorderLayout.NORTH);
        add(buildTablePanel(), BorderLayout.CENTER);

        refreshTable();
    }

    // ----------------------------------------------------------------
    // Form
    // ----------------------------------------------------------------
    private JPanel buildFormPanel() {
        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(MainFrame.COLOR_WHITE);
        form.setBorder(BorderFactory.createTitledBorder("  Register New User"));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 10, 6, 10);
        gbc.fill   = GridBagConstraints.HORIZONTAL;

        nameField  = new JTextField(16);
        emailField = new JTextField(16);
        phoneField = new JTextField(14);

        // Row 0
        gbc.gridx = 0; gbc.gridy = 0; form.add(new JLabel("Full Name:"), gbc);
        gbc.gridx = 1;                form.add(nameField,                  gbc);
        gbc.gridx = 2;                form.add(new JLabel("Email:"),       gbc);
        gbc.gridx = 3;                form.add(emailField,                 gbc);

        // Row 1
        gbc.gridx = 0; gbc.gridy = 1; form.add(new JLabel("Phone:"),     gbc);
        gbc.gridx = 1;                form.add(phoneField,                 gbc);

        // Buttons
        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 4));
        btnRow.setBackground(MainFrame.COLOR_WHITE);

        JButton addBtn    = makeBtn("Register User", MainFrame.COLOR_SUCCESS);
        JButton removeBtn = makeBtn("Remove User",   MainFrame.COLOR_DANGER);
        JButton clearBtn  = makeBtn("Clear",         Color.GRAY);

        addBtn.addActionListener(e    -> addUser());
        removeBtn.addActionListener(e -> removeUser());
        clearBtn.addActionListener(e  -> clearForm());

        btnRow.add(addBtn);
        btnRow.add(removeBtn);
        btnRow.add(clearBtn);

        gbc.gridx = 0; gbc.gridy = 2; gbc.gridwidth = 4;
        form.add(btnRow, gbc);

        return form;
    }

    // ----------------------------------------------------------------
    // Table
    // ----------------------------------------------------------------
    private JScrollPane buildTablePanel() {
        String[] cols = {"ID", "Name", "Email", "Phone", "Registered Date"};
        tableModel = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };

        table = new JTable(tableModel);
        styleTable(table);

        table.getSelectionModel().addListSelectionListener(e -> {
            int row = table.getSelectedRow();
            if (row >= 0) {
                selectedUserId = (int) tableModel.getValueAt(row, 0);
                nameField.setText((String) tableModel.getValueAt(row, 1));
                emailField.setText((String) tableModel.getValueAt(row, 2));
                phoneField.setText((String) tableModel.getValueAt(row, 3));
            }
        });

        JScrollPane sp = new JScrollPane(table);
        sp.setBorder(BorderFactory.createTitledBorder("  All Registered Users  (click to select)"));
        return sp;
    }

    // ----------------------------------------------------------------
    // Actions
    // ----------------------------------------------------------------
    private void addUser() {
        String name  = nameField.getText().trim();
        String email = emailField.getText().trim();
        String phone = phoneField.getText().trim();

        if (name.isEmpty() || email.isEmpty()) {
            showError("Name and Email are required."); return;
        }
        LibraryData.addUser(new User(name, email, phone));
        clearForm();
        refreshTable();
        showSuccess("User \"" + name + "\" registered successfully!");
    }

    private void removeUser() {
        if (selectedUserId == -1) { showError("Select a user from the table first."); return; }
        int confirm = JOptionPane.showConfirmDialog(this,
                "Remove the selected user?", "Confirm Remove", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            LibraryData.removeUser(selectedUserId);
            clearForm();
            refreshTable();
            showSuccess("User removed.");
        }
    }

    private void clearForm() {
        nameField.setText(""); emailField.setText(""); phoneField.setText("");
        selectedUserId = -1;
        table.clearSelection();
    }

    // ----------------------------------------------------------------
    // Helpers
    // ----------------------------------------------------------------
    private void refreshTable() {
        tableModel.setRowCount(0);
        for (User u : LibraryData.getAllUsers()) {
            tableModel.addRow(new Object[]{
                u.getId(), u.getName(), u.getEmail(),
                u.getPhone(), u.getRegisteredDate()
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
        btn.setPreferredSize(new Dimension(120, 32));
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
