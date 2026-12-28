import java.util.*;

/** Holds the listed stocks and simulates daily price movement. */
public class Market {
    private final Map<String, Stock> stocks = new LinkedHashMap<>();
    private final Random random = new Random();
    private int day = 1;

    public Market() {
        add(new Stock("AAPL", "Apple", 200));
        add(new Stock("GOOG", "Alphabet", 170));
        add(new Stock("MSFT", "Microsoft", 420));
        add(new Stock("AMZN", "Amazon", 185));
        add(new Stock("TSLA", "Tesla", 250));
    }

    private void add(Stock s) { stocks.put(s.getSymbol(), s); }

    public Stock find(String symbol) { return stocks.get(symbol.toUpperCase(Locale.ROOT)); }
    public Collection<Stock> getStocks() { return stocks.values(); }
    public int getDay() { return day; }
    public void setDay(int day) { this.day = day; }

    /** Moves each price randomly by up to 5% up or down. */
    public void nextDay() {
        day++;
        for (Stock s : stocks.values()) {
            double change = (random.nextDouble() * 10 - 5) / 100;
            s.updatePrice(s.getPrice() * (1 + change));
        }
    }

    public void display() {
        System.out.println("\nMarket data - Day " + day + " (simulated prices)");
        System.out.printf("%-8s %-12s %10s %9s%n", "Symbol", "Company", "Price", "Change");
        for (Stock s : stocks.values()) {
            System.out.printf("%-8s %-12s %10.2f %+8.2f%%%n",
                    s.getSymbol(), s.getCompany(), s.getPrice(), s.getChangePercent());
        }
    }
}
