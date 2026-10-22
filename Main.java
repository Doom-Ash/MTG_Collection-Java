import javax.swing.*;
import java.util.EnumSet;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            CardCollection mainCollection = new CardCollection("Main Collection");

            // Sample cards for testing. Delete these once saving/loading exists.
            mainCollection.addCard(new Card("Llanowar Elves",
                    EnumSet.of(Card.Colour.GREEN), 4, "Creature", "M19"));
            mainCollection.addCard(new Card("Glarb, Calamity's Augur",
                    EnumSet.of(Card.Colour.BLUE), 1, "Legendary Creature", "BLB"));

            new MainFrame(mainCollection).setVisible(true);
        });
    }
}