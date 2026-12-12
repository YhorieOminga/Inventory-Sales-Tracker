package inventorysalestracker.gui;

import inventorysalestracker.model.BestSeller;
import inventorysalestracker.model.Product;
import inventorysalestracker.model.SalesSummary;
import inventorysalestracker.service.ProductService;
import inventorysalestracker.service.ReportService;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.GridLayout;
import java.sql.SQLException;
import java.util.ArrayList;
import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.ScrollPaneConstants;
import javax.swing.SwingConstants;

public class DashboardPanel extends JPanel implements Refreshable {

    // Card colors (change these numbers to change the look)
    private static final Color BLUE = new Color(59, 130, 246);
    private static final Color GREEN = new Color(34, 197, 94);
    private static final Color AMBER = new Color(234, 179, 8);
    private static final Color PURPLE = new Color(168, 85, 247);

    // Each list shows at most this many lines
    private static final int MAX_LINES = 5;

    private final ReportService reportService = new ReportService();
    private final ProductService productService = new ProductService();

    // The numbers inside the four colored cards
    private final JLabel totalProductsLabel = new JLabel("0", SwingConstants.CENTER);
    private final JLabel totalSalesLabel = new JLabel("0", SwingConstants.CENTER);
    private final JLabel itemsSoldLabel = new JLabel("0", SwingConstants.CENTER);
    private final JLabel revenueLabel = new JLabel("0.00", SwingConstants.CENTER);

    // The lists inside the white cards
    private final JPanel outOfStockList = createListPanel();
    private final JPanel lowStockList = createListPanel();
    private final JPanel bestSellerList = createListPanel();
    private final JPanel summaryList = createListPanel();

    private final JComboBox<String> periodCombo = new JComboBox<>(new String[]{"Day", "Month"});

    public DashboardPanel() {
        setLayout(new BorderLayout());

        // Everything sits in one page, inside a scroll area for small windows
        JPanel page = new JPanel(new BorderLayout(0, 16));
        page.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        page.add(createStatCards(), BorderLayout.NORTH);

        JPanel body = new JPanel(new BorderLayout(0, 16));
        body.add(createListCards(), BorderLayout.NORTH);
        body.add(createSummaryCard(), BorderLayout.CENTER);
        page.add(body, BorderLayout.CENTER);

        JScrollPane scroll = new JScrollPane(page);
        scroll.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        add(scroll, BorderLayout.CENTER);

        periodCombo.addActionListener(e -> reloadSummary());

        refresh();
    }

    // ---------- Building the screen ----------

    // Row 1: four colored number cards
    private JPanel createStatCards() {
        JPanel row = new JPanel(new GridLayout(1, 4, 16, 0));
        row.add(createStatCard("Total Products", totalProductsLabel, BLUE));
        row.add(createStatCard("Total Sales", totalSalesLabel, GREEN));
        row.add(createStatCard("Items Sold", itemsSoldLabel, AMBER));
        row.add(createStatCard("Revenue", revenueLabel, PURPLE));
        return row;
    }

    private JPanel createStatCard(String title, JLabel valueLabel, Color color) {
        JPanel card = new JPanel(new BorderLayout(0, 4));
        card.setBackground(color);
        card.setBorder(BorderFactory.createEmptyBorder(18, 16, 18, 16));

        JLabel titleLabel = new JLabel(title, SwingConstants.CENTER);
        titleLabel.setFont(Design.FONT_BOLD);
        titleLabel.setForeground(Color.WHITE);

        valueLabel.setFont(Design.FONT_BIG);
        valueLabel.setForeground(Color.WHITE);

        card.add(titleLabel, BorderLayout.NORTH);
        card.add(valueLabel, BorderLayout.CENTER);
        return card;
    }

    // Row 2: three white cards with short lists
    private JPanel createListCards() {
        JPanel row = new JPanel(new GridLayout(1, 3, 16, 0));
        row.add(createInfoCard("Out of Stock Products", outOfStockList));
        row.add(createInfoCard("Low Stock Products", lowStockList));
        row.add(createInfoCard("Best-Selling Products", bestSellerList));
        return row;
    }

