package megalodonte.components;

import javafx.scene.control.ComboBox;
import javafx.scene.control.ListCell;
import javafx.scene.layout.Pane;
import javafx.application.Platform;
import javafx.util.StringConverter;
import megalodonte.base.state.ReadableState;
import megalodonte.base.theme.ThemeInterface;
import megalodonte.base.theme.ThemeManager;
import megalodonte.props.SelectProps;
import megalodonte.base.state.State;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.function.Function;
import java.util.function.BiPredicate;
import java.lang.reflect.Field;
import megalodonte.base.components.Component;

import static megalodonte.styles.util.StyleUtils.updateBackgroundColor;
import static megalodonte.styles.util.StyleUtils.updateTextColor_Input;
import static megalodonte.styles.util.StyleUtils.updateFontSize;
import static megalodonte.styles.util.StyleUtils.applyStyleProperty;

/**
 * Themed dropdown selection over arbitrary objects, backed by a JavaFX {@link ComboBox}.
 *
 * <p>The Select keeps the full option list in {@code sourceItems}; the ComboBox
 * items are a (possibly filtered) copy of it. Options are shown through a display
 * mapper ({@code toString()} by default) while the selected value stays the original
 * object. Cells are custom so the popup follows the theme (background, hover and
 * selection colors, theme {@code small} font size) instead of the default Modena
 * blue. Theme colors are read when cells are updated.</p>
 *
 * <p>In searchable mode the ComboBox becomes editable and typing filters options by
 * a case-insensitive "contains" match on their display text. Unlike the Android
 * Select, which binds a {@code String} state to a fixed option list, the desktop
 * version is generic and its items may come from a state.</p>
 *
 * <p>All methods must be called on the JavaFX Application Thread, as must changes
 * to bound states.</p>
 *
 * @param <T> type of the options
 */
public class Select<T> extends Component  {

    private final ComboBox<T> comboBox;
    private final SelectProps selectProps;
    /** Complete option list; the ComboBox items are this list after filtering. */
    private final List<T> sourceItems = new ArrayList<>();
    private BiPredicate<T, T> itemComparator = (a, b) -> a == b;
    private Function<T, String> displayMapper = item -> item == null ? "" : item.toString();
    private boolean searchable;
    /** Whether typed text that matches no option is kept as the selected value. */
    private boolean allowCustomValues;
    /** Converts typed text to a value of type T when it matches no option. */
    private Function<String, T> customValueMapper;
    /** Set while this class writes the editor text, so the editor listener ignores the change. */
    private boolean updatingEditor;
    private Component dropdownIcon;

    /** Creates an empty, non-searchable select with default props. */
    public Select() {
        this(new SelectProps());
    }

    /**
     * Creates an empty select with themed cells.
     *
     * @param props colors, font and size options; when {@code props.isSearchable()}
     *              the select starts in searchable mode
     */
    public Select(SelectProps props) {
        super(new ComboBox<T>(), props);
        this.selectProps = props;
        this.comboBox = (ComboBox<T>) this.node;
        applyDefaultCellTheme();
        if (props.isSearchable()) searchable();
    }

    /**
     * Célula padrão themada (usa item.toString()). displayText(...) troca por uma
     * versão com mapper customizado, mas reaproveita o mesmo estilo de tema — assim
     * o popup do dropdown não volta a ficar com a cor padrão (azul) do JavaFX.
     */
    private void applyDefaultCellTheme() {
        comboBox.setCellFactory(lv -> themedListCell(displayMapper));
        comboBox.setButtonCell(buttonCell(displayMapper));
    }

