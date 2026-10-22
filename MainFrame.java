import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;

/** The main window: a table of the collection plus Add / Edit / Remove buttons. */
public class MainFrame extends JFrame {

    private final CardCollection collection;
    private final CardTableModel tableModel;
    private final JTable table;

    public MainFrame(CardCollection collection) {
        super(collection.getName());
        this.collection = collection;
        this.tableModel = new CardTableModel(collection);
        this.table = new JTable(tableModel);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setFillsViewportHeight(true);

        JButton addButton = new JButton("Add Card");
        JButton editButton = new JButton("Edit Card");
        JButton removeButton = new JButton("Remove Card");
        addButton.addActionListener(e -> addCard());
        editButton.addActionListener(e -> editCard());
        removeButton.addActionListener(e -> removeCard());

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT));
        buttons.add(addButton);
        buttons.add(editButton);
        buttons.add(removeButton);

        add(new JScrollPane(table), BorderLayout.CENTER);
        add(buttons, BorderLayout.SOUTH);

        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(800, 500);
        setLocationRelativeTo(null);
    }

    private void addCard() {
        CardForm form = new CardForm(null);
        while (true) {
            int result = JOptionPane.showConfirmDialog(this, form, "Add Card",
                    JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
            if (result != JOptionPane.OK_OPTION) return;
            try {
                Card card = new Card(form.readName(), form.readColours(),
                        form.readQuantity(), form.readType(), form.readSetID());
                collection.addCard(card);
                tableModel.refresh();
                return;
            } catch (IllegalArgumentException ex) {
                showError(ex.getMessage());
            }
        }
    }

    private void editCard() {
        Card card = selectedCard();
        if (card == null) return;

        CardForm form = new CardForm(card);
        while (true) {
            int result = JOptionPane.showConfirmDialog(this, form, "Edit Card",
                    JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
            if (result != JOptionPane.OK_OPTION) return;
            try {
                // setName runs first: it is the only one that can reject input.
                card.setName(form.readName());
                card.setColourIdentity(form.readColours());
                card.setQuantity(form.readQuantity());
                card.setType(form.readType());
                card.setSetID(form.readSetID());
                tableModel.refresh();
                return;
            } catch (IllegalArgumentException ex) {
                showError(ex.getMessage());
            }
        }
    }

    private void removeCard() {
        Card card = selectedCard();
        if (card == null) return;

        int answer = JOptionPane.showConfirmDialog(this,
                "Remove " + card.getName() + " from the collection?",
                "Remove Card", JOptionPane.YES_NO_OPTION);
        if (answer == JOptionPane.YES_OPTION) {
            collection.removeCard(card);
            tableModel.refresh();
        }
    }

    /** The selected card, or null (after telling the user) if none is selected. */
    private Card selectedCard() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Select a card in the table first.");
            return null;
        }
        return tableModel.getCardAt(table.convertRowIndexToModel(row));
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Invalid card",
                JOptionPane.ERROR_MESSAGE);
    }
}