    private JPanel createInfoCard(String title, JPanel list) {
        JPanel card = new JPanel(new BorderLayout(0, 8));
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(Design.BORDER),
            BorderFactory.createEmptyBorder(14, 16, 14, 16)));

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(Design.FONT_BOLD.deriveFont(15f));

        card.add(titleLabel, BorderLayout.NORTH);
        card.add(list, BorderLayout.CENTER);
        return card;
    }

    // Row 3: the sales summary, with the Day/Month dropdown at the top right
    private JPanel createSummaryCard() {
        JPanel card = new JPanel(new BorderLayout(0, 8));
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(Design.BORDER),
            BorderFactory.createEmptyBorder(14, 16, 14, 16)));

        JLabel titleLabel = new JLabel("Sales Summary");
        titleLabel.setFont(Design.FONT_BOLD.deriveFont(15f));

        JPanel header = new JPanel(new BorderLayout());
        header.add(titleLabel, BorderLayout.WEST);
        header.add(periodCombo, BorderLayout.EAST);

        card.add(header, BorderLayout.NORTH);
        card.add(summaryList, BorderLayout.CENTER);
        return card;
    }

    // An empty panel that stacks labels top to bottom
    private JPanel createListPanel() {
        JPanel list = new JPanel();
        list.setLayout(new BoxLayout(list, BoxLayout.Y_AXIS));
        return list;
    }

    // ---------- Loading data ----------

    @Override
    public void refresh() {
        try {
            loadCards();
            loadLists();
            loadSummary();
        } catch (SQLException e) {
            showDatabaseError(e);
        }
    }

    private void loadCards() throws SQLException {
        totalProductsLabel.setText(String.valueOf(productService.getAllProducts().size()));
        totalSalesLabel.setText(String.valueOf(reportService.getTotalNumberOfSales()));
        itemsSoldLabel.setText(String.valueOf(reportService.getTotalQuantitySold()));
        revenueLabel.setText(String.format("\u20B1%,.2f", reportService.getTotalRevenue()));
    }

    private void loadLists() throws SQLException {
        // Out of stock: quantity is 0
        ArrayList<String> outLines = new ArrayList<>();
        for (Product p : productService.getOutOfStockProducts()) {
            outLines.add(line(p.getName(), "", p.getCategory()));
        }
        fillList(outOfStockList, outLines, "No products are out of stock.");

        // Low stock: still has some left, but at or below the reorder level
        ArrayList<String> lowLines = new ArrayList<>();
        for (Product p : productService.getLowStockProducts()) {
            lowLines.add(line(p.getName(), " - " + p.getQuantity() + " left", p.getCategory()));
        }
        fillList(lowStockList, lowLines, "No products are running low.");

        // Best sellers: the top 3
        ArrayList<String> bestLines = new ArrayList<>();
        ArrayList<BestSeller> bestSellers = reportService.getBestSellers();
        for (int i = 0; i < bestSellers.size() && i < 3; i++) {
            BestSeller b = bestSellers.get(i);
            bestLines.add("<html><b>" + (i + 1) + ".</b> " + escape(b.getProductName())
                + " - " + b.getQuantitySold() + " sold</html>");
        }
        fillList(bestSellerList, bestLines, "No sales yet.");
    }

    private void loadSummary() throws SQLException {
        boolean byMonth = periodCombo.getSelectedItem().equals("Month");

        ArrayList<String> lines = new ArrayList<>();
        for (SalesSummary s : reportService.getSalesSummary(byMonth)) {
            lines.add("<html><b>" + s.getPeriod() + "</b> - "
                + s.getNumberOfSales() + " sale(s), "
                + s.getQuantitySold() + " item(s), \u20B1"
                + String.format("%,.2f", s.getRevenue()) + "</html>");
        }
        fillList(summaryList, lines, "No sales yet.");
    }

    // Called only when the Day/Month dropdown changes
    private void reloadSummary() {
        try {
            loadSummary();
        } catch (SQLException e) {
            showDatabaseError(e);
        }
    }

    // ---------- Helpers ----------

    // Clears a list and fills it with one label per line (max 5, then "and N more")
    private void fillList(JPanel list, ArrayList<String> lines, String emptyText) {
        list.removeAll();

        if (lines.isEmpty()) {
            JLabel empty = new JLabel(emptyText);
            empty.setForeground(Design.TEXT_SUBDUED);
            list.add(empty);
        } else {
            for (int i = 0; i < lines.size() && i < MAX_LINES; i++) {
                JLabel label = new JLabel(lines.get(i));
                label.setBorder(BorderFactory.createEmptyBorder(3, 0, 3, 0));
                list.add(label);
            }
            if (lines.size() > MAX_LINES) {
                JLabel more = new JLabel("...and " + (lines.size() - MAX_LINES) + " more");
                more.setForeground(Design.TEXT_SUBDUED);
                more.setBorder(BorderFactory.createEmptyBorder(3, 0, 3, 0));
                list.add(more);
            }
        }
        list.revalidate();   // recalculate the layout
        list.repaint();      // redraw
    }

    // "Monitor - 3 left (Electronic)" with the name in bold and the category in gray
    private String line(String name, String detail, String category) {
        return "<html><b>" + escape(name) + "</b>" + detail
            + " <font color='#777777'>(" + escape(category) + ")</font></html>";
    }

    // Labels that start with <html> treat < and & as code, so we neutralize them
    private String escape(String text) {
        return text.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }

    private void showDatabaseError(SQLException e) {
        JOptionPane.showMessageDialog(this,
            "A database error occurred:\n" + e.getMessage(),
            "Database error", JOptionPane.ERROR_MESSAGE);
    }
}