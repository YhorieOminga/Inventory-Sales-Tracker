package inventorysalestracker;

import inventorysalestracker.database.DatabaseConnection;
import inventorysalestracker.gui.MainFrame;
import inventorysalestracker.gui.Design;
import java.sql.SQLException;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;

public class Main {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                DatabaseConnection.initializeDatabase();   // create tables if needed
            } catch (SQLException e) {
                JOptionPane.showMessageDialog(null,
                    "Could not open the database:\n" + e.getMessage(),
                    "Database error", JOptionPane.ERROR_MESSAGE);
                return;   // the app can't work without its database
            }
            Design.setup();                    // colors and fonts, BEFORE any window exists
            new MainFrame().setVisible(true);
        });
    }
}