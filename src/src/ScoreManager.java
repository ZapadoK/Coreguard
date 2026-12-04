import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Reads and writes the top-10 leaderboard in a CSV text file. */
public class ScoreManager {
    private static final int MAX_ENTRIES = 10;
    private final File file;

    public ScoreManager(String fileName) {
        this.file = new File(fileName);
    }

    /** Never throws: unreadable files or bad lines are skipped. */
    public List<ScoreEntry> load() {
        List<ScoreEntry> list = new ArrayList<>();
        if (!file.exists()) return list;
        try (BufferedReader reader = Files.newBufferedReader(file.toPath(), StandardCharsets.UTF_8)) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(",");
                if (parts.length != 3) continue;
                try {
                    list.add(new ScoreEntry(parts[0], Integer.parseInt(parts[1].trim()),
                            Integer.parseInt(parts[2].trim())));
                } catch (IllegalArgumentException ex) {
                    // skip corrupted line
                }
            }
        } catch (IOException ex) {
            System.err.println("Could not read scores: " + ex.getMessage());
        }
        Collections.sort(list);
        return list;
    }

    /** Returns true if the score was saved. */
    public boolean save(ScoreEntry entry) {
        List<ScoreEntry> list = load();
        list.add(entry);
        Collections.sort(list);
        if (list.size() > MAX_ENTRIES) list = new ArrayList<>(list.subList(0, MAX_ENTRIES));
        try (BufferedWriter writer = Files.newBufferedWriter(file.toPath(), StandardCharsets.UTF_8)) {
            for (ScoreEntry e : list) {
                writer.write(e.getName() + "," + e.getScore() + "," + e.getWave());
                writer.newLine();
            }
            return true;
        } catch (IOException ex) {
            System.err.println("Could not save scores: " + ex.getMessage());
            return false;
        }
    }
}
