package inventorysalestracker.service;

import inventorysalestracker.model.BestSeller;
import inventorysalestracker.model.SalesSummary;
import inventorysalestracker.dao.TransactionDAO;
import inventorysalestracker.dao.TransactionDAOImpl;
import inventorysalestracker.model.Sale;
import java.sql.SQLException;
import java.util.ArrayList;

public class ReportService {

    private final TransactionDAO transactionDAO = new TransactionDAOImpl();

    // Total number of sales recorded
    public int getTotalNumberOfSales() throws SQLException {
        return transactionDAO.getAllSales().size();
    }

    // Total number of items sold
    public int getTotalQuantitySold() throws SQLException {
        int total = 0;
        for (Sale sale : transactionDAO.getAllSales()) {
            total = total + sale.getQuantity();
        }
        return total;
    }

    // Total money earned (sum of price x quantity for every sale)
        public double getTotalRevenue() throws SQLException {
        double total = 0;
        for (Sale sale : transactionDAO.getAllSales()) {
            total = total + sale.getTotal();
        }
        return total;
    } 

    // The list of all sales, newest first (used by the Sales History screen)
    public ArrayList<Sale> getSalesHistory() throws SQLException {
        return transactionDAO.getAllSales();
    }

        public ArrayList<SalesSummary> getSalesSummary(boolean byMonth) throws SQLException {
        return transactionDAO.getSalesSummary(byMonth);
    }

    public ArrayList<BestSeller> getBestSellers() throws SQLException {
        return transactionDAO.getBestSellers();
    }

} 