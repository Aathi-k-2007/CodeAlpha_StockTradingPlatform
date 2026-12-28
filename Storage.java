import java.io.IOException;
import java.nio.file.*;
import java.util.*;

/** Saves and loads the user's data as a plain text file. */
public class Storage {
    private final Path file;

    public Storage(String fileName) { file = Path.of(fileName); }

    public boolean exists() { return Files.exists(file); }

    public void save(User user, Market market) throws IOException {
        Portfolio p = user.getPortfolio();
        List<String> lines = new ArrayList<>();
        lines.add("USER|" + user.getName());
        lines.add("DAY|" + market.getDay());
        lines.add("CASH|" + p.getCash());
        for (Stock s : market.getStocks()) {
            lines.add("PRICE|" + s.getSymbol() + "|" + s.getPrice() + "|" + s.getPreviousPrice());
        }
        p.getQuantities().forEach((symbol, qty) ->
                lines.add("HOLD|" + symbol + "|" + qty + "|" + p.getAverageCost(symbol)));
        for (Transaction t : p.getTransactions()) {
            lines.add("TXN|" + t.day() + "|" + t.type() + "|" + t.symbol() + "|" + t.quantity() + "|" + t.price());
        }
        p.getHistory().forEach((day, value) -> lines.add("HIST|" + day + "|" + value));
        Files.write(file, lines);
    }

    public User load(Market market) throws IOException {
        User user = null;
        for (String line : Files.readAllLines(file)) {
            String[] f = line.split("\\|");
            if (f[0].equals("USER")) {
                user = new User(f[1]);
                continue;
            }
            if (user == null) throw new IOException("Missing user record.");
            Portfolio p = user.getPortfolio();
            switch (f[0]) {
                case "DAY" -> market.setDay(Integer.parseInt(f[1]));
                case "CASH" -> p.setCash(Double.parseDouble(f[1]));
                case "PRICE" -> market.find(f[1]).restore(Double.parseDouble(f[2]), Double.parseDouble(f[3]));
                case "HOLD" -> p.setHolding(f[1], Integer.parseInt(f[2]), Double.parseDouble(f[3]));
                case "TXN" -> p.getTransactions().add(new Transaction(Integer.parseInt(f[1]),
                        Transaction.Type.valueOf(f[2]), f[3], Integer.parseInt(f[4]), Double.parseDouble(f[5])));
                case "HIST" -> p.getHistory().put(Integer.parseInt(f[1]), Double.parseDouble(f[2]));
                default -> throw new IOException("Unknown record: " + f[0]);
            }
        }
        if (user == null) throw new IOException("Save file is empty.");
        return user;
    }
}
