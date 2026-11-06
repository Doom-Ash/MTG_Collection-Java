package MagicCollection;

// Imports needed for this class
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class Main {
    @SuppressWarnings("unused")
    static void main(String[] args) {
        // args is unused so we suppress the warning
        // Swing windows should be created on the Event Dispatch Thread.
        SwingUtilities.invokeLater(() -> {
            AppSettings settings = new AppSettings();
            CollectionStorage storage = new CollectionStorage(chooseStartingFile(settings));
            new MainFrame(loadLibrary(storage), storage, settings).setVisible(true);
        });
    }

    // The library used last time if it still exists, otherwise the default location.
    private static Path chooseStartingFile(AppSettings settings) {
        Path last = settings.getLastLibraryFile();
        return (last != null && Files.exists(last)) ? last : CollectionStorage.defaultFile();
    }

    // Loads the saved library, or starts empty (after telling the user) if it can't be read.
    private static CollectionStore loadLibrary(CollectionStorage storage) {
        try {
            return storage.load();
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(null,
                    ex.getMessage() + "\nStarting with an empty library.",
                    "Could not load library", JOptionPane.WARNING_MESSAGE);
            return new CollectionStore();
        }
    }
}