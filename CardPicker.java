package MagicCollection;

// Imports needed for this class
import javax.swing.DefaultListModel;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.GridLayout;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/*
 * A dialogue for choosing cards from the main collection to add to a
 * subcollection. The user can search by name, which matters when the main
 * collection is huge. Cards already in the target collection are not listed,
 * and the selection is remembered while the search text changes.
 */

public final class CardPicker {

    // Only this many matches are listed at once, to keep the dialogue quick.
    private static final int MAX_SHOWN = 500;

    private final CardCollection source;
    private final CardCollection target;

    private final DefaultListModel<Card> listModel = new DefaultListModel<>();
    private final JList<Card> list = new JList<>(listModel);
    private final JTextField searchField = new JTextField(20);
    private final JLabel statusLabel = new JLabel(" ");
    private final JPanel panel = new JPanel(new BorderLayout(6, 6));

    private final Set<Card> chosen = new LinkedHashSet<>();
    private String matchText = "";
    private boolean rebuilding = false;

    private CardPicker(CardCollection source, CardCollection target) {
        this.source = source;
        this.target = target;

        JPanel searchRow = new JPanel(new BorderLayout(6, 0));
        searchRow.add(new JLabel("Search by name:"), BorderLayout.WEST);
        searchRow.add(searchField, BorderLayout.CENTER);

        JPanel top = new JPanel(new GridLayout(0, 1));
        top.add(searchRow);
        top.add(new JLabel("Ctrl-click or Shift-click to choose several cards."));

        panel.add(top, BorderLayout.NORTH);
        panel.add(new JScrollPane(list), BorderLayout.CENTER);
        panel.add(statusLabel, BorderLayout.SOUTH);
        panel.setPreferredSize(new Dimension(480, 420));

        searchField.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                rebuild();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                rebuild();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                rebuild();
            }
        });

        // Keep a running record of what is ticked, even across searches.
        list.addListSelectionListener(e -> {
            if (rebuilding || e.getValueIsAdjusting()) return;
            for (int i = 0; i < listModel.size(); i++) {
                Card card = listModel.get(i);
                if (list.isSelectedIndex(i)) {
                    chosen.add(card);
                } else {
                    chosen.remove(card);
                }
            }
            updateStatus();
        });

        rebuild();
    }

    // Shows the dialogue. Returns the cards the user chose, or an empty list if they cancelled or chose nothing.
    public static List<Card> pick(Component parent, CardCollection source, CardCollection target) {
        CardPicker picker = new CardPicker(source, target);
        int result = JOptionPane.showConfirmDialog(parent, picker.panel,
                "Add cards to " + target.getName(),
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (result != JOptionPane.OK_OPTION) {
            return new ArrayList<>();
        }
        return new ArrayList<>(picker.chosen);
    }

    // Refills the list to match the search text.
    private void rebuild() {
        List<Card> matches = new ArrayList<>();
        for (Card card : source.search(CardField.NAME, searchField.getText())) {
            if (!target.contains(card)) {
                matches.add(card);
            }
        }
        int shown = Math.min(matches.size(), MAX_SHOWN);

        rebuilding = true;
        listModel.clear();
        List<Integer> selectedIndexes = new ArrayList<>();
        for (int i = 0; i < shown; i++) {
            Card card = matches.get(i);
            listModel.addElement(card);
            if (chosen.contains(card)) {
                selectedIndexes.add(i);
            }
        }
        list.setSelectedIndices(selectedIndexes.stream().mapToInt(Integer::intValue).toArray());
        rebuilding = false;

        if (matches.size() > shown) {
            matchText = "Showing the first " + shown + " of " + matches.size()
                    + " matches. Type more of the name to narrow it down.";
        } else {
            matchText = matches.size() + " matching cards.";
        }
        updateStatus();
    }

    private void updateStatus() {
        statusLabel.setText(matchText + "  Selected: " + chosen.size());
    }
}