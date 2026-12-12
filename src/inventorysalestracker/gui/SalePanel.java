package inventorysalestracker.gui;

import inventorysalestracker.model.Product;
import inventorysalestracker.service.ProductService;
import inventorysalestracker.service.TransactionService;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.sql.SQLException;
import java.time.LocalDate;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;

public class SalePanel extends JPanel implements Refreshable {

    private final ProductService productService = new ProductService();
    private final TransactionService transactionService = new TransactionService();

    private final JComboBox<Product> productCombo = new JComboBox<>();
    private final JLabel priceLabel = new JLabel("-");
    private final JLabel stockLabel = new JLabel("-");
    private final JTextField dateField = new JTextField(LocalDate.now().toString());
    private final JTextField quantityField = new JTextField();
    private final JTextField customerField = new JTextField();

    public SalePanel() {
        setLayout(new BorderLayout());
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        add(createFormPanel(), BorderLayout.NORTH);

        // When the user picks a different product, update the price and stock labels
        productCombo.addActionListener(e -> showSelectedProductInfo());

        refresh();
    }

    // ---------- Building the screen ----------

    private JPanel createFormPanel() {
        JPanel form = new JPanel(new GridLayout(6, 2, 8, 8));
        form.setBorder(BorderFactory.createTitledBorder("Record a Sale"));

        form.add(new JLabel("Product:"));
        form.add(productCombo);
        form.add(new JLabel("Current price:"));
        form.add(priceLabel);
        form.add(new JLabel("Available stock:"));
        form.add(stockLabel);
        form.add(new JLabel("Date (yyyy-MM-dd):"));
        form.add(dateField);
        form.add(new JLabel("Quantity:"));
        form.add(quantityField);
        form.add(new JLabel("Customer name (optional):"));
        form.add(customerField);

        JButton recordButton = new JButton("Record Sale");
        recordButton.addActionListener(e -> recordSale());

        JPanel wrapper = new JPanel(new BorderLayout(0, 10));
        wrapper.add(form, BorderLayout.CENTER);

        JPanel buttonRow = new JPanel(new FlowLayout(FlowLayout.LEFT));
        buttonRow.add(recordButton);
        wrapper.add(buttonRow, BorderLayout.SOUTH);
        return wrapper;
    }

    // ---------- Loading data ----------

    // Called by MainFrame whenever the Sales tab is opened
    public void refresh() {
        try {
            Product previous = (Product) productCombo.getSelectedItem();

            productCombo.removeAllItems();
            for (Product p : productService.getAllProducts()) {
                productCombo.addItem(p);
            }

            // Try to keep the same product selected as before
            if (previous != null) {
                for (int i = 0; i < productCombo.getItemCount(); i++) {
                    if (productCombo.getItemAt(i).getId() == previous.getId()) {
                        productCombo.setSelectedIndex(i);
                        break;
                    }
                }
            }
            showSelectedProductInfo();
        } catch (SQLException e) {
            showDatabaseError(e);
        }
    }

    private void showSelectedProductInfo() {
        Product selected = (Product) productCombo.getSelectedItem();
        if (selected == null) {
            priceLabel.setText("-");
            stockLabel.setText("-");
        } else {
            priceLabel.setText(String.format("%.2f", selected.getPrice()));
            stockLabel.setText(String.valueOf(selected.getQuantity()));
        }
    }

    // ---------- Button action ----------

    private void recordSale() {
        Product selected = (Product) productCombo.getSelectedItem();
        int productId = (selected == null) ? 0 : selected.getId();   // 0 = "no product"

        try {
            transactionService.sellProduct(productId, dateField.getText(),
                quantityField.getText(), customerField.getText());

            Product updated = productService.findById(productId);
            JOptionPane.showMessageDialog(this,
                "Sale recorded.\nRemaining stock of " + updated.getName()
                + ": " + updated.getQuantity(),
                "Success", JOptionPane.INFORMATION_MESSAGE);

            quantityField.setText("");
            customerField.setText("");
            refresh();   // reload so the stock label shows the new number

        } catch (IllegalArgumentException e) {
            // Oversell, bad number, bad date, no product selected...
            JOptionPane.showMessageDialog(this, e.getMessage(),
                "Cannot record sale", JOptionPane.WARNING_MESSAGE);
        } catch (SQLException e) {
            showDatabaseError(e);
        }
    }

    private void showDatabaseError(SQLException e) {
        JOptionPane.showMessageDialog(this,
            "A database error occurred:\n" + e.getMessage(),
            "Database error", JOptionPane.ERROR_MESSAGE);
    }
}