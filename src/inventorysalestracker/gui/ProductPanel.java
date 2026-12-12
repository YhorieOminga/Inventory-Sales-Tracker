package inventorysalestracker.gui;

import inventorysalestracker.util.ImageHelper;
import javax.swing.ImageIcon;
import inventorysalestracker.model.Product;
import inventorysalestracker.service.ProductService;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.FlowLayout;
import java.sql.SQLException;
import java.util.ArrayList;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;

public class ProductPanel extends JPanel implements Refreshable {

    private static final String ALL_CATEGORIES = "All Categories";

    private final ProductService productService = new ProductService();

    // The products currently shown in the table (row 0 of the table = index 0 of this list)
    private ArrayList<Product> shownProducts = new ArrayList<>();

    // Used to stop the category dropdown from reloading the table while we refill it
    private boolean loadingCategories = false;

    private JTextField searchField;
    private JComboBox<String> categoryCombo;
    private JTable table;
    private DefaultTableModel tableModel;

    public ProductPanel() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        add(createTopPanel(), BorderLayout.NORTH);
        add(createTablePanel(), BorderLayout.CENTER);
        add(createBottomPanel(), BorderLayout.SOUTH);

        refreshCategories();
        loadProducts();
    }

    // ---------- Building the screen ----------

    private JPanel createTopPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT));

        searchField = new JTextField(15);
        JButton searchButton = new JButton("Search");
        categoryCombo = new JComboBox<>();
        JButton clearButton = new JButton("Clear");

        searchButton.addActionListener(e -> loadProducts());
        searchField.addActionListener(e -> loadProducts());   // pressing Enter also searches
        categoryCombo.addActionListener(e -> {
            if (!loadingCategories) {
                loadProducts();
            }
        });
        clearButton.addActionListener(e -> {
            searchField.setText("");
            categoryCombo.setSelectedIndex(0);
            loadProducts();
        });

        panel.add(new JLabel("Search name:"));
        panel.add(searchField);
        panel.add(searchButton);
        panel.add(new JLabel("Category:"));
        panel.add(categoryCombo);
        panel.add(clearButton);
        return panel;
    }

    private JScrollPane createTablePanel() {
        String[] columns = {"Photo", "ID", "Name", "Category", "Price", "Quantity", "Reorder Level", "Status"};

        // The table is read-only: the user changes data through the Edit form instead
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
            
            // Column 0 holds pictures, so the table must treat it as an icon column
            @Override
            public Class<?> getColumnClass(int columnIndex) {
                if (columnIndex == 0) {
                    return ImageIcon.class;
                }
                return Object.class;
            }
        };

        table = new JTable(tableModel);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setRowHeight(24);
        table.getTableHeader().setReorderingAllowed(false);
        table.setDefaultRenderer(Object.class, new LowStockRenderer());
        table.setDefaultRenderer(ImageIcon.class, new LowStockRenderer());   // same red rows for the photo cell
        table.getColumnModel().getColumn(0).setPreferredWidth(60);
        table.getColumnModel().getColumn(0).setMaxWidth(60);

        return new JScrollPane(table);
    }

    private JPanel createBottomPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT));

        JButton addButton = new JButton("Add Product");
        JButton editButton = new JButton("Edit Selected");
        JButton deleteButton = new JButton("Delete Selected");

        addButton.addActionListener(e -> addProduct());
        editButton.addActionListener(e -> editProduct());
        deleteButton.addActionListener(e -> deleteProduct());

        JLabel legend = new JLabel("   Red rows = low stock (quantity <= reorder level)");
        legend.setForeground(Color.RED.darker());

        panel.add(addButton);
        panel.add(editButton);
        panel.add(deleteButton);
        panel.add(legend);
        return panel;
    }

    // ---------- Loading data ----------

    // Refills the category dropdown from the database
    private void refreshCategories() {
        try {
            String previous = (String) categoryCombo.getSelectedItem();

            loadingCategories = true;
            categoryCombo.removeAllItems();
            categoryCombo.addItem(ALL_CATEGORIES);
            for (String category : productService.getCategories()) {
                categoryCombo.addItem(category);
            }
            if (previous != null) {
                categoryCombo.setSelectedItem(previous);
            }
        } catch (SQLException e) {
            showDatabaseError(e);
        } finally {
            loadingCategories = false;
        }
    }

    // Reads the search box and dropdown, asks the service, and refills the table
    private void loadProducts() {
        String keyword = searchField.getText();
        String category = (String) categoryCombo.getSelectedItem();
        if (category == null || category.equals(ALL_CATEGORIES)) {
            category = "";   // empty means "no category filter"
        }

        try {
            shownProducts = productService.searchProducts(keyword, category);

            tableModel.setRowCount(0);   // remove old rows
            for (Product p : shownProducts) {
                tableModel.addRow(new Object[]{
                    ImageHelper.loadScaledIcon(p.getImageName(), 30, 30),
                    p.getId(),
                    p.getName(),
                    p.getCategory(),
                    String.format("%.2f", p.getPrice()),
                    p.getQuantity(),
                    p.getReorderLevel(),
                    p.getQuantity() == 0 ? "OUT OF STOCK" : (p.isLowStock() ? "LOW STOCK" : "OK")
                });
            }
        } catch (SQLException e) {
            showDatabaseError(e);
        }
    }

    // Called by MainFrame whenever the Products tab is opened
    public void refresh() {
        refreshCategories();
        loadProducts();
    }
    
    // ---------- Button actions ----------

    private void addProduct() {
        ProductFormDialog dialog =
            new ProductFormDialog(SwingUtilities.getWindowAncestor(this), productService, null);
        dialog.setVisible(true);   // the code pauses here until the dialog closes

        if (dialog.isSaved()) {
            refreshCategories();
            loadProducts();
        }
    }

    private void editProduct() {
        Product selected = getSelectedProduct();
        if (selected == null) {
            return;
        }
        ProductFormDialog dialog =
            new ProductFormDialog(SwingUtilities.getWindowAncestor(this), productService, selected);
        dialog.setVisible(true);

        if (dialog.isSaved()) {
            refreshCategories();
            loadProducts();
        }
    }

    private void deleteProduct() {
        Product selected = getSelectedProduct();
        if (selected == null) {
            return;
        }

        int choice = JOptionPane.showConfirmDialog(this,
            "Delete \"" + selected.getName() + "\"?",
            "Confirm delete", JOptionPane.YES_NO_OPTION);

        if (choice == JOptionPane.YES_OPTION) {
            try {
                productService.deleteProduct(selected.getId());
                refreshCategories();
                loadProducts();
            } catch (IllegalArgumentException e) {
                JOptionPane.showMessageDialog(this, e.getMessage(),
                    "Cannot delete", JOptionPane.WARNING_MESSAGE);
            } catch (SQLException e) {
                showDatabaseError(e);
            }
        }
    }

    // ---------- Helpers ----------

    // Returns the highlighted product, or null (after showing a message) if none is selected
    private Product getSelectedProduct() {
        int row = table.getSelectedRow();   // -1 means nothing is selected
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Please select a product first.",
                "No product selected", JOptionPane.WARNING_MESSAGE);
            return null;
        }
        return shownProducts.get(row);
    }

    private void showDatabaseError(SQLException e) {
        JOptionPane.showMessageDialog(this,
            "A database error occurred:\n" + e.getMessage(),
            "Database error", JOptionPane.ERROR_MESSAGE);
    }

    // ---------- Low-stock highlighting ----------

    // An inner class: it decides how each table cell is painted
    private class LowStockRenderer extends Design.PaddedCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                boolean isSelected, boolean hasFocus, int row, int column) {

            // Let Java prepare the normal cell first
            Component cell = super.getTableCellRendererComponent(
                table, value, isSelected, hasFocus, row, column);

            // Keep the normal blue selection color for the selected row
            if (!isSelected) {
                if (row < shownProducts.size() && shownProducts.get(row).isLowStock()) {
                    cell.setBackground(new Color(255, 205, 205));   // light red
                    cell.setForeground(new Color(150, 0, 0));       // dark red text
                } else {
                    cell.setBackground(Color.WHITE);
                    cell.setForeground(Color.BLACK);
                }
            }
            return cell;
        }
    }
}