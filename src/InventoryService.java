import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/** Add, update and delete operations with input validation. */
public class InventoryService {

    private final List<Item> items;
    private final FileHandler fileHandler;

    public InventoryService(List<Item> items, FileHandler fileHandler) {
        this.items = items;
        this.fileHandler = fileHandler;
    }

    /** Checks the text typed by the user and creates an Item from it. */
    public Item createItem(String id, String name, String category,
                           String quantityText, String priceText) {
        id = clean(id);
        name = clean(name);
        category = clean(category);

        if (id.isEmpty() || name.isEmpty() || category.isEmpty()) {
            throw new IllegalArgumentException("Item ID, name and category are required.");
        }

        int quantity;
        try {
            quantity = Integer.parseInt(clean(quantityText));
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Quantity must be a whole number.");
        }

        double price;
        try {
            price = Double.parseDouble(clean(priceText));
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Price must be a number.");
        }

        if (quantity < 0 || price < 0 || !Double.isFinite(price)) {
            throw new IllegalArgumentException("Quantity and price cannot be negative or invalid.");
        }
        return new Item(id, name, category, quantity, price);
    }

    public void add(Item item) throws IOException {
        if (indexOf(item.getId()) >= 0) {
            throw new IllegalArgumentException("Item ID '" + item.getId() + "' already exists.");
        }
        List<Item> updated = new ArrayList<>(items);
        updated.add(item);
        fileHandler.save(updated); // save first, so the screen matches the file
        items.add(item);
    }

    public void update(Item item) throws IOException {
        int index = requireIndex(item.getId());
        List<Item> updated = new ArrayList<>(items);
        updated.set(index, item);
        fileHandler.save(updated);
        items.set(index, item);
    }

    public void delete(String id) throws IOException {
        int index = requireIndex(id);
        List<Item> updated = new ArrayList<>(items);
        updated.remove(index);
        fileHandler.save(updated);
        items.remove(index);
    }

    private int requireIndex(String id) {
        int index = indexOf(id);
        if (index < 0) {
            throw new IllegalArgumentException("Item ID '" + id + "' was not found.");
        }
        return index;
    }

    private int indexOf(String id) {
        for (int i = 0; i < items.size(); i++) {
            if (items.get(i).getId().equalsIgnoreCase(id)) {
                return i;
            }
        }
        return -1;
    }

    // Commas and line breaks would damage the CSV file
    private static String clean(String text) {
        return text == null ? "" : text.replaceAll("[,\\r\\n]", " ").trim();
    }
}
