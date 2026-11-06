package MagicCollection;

// Imports needed for this class
import javax.swing.JCheckBox;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import java.awt.Component;
import java.awt.GridLayout;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/*
 * A dialogue for choosing which headers (columns) a collection shows.
 */

public final class ColumnChooser {

    private ColumnChooser() {
    }

    /**
     * Shows the dialogue. Returns the headers the user ticked, in table order,
     * or an empty list if they cancelled.
     */
    public static List<CardField> choose(Component parent, CardCollection collection) {
        Map<CardField, JCheckBox> boxes = new EnumMap<>(CardField.class);
        JPanel panel = new JPanel(new GridLayout(0, 1));
        for (CardField field : CardField.values()) {
            JCheckBox box = new JCheckBox(field.getHeader(),
                    collection.getVisibleFields().contains(field));
            boxes.put(field, box);
            panel.add(box);
        }

        while (true) {
            int result = JOptionPane.showConfirmDialog(parent, panel,
                    "Columns for " + collection.getName(),
                    JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
            if (result != JOptionPane.OK_OPTION) {
                return new ArrayList<>();
            }

            List<CardField> ticked = new ArrayList<>();
            for (Map.Entry<CardField, JCheckBox> entry : boxes.entrySet()) {
                if (entry.getValue().isSelected()) {
                    ticked.add(entry.getKey());
                }
            }
            if (!ticked.isEmpty()) {
                return ticked;
            }
            JOptionPane.showMessageDialog(parent, "Choose at least one column.",
                    "Problem", JOptionPane.ERROR_MESSAGE);
        }
    }
}