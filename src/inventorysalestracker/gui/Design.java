package inventorysalestracker.gui;

import javax.swing.Icon;
import java.awt.Color;
import java.awt.Component;
import java.awt.Container;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.UIManager;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;

public class Design {

    // ---------- Colors ----------
    public static final Color TOP_BAR = new Color(26, 26, 26);
    public static final Color SIDEBAR = new Color(235, 235, 235);
    public static final Color BACKGROUND = new Color(241, 241, 241);
    public static final Color SURFACE = Color.WHITE;
    public static final Color BORDER = new Color(227, 227, 227);
    public static final Color BORDER_DARK = new Color(138, 138, 138);
    public static final Color TEXT = new Color(48, 48, 48);
    public static final Color TEXT_SUBDUED = new Color(97, 97, 97);
    public static final Color PRIMARY = new Color(48, 48, 48);
    public static final Color HEADER_BG = new Color(247, 247, 247);
    public static final Color SELECTED_ROW = new Color(235, 235, 235);

    // ---------- Fonts ----------
    public static final Font FONT_NORMAL = new Font("Segoe UI", Font.PLAIN, 13);
    public static final Font FONT_BOLD = new Font("Segoe UI", Font.BOLD, 13);
    public static final Font FONT_TITLE = new Font("Segoe UI", Font.BOLD, 20);
    public static final Font FONT_BIG = new Font("Segoe UI", Font.BOLD, 26);

    // Call ONCE, before any window is created. Sets the default look of Swing.
    public static void setup() {
        String[] fontKeys = {"Label.font", "Button.font", "TextField.font", "ComboBox.font",
            "List.font", "Table.font", "OptionPane.messageFont", "OptionPane.buttonFont"};
        for (String key : fontKeys) {
            UIManager.put(key, FONT_NORMAL);
        }
        UIManager.put("TableHeader.font", FONT_BOLD);
        UIManager.put("TitledBorder.font", FONT_BOLD);

        UIManager.put("Panel.background", SURFACE);
        UIManager.put("OptionPane.background", SURFACE);
        UIManager.put("Label.foreground", TEXT);
        UIManager.put("TitledBorder.titleColor", TEXT);
        UIManager.put("TableHeader.cellBorder", BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER),
            BorderFactory.createEmptyBorder(0, 12, 0, 12)));
    }

    // Restyles every button, text box, dropdown, and table inside a container.
    public static void applyTo(Container container) {
        for (Component child : container.getComponents()) {
            if (child instanceof JButton) {
                styleButton((JButton) child);
            } else if (child instanceof JTextField) {
                styleTextField((JTextField) child);
            } else if (child instanceof JComboBox) {
                child.setBackground(SURFACE);
                child.setFont(FONT_NORMAL);
            } else if (child instanceof JScrollPane) {
                styleScrollPane((JScrollPane) child);
            } else if (child instanceof JPanel) {
                JPanel panel = (JPanel) child;
                if (panel.getBorder() instanceof TitledBorder) {
                    TitledBorder old = (TitledBorder) panel.getBorder();
                    panel.setBorder(BorderFactory.createTitledBorder(
                        BorderFactory.createLineBorder(BORDER), old.getTitle()));
                }
                applyTo(panel);   // go inside the panel too
            }
        }
    }

    // Buttons starting with these words are the main (black) action buttons
    private static boolean isPrimaryButton(String text) {
        return text.startsWith("Add") || text.startsWith("Record") || text.startsWith("Save");
    }

    private static void styleButton(JButton button) {
        button.setFocusPainted(false);
        button.setContentAreaFilled(false);
        button.setOpaque(true);
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        if (isPrimaryButton(button.getText())) {
            button.setFont(FONT_BOLD);
            button.setBackground(PRIMARY);
            button.setForeground(Color.WHITE);
            button.setBorder(BorderFactory.createEmptyBorder(8, 16, 8, 16));
        } else {
            button.setFont(FONT_NORMAL);
            button.setBackground(SURFACE);
            button.setForeground(TEXT);
            button.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_DARK),
                BorderFactory.createEmptyBorder(7, 15, 7, 15)));
        }
    }

    private static void styleTextField(JTextField field) {
        field.setFont(FONT_NORMAL);
        field.setBackground(SURFACE);
        field.setForeground(TEXT);
        field.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER_DARK),
            BorderFactory.createEmptyBorder(5, 8, 5, 8)));
    }

    private static void styleScrollPane(JScrollPane scroll) {
        scroll.setBorder(BorderFactory.createLineBorder(BORDER));
        scroll.getViewport().setBackground(SURFACE);

        Component view = scroll.getViewport().getView();
        if (view instanceof JTable) {
            styleTable((JTable) view);
        }
    }

    private static void styleTable(JTable table) {
        table.setRowHeight(36);
        table.setShowVerticalLines(false);
        table.setShowHorizontalLines(true);
        table.setGridColor(BORDER);
        table.setIntercellSpacing(new Dimension(0, 1));
        table.setSelectionBackground(SELECTED_ROW);
        table.setSelectionForeground(TEXT);
        table.setFillsViewportHeight(true);

        JTableHeader header = table.getTableHeader();
        header.setBackground(HEADER_BG);
        header.setForeground(TEXT_SUBDUED);
        header.setPreferredSize(new Dimension(0, 36));
        if (header.getDefaultRenderer() instanceof DefaultTableCellRenderer) {
            ((DefaultTableCellRenderer) header.getDefaultRenderer())
                .setHorizontalAlignment(JLabel.LEFT);
        }
    }

    // A table cell painter that adds left/right padding and removes the focus box
    public static class PaddedCellRenderer extends DefaultTableCellRenderer {
        @Override
        
        // Decides what a cell shows: a picture if the value is an Icon, otherwise text
        protected void setValue(Object value) {
            if (value instanceof Icon) {
                setIcon((Icon) value);
                setText("");
                setHorizontalAlignment(CENTER);
            } else {
                setIcon(null);          // renderers are reused, so clear any old picture
                setHorizontalAlignment(LEFT);
                super.setValue(value);
            }
        }
        
        public Component getTableCellRendererComponent(JTable table, Object value,
                boolean isSelected, boolean hasFocus, int row, int column) {
            super.getTableCellRendererComponent(table, value, isSelected, false, row, column);
            setBorder(BorderFactory.createEmptyBorder(0, 12, 0, 12));
            return this;
        }
    }
}