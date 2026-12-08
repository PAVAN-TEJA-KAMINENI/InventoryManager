import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;

/** Reads and writes the inventory CSV file. */
public class FileHandler {

    private final Path path;
    private int skippedLines;

    public FileHandler(Path path) {
        this.path = path;
    }

    /** Number of damaged lines ignored during the last load. */
    public int getSkippedLines() {
        return skippedLines;
    }

    public List<Item> load() throws IOException {
        List<Item> items = new ArrayList<>();
        skippedLines = 0;
        if (!Files.exists(path)) {
            return items; // first run: nothing saved yet
        }
        try (BufferedReader reader = Files.newBufferedReader(path)) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.isBlank()) {
                    continue;
                }
                try {
                    items.add(Item.fromCSV(line));
                } catch (IllegalArgumentException e) {
                    skippedLines++;
                }
            }
        }
        // Keep a copy of the original so damaged lines are not lost on the next save
        if (skippedLines > 0) {
            Files.copy(path, path.resolveSibling(path.getFileName() + ".bak"),
                    StandardCopyOption.REPLACE_EXISTING);
        }
        return items;
    }

    public void save(List<Item> items) throws IOException {
        // Write to a temporary file first, then replace the real file
        Path temp = path.resolveSibling(path.getFileName() + ".tmp");
        try (BufferedWriter writer = Files.newBufferedWriter(temp)) {
            for (Item item : items) {
                writer.write(item.toCSV());
                writer.newLine();
            }
        }
        Files.move(temp, path, StandardCopyOption.REPLACE_EXISTING);
    }
}
