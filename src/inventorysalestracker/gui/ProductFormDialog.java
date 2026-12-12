package inventorysalestracker.gui;

import inventorysalestracker.model.Product;
import inventorysalestracker.service.ProductService;
import inventorysalestracker.util.ImageHelper;
import java.awt.BorderLayout;
import java.awt.Dialog;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.Window;
import java.io.File;
import java.io.IOException;
import java.sql.SQLException;
import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.filechooser.FileNameExtensionFilter;

public class ProductFormDialog extends JDialog {

    private final ProductService productService;
    private final Product productToEdit;   // null means "adding a new product"
    private boolean saved = false;

    private String imageName = "";         // stored photo file name ("" = no photo)
    private final JLabel photoPreview = new JLabel("No photo", SwingConstants.CENTER);

    private final JTextField nameField = new JTextField(20);
    private final JTextField categoryField = new JTextField(20);
    private final JTextField priceField = new JTextField(20);
    private final JTextField quantityField = new JTextField(20);
    private final JTextField reorderField = new JTextField(20);

    public ProductFormDialog(Window owner, ProductService productService, Product productToEdit) {
        super(owner, productToEdit == null ? "Add Product" : "Edit Product",
              Dialog.ModalityType.APPLICATION_MODAL);

        this.productService = productService;
        this.productToEdit = productToEdit;

        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));

        add(createPhotoPanel(), BorderLayout.WEST);
        add(createFormPanel(), BorderLayout.CENTER);
        add(createButtonPanel(), BorderLayout.SOUTH);

        // When editing, show the current values in the boxes
        if (productToEdit != null) {
            nameField.setText(productToEdit.getName());
            categoryField.setText(productToEdit.getCategory());
            priceField.setText(String.valueOf(productToEdit.getPrice()));
            quantityField.setText(String.valueOf(productToEdit.getQuantity()));
            reorderField.setText(String.valueOf(productToEdit.getReorderLevel()));
            imageName = productToEdit.getImageName();
        }
        showPhoto();

        Design.applyTo(getContentPane());   // give the pop-up the same look
        pack();
        setResizable(false);
        setLocationRelativeTo(owner);
    }

    // The main window reads this after the dialog closes
    public boolean isSaved() {
        return saved;
    }

    // ---------- Building the form ----------

    private JPanel createPhotoPanel() {
        JPanel panel = new JPanel(new BorderLayout(0, 8));
        panel.setBorder(BorderFactory.createEmptyBorder(15, 15, 5, 0));

        photoPreview.setPreferredSize(new Dimension(160, 160));
        photoPreview.setBorder(BorderFactory.createLineBorder(Design.BORDER));

        JButton chooseButton = new JButton("Choose Photo...");
        JButton removeButton = new JButton("Remove Photo");
        chooseButton.addActionListener(e -> chooseImage());
        removeButton.addActionListener(e -> {
            imageName = "";
            showPhoto();
        });

        JPanel buttons = new JPanel(new GridLayout(2, 1, 0, 6));
        buttons.add(chooseButton);
        buttons.add(removeButton);

        panel.add(photoPreview, BorderLayout.CENTER);
        panel.add(buttons, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel createFormPanel() {
        JPanel panel = new JPanel(new GridLayout(5, 2, 8, 8));
        panel.setBorder(BorderFactory.createEmptyBorder(15, 15, 5, 15));

        panel.add(new JLabel("Product name:"));
        panel.add(nameField);
        panel.add(new JLabel("Category:"));
        panel.add(categoryField);
        panel.add(new JLabel("Price:"));
        panel.add(priceField);
        panel.add(new JLabel("Quantity in stock:"));
        panel.add(quantityField);
        panel.add(new JLabel("Reorder level:"));
        panel.add(reorderField);
        return panel;
    }

    private JPanel createButtonPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton saveButton = new JButton("Save");
        JButton cancelButton = new JButton("Cancel");

        saveButton.addActionListener(e -> saveProduct());
        cancelButton.addActionListener(e -> dispose());   // close without saving

        panel.add(saveButton);
        panel.add(cancelButton);
        return panel;
    }

    // ---------- Photo handling ----------

    // Shows the current photo in the preview box, or "No photo"
    private void showPhoto() {
        ImageIcon icon = ImageHelper.loadScaledIcon(imageName, 150, 150);
        if (icon == null) {
            photoPreview.setIcon(null);
            photoPreview.setText("No photo");
        } else {
            photoPreview.setIcon(icon);
            photoPreview.setText("");
        }
    }

    // Lets the user pick a picture file, copies it into product_images
    private void chooseImage() {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Choose a product photo");
        chooser.setFileFilter(new FileNameExtensionFilter(
            "Images (png, jpg, jpeg, gif)", "png", "jpg", "jpeg", "gif"));

        if (chooser.showOpenDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;   // user pressed Cancel
        }

        File file = chooser.getSelectedFile();
        if (!ImageHelper.isReadableImage(file)) {
            JOptionPane.showMessageDialog(this,
                "That file could not be read as a picture.\nPlease choose a PNG, JPG, or GIF.",
                "Invalid photo", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            imageName = ImageHelper.copyToImageFolder(file);
            showPhoto();
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this,
                "The photo could not be copied:\n" + e.getMessage(),
                "File error", JOptionPane.ERROR_MESSAGE);
        }
    }

    // ---------- Saving ----------

    private void saveProduct() {
        try {
            if (productToEdit == null) {
                productService.addProduct(
                    nameField.getText(), categoryField.getText(), priceField.getText(),
                    quantityField.getText(), reorderField.getText(), imageName);
            } else {
                productService.updateProduct(productToEdit.getId(),
                    nameField.getText(), categoryField.getText(), priceField.getText(),
                    quantityField.getText(), reorderField.getText(), imageName);
            }
            saved = true;
            dispose();

        } catch (IllegalArgumentException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(),
                "Invalid input", JOptionPane.WARNING_MESSAGE);
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this,
                "A database error occurred:\n" + e.getMessage(),
                "Database error", JOptionPane.ERROR_MESSAGE);
        }
    }
}