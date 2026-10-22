import java.util.function.Function;

public enum CardField {
    NAME("Name", Card::getName),
    COLOUR_IDENTITY("Colour Identity", Card::colourIdentityAsString),
    QUANTITY("Quantity", card -> String.valueOf(card.getQuantity())),
    TYPE("Card Type", Card::getType),
    SET_ID("Set ID", Card::getSetID);

    private final String header;
    private final Function<Card, String> extractor;

    CardField(String header, Function<Card, String> extractor) {
        this.header = header;
        this.extractor = extractor;
    }

    public String getHeader() {
        return header;
    }

    public String valueFor(Card card) {
        return extractor.apply(card);
    }

    @Override
    public String toString() {
        return header;
    }
}
