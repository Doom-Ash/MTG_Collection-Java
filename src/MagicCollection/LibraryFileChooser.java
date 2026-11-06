package MagicCollection;

// Imports needed for this class
import javax.swing.JFileChooser;
import javax.swing.JOptionPane;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.Component;
import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;

/*
 * The file dialogues for opening a library file and for saving it somewhere else.
 */

public final class LibraryFileChooser {

    private LibraryFileChooser() {
    }

    /** Asks which existing library file to open. Returns null if cancelled or the file is missing. */
    public static Path chooseFileToOpen(Component parent, Path currentFile) {
        JFileChooser chooser = createChooser(currentFile);
        chooser.setDialogTitle("Open Library");
        if (chooser.showOpenDialog(parent) != JFileChooser.APPROVE_OPTION) {
            return null;
        }

        Path path = chooser.getSelectedFile().toPath();
        if (!Files.exists(path)) {
            JOptionPane.showMessageDialog(parent, "That file does not exist.",
                    "Problem", JOptionPane.ERROR_MESSAGE);
            return null;
        }
        return path;
    }

    /**
     * Asks where to save the library. Adds .json if it is missing and asks
     * before replacing a different existing file. Returns null if cancelled.
     */
    public static Path chooseFileToSave(Component parent, Path currentFile) {
        JFileChooser chooser = createChooser(currentFile);
        chooser.setDialogTitle("Save Library As");
        chooser.setSelectedFile(currentFile.toAbsolutePath().toFile());
        if (chooser.showSaveDialog(parent) != JFileChooser.APPROVE_OPTION) {
            return null;
        }

        Path path = chooser.getSelectedFile().toPath().toAbsolutePath();
        if (!path.getFileName().toString().toLowerCase().endsWith(".json")) {
            path = path.resolveSibling(path.getFileName() + ".json");
        }

        // The file chooser does not warn about overwriting, so we do.
        boolean replacesAnotherFile = Files.exists(path)
                && !path.normalize().equals(currentFile.toAbsolutePath().normalize());
        if (replacesAnotherFile) {
            int answer = JOptionPane.showConfirmDialog(parent,
                    path.getFileName() + " already exists. Replace it?",
                    "Save Library As", JOptionPane.YES_NO_OPTION);
            if (answer != JOptionPane.YES_OPTION) {
                return null;
            }
        }
        return path;
    }

    private static JFileChooser createChooser(Path currentFile) {
        Path parent = currentFile.toAbsolutePath().getParent();
        File startDir = (parent == null) ? null : parent.toFile();
        JFileChooser chooser = new JFileChooser(startDir);
        chooser.setFileFilter(new FileNameExtensionFilter("Collection library (*.json)", "json"));
        return chooser;
    }
}