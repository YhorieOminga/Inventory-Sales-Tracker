package inventorysalestracker.service;

import inventorysalestracker.dao.ProductDAO;
import inventorysalestracker.dao.ProductDAOImpl;
import inventorysalestracker.dao.TransactionDAO;
import inventorysalestracker.dao.TransactionDAOImpl;
import inventorysalestracker.model.Product;
import inventorysalestracker.util.Validator;
import java.sql.SQLException;
import java.util.ArrayList;

public class ProductService {

    // The type on the left is the INTERFACE (abstraction). The object is the implementation.
    private final ProductDAO productDAO = new ProductDAOImpl();
    private final TransactionDAO transactionDAO = new TransactionDAOImpl();

        // ---------- Add ----------
    public Product addProduct(String name, String category, String priceText,
                              String quantityText, String reorderText,
                              String imageName) throws SQLException {

        double price = Validator.parseDouble(priceText, "Price");
        int quantity = Validator.parseInt(quantityText, "Quantity");
        int reorderLevel = Validator.parseInt(reorderText, "Reorder level");

        Product product = new Product(name, category, price, quantity, reorderLevel);
        product.setImageName(imageName);   // optional: "" means no photo

        productDAO.addProduct(product);
        return product;
    }

    // ---------- Update ----------
    public void updateProduct(int id, String name, String category, String priceText,
                              String quantityText, String reorderText,
                              String imageName) throws SQLException {

        if (productDAO.findById(id) == null) {
            throw new IllegalArgumentException("Product not found.");
        }

        double price = Validator.parseDouble(priceText, "Price");
        int quantity = Validator.parseInt(quantityText, "Quantity");
        int reorderLevel = Validator.parseInt(reorderText, "Reorder level");

        Product product = new Product(id, name, category, price, quantity, reorderLevel);
        product.setImageName(imageName);
        productDAO.updateProduct(product);
    }

    // ---------- Delete ----------
    public void deleteProduct(int id) throws SQLException {
        if (productDAO.findById(id) == null) {
            throw new IllegalArgumentException("Product not found.");
        }
        if (transactionDAO.hasTransactionsForProduct(id)) {
            throw new IllegalArgumentException(
                "Cannot delete this product because it has sales or restock history.");
        }
        productDAO.deleteProduct(id);
    }

    // ---------- Reading ----------
    public Product findById(int id) throws SQLException {
        return productDAO.findById(id);
    }

    public ArrayList<Product> getAllProducts() throws SQLException {
        return productDAO.getAllProducts();
    }

    public ArrayList<Product> searchProducts(String keyword, String category) throws SQLException {
        return productDAO.searchProducts(keyword, category);
    }

    public ArrayList<String> getCategories() throws SQLException {
        return productDAO.getAllCategories();
    }

    // ---------- Low stock ----------
    // Loops through all products and keeps only the ones where isLowStock() is true.
    // Low stock = still has some left, but quantity <= reorderLevel
    public ArrayList<Product> getLowStockProducts() throws SQLException {
        ArrayList<Product> lowStock = new ArrayList<>();
        for (Product product : productDAO.getAllProducts()) {
            if (product.isLowStock() && product.getQuantity() > 0) {
                lowStock.add(product);
            }
        }
        return lowStock;
    }
    
    // Out of stock = quantity is exactly 0
    public ArrayList<Product> getOutOfStockProducts() throws SQLException {
        ArrayList<Product> outOfStock = new ArrayList<>();
        for (Product product : productDAO.getAllProducts()) {
            if (product.getQuantity() == 0) {
                outOfStock.add(product);
            }
        }
        return outOfStock;
    }
}