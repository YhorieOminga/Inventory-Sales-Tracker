package inventorysalestracker.model;

import java.time.LocalDate;

// ABSTRACTION + INHERITANCE: this is the parent class.
// "abstract" means you cannot create a plain Transaction. You must create a Sale or a Restock.
public abstract class Transaction {

    private int id;
    private LocalDate date;
    private int productId;
    private int quantity;

    public Transaction(LocalDate date, int productId, int quantity) {
        setDate(date);
        setProductId(productId);
        setQuantity(quantity);
    }

    // ---------- Getters ----------
    public int getId() { return id; }
    public LocalDate getDate() { return date; }
    public int getProductId() { return productId; }
    public int getQuantity() { return quantity; }

    // ---------- Setters with validation ----------
    public void setId(int id) {
        this.id = id;
    }

    public void setDate(LocalDate date) {
        if (date == null) {
            throw new IllegalArgumentException("Date is required.");
        }
        this.date = date;
    }
    
    public void setProductId(int productId) {
        if (productId <= 0) {
            throw new IllegalArgumentException("Please select a valid product.");
        }
        this.productId = productId;
    }
    
    public void setQuantity(int quantity) {
        if (quantity <= 0) {
            throw new IllegalArgumentException("Quantity must be greater then zero.");
        }
        this.quantity = quantity;
    }

    // POLYMORPHISM: every child MUST write its own version of these methods.
    public abstract void applyToStock(Product product);

    public abstract String getType();
}