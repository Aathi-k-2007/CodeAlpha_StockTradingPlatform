/** A trader and their portfolio. */
public class User {
    private final String name;
    private final Portfolio portfolio = new Portfolio();

    public User(String name) { this.name = name; }

    public String getName() { return name; }
    public Portfolio getPortfolio() { return portfolio; }
}
