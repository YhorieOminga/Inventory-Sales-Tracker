package inventorysalestracker.model;

public class SalesSummary {

    private final String period;        // "2026-11-25" (day) or "2026-11" (month)
    private final int numberOfSales;
    private final int quantitySold;
    private final double revenue;

    public SalesSummary(String period, int numberOfSales, int quantitySold, double revenue) {
        this.period = period;
        this.numberOfSales = numberOfSales;
        this.quantitySold = quantitySold;
        this.revenue = revenue;
    }

    public String getPeriod() { return period; }
    public int getNumberOfSales() { return numberOfSales; }
    public int getQuantitySold() { return quantitySold; }
    public double getRevenue() { return revenue; }
}