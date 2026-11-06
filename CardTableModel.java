package MagicCollection;

// Imports needed for this class
import javax.swing.table.AbstractTableModel;
import java.util.ArrayList;
import java.util.List;

/*
 * Feeds a CardCollection into a JTable. The columns come from the
 * collection's visible fields, and an optional name filter narrows the rows.
 * The collection shown can be switched with setCollection.
 */

public class CardTableModel extends AbstractTableModel {

    private CardCollection collection;
    private String filter = "";
    private List<Card> rows = new ArrayList<>();

    public CardTableModel(CardCollection collection) {
        this.collection = collection;
        reloadRows();
    }

    @Override
    public int getRowCount() {
        return rows.size();
    }

    @Override
    public int getColumnCount() {
        return collection.getVisibleFields().size();
    }

    @Override
    public String getColumnName(int column) {
        return collection.getVisibleFields().get(column).getHeader();
    }

    @Override
    public Object getValueAt(int row, int column) {
        Card card = rows.get(row);
        return collection.getVisibleFields().get(column).valueFor(card);
    }

    // The card shown on the given row (a model row, not a view row).
    public Card getCardAt(int row) {
        return rows.get(row);
    }

    // Switches the table to a different collection.
    public void setCollection(CardCollection collection) {
        this.collection = collection;
        refreshColumns();
    }

    // Only rows whose card name contains this text are shown. Blank shows everything.
    public void setFilter(String text) {
        this.filter = (text == null) ? "" : text;
        refresh();
    }

    // Call after cards are added, removed or edited.
    public void refresh() {
        reloadRows();
        fireTableDataChanged();
    }

    // Call after the collection's headers change.
    public void refreshColumns() {
        reloadRows();
        fireTableStructureChanged();
    }

    private void reloadRows() {
        rows = collection.search(CardField.NAME, filter);
    }
}