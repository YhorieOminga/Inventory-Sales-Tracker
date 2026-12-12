package inventorysalestracker.database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public class DatabaseConnection {

    // The "address" of our database. This creates/uses a file named inventory.db
    private static final String DB_URL = "jdbc:sqlite:inventory.db";

    // Opens and returns a new connection to the database
    public static Connection getConnection() throws SQLException {
        Connection conn = DriverManager.getConnection(DB_URL);

        // SQLite ignores foreign keys unless we turn this on for each connection
        try (Statement stmt = conn.createStatement()) {
            stmt.execute("PRAGMA foreign_keys = ON");
        }
        return conn;
    }

    // Creates the tables if they do not exist yet. Safe to call every time the app starts.
    public static void initializeDatabase() throws SQLException {

        String createProducts =
            "CREATE TABLE IF NOT EXISTS products ("
            + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
            + "name TEXT NOT NULL, "
            + "category TEXT NOT NULL, "
            + "price REAL NOT NULL CHECK (price >= 0), "
            + "quantity INTEGER NOT NULL CHECK (quantity >= 0), "
            + "reorder_level INTEGER NOT NULL CHECK (reorder_level >= 0), "
            + "image_name TEXT"
            + ")";

        String createTransactions =
            "CREATE TABLE IF NOT EXISTS transactions ("
            + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
            + "type TEXT NOT NULL CHECK (type IN ('SALE', 'RESTOCK')), "
            + "transaction_date TEXT NOT NULL, "
            + "product_id INTEGER NOT NULL, "
            + "quantity INTEGER NOT NULL CHECK (quantity > 0), "
            + "unit_price REAL, "
            + "customer_name TEXT, "
            + "note TEXT, "
            + "FOREIGN KEY (product_id) REFERENCES products(id)"
            + ")";

        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement()) {
            stmt.execute(createProducts);
            stmt.execute(createTransactions);
            addImageColumnIfMissing(conn);
        }
    }   // <-- initializeDatabase ENDS here

    // Older databases don't have the image_name column yet, so we add it once.
    private static void addImageColumnIfMissing(Connection conn) throws SQLException {
        boolean found = false;

        // PRAGMA table_info lists every column of a table, one row per column
        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("PRAGMA table_info(products)")) {
            while (rs.next()) {
                if (rs.getString("name").equals("image_name")) {
                    found = true;
                }
            }
        }

        if (!found) {
            try (Statement stmt = conn.createStatement()) {
                stmt.execute("ALTER TABLE products ADD COLUMN image_name TEXT");
            }
        }
    }
}