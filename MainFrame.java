package MagicCollection;

// Imports needed for this class
import javax.swing.DefaultComboBoxModel;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.io.IOException;
import java.nio.file.Path;
import java.util.List;
import java.util.function.Consumer;

/**
 * The main window: pick a collection, search it by name, and add, edit or
 * remove cards. The File menu opens a library file or saves it somewhere else.
 */
public class MainFrame extends JFrame {

    private CollectionStore store;
    private final CollectionStorage storage;
    private final AppSettings settings;

    private final CardTableModel tableModel;
    private final JTable table;

    private final DefaultComboBoxModel<CardCollection> collectionModel = new DefaultComboBoxModel<>();
    private final JComboBox<CardCollection> collectionBox = new JComboBox<>(collectionModel);
    private final JTextField searchField = new JTextField(20);
    private final JLabel countsLabel = new JLabel();

    private final JButton addButton = new JButton("Add Card");
    private final JButton addMultipleButton = new JButton("Add Multiple Cards");
    private final JButton editButton = new JButton("Edit Card");
    private final JButton removeButton = new JButton("Remove Card");
    private final JButton newCollectionButton = new JButton("New Collection");
    private final JButton renameButton = new JButton("Rename");
    private final JButton deleteButton = new JButton("Delete Collection");
    private final JButton columnsButton = new JButton("Choose Columns...");

    private CardCollection currentCollection;   // the collection being shown
    private boolean updatingBox = false;        // true while we refill the drop-down ourselves

    public MainFrame(CollectionStore store, CollectionStorage storage, AppSettings settings) {
        super("Magic Collection");
        this.store = store;
        this.storage = storage;
        this.settings = settings;

        this.tableModel = new CardTableModel(store.getMain());
        this.table = new JTable(tableModel);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setFillsViewportHeight(true);

        buildMenu();
        buildLayout();
        wireListeners();

        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(950, 560);
        setLocationRelativeTo(null);

        refreshCollectionBox(store.getMain());
        updateTitle();
    }

    // --- Building the window ---------------------------------------------

    private void buildMenu() {
        JMenuItem openItem = new JMenuItem("Open Library...");
        JMenuItem saveAsItem = new JMenuItem("Save Library As...");
        openItem.addActionListener(_ -> openLibrary());
        saveAsItem.addActionListener(_ -> saveLibraryAs());

        JMenu fileMenu = new JMenu("File");
        fileMenu.add(openItem);
        fileMenu.add(saveAsItem);

        JMenuBar menuBar = new JMenuBar();
        menuBar.add(fileMenu);
        setJMenuBar(menuBar);
    }

