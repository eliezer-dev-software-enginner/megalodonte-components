package megalodonte.components;

import javafx.scene.control.*;
import javafx.scene.input.*;
import megalodonte.base.components.Component;
import megalodonte.base.theme.ThemeManager;
import java.util.Arrays;
import java.util.Objects;

/**
 * Virtualized unified diff with line selection, keyboard navigation and clipboard support.
 * <p>
 * Rendered as a JavaFX {@link ListView} with one 23 px monospace row per diff
 * line, so very long diffs only create cells for the visible lines. Rows are
 * tinted by {@link Kind}: green for added, red for removed, blue for hunk
 * headers and the theme background for file headers. Several lines can be
 * selected (Shift/Ctrl-click, Shift+arrows); Ctrl+C (Cmd+C on macOS) or the
 * context menu copies them, and the context menu can also copy the whole diff.
 * Theme colors are read once, when the view is built. Use it on the JavaFX
 * Application Thread.
 * </p>
 */
public final class DiffView extends Component implements AutoCloseable {
    /** Role of a line in a unified diff, used to pick its background. */
    public enum Kind { /** File header line ({@code diff}, {@code index}, {@code ---}, {@code +++}). */ HEADER, /** Hunk header starting with {@code @@}. */ HUNK, /** Added line ({@code +}). */ ADDED, /** Removed line ({@code -}). */ REMOVED, /** Unchanged or unrecognized line. */ CONTEXT }
    private final ListView<String> list;
    private final ContextMenu menu;
    /** Full diff as given to {@link #setText(String)}, kept for "copy all". */
    private String text = "";
    /**
     * Creates an empty view with a placeholder asking the user to pick a file.
     *
     * @throws NullPointerException when {@code /desktop-list.css} is missing from the classpath
     */
    public DiffView() {
        super(new ListView<String>());
        @SuppressWarnings("unchecked") var control = (ListView<String>) node;
        list = control;
        list.setFixedCellSize(23);
        list.getStyleClass().add("megalodonte-diff-view");
        list.getStylesheets().add(getClass().getResource("/desktop-list.css").toExternalForm());
        list.getSelectionModel().setSelectionMode(SelectionMode.MULTIPLE);
        var colors = ThemeManager.theme().colors();
        var placeholder = new Label("Selecione um arquivo para visualizar as alterações");
        placeholder.setStyle("-fx-text-fill: " + colors.textSecondary() + ";");
        list.setPlaceholder(placeholder);
        list.setStyle("-fx-font-family: monospace; -fx-font-size: 12px; -fx-control-inner-background: " + colors.surface() + "; -fx-focus-color: transparent; -fx-faint-focus-color: transparent; -fx-background-insets: 0; -fx-border-color: " + colors.border() + ";");
        list.setCellFactory(view -> new ListCell<>() {
            // Selection changes do not call updateItem, so repaint on them too.
            { selectedProperty().addListener((observable, previous, selected) -> paint()); }
            /**
             * Shows the raw diff line and repaints the row, since cells are reused while scrolling.
             *
             * @param item  diff line, or {@code null} for an empty cell
             * @param empty whether the cell is below the last line
             */
            @Override protected void updateItem(String item, boolean empty) { super.updateItem(item, empty); setText(empty ? null : item); paint(); }
            /**
             * Sets the row background from the line kind, or the theme hover
             * color when selected. The added/removed/hunk tints are fixed dark
             * colors, not theme colors. Empty rows lose any inline style.
             */
            private void paint() {
                if (isEmpty() || getItem() == null) { setStyle(""); return; }
                String background = switch (kind(getItem())) { case ADDED -> "#1c3a2a"; case REMOVED -> "#44262b"; case HUNK -> "#24384c"; case HEADER -> colors.background(); default -> colors.surface(); };
                setStyle("-fx-text-fill: " + colors.textPrimary() + "; -fx-background-color: " + (isSelected() ? colors.hover() : background) + "; -fx-font-family: monospace;");
            }
        });
        var selected = new javafx.scene.control.MenuItem("Copiar linhas selecionadas"); selected.setOnAction(event -> copy(selectedText()));
        var all = new javafx.scene.control.MenuItem("Copiar diff completo"); all.setOnAction(event -> copy(text));
        menu = new ContextMenu(selected, all); list.setContextMenu(menu);
        // isShortcutDown() is Ctrl on Windows/Linux and Cmd on macOS.
        list.setOnKeyPressed(event -> { if (event.isShortcutDown() && event.getCode() == KeyCode.C) { copy(selectedText()); event.consume(); } });
    }
    /**
     * Classifies one line of unified diff output by its prefix.
     * <p>
     * File headers ({@code diff }, {@code index }, {@code --- }, {@code +++ })
     * are checked before the single {@code +}/{@code -} prefixes, otherwise
     * {@code +++ b/file} would count as an added line. As a consequence, an
     * added line whose content starts with {@code "++ "} (or a removed line
     * starting with {@code "-- "}) is also shown as a header.
     * </p>
     *
     * @param line one line without its line break; must not be {@code null}
     * @return the line kind; anything unrecognized, including blank lines, is {@link Kind#CONTEXT}
     */
    public static Kind kind(String line) {
        if (line.startsWith("diff ") || line.startsWith("index ") || line.startsWith("--- ") || line.startsWith("+++ ")) return Kind.HEADER;
        if (line.startsWith("@@")) return Kind.HUNK;
        if (line.startsWith("+")) return Kind.ADDED;
        if (line.startsWith("-")) return Kind.REMOVED;
        return Kind.CONTEXT;
    }
    /**
     * Replaces the diff, clears the selection and scrolls to the top.
     * <p>
     * The text is split on {@code \n} and {@code \r\n}, keeping trailing empty
     * lines, so a diff ending with a line break shows one empty last row. An
     * empty string shows the placeholder.
     * </p>
     *
     * @param value unified diff text
     * @throws NullPointerException when {@code value} is {@code null}
     */
    public void setText(String value) {
        text = Objects.requireNonNull(value);
        list.getSelectionModel().clearSelection();
        list.getItems().setAll(text.isEmpty() ? java.util.List.of() : Arrays.asList(text.split("\\r?\\n", -1)));
        list.scrollTo(0);
    }
    /**
     * Returns the diff exactly as last given, with its original line breaks.
     *
     * @return the full diff text, or an empty string
     */
    public String text() { return text; }
    /**
     * Joins the selected lines with {@code \n}, in the order kept by the
     * selection model, which may follow the clicks rather than the diff order.
     *
     * @return the selected lines, or an empty string when none is selected
     */
    public String selectedText() { return String.join("\n", list.getSelectionModel().getSelectedItems()); }
    /**
     * Puts plain text on the system clipboard, replacing its content.
     *
     * @param value text to copy; must not be {@code null}
     */
    private static void copy(String value) { var content = new ClipboardContent(); content.putString(value); javafx.scene.input.Clipboard.getSystemClipboard().setContent(content); }
    /**
     * Releases the view: hides the context menu, detaches every handler and
     * the cell factory and drops the text. The view is not meant to be shown again.
     */
    @Override public void close() {
        menu.hide(); menu.getItems().forEach(item -> item.setOnAction(null));
        list.setContextMenu(null); list.setOnKeyPressed(null); list.setCellFactory(null); list.getItems().clear(); text = "";
    }
}
