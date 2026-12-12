package inventorysalestracker.dao;

import inventorysalestracker.model.BestSeller;
import inventorysalestracker.model.SalesSummary;
import inventorysalestracker.database.DatabaseConnection;
import inventorysalestracker.model.Product;
import inventorysalestracker.model.Restock;
import inventorysalestracker.model.Sale;
import inventorysalestracker.model.Transaction;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.time.LocalDate;
import java.util.ArrayList;

public class TransactionDAOImpl implements TransactionDAO {

    @Override
    public void saveTransaction(Transaction transaction, Product updatedProduct) throws SQLException {
        String insertSql = "INSERT INTO transactions "
            + "(type, transaction_date, product_id, quantity, unit_price, customer_name, note) "
            + "VALUES (?, ?, ?, ?, ?, ?, ?)";
        String updateSql = "UPDATE products SET quantity = ? WHERE id = ?";

        try (Connection conn = DatabaseConnection.getConnection()) {
            try {
                // Treat both steps below as ONE job: both succeed, or neither does.
                conn.setAutoCommit(false);

                // Step A: record the transaction
                try (PreparedStatement ps = conn.prepareStatement(insertSql)) {
                    ps.setString(1, transaction.getType());
                    ps.setString(2, transaction.getDate().toString());   // "2026-11-22"
                    ps.setInt(3, transaction.getProductId());
                    ps.setInt(4, transaction.getQuantity());

                    if (transaction instanceof Sale) {
                        Sale sale = (Sale) transaction;
                        ps.setDouble(5, sale.getUnitPrice());
                        ps.setString(6, sale.getCustomerName());
                        ps.setNull(7, Types.VARCHAR);
                    } else if (transaction instanceof Restock) {
                        Restock restock = (Restock) transaction;
                        ps.setNull(5, Types.DOUBLE);
                        ps.setNull(6, Types.VARCHAR);
                        ps.setString(7, restock.getNote());
                    }
                    ps.executeUpdate();
                }

                // Step B: save the product's new stock number
                try (PreparedStatement ps = conn.prepareStatement(updateSql)) {
                    ps.setInt(1, updatedProduct.getQuantity());
                    ps.setInt(2, updatedProduct.getId());
                    ps.executeUpdate();
                }

                conn.commit();       // make both changes permanent

            } catch (SQLException e) {
                conn.rollback();     // undo everything if anything failed
                throw e;             // pass the error to whoever called us
            }
        }
    }

    @Override
    public ArrayList<Sale> getAllSales() throws SQLException {
        ArrayList<Sale> sales = new ArrayList<>();
        String sql = "SELECT t.id, t.transaction_date, t.product_id, t.quantity, "
                   + "t.unit_price, t.customer_name, p.name AS product_name "
                   + "FROM transactions t "
                   + "JOIN products p ON t.product_id = p.id "
                   + "WHERE t.type = 'SALE' "
                   + "ORDER BY t.transaction_date DESC, t.id DESC";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Sale sale = new Sale(
                    LocalDate.parse(rs.getString("transaction_date")),
                    rs.getInt("product_id"),
                    rs.getInt("quantity"),
                    rs.getString("customer_name"),
                    rs.getDouble("unit_price"));
                sale.setId(rs.getInt("id"));
                sale.setProductName(rs.getString("product_name"));
                sales.add(sale);
            }
        }
        return sales;
    }

    @Override
    public boolean hasTransactionsForProduct(int productId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM transactions WHERE product_id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, productId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
        }
        return false;
    }
    
        @Override
    public ArrayList<SalesSummary> getSalesSummary(boolean byMonth) throws SQLException {
        ArrayList<SalesSummary> summaries = new ArrayList<>();

        // Dates look like 2026-11-25. The first 10 characters are the day,
        // and the first 7 characters ("2026-11") are the month.
        int length = byMonth ? 7 : 10;

        String sql = "SELECT substr(transaction_date, 1, " + length + ") AS period, "
                   + "COUNT(*) AS number_of_sales, "
                   + "SUM(quantity) AS quantity_sold, "
                   + "SUM(quantity * unit_price) AS revenue "
                   + "FROM transactions "
                   + "WHERE type = 'SALE' "
                   + "GROUP BY period "
                   + "ORDER BY period DESC";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                summaries.add(new SalesSummary(
                    rs.getString("period"),
                    rs.getInt("number_of_sales"),
                    rs.getInt("quantity_sold"),
                    rs.getDouble("revenue")));
            }
        }
        return summaries;
    }

    @Override
    public ArrayList<BestSeller> getBestSellers() throws SQLException {
        ArrayList<BestSeller> bestSellers = new ArrayList<>();

        String sql = "SELECT p.name AS product_name, "
                   + "SUM(t.quantity) AS quantity_sold, "
                   + "SUM(t.quantity * t.unit_price) AS revenue "
                   + "FROM transactions t "
                   + "JOIN products p ON t.product_id = p.id "
                   + "WHERE t.type = 'SALE' "
                   + "GROUP BY t.product_id, p.name "
                   + "ORDER BY quantity_sold DESC, revenue DESC "
                   + "LIMIT 10";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                bestSellers.add(new BestSeller(
                    rs.getString("product_name"),
                    rs.getInt("quantity_sold"),
                    rs.getDouble("revenue")));
            }
        }
        return bestSellers;
    }
}