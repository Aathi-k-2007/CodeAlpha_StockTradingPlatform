/** A tradable stock with a current and previous price. */
public class Stock {
    private final String symbol;
    private final String company;
    private double price;
    private double previousPrice;

    public Stock(String symbol, String company, double price) {
        this.symbol = symbol;
        this.company = company;
        this.price = price;
        this.previousPrice = price;
    }

    public String getSymbol() { return symbol; }
    public String getCompany() { return company; }
    public double getPrice() { return price; }

    public double getChangePercent() {
        return (price - previousPrice) / previousPrice * 100;
    }

    public void updatePrice(double newPrice) {
        previousPrice = price;
        price = Math.max(1, Math.round(newPrice * 100) / 100.0);
    }

    public void restore(double price, double previousPrice) {
        this.price = price;
        this.previousPrice = previousPrice;
    }

    public double getPreviousPrice() { return previousPrice; }
}
