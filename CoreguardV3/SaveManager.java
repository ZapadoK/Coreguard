import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.HashMap;
import java.util.Map;
import java.util.Properties;

/** Saves and loads the PlayerProfile in a small .properties text file. */
public class SaveManager {
    private final Path file;

    public SaveManager(String fileName) {
        this.file = Paths.get(fileName);
    }

    /** Never throws: a missing or damaged file just gives a fresh profile. */
    public PlayerProfile load(long nowMillis) {
        PlayerProfile profile = new PlayerProfile(nowMillis);
        if (!Files.exists(file)) return profile;

        Properties p = new Properties();
        try (InputStream in = Files.newInputStream(file)) {
            p.load(in);
        } catch (IOException ex) {
            System.err.println("Could not read save: " + ex.getMessage());
            return profile;
        }

        profile.restore(
                num(p, "scrap", 0),
                (int) num(p, "bestWave", 0),
                (int) num(p, "runs", 0),
                num(p, "kills", 0),
                num(p, "lastClaim", nowMillis));
        try {
            profile.setPlayerName(p.getProperty("name", "Commander"));
        } catch (IllegalArgumentException ex) {
            // keep the default name
        }
        try {
            profile.setDifficulty(Difficulty.valueOf(p.getProperty("difficulty", "NORMAL")));
        } catch (IllegalArgumentException ex) {
            profile.setDifficulty(Difficulty.NORMAL);
        }
        profile.setShakeEnabled(Boolean.parseBoolean(p.getProperty("shake", "true")));
        profile.setParticlesEnabled(Boolean.parseBoolean(p.getProperty("particles", "true")));

        Map<String, Integer> levels = new HashMap<>();
        for (String key : p.stringPropertyNames()) {
            if (key.startsWith("level.")) {
                levels.put(key.substring(6).replace('_', ' '), (int) num(p, key, 0));
            }
        }
        profile.getFoundry().setLevels(levels);
        return profile;
    }

    /** Returns true if the save worked. */
    public boolean save(PlayerProfile profile) {
        Properties p = new Properties();
        p.setProperty("scrap", String.valueOf(profile.getScrap()));
        p.setProperty("bestWave", String.valueOf(profile.getBestWave()));
        p.setProperty("runs", String.valueOf(profile.getRuns()));
        p.setProperty("kills", String.valueOf(profile.getTotalKills()));
        p.setProperty("lastClaim", String.valueOf(profile.getLastClaimMillis()));
        p.setProperty("name", profile.getPlayerName());
        p.setProperty("difficulty", profile.getDifficulty().name());
        p.setProperty("shake", String.valueOf(profile.isShakeEnabled()));
        p.setProperty("particles", String.valueOf(profile.isParticlesEnabled()));
        for (Map.Entry<String, Integer> e : profile.getFoundry().getLevels().entrySet()) {
            p.setProperty("level." + e.getKey().replace(' ', '_'), String.valueOf(e.getValue()));
        }
        try (OutputStream out = Files.newOutputStream(file)) {
            p.store(out, "Coreguard save");
            return true;
        } catch (IOException ex) {
            System.err.println("Could not save: " + ex.getMessage());
            return false;
        }
    }

    private static long num(Properties p, String key, long fallback) {
        try {
            return Long.parseLong(p.getProperty(key, String.valueOf(fallback)).trim());
        } catch (NumberFormatException ex) {
            return fallback;
        }
    }
}
