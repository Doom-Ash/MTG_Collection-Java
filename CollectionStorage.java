package MagicCollection;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonParseException;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

/**
 * Saves a whole CollectionStore (main collection plus subcollections) to one
 * JSON file and loads it back. The file used can be changed with setFile,
 * which is how "Open Library" and "Save Library As" work. What goes into the
 * file is described by SaveData.
 */
public final class CollectionStorage {

    private Path file;
    private final Gson gson = new GsonBuilder().setPrettyPrinting().create();

    /** ~/MagicCollection/collection.json */
    public static Path defaultFile() {
        return Path.of(System.getProperty("user.home"), "MagicCollection", "collection.json");
    }

    public CollectionStorage() {
        this(defaultFile());
    }

    public CollectionStorage(Path file) {
        setFile(file);
    }

    public Path getFile() {
        return file;
    }

    /** Changes the file that save() and load() use. */
    public void setFile(Path file) {
        if (file == null) {
            throw new IllegalArgumentException("A save file must be chosen.");
        }
        this.file = file;
    }

    public void save(CollectionStore store) throws IOException {
        Path parent = file.toAbsolutePath().getParent();
        if (parent != null) {
            Files.createDirectories(parent);
        }

        // Write to a temp file first, then swap it in, so a crash
        // mid-write can't leave a half-written save file.
        Path temp = siblingFile(".tmp");
        try (Writer writer = Files.newBufferedWriter(temp, StandardCharsets.UTF_8)) {
            gson.toJson(SaveData.from(store), writer);
        }
        Files.move(temp, file, StandardCopyOption.REPLACE_EXISTING);
    }

    /** Returns the saved library, or an empty one if there is no save file yet. */
    public CollectionStore load() throws IOException {
        if (!Files.exists(file)) {
            return new CollectionStore();
        }

        try (Reader reader = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
            SaveData data = gson.fromJson(reader, SaveData.class);
            return (data == null) ? new CollectionStore() : data.toStore();
        } catch (JsonParseException ex) {
            // Keep the unreadable file so it is not overwritten by the next save.
            Path broken = siblingFile(".broken");
            Files.move(file, broken, StandardCopyOption.REPLACE_EXISTING);
            throw new IOException("The save file could not be read and was kept as "
                    + broken + ".", ex);
        }
    }

    /** A file next to the save file with the same name plus a suffix, e.g. collection.json.tmp */
    private Path siblingFile(String suffix) {
        return file.resolveSibling(file.getFileName() + suffix);
    }
}