    private void buildLayout() {
        JPanel collectionRow = new JPanel(new FlowLayout(FlowLayout.LEFT));
        collectionRow.add(new JLabel("Collection:"));
        collectionRow.add(collectionBox);
        collectionRow.add(newCollectionButton);
        collectionRow.add(renameButton);
        collectionRow.add(deleteButton);
        collectionRow.add(columnsButton);

        JPanel searchRow = new JPanel(new FlowLayout(FlowLayout.LEFT));
        searchRow.add(new JLabel("Search by name:"));
        searchRow.add(searchField);

        JPanel top = new JPanel(new GridLayout(0, 1));
        top.add(collectionRow);
        top.add(searchRow);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT));
        buttons.add(addButton);
        buttons.add(addMultipleButton);
        buttons.add(editButton);
        buttons.add(removeButton);

        JPanel countsRow = new JPanel(new FlowLayout(FlowLayout.LEFT));
        countsRow.add(countsLabel);

        JPanel bottom = new JPanel(new GridLayout(0, 1));
        bottom.add(buttons);
        bottom.add(countsRow);

        add(top, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        add(bottom, BorderLayout.SOUTH);
    }

    private void wireListeners() {
        collectionBox.addActionListener(_ -> {
            if (updatingBox) return;
            CardCollection selected = (CardCollection) collectionBox.getSelectedItem();
            if (selected != null && selected != currentCollection) {
                showCollection(selected);
            }
        });

        searchField.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) { applySearch(); }

            @Override
            public void removeUpdate(DocumentEvent e) { applySearch(); }

            @Override
            public void changedUpdate(DocumentEvent e) { applySearch(); }
        });

        addButton.addActionListener(_ -> onAdd());
        addMultipleButton.addActionListener(_ -> addMultipleCards());
        editButton.addActionListener(_ -> editCard());
        removeButton.addActionListener(_ -> onRemove());
        newCollectionButton.addActionListener(_ -> newCollection());
        renameButton.addActionListener(_ -> renameCollection());
        deleteButton.addActionListener(_ -> deleteCollection());
        columnsButton.addActionListener(_ -> chooseColumns());
    }

    // --- Switching collections ---------------------------------------------

    /** Refills the drop-down from the store, selects one collection and shows it. */
    private void refreshCollectionBox(CardCollection toSelect) {
        updatingBox = true;
        collectionModel.removeAllElements();
        for (CardCollection collection : store.getAllCollections()) {
            collectionModel.addElement(collection);
        }
        collectionModel.setSelectedItem(toSelect);
        updatingBox = false;
        showCollection(toSelect);
    }

    private void showCollection(CardCollection collection) {
        currentCollection = collection;
        searchField.setText("");
        tableModel.setCollection(collection);
        updateControls();
        updateCounts();
    }

    /** Buttons change meaning depending on whether the main collection is shown. */
    private void updateControls() {
        boolean isMain = store.isMain(currentCollection);
        addButton.setText(isMain ? "Add Card" : "Add From Main...");
        removeButton.setText(isMain ? "Remove Card" : "Remove From Collection");
        addMultipleButton.setEnabled(isMain);   // subcollections already pick several cards at once
        renameButton.setEnabled(!isMain);
        deleteButton.setEnabled(!isMain);
        columnsButton.setEnabled(!isMain);
    }

    /** Shows how many different cards, and how many copies in total, the collection holds. */
    private void updateCounts() {
        countsLabel.setText(String.format("Unique cards in collection: %,d      Total cards in collection: %,d",
                currentCollection.getCards().size(), currentCollection.getTotalQuantity()));
    }

    private void applySearch() {
        tableModel.setFilter(searchField.getText());
    }

    private void updateTitle() {
        setTitle("Magic Collection - " + storage.getFile().toAbsolutePath());
    }

    // --- Card actions ----------------------------------------------------------

    private void onAdd() {
        if (store.isMain(currentCollection)) {
            addNewCard();
        } else {
            addFromMain();
        }
    }

    private void onRemove() {
        if (store.isMain(currentCollection)) {
            removeFromLibrary();
        } else {
            removeFromCollection();
        }
    }

    /** Main collection: create one brand-new card. */
    private void addNewCard() {
        Card card = askForNewCard("Add Card");
        if (card != null) {
            store.getMain().addCard(card);
            afterChange();
        }
    }

    /**
     * Main collection: keep asking for new cards until the form is left blank
     * (or cancelled). The blank form adds nothing; every card before it is kept.
     */
    private void addMultipleCards() {
        int added = 0;
        Card card = askForNewCard("Add Card 1 (leave blank to finish)");
        while (card != null) {
            store.getMain().addCard(card);
            added++;
            card = askForNewCard("Add Card " + (added + 1) + " (leave blank to finish)");
        }
        if (added > 0) {
            afterChange();
        }
    }

    /** Subcollection: choose existing cards from the main collection. */
    private void addFromMain() {
        List<Card> picked = CardPicker.pick(this, store.getMain(), currentCollection);
        if (picked.isEmpty()) return;
        for (Card card : picked) {
            store.addCardToSubCollection(currentCollection, card);
        }
        afterChange();
    }

    /** Edits the card itself, so the change shows in every collection it is in. */
    private void editCard() {
        Card card = selectedCard();
        if (card == null) return;

        CardForm form = new CardForm(card);
        while (true) {
            int result = JOptionPane.showConfirmDialog(this, form, "Edit Card",
                    JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
            if (result != JOptionPane.OK_OPTION) return;
            try {
                form.applyTo(card);
                afterChange();
                return;
            } catch (IllegalArgumentException ex) {
                showError(ex.getMessage());
            }
        }
    }

    /** Main collection: delete the card from the whole library. */
    private void removeFromLibrary() {
        Card card = selectedCard();
        if (card == null) return;

        if (confirm("Remove " + card.getName() + " from your library?\n"
                + "It will also be removed from every collection it is in.", "Remove Card")) {
            store.removeCardEverywhere(card);
            afterChange();
        }
    }

    /** Subcollection: take the card out of this collection only. */
    private void removeFromCollection() {
        Card card = selectedCard();
        if (card == null) return;

        if (confirm("Remove " + card.getName() + " from " + currentCollection.getName() + "?\n"
                + "It stays in your main collection.", "Remove From Collection")) {
            store.removeCardFromSubCollection(currentCollection, card);
            afterChange();
        }
    }

    // --- Collection actions -------------------------------------------------------

    private void newCollection() {
        promptForName("Name for the new collection:", "", name -> {
            CardCollection created = store.createSubCollection(name);
            refreshCollectionBox(created);
            saveChanges();
        });
    }

    private void renameCollection() {
        if (store.isMain(currentCollection)) return;
        promptForName("New name for this collection:", currentCollection.getName(), name -> {
            store.renameSubCollection(currentCollection, name);
            refreshCollectionBox(currentCollection);
            saveChanges();
        });
    }

    private void deleteCollection() {
        if (store.isMain(currentCollection)) return;
        if (!confirm("Delete the collection \"" + currentCollection.getName() + "\"?\n"
                + "The cards stay in your main collection.", "Delete Collection")) {
            return;
        }
        store.deleteSubCollection(currentCollection);
        refreshCollectionBox(store.getMain());
        saveChanges();
    }

    /** Lets the user tick which headers this collection shows. */
    private void chooseColumns() {
        if (store.isMain(currentCollection)) return;

        List<CardField> chosen = ColumnChooser.choose(this, currentCollection);
        if (chosen.isEmpty()) return;   // cancelled

        currentCollection.setVisibleFields(chosen);
        tableModel.refreshColumns();
        saveChanges();
    }

    // --- Choosing where the library is saved ---------------------------------------

    private void openLibrary() {
        Path path = LibraryFileChooser.chooseFileToOpen(this, storage.getFile());
        if (path == null) return;

        try {
            CollectionStore loaded = new CollectionStorage(path).load();
            storage.setFile(path);
            store = loaded;
            settings.setLastLibraryFile(path);
            refreshCollectionBox(store.getMain());
            updateTitle();
        } catch (IOException ex) {
            showError("Could not open that library:\n" + ex.getMessage());
        }
    }

    private void saveLibraryAs() {
        Path path = LibraryFileChooser.chooseFileToSave(this, storage.getFile());
        if (path == null) return;

        Path previous = storage.getFile();
        storage.setFile(path);
        try {
            storage.save(store);
            settings.setLastLibraryFile(path);
            updateTitle();
        } catch (IOException ex) {
            storage.setFile(previous);   // saving failed, so keep using the old file
            showError("Could not save the library:\n" + ex.getMessage());
        }
    }

    // --- Helpers ---------------------------------------------------------------------

    /**
     * Shows a blank card form until it holds a valid card, and returns that card.
     * Returns null if the user cancels or leaves the form blank. Invalid input
     * shows an error and reopens the form.
     */
    private Card askForNewCard(String title) {
        CardForm form = new CardForm();
        while (true) {
            int result = JOptionPane.showConfirmDialog(this, form, title,
                    JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
            if (result != JOptionPane.OK_OPTION || form.isBlank()) return null;
            try {
                return form.createCard();
            } catch (IllegalArgumentException ex) {
                showError(ex.getMessage());
            }
        }
    }

    /**
     * Asks for a collection name until onName accepts it or the user cancels.
     * A rejected name shows the error and is offered again for correcting.
     */
    private void promptForName(String message, String initialName, Consumer<String> onName) {
        String suggestion = initialName;
        while (true) {
            String name = JOptionPane.showInputDialog(this, message, suggestion);
            if (name == null) return;
            try {
                onName.accept(name);
                return;
            } catch (IllegalArgumentException ex) {
                showError(ex.getMessage());
                suggestion = name;
            }
        }
    }

    private boolean confirm(String message, String title) {
        return JOptionPane.showConfirmDialog(this, message, title,
                JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION;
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

    /** Refreshes the table and drop-down after a change, then saves. */
    private void afterChange() {
        tableModel.refresh();
        updateCounts();
        collectionBox.repaint();
        saveChanges();
    }

    /** Writes the library to disk; tells the user if that fails. */
    private void saveChanges() {
        try {
            storage.save(store);
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this,
                    "Could not save your library:\n" + ex.getMessage(),
                    "Save failed", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Problem",
                JOptionPane.ERROR_MESSAGE);
    }
}