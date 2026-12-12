package inventorysalestracker.service;

import inventorysalestracker.dao.ProductDAO;
import inventorysalestracker.dao.ProductDAOImpl;
import inventorysalestracker.dao.TransactionDAO;
import inventorysalestracker.dao.TransactionDAOImpl;
import inventorysalestracker.model.Product;
import inventorysalestracker.model.Restock;
import inventorysalestracker.model.Sale;
import inventorysalestracker.model.Transaction;
import inventorysalestracker.util.Validator;
import java.sql.SQLException;
import java.time.LocalDate;

public class TransactionService {

    private final ProductDAO productDAO = new ProductDAOImpl();
    private final TransactionDAO transactionDAO = new TransactionDAOImpl();

    // ---------- Record a sale ----------
    public void sellProduct(int productId, String dateText, String quantityText,
                            String customerName) throws SQLException {

        Product product = findProductOrFail(productId);
        LocalDate date = Validator.parseDate(dateText);
        int quantity = Validator.parseInt(quantityText, "Quantity");

        // The sale remembers the price the product has RIGHT NOW
        Sale sale = new Sale(date, productId, quantity, customerName, product.getPrice());

        applyAndSave(sale, product);
    }

    // ---------- Record a restock ----------
    public void restockProduct(int productId, String dateText, String quantityText,
                               String note) throws SQLException {

        Product product = findProductOrFail(productId);
        LocalDate date = Validator.parseDate(dateText);
        int quantity = Validator.parseInt(quantityText, "Quantity");

        Restock restock = new Restock(date, productId, quantity, note);

        applyAndSave(restock, product);
    }

    // ---------- Shared steps (POLYMORPHISM happens here) ----------
    private void applyAndSave(Transaction transaction, Product product) throws SQLException {
        // Sale subtracts, Restock adds. This line does not know or care which one it has.
        transaction.applyToStock(product);

        // Save the transaction row AND the product's new stock together
        transactionDAO.saveTransaction(transaction, product);
    }

    private Product findProductOrFail(int productId) throws SQLException {
        Product product = productDAO.findById(productId);
        if (product == null) {
            throw new IllegalArgumentException("Please select a valid product.");
        }
        return product;
    }
}