import javax.swing.SwingUtilities;
import javax.swing.UIManager;

/**
 * Main entry point for the Library Management System.
 * SwingUtilities.invokeLater ensures the GUI is created on the Event Dispatch Thread (EDT).
 */
public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                // Use the system's native look and feel (Windows style)
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception e) {
                // Fall back to default Swing look and feel
            }
            new MainFrame().setVisible(true);
        });
    }
}
