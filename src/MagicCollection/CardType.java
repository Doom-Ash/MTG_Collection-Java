package MagicCollection;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;

/**
 * The card types in Magic: The Gathering, as listed in the Comprehensive Rules
 * (rule 205.2a). The card form offers these in its card type drop-down.
 */
public enum CardType {
    // Below are the Types of MTG cards.
    CREATURE("Creature"),
    ARTIFACT("Artifact"),
    ENCHANTMENT("Enchantment"),
    INSTANT("Instant"),
    SORCERY("Sorcery"),
    BASIC_LAND("Basic Land"),
    LAND("Land"),
    KINDRED("Kindred"),
    PLANESWALKER("Planeswalker"),

    // Below are the Supertypes of MTG cards.
    LEGENDARY("Legendary"),
    SNOW("Snow"),
    WORLD("World"),
    ONGOING("Ongoing"),

    // Unusual or not so common card types
    CONSPIRACY("Conspiracy"),
    DUNGEON("Dungeon"),
    PHENOMENON("Phenomenon"),
    PLANE("Plane"),
    SCHEME("Scheme"),
    BATTLE("Battle");


    /** The order these types are printed in on a type line, e.g. "Land Creature" or "Kindred Enchantment". */
    private static final List<CardType> TYPE_LINE_ORDER =
            List.of(LEGENDARY, KINDRED, ENCHANTMENT, ARTIFACT, LAND, CREATURE);

    private final String displayName;

    CardType(String displayName) {
        this.displayName = displayName;
    }

    /** The name as it appears on a card's type line, e.g. "Planeswalker". */
    public String getDisplayName() {
        return displayName;
    }

    /** The display names of every card type, in list order. */
    public static List<String> displayNames() {
        return Arrays.stream(values()).map(CardType::getDisplayName).toList();
    }

    /**
     * Joins words from a type line in the order they are printed: words that are
     * not card types (such as the supertype Legendary) stay at the front, then
     * Kindred, Enchantment, Artifact, Land and Creature, then any other types.
     */
    public static String toTypeLine(List<String> words) {
        List<String> ordered = new ArrayList<>(words);
        ordered.sort(Comparator.comparingInt(CardType::typeLineRank));   // a stable sort: equal ranks keep their order
        return String.join(" ", ordered);
    }

    private static int typeLineRank(String word) {
        for (CardType type : values()) {
            if (type.displayName.equalsIgnoreCase(word)) {
                int index = TYPE_LINE_ORDER.indexOf(type);
                return (index >= 0) ? index + 1 : TYPE_LINE_ORDER.size() + 1;
            }
        }
        return 0;
    }
}