package inventorysalestracker.dao;

import inventorysalestracker.model.Product;
import java.sql.SQLException;
import java.util.ArrayList;

// ABSTRACTION: this lists WHAT we can do with products. There is no SQL here.
public interface ProductDAO {

    void addProduct(Product product) throws SQLException;

    void updateProduct(Product product) throws SQLException;

    void deleteProduct(int id) throws SQLException;

    Product findById(int id) throws SQLException;

    ArrayList<Product> getAllProducts() throws SQLException;

    // keyword = part of a name ("" means any name)
    // category = exact category ("" means any category)
    ArrayList<Product> searchProducts(String keyword, String category) throws SQLException;

    ArrayList<String> getAllCategories() throws SQLException;
}