    /**
     * Célula da lista do popup: recebe fundo/hover/seleção do tema.
     *
     * <p>The style is recomputed when the cell's item, hover or selected flag
     * changes, because cells are recycled by the popup's {@code ListView}.</p>
     *
     * @param mapper converts a non-null item to its displayed text
     * @return a new cell for the popup list
     */
    private ListCell<T> themedListCell(Function<T, String> mapper) {
        ListCell<T> cell = new ListCell<>() {
            /**
             * Shows the mapped text (empty for empty cells or {@code null} items) and
             * re-applies the theme style.
             *
             * @param item  item displayed by this recycled cell
             * @param empty whether the cell has no item
             */
            @Override
            protected void updateItem(T item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? "" : mapper.apply(item));
                styleListCell(this);
            }
        };
        cell.hoverProperty().addListener((obs, was, isHover) -> styleListCell(cell));
        cell.selectedProperty().addListener((obs, was, isSelected) -> styleListCell(cell));
        return cell;
    }

    /**
     * Célula que mostra o valor selecionado com o ComboBox fechado. Fica
     * transparente de propósito: o próprio ComboBox já tem fundo/borda/radius
     * do tema (via SelectProps) — se essa célula também pintar um fundo (como a
     * da lista faz), vira um retângulo reto por cima do box já arredondado.
     *
     * @param mapper converts a non-null item to its displayed text
     * @return a new cell for the closed ComboBox
     */
    private ListCell<T> buttonCell(Function<T, String> mapper) {
        return new ListCell<>() {
            /**
             * Shows the mapped text with the theme {@code small} font size. The text
             * color is the props' explicit text color or, when blank, the theme color
             * of the props' tone ({@code INVERTED} uses the background color).
             *
             * @param item  the selected value
             * @param empty whether nothing is selected
             */
            @Override
            protected void updateItem(T item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? "" : mapper.apply(item));
                updateBackgroundColor(this, "transparent");
                updateFontSize(this, ThemeManager.theme().typography().small());
                var colors = ThemeManager.theme().colors();
                String foreground = selectProps.getTextColor();
                if (foreground == null || foreground.isBlank()) foreground = switch (selectProps.getTone()) {
                    case PRIMARY -> colors.textPrimary();
                    case SECONDARY, DISABLED -> colors.textSecondary();
                    case INVERTED -> colors.background();
                };
                setTextFill(javafx.scene.paint.Color.web(foreground));
            }
        };
    }

    /**
     * Applies the theme look to a popup cell: background is the selection color for
     * the selected item, the hover color under the mouse, otherwise the theme
     * background; text uses the primary text color. Empty cells get no style.
     *
     * @param cell popup cell to style
     */
    private void styleListCell(ListCell<T> cell) {
        if (cell.isEmpty()) {
            cell.setStyle("");
            return;
        }

        ThemeInterface theme = ThemeManager.theme();
        // O popup do dropdown roda numa Scene separada da do ComboBox (ver
        // comentário em SelectProps.applyTheme), então -fx-font-size setado
        // ali não chega até aqui — precisa ser aplicado direto na célula.
        updateFontSize(cell, theme.typography().small());
        String bg = cell.isSelected() ? theme.colors().selection()
                : cell.isHover() ? theme.colors().hover()
                : theme.colors().background();

        updateBackgroundColor(cell, bg);
        updateTextColor_Input(cell, theme.colors().textPrimary());
    }

    /**
     * Replaces the options with a snapshot of {@code items}.
     *
     * <p>The current filter is re-applied, and a selected value is kept, re-matched
     * against the new list with the item comparator.</p>
     *
     * @param items new options in display order; {@code null} clears them
     * @return this Select instance for method chaining
     */
    public Select<T> items(Iterable<T> items) {
        var replacement = new ArrayList<T>();
        if (items != null) items.forEach(replacement::add);
        replaceItems(replacement);
        return this;
    }

    /**
     * Binds the Select items to a reactive {@code State<List<T>>}.
     * When the state changes, the ComboBox items are automatically updated.
     * The state is read immediately; the current selection is kept and re-matched
     * on every update (see {@link #items(Iterable)}).
     * 
     * @param state the {@code State<List<T>>} containing the items; a {@code null} list clears them
     * @return this Select instance for method chaining
     */
    public Select<T> items(State<List<T>> state) {
        state.subscribe(items -> {
            replaceItems(items);
        });
        return this;
    }

