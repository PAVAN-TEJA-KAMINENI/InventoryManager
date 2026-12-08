import java.util.List;

/** Search, filter, low-stock and stock value calculations. */
public class ReportService {

    public static final int LOW_STOCK_LIMIT = 5;
    public static final String ALL = "All";

    /** True if the item matches both the search text and the chosen category. */
    public static boolean matches(Item item, String search, String category) {
        String text = search == null ? "" : search.trim().toLowerCase();
        boolean textMatches = item.getName().toLowerCase().contains(text)
                || item.getCategory().toLowerCase().contains(text);
        boolean categoryMatches = ALL.equals(category)
                || item.getCategory().equals(category);
        return textMatches && categoryMatches;
    }

    public static boolean isLowStock(Item item) {
        return item.getQuantity() < LOW_STOCK_LIMIT;
    }

    public static long lowStockCount(List<Item> items) {
        return items.stream().filter(ReportService::isLowStock).count();
    }

    public static double totalValue(List<Item> items) {
        return items.stream().mapToDouble(i -> i.getQuantity() * i.getPrice()).sum();
    }
}
