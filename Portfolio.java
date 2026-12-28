import java.util.*;

/** Cash, holdings, transaction log and value history. */
public class Portfolio {
    public static final double STARTING_CASH = 10_000;

    private double cash = STARTING_CASH;
    private final Map<String, Integer> quantities = new TreeMap<>();
    private final Map<String, Double> averageCosts = new HashMap<>();
    private final List<Transaction> transactions = new ArrayList<>();
    private final Map<Integer, Double> history = new TreeMap<>();

    public double getCash() { return cash; }
    public void setCash(double cash) { this.cash = cash; }
    public Map<String, Integer> getQuantities() { return quantities; }
    public double getAverageCost(String symbol) { return averageCosts.getOrDefault(symbol, 0.0); }
    public List<Transaction> getTransactions() { return transactions; }
    public Map<Integer, Double> getHistory() { return history; }

    public void setHolding(String symbol, int quantity, double averageCost) {
        quantities.put(symbol, quantity);
        averageCosts.put(symbol, averageCost);
    }

    public void buy(Stock stock, int quantity, int day) {
        if (quantity <= 0) throw new IllegalArgumentException("Quantity must be positive.");
        double cost = stock.getPrice() * quantity;
        if (cost > cash) throw new IllegalArgumentException("Not enough cash.");
        String symbol = stock.getSymbol();
        int owned = quantities.getOrDefault(symbol, 0);
        double average = (getAverageCost(symbol) * owned + cost) / (owned + quantity);
        cash -= cost;
        setHolding(symbol, owned + quantity, average);
        transactions.add(new Transaction(day, Transaction.Type.BUY, symbol, quantity, stock.getPrice()));
    }

    public void sell(Stock stock, int quantity, int day) {
        if (quantity <= 0) throw new IllegalArgumentException("Quantity must be positive.");
        String symbol = stock.getSymbol();
        int owned = quantities.getOrDefault(symbol, 0);
        if (quantity > owned) throw new IllegalArgumentException("You own only " + owned + " shares.");
        cash += stock.getPrice() * quantity;
        if (quantity == owned) {
            quantities.remove(symbol);
            averageCosts.remove(symbol);
        } else {
            quantities.put(symbol, owned - quantity);
        }
        transactions.add(new Transaction(day, Transaction.Type.SELL, symbol, quantity, stock.getPrice()));
    }

    public double totalValue(Market market) {
        double value = cash;
        for (Map.Entry<String, Integer> e : quantities.entrySet()) {
            value += market.find(e.getKey()).getPrice() * e.getValue();
        }
        return value;
    }

    public void recordValue(Market market) {
        history.put(market.getDay(), totalValue(market));
    }
}
