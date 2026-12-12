package inventorysalestracker.model;

import java.time.LocalDate;

public class Restock extends Transaction {

    private String note;   // optional remark, e.g. "From supplier Cebu Ceramics"

    public Restock(LocalDate date, int productId, int quantity, String note) {
        super(date, productId, quantity);
        setNote(note);
    }

    public String getNote() { return note; }

    public void setNote(String note) {
        if (note == null) {
            this.note = "";
        } else {
            this.note = note.trim();
        }
    }

    // POLYMORPHISM: a Restock INCREASES stock
    @Override
    public void applyToStock(Product product) {
        product.setQuantity(product.getQuantity() + getQuantity());
    }

    @Override
    public String getType() {
        return "RESTOCK";
    }
}