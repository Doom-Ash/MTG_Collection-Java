package MagicCollection;

import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JPanel;
import javax.swing.JPopupMenu;
import javax.swing.SwingConstants;
import java.awt.GridLayout;
import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

/**
 * A drop-down with a check box for every option, so several can be ticked at
 * once. It looks like a button showing what is ticked; clicking it opens the
 * list of check boxes, which stays open until you click somewhere else.
 */
public class CheckBoxDropdown extends JButton {

    private static final String ARROW = "  \u25BC";

    private final String emptyText;
    private final Function<List<String>, String> formatter;
    private final Map<String, JCheckBox> boxes = new LinkedHashMap<>();
    private final JPanel optionsPanel = new JPanel(new GridLayout(0, 2));

    /**
     * @param options   what can be ticked, in list order
     * @param emptyText what the button shows when nothing is ticked
     * @param formatter turns the ticked options (in list order) into the text to show and keep
     */
    public CheckBoxDropdown(List<String> options, String emptyText,
                            Function<List<String>, String> formatter) {
        this.emptyText = emptyText;
        this.formatter = formatter;
        options.forEach(this::addOption);

        JPopupMenu popup = new JPopupMenu();
        popup.add(optionsPanel);
        setHorizontalAlignment(SwingConstants.LEFT);
        addActionListener(_ -> popup.show(this, 0, getHeight()));
        updateText();
    }

    /** The ticked options as formatted text, or an empty string if nothing is ticked. */
    public String getSelectedText() {
        List<String> selected = new ArrayList<>();
        for (Map.Entry<String, JCheckBox> entry : boxes.entrySet()) {
            if (entry.getValue().isSelected()) {
                selected.add(entry.getKey());
            }
        }
        return selected.isEmpty() ? "" : formatter.apply(selected);
    }

    /**
     * Ticks exactly these options and nothing else. Capitals are ignored when matching.
     * A value that is not in the list gets a check-box of its own, so nothing is lost.
     */
    public void setSelectedOptions(Collection<String> values) {
        boxes.values().forEach(box -> box.setSelected(false));
        for (String value : values) {
            JCheckBox box = findBox(value);
            if (box == null) {
                box = addOption(value);
            }
            box.setSelected(true);
        }
        updateText();
    }

    private JCheckBox addOption(String option) {
        JCheckBox box = new JCheckBox(option);
        box.addActionListener(_ -> updateText());
        boxes.put(option, box);
        optionsPanel.add(box);
        return box;
    }

    private JCheckBox findBox(String option) {
        for (Map.Entry<String, JCheckBox> entry : boxes.entrySet()) {
            if (entry.getKey().equalsIgnoreCase(option)) {
                return entry.getValue();
            }
        }
        return null;
    }

    private void updateText() {
        String text = getSelectedText();
        setText((text.isEmpty() ? emptyText : text) + ARROW);
    }
}