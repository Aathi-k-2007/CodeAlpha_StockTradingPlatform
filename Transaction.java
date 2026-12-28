/** One completed buy or sell order. */
public record Transaction(int day, Type type, String symbol, int quantity, double price) {
    public enum Type { BUY, SELL }

    public double total() { return quantity * price; }
}
