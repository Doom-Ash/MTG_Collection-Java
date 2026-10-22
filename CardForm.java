import javax.swing.JCheckBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JSpinner;
import javax.swing.JTextField;
import javax.swing.SpinnerNumberModel;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.Map;
import java.util.Set;

/**
 * The form shown when adding or editing a card. Pass a Card to
 * pre-fill it for editing, or null for a blank form.
 */
public class CardForm extends JPanel {

    private final JTextField nameField = new JTextField(20);
    private final JSpinner quantitySpinner =
            new JSpinner(new SpinnerNumberModel(1, 0, 9999, 1));
    private final JTextField typeField = new JTextField(20);
    private final JTextField setIDField = new JTextField(8);
    private final Map<Card.Colour, JCheckBox> colourBoxes =
            new EnumMap<>(Card.Colour.class);

    public CardForm(Card card) {
        setLayout(new GridLayout(0, 2, 8, 8));

        // One check box per colour; leaving all unticked means colourless.
        JPanel colourPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 0));
        for (Card.Colour colour : Card.Colour.values()) {
            if (colour == Card.Colour.COLOURLESS) continue;
            String label = colour.name().charAt(0)
                    + colour.name().substring(1).toLowerCase();
            JCheckBox box = new JCheckBox(label);
            colourBoxes.put(colour, box);
            colourPanel.add(box);
        }

        add(new JLabel("Name:"));
        add(nameField);
        add(new JLabel("Colour Identity:"));
        add(colourPanel);
        add(new JLabel("Quantity:"));
        add(quantitySpinner);
        add(new JLabel("Type:"));
        add(typeField);
        add(new JLabel("Set ID:"));
        add(setIDField);

        if (card != null) {
            nameField.setText(card.getName());
            quantitySpinner.setValue(card.getQuantity());
            typeField.setText(card.getType());
            setIDField.setText(card.getSetID());
            for (Card.Colour colour : card.getColourIdentity()) {
                JCheckBox box = colourBoxes.get(colour);
                if (box != null) box.setSelected(true);
            }
        }
    }

    // Named read... so they don't clash with JPanel's own getName().
    public String readName() {
        return nameField.getText();
    }

    public int readQuantity() {
        return ((Number) quantitySpinner.getValue()).intValue();
    }

    public String readType() {
        return typeField.getText();
    }

    public String readSetID() {
        return setIDField.getText();
    }

    public Set<Card.Colour> readColours() {
        Set<Card.Colour> selected = EnumSet.noneOf(Card.Colour.class);
        for (Map.Entry<Card.Colour, JCheckBox> entry : colourBoxes.entrySet()) {
            if (entry.getValue().isSelected()) {
                selected.add(entry.getKey());
            }
        }
        return selected;
    }
}