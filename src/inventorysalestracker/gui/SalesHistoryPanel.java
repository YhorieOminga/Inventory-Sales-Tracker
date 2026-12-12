package inventorysalestracker.gui;

import inventorysalestracker.model.Sale;
import inventorysalestracker.service.ReportService;
import java.awt.BorderLayout;
import java.sql.SQLException;
import javax.swing.BorderFactory;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;

public class SalesHistoryPanel extends JPanel implements Refreshable {

    private final ReportService reportService = new ReportService();
    private final DefaultTableModel tableModel;

    public SalesHistoryPanel() {
        setLayout(new BorderLayout());
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        String[] columns = {"Date", "Product", "Quantity", "Customer", "Price", "Total"};

        // Read-only table, same idea as the Products table
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        JTable table = new JTable(tableModel);
        table.getTableHeader().setReorderingAllowed(false);
        table.setDefaultRenderer(Object.class, new Design.PaddedCellRenderer());

        add(new JScrollPane(table), BorderLayout.CENTER);
        refresh();
    }

    @Override
    public void refresh() {
        try {
            tableModel.setRowCount(0);   // clear old rows
            for (Sale sale : reportService.getSalesHistory()) {
                String customer = sale.getCustomerName().isEmpty() ? "-" : sale.getCustomerName();
                tableModel.addRow(new Object[]{
                    sale.getDate().toString(),
                    sale.getProductName(),
                    sale.getQuantity(),
                    customer,
                    String.format("%.2f", sale.getUnitPrice()),
                    String.format("%.2f", sale.getTotal())
                });
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this,
                "A database error occurred:\n" + e.getMessage(),
                "Database error", JOptionPane.ERROR_MESSAGE);
        }
    }
}