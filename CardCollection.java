package MagicCollection;

// Imports needed for this class
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;

/*
 * CardCollection class
 * A named group of cards plus the columns (headers) it displays. The same
 * class serves for the main collection and for any subcollection (a deck,
 * "green cards", and so on). Collections hold references to Card objects, not
 * copies, so editing a card in one place is visible everywhere it appears.
 */

public final class CardCollection {
    private String name;
    private final List<Card> cards;
    private final List<CardField> visibleFields;

    public CardCollection(String name) {
        this.cards = new ArrayList<>();
        this.visibleFields = new ArrayList<>(List.of(CardField.values()));
        setName(name);
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Collection needs a name.");
        }
        this.name = name.trim();
    }

    public boolean addCard(Card card) {
        if (card == null || cards.contains(card)) {
            return false;
        }
        return cards.add(card);
    }

    public void removeCard(Card card) {
        cards.remove(card);
    }

    @SuppressWarnings("BooleanMethodIsAlwaysInverted")
    public boolean contains(Card card) {
        return cards.contains(card);
    }

    public List<Card> getCards() {
        return Collections.unmodifiableList(cards);
    }

    public long getTotalQuantity() {
        return cards.stream().mapToLong(Card::getQuantity).sum();
    }

    public List<CardField> getVisibleFields() {
        return Collections.unmodifiableList(visibleFields);
    }

    public void setVisibleFields(List<CardField> fields) {
        if (fields == null || fields.isEmpty()) {
            throw new IllegalArgumentException("Your collection needs at least one header.");
        }
        visibleFields.clear();
        visibleFields.addAll(new LinkedHashSet<>(fields));
    }

    public List<Card> search(CardField field, String text) {
        if (field == null) {
            throw new IllegalArgumentException("Choose a header to search by.");
        }
        List<Card> matches = new ArrayList<>();
        String needle = (text == null) ? "" : text.trim().toLowerCase();
        for (Card card : cards) {
            if (field.valueFor(card).toLowerCase().contains(needle)) {
                matches.add(card);
            }
        }
        return matches;
    }

    @Override
    public String toString() {
        return name + " (" + cards.size() + " cards)";
    }
}