package inventorysalestracker.model;

public class Product {

    // ENCAPSULATION: fields are private. Nobody outside can touch them directly.
    private int id;
    private String name;
    private String category;
    private double price;
    private int quantity;
    private int reorderLevel;

    // Constructor for a NEW product (no id yet, the database gives it one)
    public Product(String name, String category, double price,
                   int quantity, int reorderLevel) {
        setName(name);
        setCategory(category);
        setPrice(price);
        setQuantity(quantity);
        setReorderLevel(reorderLevel);
    }

    // Constructor for a product loaded FROM the database (it already has an id)
    public Product(int id, String name, String category, double price,
                   int quantity, int reorderLevel) {
        this(name, category, price, quantity, reorderLevel);
        this.id = id;
    }

    // ---------- Getters: let others READ the values ----------
    public int getId() { return id; }
    public String getName() { return name; }
    public String getCategory() { return category; }
    public double getPrice() { return price; }
    public int getQuantity() { return quantity; }
    public int getReorderLevel() { return reorderLevel; }
    private String imageName = "";   // optional photo file name ("" = no photo)

    // ---------- Setters: let others CHANGE values, but only valid ones ----------
    public void setId(int id) {
        this.id = id;
    }

    public void setName(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Product name cannot be blank.");
        }
        this.name = name.trim();
    }

    public void setCategory(String category) {
        if (category == null || category.trim().isEmpty()) {
            throw new IllegalArgumentException("Category cannot be blank.");
        }
        this.category = category.trim();
    }

    public void setPrice(double price) {
        if (price < 0) {
            throw new IllegalArgumentException("Price cannot be negative.");
        }
        this.price = price;
    }

    public void setQuantity(int quantity) {
        if (quantity < 0) {
            throw new IllegalArgumentException("Quantity cannot be negative.");
        }
        this.quantity = quantity;
    }

    public void setReorderLevel(int reorderLevel) {
        if (reorderLevel < 0) {
            throw new IllegalArgumentException("Reorder level cannot be negative.");
        }
        this.reorderLevel = reorderLevel;
    }
    
    public String getImageName() { return imageName; }

    public void setImageName(String imageName) {
        // The photo is optional, so null becomes an empty string (same idea as customerName)
        if (imageName == null) {
            this.imageName = "";
        } else {
            this.imageName = imageName.trim();
        }
    }

    // ---------- Business method ----------
    // Low stock rule from your proposal: quantity <= reorderLevel
    public boolean isLowStock() {
        return quantity <= reorderLevel;
    }

    @Override
    public String toString() {
        return name + " (" + category + ") - stock: " + quantity;
    }
}