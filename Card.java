import java.util.*;

public class Card {
    // fields
    private final String id;
    private String name;
    private final Set<Colour> colourIdentity;
    private int quantity;
    private String type;
    private String setID;

    // enum for five colour identities in magic
    public enum Colour {
        WHITE("W"),
        BLUE("U"),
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
    public Card(String name, Set<Colour> colourIdentity, int quantity,
                String type, String setID) {
        this.id = UUID.randomUUID().toString();
        this.colourIdentity = EnumSet.noneOf(Colour.class);
        setName(name);
        setColourIdentity(colourIdentity);
        setQuantity(quantity);
        setType(type);
        setSetID(setID);
    }

    // getters
    public String getId() { return id; }
    public String getName() { return name; }
    public int getQuantity() { return quantity; }
    public String getType() { return type; }
    public String getSetID() { return setID; }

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
            throw new IllegalArgumentException("Quantity cannot be below zero");
        }
        this.quantity = quantity;
    }

    public void setType(String type) {
        this.type = (type == null) ?"" : type.trim();
    }

    public void setSetID(String setID) {
        this.setID = (setID == null) ?"" : setID.trim();
    }

    public String colourIdentityAsString() {
        StringBuilder sb = new StringBuilder();
        for (Colour c: colourIdentity) {
            if (sb.length() > 0) sb.append("/");
            sb.append(c.getSymbol());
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
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return quantity + "x " + name + " [" + colourIdentityAsString() + "]";
    }
}
