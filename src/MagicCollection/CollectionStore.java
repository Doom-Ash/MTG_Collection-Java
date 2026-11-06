package MagicCollection;

// Imports needed for this class
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/*
 * The whole library: one main collection holding every card, plus any
 * number of named subcollections that refer to cards in the main one.
 * All the rules between collections live here:
 *  - collection names can't be blank or repeat (ignoring case)
 *  - a subcollection can only contain cards that are in the main collection
 *  - removing a card from the library removes it from every subcollection
 */

public final class CollectionStore {

    public static final String DEFAULT_MAIN_NAME = "Main Collection";
    private final CardCollection main;
    private final List<CardCollection> subCollections = new ArrayList<>();

    public CollectionStore(CardCollection main) {
        if (main == null) {
            throw new IllegalArgumentException("The main collection cannot be null.");
        }
        this.main = main;
    }

    // A new, empty library.
    public CollectionStore() {
        this(new CardCollection(DEFAULT_MAIN_NAME));
    }

    // --- Looking at collections ---------------------------------------

    public CardCollection getMain() {
        return main;
    }

    public boolean isMain(CardCollection collection) {
        return collection == main;
    }

    // Read-only view of the subcollections, in the order they were created.
    public List<CardCollection> getSubCollections() {
        return Collections.unmodifiableList(subCollections);
    }

    // The main collection first, then every subcollection.
    public List<CardCollection> getAllCollections() {
        List<CardCollection> all = new ArrayList<>();
        all.add(main);
        all.addAll(subCollections);
        return all;
    }

    // --- Creating, renaming and deleting subcollections ----------------

    public CardCollection createSubCollection(String name) {
        checkNameAvailable(name, null);
        CardCollection sub = new CardCollection(name);
        subCollections.add(sub);
        return sub;
    }

    public void renameSubCollection(CardCollection sub, String newName) {
        requireSubCollection(sub);
        checkNameAvailable(newName, sub);
        sub.setName(newName);
    }

    /** Deletes the collection only; its cards stay in the main collection. */
    public void deleteSubCollection(CardCollection sub) {
        requireSubCollection(sub);
        subCollections.remove(sub);
    }

    // --- Cards ----------------------------------------------------------

    /**
     * Adds a main-collection card to a subcollection. Returns false if it was already there.
     */
    public void addCardToSubCollection(CardCollection sub, Card card) {
        requireSubCollection(sub);
        if (card == null || !main.contains(card)) {
            throw new IllegalArgumentException(
                    "Only cards from the main collection can be added to a collection.");
        }
        sub.addCard(card);
    }

    /**
     * Takes a card out of one subcollection; it stays in the main collection.
     */
    public void removeCardFromSubCollection(CardCollection sub, Card card) {
        requireSubCollection(sub);
        sub.removeCard(card);
    }

    /** Removes a card from the whole library: every subcollection, then the main collection. */
    public void removeCardEverywhere(Card card) {
        for (CardCollection sub : subCollections) {
            sub.removeCard(card);
        }
        main.removeCard(card);
    }

    // --- Checks ---------------------------------------------------------

    private void requireSubCollection(CardCollection collection) {
        if (collection == null || !subCollections.contains(collection)) {
            throw new IllegalArgumentException("That is not one of this library's collections.");
        }
    }

    /** Throws if the name is blank or used by another collection (ignoring case). */
    private void checkNameAvailable(String name, CardCollection ignore) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Collection name cannot be empty.");
        }
        String wanted = name.trim();
        for (CardCollection existing : getAllCollections()) {
            if (existing != ignore && existing.getName().equalsIgnoreCase(wanted)) {
                throw new IllegalArgumentException(
                        "A collection named \"" + existing.getName() + "\" already exists.");
            }
        }
    }
}