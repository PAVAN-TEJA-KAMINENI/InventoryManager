/** One stock item. Converts itself to and from a CSV line. */
public class Item {

    private final String id;
    private final String name;
    private final String category;
    private final int quantity;
    private final double price;

    public Item(String id, String name, String category, int quantity, double price) {
        this.id = id;
        this.name = name;
        this.category = category;
        this.quantity = quantity;
        this.price = price;
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public String getCategory() { return category; }
    public int getQuantity() { return quantity; }
    public double getPrice() { return price; }

    // Converts the object to a CSV row
    public String toCSV() {
        return id + "," + name + "," + category + "," + quantity + "," + price;
    }

    // Converts a CSV row back to an Item object
    public static Item fromCSV(String line) {
        String[] parts = line.split(",", -1);
        if (parts.length != 5) {
            throw new IllegalArgumentException("Expected 5 values: " + line);
        }
        return new Item(parts[0], parts[1], parts[2],
                Integer.parseInt(parts[3].trim()),
                Double.parseDouble(parts[4].trim()));
    }
}
