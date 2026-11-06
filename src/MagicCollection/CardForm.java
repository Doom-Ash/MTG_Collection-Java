package MagicCollection;

// Imports needed for this class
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
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * The form shown when adding or editing a card. Use new CardForm() for a blank
 * form, or new CardForm(card) to pre-fill it for editing. Afterwards,
 * createCard() builds a new card from what was entered and applyTo(card)
 * updates an existing one, so no other class needs to know which fields exist.
 * isBlank() tells whether the user has entered nothing at all.
 */
public class CardForm extends JPanel {

    /** What the card type drop-down shows when no type is ticked. */
    private static final String NO_TYPE = "No Type";

    private final JTextField nameField = new JTextField(20);
    private final JSpinner quantitySpinner =
            new JSpinner(new SpinnerNumberModel(1, 0, 9999, 1));
    private final CheckBoxDropdown typeDropdown =
            new CheckBoxDropdown(CardType.displayNames(), NO_TYPE, CardType::toTypeLine);
    private final JTextField subTypeField = new JTextField(20);
    private final JTextField setIdField = new JTextField(8);
    private final JTextField collectorNumberField = new JTextField(8);
    private final Map<Card.Colour, JCheckBox> colourBoxes =
            new EnumMap<>(Card.Colour.class);

    /** A blank form, for adding a new card. */
    public CardForm() {
        setLayout(new GridLayout(0, 2, 8, 8));

        typeDropdown.setToolTipText("Check all box's for card type. e.g Creature, Artifact");
        subTypeField.setToolTipText("Optional, e.g. Elf Druid or Equipment");
        setIdField.setToolTipText("The set ID on the card, e.g. M19, ECC");
        collectorNumberField.setToolTipText("The collector number on the card.");

        add(labelFor(CardField.NAME));
        add(nameField);
        add(labelFor(CardField.COLOUR_IDENTITY));
        add(buildColourPanel());
        add(labelFor(CardField.TYPE));
        add(typeDropdown);
        add(new JLabel(CardField.SUB_TYPE.getHeader() + " (optional):"));
        add(subTypeField);
        add(labelFor(CardField.SET_ID));
        add(setIdField);
        add(labelFor(CardField.COLLECTOR_NUMBER));
        add(collectorNumberField);
        add(labelFor(CardField.QUANTITY));
        add(quantitySpinner);
    }

    /** A form pre-filled with an existing card, for editing it. */
    public CardForm(Card card) {
        this();
        nameField.setText(card.getName());
        quantitySpinner.setValue(card.getQuantity());
        selectType(card.getType());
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
                selectedType(), subTypeField.getText(),
                setIdField.getText(), collectorNumberField.getText());
    }

    /** Copies the form into an existing card. Throws IllegalArgumentException if the input is invalid. */
    public void applyTo(Card card) {
        // setName runs first: it is the only setter that can reject input here,
        // so a bad name leaves the card untouched.
        card.setName(nameField.getText());
        card.setColourIdentity(selectedColours());
        card.setQuantity(selectedQuantity());
        card.setType(selectedType());
        card.setSubType(subTypeField.getText());
        card.setSetId(setIdField.getText());
        card.setCollectorNumber(collectorNumberField.getText());
    }

    /** True if nothing was entered: every text field is empty and no colour is ticked. Quantity is ignored. */
    public boolean isBlank() {
        return nameField.getText().isBlank()
                && selectedType().isBlank()
                && subTypeField.getText().isBlank()
                && setIdField.getText().isBlank()
                && collectorNumberField.getText().isBlank()
                && selectedColours().isEmpty();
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

    /** The ticked card types written as on a type line, e.g. "Artifact Creature"; empty if none. */
    private String selectedType() {
        return typeDropdown.getSelectedText();
    }

    /**
     * Ticks the types in a saved type text. Words that are not card types (such as
     * "Legendary", typed before the drop-down existed) get a tick box of their own,
     * so editing a card never loses them.
     */
    private void selectType(String type) {
        List<String> words = type.isBlank() ? List.of() : List.of(type.trim().split("\\s+"));
        typeDropdown.setSelectedOptions(words);
    }

    private int selectedQuantity() {
        return ((Number) quantitySpinner.getValue()).intValue();
    }

    /** Form labels reuse the table headers, so each name is written in one place. */
    private static JLabel labelFor(CardField field) {
        return new JLabel(field.getHeader() + ":");
    }
}