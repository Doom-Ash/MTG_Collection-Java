package MagicCollection;

// Imports needed for this class
import java.nio.file.InvalidPathException;
import java.nio.file.Path;
import java.util.prefs.Preferences;

/*
 * Setting kept between runs of the Java app using built-in preferences,
 * storing values in a per-user location chosen by the operating system.
 */

public final class AppSettings {

    private static final String KEY_LAST_FILE = "lastLibraryFile";
    private final Preferences prefs = Preferences.userRoot().node("MagicCollectionApp");

    // The library file used last time, or null if none was remembered.
    public Path getLastLibraryFile() {
        String stored = prefs.get(KEY_LAST_FILE, null);
        if (stored == null || stored.isBlank()) {
            return null;
        }
        try {
            return Path.of(stored);
        } catch (InvalidPathException ex) {
            return null;
        }
    }

    public void setLastLibraryFile(Path file) {
        prefs.put(KEY_LAST_FILE, file.toAbsolutePath().toString());
    }
}