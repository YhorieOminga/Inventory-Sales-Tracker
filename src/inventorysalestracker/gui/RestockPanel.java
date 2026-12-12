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

public class RestockPanel extends JPanel implements Refreshable {

    private final ProductService productService = new ProductService();
    private final TransactionService transactionService = new TransactionService();

    private final JComboBox<Product> productCombo = new JComboBox<>();
    private final JLabel stockLabel = new JLabel("-");
    private final JTextField dateField = new JTextField(LocalDate.now().toString());
    private final JTextField quantityField = new JTextField();
    private final JTextField noteField = new JTextField();

    public RestockPanel() {
        setLayout(new BorderLayout());
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        add(createFormPanel(), BorderLayout.NORTH);

        productCombo.addActionListener(e -> showSelectedProductInfo());

        refresh();
    }

    private JPanel createFormPanel() {
        JPanel form = new JPanel(new GridLayout(5, 2, 8, 8));
        form.setBorder(BorderFactory.createTitledBorder("Record a Restock"));

        form.add(new JLabel("Product:"));
        form.add(productCombo);
        form.add(new JLabel("Current stock:"));
        form.add(stockLabel);
        form.add(new JLabel("Date (yyyy-MM-dd):"));
        form.add(dateField);
        form.add(new JLabel("Quantity received:"));
        form.add(quantityField);
        form.add(new JLabel("Note (optional):"));
        form.add(noteField);

        JButton recordButton = new JButton("Record Restock");
        recordButton.addActionListener(e -> recordRestock());

        JPanel wrapper = new JPanel(new BorderLayout(0, 10));
        wrapper.add(form, BorderLayout.CENTER);

        JPanel buttonRow = new JPanel(new FlowLayout(FlowLayout.LEFT));
        buttonRow.add(recordButton);
        wrapper.add(buttonRow, BorderLayout.SOUTH);
        return wrapper;
    }

    // Called by MainFrame whenever the Restock tab is opened
    public void refresh() {
        try {
            Product previous = (Product) productCombo.getSelectedItem();

            productCombo.removeAllItems();
            for (Product p : productService.getAllProducts()) {
                productCombo.addItem(p);
            }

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
            stockLabel.setText("-");
        } else {
            stockLabel.setText(String.valueOf(selected.getQuantity()));
        }
    }

    private void recordRestock() {
        Product selected = (Product) productCombo.getSelectedItem();
        int productId = (selected == null) ? 0 : selected.getId();

        try {
            transactionService.restockProduct(productId, dateField.getText(),
                quantityField.getText(), noteField.getText());

            Product updated = productService.findById(productId);
            JOptionPane.showMessageDialog(this,
                "Restock recorded.\nNew stock of " + updated.getName()
                + ": " + updated.getQuantity(),
                "Success", JOptionPane.INFORMATION_MESSAGE);

            quantityField.setText("");
            noteField.setText("");
            refresh();

        } catch (IllegalArgumentException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(),
                "Cannot record restock", JOptionPane.WARNING_MESSAGE);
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