//    public Select<T> items(ReadableState<List<T>> state) {
//        state.subscribe(items -> {
//            // Fecha o dropdown antes de trocar a lista
//            comboBox.hide();
//            comboBox.getSelectionModel().clearSelection();
//            comboBox.getItems().clear();
//            if (items != null) {
//                comboBox.getItems().addAll(items);
//            }
//        });
//        return this;
//    }

    /**
     * Read-only variant of {@link #items(State)}, e.g. for derived (mapped) states.
     *
     * @param state list of options, applied immediately and on every change;
     *              a {@code null} list clears them
     * @return this Select instance for method chaining
     */
    public Select<T> items(ReadableState<List<T>> state) {
        state.subscribe(items -> {
            replaceItems(items);
        });
        return this;
    }




    /**
     * Opens the dropdown when {@code condition} becomes {@code true} and closes it
     * when it becomes {@code false}. The state is applied immediately, so a
     * {@code true} value opens the popup as soon as possible; the popup can only show
     * once the select is in a visible window.
     *
     * @param condition whether the dropdown should be open; must not hold {@code null}
     * @return this Select instance for method chaining
     */
    public Select<T> expandWhen(ReadableState<Boolean> condition) {
        condition.subscribe(shouldExpand -> {
            if (shouldExpand) {
                comboBox.show();
            } else {
                comboBox.hide();
            }
        });
        return this;
    }

    /**
     * Binds the selected value in both directions.
     *
     * <p>Choosing an option writes it to the state; in searchable mode, typing text
     * that differs from the selected option clears the selection and writes
     * {@code null}. Setting the state selects the option that the item comparator
     * considers equal (so a freshly loaded copy of an entity selects the instance
     * in the list); if none matches, the given object itself becomes the value even
     * though it is not an option.</p>
     *
     * @param state selected value; {@code null} clears the selection
     * @return this Select instance for method chaining
     */
    public Select<T> value(State<T> state) {
        comboBox.valueProperty().addListener((obs, o, n) -> state.set(n));
        state.subscribe(newValue -> {
            if (newValue != null) {
                T matchingItem = findMatchingItem(newValue);
                comboBox.setValue(matchingItem);
            } else {
                comboBox.setValue(null);
            }
        });
        return this;
    }

    /**
     * Sets a custom comparator to determine if two items are equal.
     * This is useful when working with objects that don't implement equals() properly
     * or when you want to compare items based on a specific field (like ID).
     * 
     * The default compares references ({@code ==}). It is used when the bound value
     * or the item list changes; it does not re-select the current value.
     * 
     * @param comparator function that takes two items and returns true if they should be considered equal
     * @return this Select instance for method chaining
     */
    public Select<T> itemComparator(BiPredicate<T, T> comparator) {
        this.itemComparator = comparator;
        return this;
    }

    /**
     * Finds an item in the ComboBox items list that matches the target value
     * using the custom comparator.
     * 
     * @param target the value to find
     * @return the matching item from the full (unfiltered) list, or {@code target}
     *         itself if not found
     */
    private T findMatchingItem(T target) {
        for (T item : sourceItems) {
            if (itemComparator.test(item, target)) {
                return item;
            }
        }
        return target;
    }

    /**
     * Configures the Select to compare items by their 'id' field using reflection.
     * This is useful for model objects that have an 'id' field but don't implement equals().
     * Only a field declared directly in each object's own class is read (not an
     * inherited one); when either object lacks it, or it cannot be read, the items
     * are considered different unless they are the same reference. IDs are compared
     * with {@code Objects.equals}.
     * 
     * @return this Select instance for method chaining
     */
    public Select<T> compareById() {
        this.itemComparator = (a, b) -> {
            if (a == b) return true;
            if (a == null || b == null) return false;
            
            try {
                Field idFieldA = a.getClass().getDeclaredField("id");
                Field idFieldB = b.getClass().getDeclaredField("id");
                idFieldA.setAccessible(true);
                idFieldB.setAccessible(true);
                
                Object idA = idFieldA.get(a);
                Object idB = idFieldB.get(b);
                
                return java.util.Objects.equals(idA, idB);
            } catch (Exception e) {
                return false;
            }
        };
        return this;
    }
    
    /**
     * Sets custom display text for items while maintaining full object references.
     * 
     * The mapper is used by the popup cells, the closed box, the search filter and,
     * in searchable mode, the editor text converter. Cells are re-created with it.
     * 
     * @param mapper function to convert item to display text; {@code null} restores
     *               {@code toString()}
     * @return this Select instance for method chaining
     */
    public Select<T> displayText(Function<T, String> mapper) {
        this.displayMapper = mapper == null ? item -> item == null ? "" : item.toString() : mapper;
        comboBox.setCellFactory(param -> themedListCell(displayMapper));
        comboBox.setButtonCell(buttonCell(displayMapper));
        if (searchable) configureConverter();
        return this;
    }

    /**
     * Enables an editable, searchable dropdown. Typing filters the available
     * options by their display text while selecting an option still returns the
     * original typed object through {@link #value(State)}.
     *
     * <p>Behavior, all on the JavaFX Application Thread:</p>
     * <ul>
     *   <li>Editing text that differs from the selected option's display text clears
     *       the value (keeping the typed text), filters the options and opens the
     *       popup while focused, or closes it when nothing matches.</li>
     *   <li>Selecting an option writes its display text into the editor.</li>
     *   <li>Opening the popup shows every option when the editor still shows the
     *       selected value, otherwise only matches; it closes again on the next pulse
     *       if the filter leaves nothing.</li>
     *   <li>Pressing the mouse on the editor opens the filtered popup.</li>
     *   <li>Committing text (e.g. Enter) selects the option whose display text equals
     *       it, ignoring case and surrounding spaces; otherwise the value becomes
     *       {@code null}.</li>
     * </ul>
     * <p>The editor is restyled with theme colors and the native arrow is hidden
     * unless a {@link #dropdownIcon(Component)} is set. Calling it again does nothing.
     * To keep text that matches no option as a custom value, call
     * {@link #allowCustomValues(Function)} or {@link #allowCustomText()}.</p>
     *
     * @return this Select instance for method chaining
     */
    public Select<T> searchable() {
        if (searchable) return this;
        searchable = true;
        comboBox.setEditable(true);
        configureConverter();
        applySearchableSkin();
        comboBox.skinProperty().addListener((observable, oldSkin, newSkin) -> applySearchableSkin());
        comboBox.sceneProperty().addListener((observable, oldScene, newScene) -> {
            if (newScene != null) applySearchableSkin();
        });
        comboBox.getEditor().textProperty().addListener((observable, oldText, newText) -> {
            if (updatingEditor) return;
            T selected = comboBox.getValue();
            String selectedText = selected == null ? "" : display(selected);
            if (selected != null && selectedText.equals(newText)) return;
            if (allowCustomValues) {
                // O texto digitado é o valor quando não há opção correspondente: não limpar a seleção.
                updatingEditor = true;
                try {
                    comboBox.setValue(customValueFromText(newText));
                } finally {
                    updatingEditor = false;
                }
                applyFilter(newText);
            } else if (selected != null) {
                updatingEditor = true;
                try {
                    comboBox.setValue(null);
                    comboBox.getEditor().setText(newText);
                } finally {
                    updatingEditor = false;
                }
                applyFilter(newText);
            } else {
                applyFilter(newText);
            }
            if (comboBox.getItems().isEmpty()) {
                comboBox.hide();
            } else if ((comboBox.isFocused() || comboBox.getEditor().isFocused()) && !comboBox.isShowing()) {
                comboBox.show();
            }
        });
        comboBox.valueProperty().addListener((observable, oldValue, newValue) -> {
            if (newValue != null) setEditorText(display(newValue));
        });
        comboBox.setOnShowing(event -> {
            applyFilter(currentFilterQuery());
            if (comboBox.getItems().isEmpty()) Platform.runLater(comboBox::hide);
        });
        comboBox.getEditor().setOnMousePressed(event -> {
            if (!comboBox.isShowing()) {
                applyFilter(allowCustomValues ? currentFilterQuery() : comboBox.getEditor().getText());
                if (!comboBox.getItems().isEmpty()) comboBox.show();
            }
        });
        return this;
    }

    /**
     * Habilita valores livres no modo pesquisável para selects de texto ({@code T = String}):
     * o texto digitado que não corresponde a nenhuma opção é mantido como valor e gravado no
     * {@link State} vinculado, em vez de limpar a seleção.
     *
     * @return this Select instance for method chaining
     */
    @SuppressWarnings("unchecked")
    public Select<T> allowCustomText() {
        return allowCustomValues(text -> (T) text);
    }

    /**
     * Habilita valores livres no modo pesquisável, convertendo o texto digitado que não
     * corresponde a nenhuma opção por meio de {@code customValueMapper}.
     *
     * @param customValueMapper converte o texto digitado em um valor de tipo {@code T}; não pode ser nulo
     * @return this Select instance for method chaining
     * @throws NullPointerException if {@code customValueMapper} is null
     */
    public Select<T> allowCustomValues(Function<String, T> customValueMapper) {
        this.allowCustomValues = true;
        this.customValueMapper = Objects.requireNonNull(customValueMapper, "customValueMapper");
        if (searchable) configureConverter();
        return this;
    }

    /**
     * Query usada para filtrar o popup: quando o editor mostra o valor atual (inclusive um
     * valor livre), exibe todas as opções em vez de filtrar pelo próprio valor.
     *
     * @return texto de filtro, ou {@code ""} quando o editor mostra o valor selecionado
     */
    private String currentFilterQuery() {
        String query = comboBox.getEditor().getText();
        T selected = comboBox.getValue();
        return selected != null && display(selected).equals(query) ? "" : query;
    }

    /**
     * Converte texto digitado ou confirmado em um valor livre.
     *
     * @param text texto a converter
     * @return valor mapeado, sem espaços nas pontas
     */
    private T customValueFromText(String text) {
        return customValueMapper.apply(text == null ? "" : text.trim());
    }

    /**
     * Replaces the native dropdown arrow with a framework component icon.
     *
     * <p>Applied on the next pulse: the arrow button found in the skin gets a
     * transparent background, 7 px padding and {@code icon} as its only child. On a
     * non-searchable select it is applied once, so it only takes effect if the skin
     * already exists by then.</p>
     *
     * @param icon component shown instead of the arrow
     * @return this Select instance for method chaining
     */
    public Select<T> dropdownIcon(Component icon) {
        this.dropdownIcon = icon;
        applySearchableSkin();
        return this;
    }

    /**
     * Restyles the skin's internal nodes on the next pulse ({@code Platform.runLater}),
     * after {@code applyCss()} has created them: a borderless editor with theme
     * background, primary text color and 6 px radius, and the arrow button either
     * hidden (no icon) or showing {@link #dropdownIcon}.
     *
     * <p>Called again when the skin changes or the select enters a scene, because a
     * new skin re-creates those nodes. The arrow button's children are replaced
     * only when the icon is not already there.</p>
     */
    private void applySearchableSkin() {
        Platform.runLater(() -> {
            comboBox.applyCss();
            var colors = ThemeManager.theme().colors();
            var editor = comboBox.getEditor();
            updateBackgroundColor(editor, colors.background());
            updateTextColor_Input(editor, colors.textPrimary());
            applyStyleProperty(editor, "0", "-fx-background-insets");
            applyStyleProperty(editor, "transparent", "-fx-border-color");
            applyStyleProperty(editor, "0", "-fx-border-width");
            applyStyleProperty(editor, "6", "-fx-background-radius");
            applyStyleProperty(editor, "6", "-fx-border-radius");
            var arrowButton = comboBox.lookup(".arrow-button");
            if (arrowButton != null) {
                if (dropdownIcon == null) {
                    arrowButton.setManaged(false);
                    arrowButton.setVisible(false);
                } else {
                    arrowButton.setManaged(true);
                    arrowButton.setVisible(true);
                    applyStyleProperty(arrowButton, "transparent", "-fx-background-color");
                    applyStyleProperty(arrowButton, "0", "-fx-background-insets");
                    applyStyleProperty(arrowButton, "0", "-fx-border-width");
                    applyStyleProperty(arrowButton, "7", "-fx-padding");
                    var nativeArrow = arrowButton.lookup(".arrow");
                    if (nativeArrow != null) nativeArrow.setVisible(false);
                    if (arrowButton instanceof Pane pane
                            && !pane.getChildren().contains(dropdownIcon.getJavaFxNode())) {
                        pane.getChildren().setAll(dropdownIcon.getJavaFxNode());
                    }
                }
            }
        });
    }

    /**
     * Installs the converter an editable ComboBox uses between its value and the
     * editor text, based on the current display mapper.
     */
    private void configureConverter() {
        comboBox.setConverter(new StringConverter<>() {
            /**
             * Converts the value to the editor text.
             *
             * @param item value to show
             * @return its display text, or {@code ""} for {@code null}
             */
            @Override public String toString(T item) { return display(item); }

            /**
             * Converts committed editor text back to a value by searching every option
             * (not just the filtered ones) for an equal display text, ignoring case.
             *
             * @param text committed editor text
             * @return the first matching option, the mapped custom value when free text is enabled,
             *         or {@code null} when none matches
             */
            @Override public T fromString(String text) {
                String expected = text == null ? "" : text.trim();
                T match = sourceItems.stream()
                        .filter(item -> display(item).equalsIgnoreCase(expected))
                        .findFirst().orElse(null);
                if (match != null) return match;
                return allowCustomValues ? customValueFromText(expected) : null;
            }
        });
    }

    /**
     * Stores the new full option list, re-applies the current search text (searchable
     * mode) or shows all options, and restores the previously selected value by
     * matching it against the new list.
     *
     * @param items new options; {@code null} clears them
     */
    private void replaceItems(Iterable<T> items) {
        T selected = comboBox.getValue();
        sourceItems.clear();
        if (items != null) items.forEach(sourceItems::add);
        applyFilter(searchable ? comboBox.getEditor().getText() : "");
        if (selected != null) comboBox.setValue(findMatchingItem(selected));
    }

    /**
     * Replaces the ComboBox items with the options matching {@code query}.
     *
     * @param query search text; blank shows every option
     */
    private void applyFilter(String query) {
        comboBox.getItems().setAll(filteredItems(sourceItems, query, displayMapper));
    }

    /**
     * Pure filtering rule, package-private for tests: keeps the options whose display
     * text contains the query, ignoring case ({@link Locale#ROOT}) and the query's
     * surrounding whitespace. Accents are not normalized ("Sao" does not match "São").
     *
     * @param source  all options, in order
     * @param query   search text; {@code null} or blank keeps every option
     * @param display maps an option to its text; {@code null} items and {@code null}
     *                texts never match a non-blank query
     * @param <T>     type of the options
     * @return an immutable list of the matching options, in source order
     */
    static <T> List<T> filteredItems(List<T> source, String query, Function<T, String> display) {
        String normalized = query == null ? "" : query.strip().toLowerCase(Locale.ROOT);
        if (normalized.isEmpty()) return List.copyOf(source);
        return source.stream().filter(item -> {
            String text = item == null ? "" : display.apply(item);
            return text != null && text.toLowerCase(Locale.ROOT).contains(normalized);
        }).toList();
    }

    /**
     * Null-safe display text of an option.
     *
     * @param item option, possibly {@code null}
     * @return the mapper's text, or {@code ""} when the item or the text is {@code null}
     */
    private String display(T item) {
        if (item == null) return "";
        String value = displayMapper.apply(item);
        return value == null ? "" : value;
    }

    /**
     * Writes the editor text without triggering the search listener, which would
     * otherwise treat it as typing and clear the selection.
     *
     * @param value text to show in the editor
     */
    private void setEditorText(String value) {
        updatingEditor = true;
        try {
            comboBox.getEditor().setText(value);
        } finally {
            updatingEditor = false;
        }
    }
}
