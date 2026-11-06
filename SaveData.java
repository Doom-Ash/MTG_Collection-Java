package MagicCollection;

// Imports needed for this class
import com.google.gson.annotations.SerializedName;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/*
 * The shape of the JSON save file, and the conversion to and from a
 * CollectionStore. CollectionStorage only deals with files and JSON; this
 * class only deals with what a save file contains.
 * Subcollections are saved as lists of card ids, so a card's details are
 * stored once, in the main collection's list.
 */

final class SaveData {
    String collectionName;
    List<CardData> cards = new ArrayList<>();
    List<SubCollectionData> subCollections = new ArrayList<>();

    // Captures the whole library as plain data, ready to be written as JSON.
    static SaveData from(CollectionStore store) {
        SaveData data = new SaveData();
        CardCollection main = store.getMain();
        data.collectionName = main.getName();
        for (Card card : main.getCards()) {
            data.cards.add(CardData.from(card));
        }
        for (CardCollection sub : store.getSubCollections()) {
            data.subCollections.add(SubCollectionData.from(sub));
        }
        return data;
    }

    /** Rebuilds the library. Anything invalid in the file is skipped rather than failing the whole load. */
    CollectionStore toStore() {
        String name = (collectionName == null || collectionName.isBlank())
                ? CollectionStore.DEFAULT_MAIN_NAME : collectionName;
        CardCollection main = new CardCollection(name);

        // Remember each loaded card by id so subcollections can find them.
        Map<String, Card> cardsById = new HashMap<>();
        if (cards != null) {
            for (CardData cardData : cards) {
                if (cardData == null) continue;
                try {
                    Card card = cardData.toCard();
                    if (main.addCard(card)) {
                        cardsById.put(card.getId(), card);
                    }
                } catch (IllegalArgumentException ex) {
                    System.err.println("Skipping invalid saved card: " + ex.getMessage());
                }
            }
        }

        CollectionStore store = new CollectionStore(main);
        if (subCollections != null) {
            for (SubCollectionData subData : subCollections) {
                if (subData == null) continue;
                try {
                    subData.addTo(store, cardsById);
                } catch (IllegalArgumentException ex) {
                    System.err.println("Skipping invalid saved collection: " + ex.getMessage());
                }
            }
        }
        return store;
    }

    static final class SubCollectionData {
        String name;
        List<String> cardIds = new ArrayList<>();
        List<CardField> visibleFields = new ArrayList<>();

        static SubCollectionData from(CardCollection sub) {
            SubCollectionData data = new SubCollectionData();
            data.name = sub.getName();
            for (Card card : sub.getCards()) {
                data.cardIds.add(card.getId());
            }
            data.visibleFields = new ArrayList<>(sub.getVisibleFields());
            return data;
        }

        /** Creates this subcollection in the store and fills it. Ids with no matching card are skipped. */
        void addTo(CollectionStore store, Map<String, Card> cardsById) {
            CardCollection sub = store.createSubCollection(name);

            List<CardField> fields = new ArrayList<>();
            if (visibleFields != null) {
                for (CardField field : visibleFields) {
                    if (field != null) {
                        fields.add(field);
                    }
                }
            }
            if (!fields.isEmpty()) {
                sub.setVisibleFields(fields);
            }

            if (cardIds != null) {
                for (String id : cardIds) {
                    Card card = cardsById.get(id);
                    if (card != null) {
                        store.addCardToSubCollection(sub, card);
                    }
                }
            }
        }
    }

    static final class CardData {
        String id;
        String name;
        List<Card.Colour> colours;
        int quantity;
        String type;
        String subType;
        @SerializedName(value = "setId", alternate = "setID")   // "setID" is what older save files used
        String setId;
        String collectorNumber;

        static CardData from(Card card) {
            CardData data = new CardData();
            data.id = card.getId();
            data.name = card.getName();
            data.colours = new ArrayList<>(card.getColourIdentity());
            data.quantity = card.getQuantity();
            data.type = card.getType();
            data.subType = card.getSubType();
            data.setId = card.getSetId();
            data.collectorNumber = card.getCollectorNumber();
            return data;
        }

        Card toCard() {
            Set<Card.Colour> colourSet = EnumSet.noneOf(Card.Colour.class);
            if (colours != null) {
                for (Card.Colour colour : colours) {
                    if (colour != null) {
                        colourSet.add(colour);
                    }
                }
            }
            return new Card(id, name, colourSet, quantity, type, subType, setId, collectorNumber);
        }
    }
}