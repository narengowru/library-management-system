import javax.swing.*;
import java.awt.*;

/**
 * Main application window (JFrame).
 * Contains a header bar and a JTabbedPane with 5 panels.
 */
public class MainFrame extends JFrame {

    // ----------------------------------------------------------------
    // Shared colour palette — used by all panels for consistency
    // ----------------------------------------------------------------
    public static final Color COLOR_PRIMARY   = new Color(25,  70,  140);
    public static final Color COLOR_SECONDARY = new Color(41,  128, 185);
    public static final Color COLOR_ACCENT    = new Color(52,  152, 219);
    public static final Color COLOR_BG        = new Color(240, 244, 248);
    public static final Color COLOR_WHITE     = Color.WHITE;
    public static final Color COLOR_SUCCESS   = new Color(39,  174,  96);
    public static final Color COLOR_DANGER    = new Color(192,  57,  43);
    public static final Color COLOR_WARNING   = new Color(211,  84,   0);

    private DashboardPanel dashboardPanel;

    public MainFrame() {
        setTitle("Library Management System");
        setSize(1080, 740);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);            // open in centre of screen
        setMinimumSize(new Dimension(900, 620));
        buildUI();
    }

    private void buildUI() {
        setLayout(new BorderLayout());

        // ---- Header bar ----
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(COLOR_PRIMARY);
        header.setBorder(BorderFactory.createEmptyBorder(14, 24, 14, 24));

        JLabel appTitle = new JLabel("  Library Management System");
        appTitle.setFont(new Font("Segoe UI", Font.BOLD, 20));
        appTitle.setForeground(COLOR_WHITE);

        JLabel appSub = new JLabel("Automate your library operations  ");
        appSub.setFont(new Font("Segoe UI", Font.ITALIC, 12));
        appSub.setForeground(new Color(180, 210, 240));

        header.add(appTitle, BorderLayout.WEST);
        header.add(appSub,   BorderLayout.EAST);

        // ---- Tabbed pane ----
        dashboardPanel = new DashboardPanel();

        JTabbedPane tabs = new JTabbedPane(JTabbedPane.TOP);
        tabs.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        tabs.setBackground(COLOR_BG);

        tabs.addTab("  Dashboard   ", dashboardPanel);
        tabs.addTab("  Books       ", new BooksPanel());
        tabs.addTab("  Users       ", new UsersPanel());
        tabs.addTab("  Issue/Return", new TransactionPanel());
        tabs.addTab("  Search      ", new SearchPanel());

        // Refresh dashboard stats whenever we switch back to it
        tabs.addChangeListener(e -> {
            if (tabs.getSelectedIndex() == 0) {
                dashboardPanel.refresh();
            }
        });

        add(header, BorderLayout.NORTH);
        add(tabs,   BorderLayout.CENTER);
    }
}
