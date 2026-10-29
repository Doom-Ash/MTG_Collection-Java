package MagicCollection;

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
 * The form shown when adding or editing a card. Use new CardForm() for a blank
 * form, or new CardForm(card) to pre-fill it for editing. Afterwards,
 * createCard() builds a new card from what was entered and applyTo(card)
 * updates an existing one, so no other class needs to know which fields exist.
 */
public class CardForm extends JPanel {

    private final JTextField nameField = new JTextField(20);
    private final JSpinner quantitySpinner =
            new JSpinner(new SpinnerNumberModel(1, 0, 9999, 1));
    private final JTextField typeField = new JTextField(20);
    private final JTextField subTypeField = new JTextField(20);
    private final JTextField setIdField = new JTextField(8);
    private final JTextField collectorNumberField = new JTextField(8);
    private final Map<Card.Colour, JCheckBox> colourBoxes =
            new EnumMap<>(Card.Colour.class);

    /** A blank form, for adding a new card. */
    public CardForm() {
        setLayout(new GridLayout(0, 2, 8, 8));

        typeField.setToolTipText("The card's type, e.g. Creature, Instant, Land");
        subTypeField.setToolTipText("Optional, e.g. Elf Druid (creatures) or Equipment (artifacts)");
        collectorNumberField.setToolTipText("The number printed on the card, e.g. 123 or 45a");

        add(labelFor(CardField.NAME));
        add(nameField);
        add(labelFor(CardField.COLOUR_IDENTITY));
        add(buildColourPanel());
        add(labelFor(CardField.QUANTITY));
        add(quantitySpinner);
        add(labelFor(CardField.TYPE));
        add(typeField);
        add(new JLabel(CardField.SUB_TYPE.getHeader() + " (optional):"));
        add(subTypeField);
        add(labelFor(CardField.SET_ID));
        add(setIdField);
        add(labelFor(CardField.COLLECTOR_NUMBER));
        add(collectorNumberField);
    }

    /** A form pre-filled with an existing card, for editing it. */
    public CardForm(Card card) {
        this();
        nameField.setText(card.getName());
        quantitySpinner.setValue(card.getQuantity());
        typeField.setText(card.getType());
        subTypeField.setText(card.getSubType());
        setIdField.setText(card.getSetId());
        collectorNumberField.setText(card.getCollectorNumber());
        for (Card.Colour colour : card.getColourIdentity()) {
            JCheckBox box = colourBoxes.get(colour);   // colourless has no box
            if (box != null) box.setSelected(true);
        }
    }

    /** Builds a new card from the form. Throws IllegalArgumentException if the input is invalid. */
    public Card createCard() {
        return new Card(nameField.getText(), selectedColours(), selectedQuantity(),
                typeField.getText(), subTypeField.getText(),
                setIdField.getText(), collectorNumberField.getText());
    }

    /** Copies the form into an existing card. Throws IllegalArgumentException if the input is invalid. */
    public void applyTo(Card card) {
        // setName runs first: it is the only setter that can reject input here,
        // so a bad name leaves the card untouched.
        card.setName(nameField.getText());
        card.setColourIdentity(selectedColours());
        card.setQuantity(selectedQuantity());
        card.setType(typeField.getText());
        card.setSubType(subTypeField.getText());
        card.setSetId(setIdField.getText());
        card.setCollectorNumber(collectorNumberField.getText());
    }

    /** One check box per colour; leaving all unticked means colourless. */
    private JPanel buildColourPanel() {
        JPanel colourPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 0));
        for (Card.Colour colour : Card.Colour.values()) {
            if (colour == Card.Colour.COLOURLESS) continue;
            String label = colour.name().charAt(0)
                    + colour.name().substring(1).toLowerCase();
            JCheckBox box = new JCheckBox(label);
            colourBoxes.put(colour, box);
            colourPanel.add(box);
        }
        return colourPanel;
    }

    private Set<Card.Colour> selectedColours() {
        Set<Card.Colour> selected = EnumSet.noneOf(Card.Colour.class);
        for (Map.Entry<Card.Colour, JCheckBox> entry : colourBoxes.entrySet()) {
            if (entry.getValue().isSelected()) {
                selected.add(entry.getKey());
            }
        }
        return selected;
    }

    private int selectedQuantity() {
        return ((Number) quantitySpinner.getValue()).intValue();
    }

    /** Form labels reuse the table headers, so each name is written in one place. */
    private static JLabel labelFor(CardField field) {
        return new JLabel(field.getHeader() + ":");
    }
}