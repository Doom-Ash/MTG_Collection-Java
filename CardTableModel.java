import javax.swing.table.AbstractTableModel;

/**
 * Feeds a CardCollection into a JTable. The columns come from the
 * collection's visible fields, so changing the headers changes the table.
 */
public class CardTableModel extends AbstractTableModel {

    private final CardCollection collection;

    public CardTableModel(CardCollection collection) {
        this.collection = collection;
    }

    @Override
    public int getRowCount() {
        return collection.size();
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
        Card card = collection.getCards().get(row);
        return collection.getVisibleFields().get(column).valueFor(card);
    }

    /** The card shown on the given row (a model row, not a view row). */
    public Card getCardAt(int row) {
        return collection.getCards().get(row);
    }

    /** Call after cards are added, removed or edited. */
    public void refresh() {
        fireTableDataChanged();
    }

    /** Call after the collection's headers change. */
    public void refreshColumns() {
        fireTableStructureChanged();
    }
}