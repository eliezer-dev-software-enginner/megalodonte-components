package megalodonte.components;

import javafx.beans.value.ChangeListener;
import javafx.scene.control.*;
import megalodonte.base.components.Component;
import megalodonte.base.theme.ThemeManager;
import java.util.List;
import java.util.Objects;
import java.util.function.IntConsumer;

/**
 * Virtualized, keyboard-accessible data list. Platform controls stay inside the framework.
 * <p>
 * Rendered as a single-selection JavaFX {@link ListView}: only visible rows
 * have cells, so long lists stay cheap. Every row is 54 px tall and shows an
 * optional badge and the label on the first line and the optional detail on
 * the second, cut with an ellipsis when too long. Colors are read from the
 * theme once, when the list is built. Arrow keys, Home/End and Page Up/Down
 * come from {@code ListView}. Use it on the JavaFX Application Thread.
 * </p>
 */
public final class DataList extends Component implements AutoCloseable {
    /**
     * One row.
     *
     * @param label  main text; must not be {@code null}
     * @param detail second line; empty for none, must not be {@code null}
     * @param badge  short prefix such as a status; empty for none, must not be {@code null}
     */
    public record Item(String label, String detail, String badge) {
        /**
         * Rejects {@code null} parts; use empty strings for missing text.
         *
         * @throws NullPointerException when any component is {@code null}
         */
        public Item { Objects.requireNonNull(label); Objects.requireNonNull(detail); Objects.requireNonNull(badge); }
    }
    private final ListView<Item> list;
    /** Kept so {@link #close()} can detach it from the selection model. */
    private final ChangeListener<Number> selectionListener;
    private IntConsumer onSelect = index -> {};
    /** True while the list is changed by code, so the change is not reported as a user selection. */
    private boolean updating;
    /**
     * Creates an empty list with the "Nenhum item" placeholder.
     * <p>
     * Loads {@code /desktop-list.css} from the classpath for the shared list
     * styling and paints surface, border and text with the current theme. The
     * focus ring is hidden because the selected row already shows focus.
     * </p>
     *
     * @throws NullPointerException when {@code /desktop-list.css} is missing
     *                              from the classpath
     */
    public DataList() {
        super(new ListView<Item>());
        @SuppressWarnings("unchecked") var control = (ListView<Item>) node;
        list = control;
        list.setFixedCellSize(54);
        list.getStyleClass().add("megalodonte-data-list");
        list.getStylesheets().add(getClass().getResource("/desktop-list.css").toExternalForm());
        var colors = ThemeManager.theme().colors();
        var placeholder = new Label("Nenhum item");
        placeholder.setStyle("-fx-text-fill: " + colors.textSecondary() + ";");
        list.setPlaceholder(placeholder);
        list.setStyle("-fx-background-color: " + colors.surface() + "; -fx-control-inner-background: " + colors.surface() + "; -fx-text-fill: " + colors.textPrimary() + "; -fx-font-size: 13px; -fx-focus-color: transparent; -fx-faint-focus-color: transparent; -fx-background-insets: 0; -fx-border-color: " + colors.border() + ";");
        list.setCellFactory(view -> new ListCell<>() {
            // A zero preferred width lets the cell shrink to the list width, so long
            // text is cut with an ellipsis instead of adding a horizontal scroll bar.
            { setTextOverrun(OverrunStyle.ELLIPSIS); setPrefWidth(0); }
            /**
             * Shows {@code "badge  label\ndetail"}, leaving out the badge and the
             * detail line when they are blank, and exposes the same text to screen
             * readers. Cells are reused while scrolling, so the background is
             * recomputed here: hover color when selected, surface otherwise.
             *
             * @param item  row to show, or {@code null} for an empty cell
             * @param empty whether the cell is below the last row
             */
            @Override protected void updateItem(Item item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? null : (item.badge().isBlank() ? "" : item.badge() + "  ") + item.label() + (item.detail().isBlank() ? "" : "\n" + item.detail()));
                setAccessibleText(getText());
                setGraphic(null);
                setStyle("-fx-background-color: " + (isSelected() ? colors.hover() : colors.surface()) + "; -fx-text-fill: " + colors.textPrimary() + ";");
            }
        });
        // Report only selections made by the user; programmatic ones set `updating`.
        selectionListener = (observable, previous, next) -> { if (!updating) onSelect.accept(next.intValue()); };
        list.getSelectionModel().selectedIndexProperty().addListener(selectionListener);
    }
    /**
     * Atomic replacement preserves the current index when possible and emits no business action.
     * <p>
     * The selection is kept by position, not by item: if row 3 was selected and
     * the new list has at least 4 rows, row 3 stays selected even if it now
     * holds another item; otherwise nothing is selected. The callback set with
     * {@link #onSelect(IntConsumer)} is not called.
     * </p>
     *
     * @param items new rows, copied; must not be {@code null} nor contain {@code null}
     * @throws NullPointerException when {@code items} or one of its elements is {@code null}
     */
    public void setItems(List<Item> items) {
        var checked = List.copyOf(items);
        int selected = selectedIndex();
        updating = true;
        try { list.getItems().setAll(checked); list.getSelectionModel().clearSelection(); if (selected >= 0 && selected < checked.size()) list.getSelectionModel().select(selected); }
        finally { updating = false; }
    }
    /**
     * Selects a row by code and scrolls it into view, without calling the
     * {@link #onSelect(IntConsumer)} callback.
     *
     * @param index row to select; any index outside the list clears the selection
     */
    public void select(int index) {
        updating = true;
        try { if (index < 0 || index >= list.getItems().size()) list.getSelectionModel().clearSelection(); else { list.getSelectionModel().select(index); list.scrollTo(index); } }
        finally { updating = false; }
    }
    /**
     * Returns the selected row.
     *
     * @return the selected index, or {@code -1} when nothing is selected
     */
    public int selectedIndex() { return list.getSelectionModel().getSelectedIndex(); }
    /**
     * Returns the rows currently shown.
     *
     * @return an immutable copy of the rows
     */
    public List<Item> items() { return List.copyOf(list.getItems()); }
    /**
     * Sets the action run when the user selects a row with the mouse or the
     * keyboard, replacing the previous one. Programmatic changes through
     * {@link #setItems(List)} and {@link #select(int)} do not call it.
     *
     * @param callback receives the new index, or {@code -1} when the user clears the selection
     * @throws NullPointerException when {@code callback} is {@code null}
     */
    public void onSelect(IntConsumer callback) { onSelect = Objects.requireNonNull(callback); }
    /**
     * Releases the list: detaches the selection listener, drops the callback
     * and the rows, and removes the cell factory so cells no longer reference
     * theme colors. The list is not meant to be shown again afterwards.
     */
    @Override public void close() {
        list.getSelectionModel().selectedIndexProperty().removeListener(selectionListener);
        onSelect = index -> {};
        list.getItems().clear();
        list.setCellFactory(null);
    }
}
