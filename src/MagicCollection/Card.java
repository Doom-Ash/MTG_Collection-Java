package MagicCollection;

// Imports needed for this class
import java.util.Collections;
import java.util.EnumSet;
import java.util.Set;
import java.util.UUID;

/*
 * Card class
 */

public final class Card {

// fields
    private final String id;                                                                                            // UUID used to reference the card in subcollections, reducing the need to store multiple copies
    private String name;
    private final Set<Colour> colourIdentity;
    private int quantity;
    private String type;                                                                                                // card type, e.g. "Creature", "Instant", "Land"
    private String subType;                                                                                             // optional, e.g. "Elf Druid"; empty if not set
    private String setId;                                                                                               // Set identifier fo
    private String collectorNumber;                                                                                     // e.g. "123" or "45a"; empty if not set
    private final static int COLLECTOR_NUMBER_LENGTH = 4;                                                               // Max length of a collector number

// enum for the colours in magic (five colours plus colourless)
    public enum Colour {
        WHITE("W"),                                                                                              // Change to the actual mana pip at some point for each
        BLUE("U"),                                                                                               //  of these, could add generic and phyrexian pips
        BLACK("B"),
        RED("R"),
        GREEN("G"),
        COLOURLESS("C");

        private final String symbol;
        Colour(String symbol) {
            this.symbol = symbol;
        }
        public String getSymbol() {
            return symbol;
        }
    }

// Constructors
// Used when loading a saved card, so it keeps its saved id.
    public Card(String id, String name, Set<Colour> colourIdentity, int quantity,
                String type, String subType, String setId, String collectorNumber) {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("Card ID cannot be empty.");
        }
        this.id = id;
        this.colourIdentity = EnumSet.noneOf(Colour.class);

        setName(name);
        setColourIdentity(colourIdentity);
        setQuantity(quantity);
        setType(type);
        setSubType(subType);
        setSetId(setId);
        setCollectorNumber(collectorNumber);
    }

// Used when creating a new card: generates a fresh id.
    public Card(String name, Set<Colour> colourIdentity, int quantity,
                String type, String subType, String setId, String collectorNumber) {
        this(UUID.randomUUID().toString(), name, colourIdentity, quantity,
                type, subType, setId, collectorNumber);
    }

// getters
    public String getId() {
        return id;
    }
    public String getName() {
        return name;
    }
    public int getQuantity() {
        return quantity;
    }
    public String getType() {
        return type;
    }
    public String getSubType() {
        return subType;
    }
    public String getSetId() {
        return setId;
    }
    public String getCollectorNumber() {
        return collectorNumber;
    }
    public Set<Colour> getColourIdentity() {
        return Collections.unmodifiableSet(colourIdentity);
    }

// setters
    public void setName(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Card name cannot be empty.");
        }
        this.name = name.trim();
    }

    public void setColourIdentity(Set<Colour> colours) {
        this.colourIdentity.clear();
        if (colours == null || colours.isEmpty()) {
            this.colourIdentity.add(Colour.COLOURLESS);
        } else {
            this.colourIdentity.addAll(colours);
        }
    }

    public void setQuantity(int quantity) {
        if (quantity < 0) {
            throw new IllegalArgumentException("Quantity cannot be below zero.");
        }
        this.quantity = quantity;
    }

    public void setType(String type) {
        this.type = cleanText(type);
    }

    public void setSubType(String subType) {
        this.subType = cleanText(subType);
    }

    public void setSetId(String setId) {
        this.setId = cleanText(setId);
    }

    public void setCollectorNumber(String collectorNumber) {
        String number = cleanText(collectorNumber);
        if (number.matches("\\d+") && number.length() < COLLECTOR_NUMBER_LENGTH) {
            number = "0".repeat(COLLECTOR_NUMBER_LENGTH - number.length()) + number;
        }
        this.collectorNumber = number;
    }

// For the optional text fields: null becomes empty, and surrounding spaces are removed.
    private static String cleanText(String text) {
        return (text == null) ? "" : text.trim();
    }

// display helper
    public String colourIdentityAsString() {
        StringBuilder sb = new StringBuilder();
        for (Colour colour : colourIdentity) {
            if (sb.length() > 0) sb.append("/");
            sb.append(colour.getSymbol());
        }
        return sb.toString();
    }

// Object Overrides
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Card)) return false;
        return id.equals(((Card) o).id);
    }

    @Override
    public int hashCode() {
        return id.hashCode();
    }

    @Override
    public String toString() {
        return quantity + "x " + name + " [" + colourIdentityAsString() + "]";
    }
}