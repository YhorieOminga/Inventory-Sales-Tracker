package inventorysalestracker.dao;

import inventorysalestracker.model.BestSeller;
import inventorysalestracker.model.SalesSummary;
import inventorysalestracker.model.Product;
import inventorysalestracker.model.Sale;
import inventorysalestracker.model.Transaction;
import java.sql.SQLException;
import java.util.ArrayList;

public interface TransactionDAO {

    // Saves a Sale or Restock AND the product's new stock quantity together.
    void saveTransaction(Transaction transaction, Product updatedProduct) throws SQLException;

    // All sales, newest first (used for Sales History in Step 8)
    ArrayList<Sale> getAllSales() throws SQLException;

    // True if the product has any sale or restock recorded
    boolean hasTransactionsForProduct(int productId) throws SQLException;
    
    // One row per day (byMonth = false) or per month (byMonth = true)
    ArrayList<SalesSummary> getSalesSummary(boolean byMonth) throws SQLException;

    // Products ordered by how many items were sold, highest first
    ArrayList<BestSeller> getBestSellers() throws SQLException;
}