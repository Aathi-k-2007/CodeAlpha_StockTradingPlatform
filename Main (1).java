import java.io.IOException;
import java.util.Scanner;

/** Console menu for the Stock Trading Platform. */
public class Main {
    private static final Scanner in = new Scanner(System.in);
    private static final Market market = new Market();
    private static final Storage storage = new Storage("portfolio.txt");
    private static User user;

    public static void main(String[] args) {
        System.out.println("=== Stock Trading Platform ===");
        loadOrCreateUser();
        user.getPortfolio().recordValue(market);

        while (true) {
            System.out.println("\n1. Market data\n2. Buy\n3. Sell\n4. Portfolio");
            System.out.println("5. Transactions\n6. Performance\n7. Next day\n8. Save and exit");
            switch (prompt("Choose an option: ")) {
                case "1" -> market.display();
                case "2" -> trade(true);
                case "3" -> trade(false);
                case "4" -> showPortfolio();
                case "5" -> showTransactions();
                case "6" -> showPerformance();
                case "7" -> {
                    market.nextDay();
                    user.getPortfolio().recordValue(market);
                    market.display();
                }
                case "8" -> {
                    save();
                    return;
                }
                default -> System.out.println("Invalid option. Enter 1-8.");
            }
        }
    }

    private static String prompt(String message) {
        System.out.print(message);
        if (!in.hasNextLine()) System.exit(0);
        return in.nextLine().trim();
    }

    private static void loadOrCreateUser() {
        if (storage.exists()) {
            try {
                user = storage.load(market);
                System.out.println("Welcome back, " + user.getName() + "!");
                return;
            } catch (IOException | RuntimeException e) {
                System.out.println("Could not read portfolio.txt: " + e.getMessage());
                System.out.println("Fix or delete the file, then run again.");
                System.exit(1);
            }
        }
        String name = prompt("Enter your name: ").replace("|", "");
        user = new User(name.isEmpty() ? "Trader" : name);
    }

    private static void trade(boolean buying) {
        market.display();
        Stock stock = market.find(prompt("Symbol: "));
        if (stock == null) {
            System.out.println("Unknown symbol.");
            return;
        }
        try {
            int quantity = Integer.parseInt(prompt("Quantity: "));
            Portfolio p = user.getPortfolio();
            if (buying) p.buy(stock, quantity, market.getDay());
            else p.sell(stock, quantity, market.getDay());
            p.recordValue(market);
            System.out.println("Order completed. Cash left: " + String.format("%.2f", p.getCash()));
        } catch (NumberFormatException e) {
            System.out.println("Quantity must be a whole number.");
        } catch (IllegalArgumentException e) {
            System.out.println(e.getMessage());
        }
    }

    private static void showPortfolio() {
        Portfolio p = user.getPortfolio();
        System.out.printf("%n%-8s %6s %10s %10s %12s%n", "Symbol", "Qty", "Avg cost", "Price", "Profit/Loss");
        p.getQuantities().forEach((symbol, qty) -> {
            double price = market.find(symbol).getPrice();
            System.out.printf("%-8s %6d %10.2f %10.2f %+12.2f%n", symbol, qty,
                    p.getAverageCost(symbol), price, (price - p.getAverageCost(symbol)) * qty);
        });
        System.out.printf("Cash: %.2f%nTotal value: %.2f%n", p.getCash(), p.totalValue(market));
    }

    private static void showTransactions() {
        if (user.getPortfolio().getTransactions().isEmpty()) {
            System.out.println("No transactions yet.");
            return;
        }
        for (Transaction t : user.getPortfolio().getTransactions()) {
            System.out.printf("Day %d: %-4s %d %s @ %.2f = %.2f%n",
                    t.day(), t.type(), t.quantity(), t.symbol(), t.price(), t.total());
        }
    }

    private static void showPerformance() {
        System.out.printf("%n%-6s %12s %10s%n", "Day", "Value", "Return");
        user.getPortfolio().getHistory().forEach((day, value) ->
                System.out.printf("%-6d %12.2f %+9.2f%%%n", day, value,
                        (value - Portfolio.STARTING_CASH) / Portfolio.STARTING_CASH * 100));
    }

    private static void save() {
        try {
            storage.save(user, market);
            System.out.println("Portfolio saved. Goodbye!");
        } catch (IOException e) {
            System.out.println("Could not save: " + e.getMessage());
        }
    }
}
