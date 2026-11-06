package MagicCollection;

// Imports needed for this class
import java.util.function.Function;

/*
 * The columns a card can show in a table. Each constant pairs a header
 * label with the logic that pulls that value out of a Card.
 */

public enum CardField {
    NAME("Name", Card::getName),
    COLOUR_IDENTITY("Colour Identity", Card::colourIdentityAsString),
    QUANTITY("Quantity", card -> String.valueOf(card.getQuantity())),
    TYPE("Card Type", Card::getType),
    SUB_TYPE("Card Subtype", Card::getSubType),
    SET_ID("Set ID", Card::getSetId),
    COLLECTOR_NUMBER("Collector Number", Card::getCollectorNumber);

    private final String header;
    private final Function<Card, String> extractor;

    CardField(String header, Function<Card, String> extractor) {
        this.header = header;
        this.extractor = extractor;
    }

    // The label shown at the top of the table column.
    public String getHeader() {
        return header;
    }

    // The value this column shows for the given card.
    public String valueFor(Card card) {
        return extractor.apply(card);
    }
}