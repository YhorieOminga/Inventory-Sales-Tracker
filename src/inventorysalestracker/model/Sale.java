package inventorysalestracker.model;

import java.time.LocalDate;

// INHERITANCE: "extends" means Sale automatically has everything from Transaction.
public class Sale extends Transaction {

    private String customerName;   // optional
    private double unitPrice;      // price charged per item at the time of sale
    private String productName = "";   // for display only, filled when loading history

    public Sale(LocalDate date, int productId, int quantity,
                String customerName, double unitPrice) {
        super(date, productId, quantity);   // let the parent set up its part
        setCustomerName(customerName);
        setUnitPrice(unitPrice);
    }

    public String getCustomerName() { return customerName; }
    public double getUnitPrice() { return unitPrice; }
    public String getProductName() { return productName; }

    public void setProductName(String productName) {
        this.productName = productName;
    }

    public void setCustomerName(String customerName) {
        // Customer is optional, so blank or null becomes an empty string
        if (customerName == null) {
            this.customerName = "";
        } else {
            this.customerName = customerName.trim();
        }
    }

    public void setUnitPrice(double unitPrice) {
        if (unitPrice < 0) {
            throw new IllegalArgumentException("Unit price cannot be negative.");
        }
        this.unitPrice = unitPrice;
    }

    // Total = price per item x number of items
    public double getTotal() {
        return unitPrice * getQuantity();
    }

    // POLYMORPHISM: a Sale DECREASES stock
    @Override
    public void applyToStock(Product product) {
        if (getQuantity() > product.getQuantity()) {
            throw new IllegalArgumentException(
                "Not enough stock. Available: " + product.getQuantity()
                + ", requested: " + getQuantity());
        }
        product.setQuantity(product.getQuantity() - getQuantity());
    }

    @Override
    public String getType() {
        return "SALE";
    }
}