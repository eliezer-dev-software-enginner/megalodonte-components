package megalodonte.components;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TableCell;
import javafx.scene.control.SelectionMode;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.event.EventHandler;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import megalodonte.base.state.State;
import megalodonte.base.state.ReadableState;
import megalodonte.base.theme.ThemeManager;
import megalodonte.props.SimpleTableProps;

import java.util.List;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.function.Function;
import megalodonte.base.components.Component;
/**
 * Themed data table backed by a JavaFX {@link TableView}, configured through a
 * fluent column builder ({@link #header()}).
 *
 * <p>Rows are the objects themselves; every column turns a row into text with a
 * value extractor (exceptions and {@code null} become an empty cell). Data comes
 * either from a reactive list ({@link #fromData(ReadableState)}), optionally split
 * into client-side pages ({@link #paginate(int)}), or from the imperative
 * {@link #addItem}/{@link #removeItem}/{@link #clear()} methods. Columns without a
 * fixed width are auto-sized from the measured text of the header and the visible
 * rows.</p>
 *
 * <p>Built-in behavior: rows keep the hover/selection/zebra row factory of
 * {@link SimpleTableProps}; Escape anywhere in the scene clears the row selection;
 * wheel events never leak to an enclosing scroll pane; the table has a 200 px
 * minimum height and grows inside a {@code VBox}. All methods must be called on the
 * JavaFX Application Thread. Unlike the Android {@code SimpleTable}, this one
 * supports pagination, checkbox multi-selection, image and editable columns and
 * export.</p>
 *
 * @param <T> type of the row objects
 */
public class SimpleTable<T> extends Component  {

    private final TableView<T> tableView;
    /** Rows currently displayed (the current page when paginated). */
    private final ObservableList<T> items;
    /** Rows ticked in the checkbox column; may include rows of other pages. */
    private final ObservableList<T> checkedItems;
    private Consumer<T> onItemSelectChange;
    private Consumer<T> onItemDoubleClick;
    private Consumer<Boolean> onChangeFocus;
    private Consumer<List<T>> onItemsSelectChange;
    private javafx.scene.control.CheckBox selectAllCheckBox;
    private final EventHandler<KeyEvent> clearSelectionOnEscape;

    // Cache por tabela — evita reler/redecodificar do disco a cada recycle de célula
    // enquanto rola (TableView virtualiza: a mesma imagem passa por updateItem() várias
    // vezes conforme o usuário rola pra cima/baixo). Uma entrada com valor null (falha
    // ao carregar) não fica em cache — tenta de novo na próxima vez, de propósito.
    private final java.util.Map<String, javafx.scene.image.Image> imageCache = new java.util.HashMap<>();
    /** Columns created without a fixed width, re-measured whenever the rows change. */
    private final List<AutoSizedColumn<T>> autoSizedColumns = new java.util.ArrayList<>();
    private final List<ExportableColumn<T>> exportableColumns = new java.util.ArrayList<>();
    private final List<ColumnDefinition<T>> columnDefinitions = new java.util.ArrayList<>();
    /** Extra px added to a measured header title: cell padding plus room for the sort arrow. */
    private static final double HEADER_PADDING_AND_SORT_ICON = 40;
    /** Extra px added to a measured cell text for the cell's left and right padding. */
    private static final double CELL_HORIZONTAL_PADDING = 16;
    /** Px taken by the table's 1 px left and right borders. */
    private static final double TABLE_CHROME_WIDTH = 2;


    //pagination

    /** Complete list from {@link #fromData(ReadableState)}; {@link #items} shows a page of it. */
    private List<T> fullData = List.of();
    private int pageSize = -1; // -1 = paginação desabilitada (comportamento atual, sem mudança)
    private final State<Integer> currentPage = State.of(0); // 0-indexed
    private final State<String> pageLabel = State.of("");
    private final State<String> pageInput = State.of("1");
    private final State<Boolean> hasPreviousPage = State.of(false);
    private final State<Boolean> hasNextPage = State.of(false);
    
    /** Creates an empty table with default props. */
    public SimpleTable() {
        this(new SimpleTableProps());
    }

    private boolean horizontalScrollEnabled = false;


    /**
     * Creates an empty, editable table with no columns.
     *
     * <p>Columns share the width proportionally ({@code CONSTRAINED_RESIZE_POLICY})
     * until {@link #horizontalScroll()} is called. The Escape filter is moved to the
     * table's scene whenever the table changes scene. A wheel event is consumed, and
     * the table scrolled back to the top, when all rows fit in the viewport; this
     * only applies when a fixed cell size has been set on the {@code TableView}.</p>
     *
     * @param props colors, row style and optional maximum height, applied by
     *              {@link Component} before this constructor's own settings
     */
    public SimpleTable(SimpleTableProps props) {
        super(new TableView<>(), props);
        this.tableView = (TableView<T>) this.node;
        this.clearSelectionOnEscape = event -> {
            if (event.getCode() == KeyCode.ESCAPE) tableView.getSelectionModel().clearSelection();
        };
        this.items = FXCollections.observableArrayList();
        this.checkedItems = FXCollections.observableArrayList();
        this.tableView.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY); // default
        this.tableView.setItems(items);
        this.tableView.setEditable(true);
        this.tableView.sceneProperty().addListener((obs, previous, current) -> {
            if (previous != null) {
                previous.removeEventFilter(KeyEvent.KEY_PRESSED, clearSelectionOnEscape);
            }
            if (current != null) {
                current.addEventFilter(KeyEvent.KEY_PRESSED, clearSelectionOnEscape);
            }
        });
        this.tableView.widthProperty().addListener((obs, oldWidth, newWidth) -> {
            if (horizontalScrollEnabled && !newWidth.equals(oldWidth)) {
                adjustAutoSizedColumns();
            }
        });

        // maxHeight (livre por padrão, ou o teto de SimpleTableProps.maxHeight) já foi
        // aplicado por props.apply(node) dentro do super(...) acima — ver
        // SimpleTableProps.applyContainerStyling. Setar de novo aqui sempre sobrescreveria
        // um teto customizado de volta pro padrão, incondicionalmente.
        this.tableView.setMinWidth(0);   // <- não deixa o piso das colunas virar o piso da página
        // Piso mínimo de altura: sem isso, dentro de um ScrollPane com fitToHeight,
        // a tabela encolhe pra caber no viewport em vez de nunca ultrapassá-lo — e
        // como o conteúdo nunca ultrapassa a altura disponível, o scroll de fora
        // nunca ativa. Com um mínimo, quando janela+form+busca+esse mínimo não
        // cabem mais, o overflow acontece de verdade e o scroll externo volta.
        this.tableView.setMinHeight(200);
        javafx.scene.layout.VBox.setVgrow(this.tableView, javafx.scene.layout.Priority.ALWAYS); // <- pede prioridade quando pai é VBox

        // Sem isso, rolar rápido/forte dentro da tabela (ex: chegando no fim da lista
        // numa única passada de roda) deixa o resto do scroll vazar pro ScrollPane da
        // página, rolando ela também. Ver Scroll.confineScrollEvents.
        Scroll.confineScrollEvents(this.tableView);
        this.tableView.addEventFilter(javafx.scene.input.ScrollEvent.SCROLL, event -> {
            if (event.getDeltaY() == 0 || !allRowsFitInViewport()) return;
            event.consume();
            tableView.scrollTo(0);
        });

        loadStyleSheet();
        setupDefaultBehavior();
    }

    /**
     * Lets columns keep their natural widths and shows a horizontal scroll bar when
     * they exceed the table width, instead of squeezing them.
     *
     * <p>Switches to {@code UNCONSTRAINED_RESIZE_POLICY}; from then on auto-sized
     * columns are also widened to fill free space, and re-adjusted whenever the table
     * width changes.</p>
     *
     * @return this table, for chaining
     */
    public SimpleTable<T> horizontalScroll() {
        this.horizontalScrollEnabled = true;
        tableView.setColumnResizePolicy(TableView.UNCONSTRAINED_RESIZE_POLICY);
        adjustAutoSizedColumns();
        return this;
    }

    /**
     * Tells whether every row is visible without scrolling: rows times the fixed
     * cell size is at most the {@code .virtual-flow} height plus a 1 px tolerance for
     * rounding. With 5 rows of 24 px and a 121 px viewport, {@code 120 <= 122} holds.
     *
     * @return {@code false} when no fixed cell size is set or the skin is not laid
     *         out yet, since the total height cannot be known then
     */
    private boolean allRowsFitInViewport() {
        double rowHeight = tableView.getFixedCellSize();
        if (rowHeight <= 0) return false;
        var viewport = tableView.lookup(".virtual-flow");
        return viewport != null && viewport.getLayoutBounds().getHeight() > 0
                && items.size() * rowHeight <= viewport.getLayoutBounds().getHeight() + 1;
    }


    /**
     * Returns the thumbnail for {@code path}, decoding it once per table.
     *
     * <p>The image is loaded in the background, scaled to fit a {@code size} square
     * with its aspect ratio preserved. The cache key is the path only, so the first
     * requested size wins. Only an exception thrown while creating the image (e.g. an
     * invalid URL) yields {@code null}, which is not cached; an image that fails later
     * while loading in the background stays cached in its error state.</p>
     *
     * @param path image URL accepted by {@link javafx.scene.image.Image}
     * @param size thumbnail width and height in px
     * @return the cached or new image, or {@code null} when it could not be created
     */
    private javafx.scene.image.Image loadImage(String path, double size) {
        return imageCache.computeIfAbsent(path, p -> {
            try {
                return new javafx.scene.image.Image(p, size, size, true, true, true);
            } catch (Exception e) {
                return null;
            }
        });
    }

    /**
     * Adds the library's {@code simple-table.css} to the table once, if the resource
     * is on the classpath; a missing stylesheet is silently ignored.
     */
    private void loadStyleSheet() {
        var css = getClass().getResource("/simple-table.css");
        if (css != null && !tableView.getStylesheets().contains(css.toExternalForm())) {
            tableView.getStylesheets().add(css.toExternalForm());
        }
    }

    /**
     * Returns the underlying control, for settings this API does not cover.
     *
     * @return the JavaFX table view (also this component's node)
     */
    public TableView<T> getTableView() {
        return tableView;
    }

    /** Limpa a seleção da linha e notifica onItemSelectChange com null. */
    public void clearSelection() {
        tableView.getSelectionModel().clearSelection();
    }
    
    /**
     * Wires the callbacks: row selection, checked rows (which also refresh the
     * header checkbox), focus changes and double clicks on non-empty rows.
     *
     * <p>The double-click handler wraps the row factory installed by
     * {@link SimpleTableProps} instead of replacing it, so hover, selection and zebra
     * styling keep working.</p>
     */
    private void setupDefaultBehavior() {
        // Configurar seleção de item
        tableView.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            if (onItemSelectChange != null) {
                onItemSelectChange.accept(newVal);
            }
        });

        checkedItems.addListener(
                (javafx.collections.ListChangeListener<T>) change -> {
                    if (onItemsSelectChange != null) {
                        onItemsSelectChange.accept(List.copyOf(checkedItems));
                    }
                    refreshSelectionColumn();
                });

        tableView.focusedProperty().addListener((obs, oldVal, newVal) -> {
           //IO.println("Table view focused: " + newVal);
            if(onChangeFocus != null) {
                onChangeFocus.accept(newVal);
            }
        });
        
        // Configurar double click, preservando o rowFactory já definido por
        // SimpleTableProps (hover/seleção/zebra) em vez de substituí-lo por
        // uma TableRow "crua" — senão o hover para de funcionar.
        var previousRowFactory = tableView.getRowFactory();
        tableView.setRowFactory(tv -> {
            javafx.scene.control.TableRow<T> row = previousRowFactory != null
                    ? previousRowFactory.call(tv)
                    : new javafx.scene.control.TableRow<>();
            row.setOnMouseClicked(event -> {
                if (event.getClickCount() == 2 && !row.isEmpty()) {
                    if (onItemDoubleClick != null) {
                        onItemDoubleClick.accept(row.getItem());
                    }
                }
            });
            return row;
        });
    }

    /**
     * Habilita paginação client-side sobre a lista completa já vinculada via fromData.
     *
     * <p>Only rows bound through {@link #fromData(ReadableState)} are paginated; rows
     * added with {@link #addItem} are replaced on the next page refresh. Use
     * {@link #paginationControls()} to show navigation.</p>
     *
     * @param pageSize rows per page; zero or negative disables pagination and shows
     *                 every row
     * @return this table, for chaining
     */
    public SimpleTable<T> paginate(int pageSize) {
        this.pageSize = pageSize;
        refreshPage();
        return this;
    }
    
    /**
     * Vincula os dados da tabela a um {@code State<List<T>>} reativo.
     * Quando o state mudar, a tabela será atualizada automaticamente.
     * 
     * <p>The state is read immediately. On each change, checked rows no longer in
     * the list are unticked, and the current page is clamped to the last existing
     * page (e.g. on page 5 of 5, a list that shrinks to 3 pages moves to page 3).
     * Each call adds another subscription to the internal page state, so call it only
     * once per table.</p>
     * 
     * @param state o {@code State<List<T>>} contendo os dados; {@code null} counts as empty
     * @return this SimpleTable instance para method chaining
     */
    public SimpleTable<T> fromData(ReadableState<List<T>> state) {
        state.subscribe(newItems -> {
            fullData = newItems != null ? newItems : List.of();
            checkedItems.retainAll(fullData);
            int maxPage = Math.max(0, totalPages() - 1);
            if (currentPage.get() > maxPage) currentPage.set(maxPage); // dispara refreshPage via listener abaixo
            else refreshPage();
        });
        currentPage.subscribe(p -> refreshPage());
        return this;
    }

    /**
     * Shows the rows of the current page and updates the pagination states.
     *
     * <p>Without pagination it shows {@link #fullData} entirely. Otherwise it shows
     * {@code [page * pageSize, min(start + pageSize, size))}: with 25 per page and 60
     * rows, page index 2 shows rows 50 to 59 and the label reads "Página 3 de 3". The
     * label never says "de 0": an empty list reports one page. Auto-sized columns and
     * the checkbox column are refreshed afterwards.</p>
     */
    private void refreshPage() {
        if (pageSize <= 0) {
            items.setAll(fullData);
            pageLabel.set("");
            pageInput.set("1");
            hasPreviousPage.set(false);
            hasNextPage.set(false);
            adjustAutoSizedColumns();
            refreshSelectionColumn();
            return;
        }
        int from = currentPage.get() * pageSize;
        items.setAll(from < fullData.size()
                ? fullData.subList(from, Math.min(from + pageSize, fullData.size()))
                : List.of());
        pageLabel.set("Página " + (currentPage.get() + 1) + " de " + Math.max(1, totalPages()));
        pageInput.set(String.valueOf(currentPage.get() + 1));
        hasPreviousPage.set(currentPage.get() > 0);
        hasNextPage.set(currentPage.get() + 1 < totalPages());
        adjustAutoSizedColumns();
        refreshSelectionColumn();
    }

    /**
     * Sets the preferred width of every auto-sized column.
     *
     * <p>A column's width is the widest of its bold header text plus 40 px (padding
     * and sort icon) and each displayed row's text plus 16 px of padding. Only the
     * current page is measured, so widths can change between pages; extractor errors
     * are skipped.</p>
     *
     * <p>With {@link #horizontalScroll()} enabled and a laid-out table, leftover width
     * is shared among the auto-sized columns in proportion to their measured widths,
     * so the table is filled without a gap at the right. Example: 600 px available
     * after fixed columns, measured widths 100 and 200 px, surplus 300 px; the columns
     * become {@code 100 + 300 * 100/300 = 200} and {@code 200 + 300 * 200/300 = 400}.
     * Without surplus the measured widths are kept and the table scrolls
     * horizontally.</p>
     */
    private void adjustAutoSizedColumns() {
        if (autoSizedColumns.isEmpty()) return;

        var calculatedWidths = new java.util.LinkedHashMap<AutoSizedColumn<T>, Double>();
        for (var autoSizedColumn : autoSizedColumns) {
            double width = textWidth(autoSizedColumn.title(), true) + HEADER_PADDING_AND_SORT_ICON;
            for (var item : items) {
                try {
                    Object value = autoSizedColumn.valueExtractor().apply(item);
                    width = Math.max(width,
                            textWidth(value != null ? value.toString() : "", false) + CELL_HORIZONTAL_PADDING);
                } catch (Exception ignored) {
                    // Uma célula inválida já é exibida vazia; não deve impedir o ajuste das demais.
                }
            }
            calculatedWidths.put(autoSizedColumn, width);
        }

        if (horizontalScrollEnabled && tableView.getWidth() > 0) {
            double fixedColumnsWidth = tableView.getColumns().stream()
                    .filter(column -> autoSizedColumns.stream().noneMatch(auto -> auto.column() == column))
                    .mapToDouble(column -> column.getPrefWidth() > 0 ? column.getPrefWidth() : column.getWidth())
                    .sum();
            double calculatedTotal = calculatedWidths.values().stream().mapToDouble(Double::doubleValue).sum();
            double availableWidth = availableColumnWidth() - fixedColumnsWidth;
            double surplus = availableWidth - calculatedTotal;

            // Quando há espaço livre, todas as colunas automáticas crescem proporcionalmente.
            // Se não há, preserva os mínimos calculados e o TableView oferece scroll horizontal.
            if (surplus > 0 && calculatedTotal > 0) {
                calculatedWidths.replaceAll((column, width) ->
                        width + surplus * (width / calculatedTotal));
            }
        }

        calculatedWidths.forEach((autoSizedColumn, width) ->
                autoSizedColumn.column().setPrefWidth(width));
    }

    /**
     * Width the columns can use without a horizontal bar: the table width minus the
     * visible vertical scroll bar (if any) and the 2 px border.
     *
     * @return the usable width in px, never negative
     */
    private double availableColumnWidth() {
        double verticalScrollbarWidth = tableView.lookupAll(".scroll-bar").stream()
                .filter(node -> node instanceof javafx.scene.control.ScrollBar scrollBar
                        && scrollBar.getOrientation() == javafx.geometry.Orientation.VERTICAL
                        && scrollBar.isVisible())
                .mapToDouble(node -> node.getLayoutBounds().getWidth())
                .findFirst()
                .orElse(0);
        return Math.max(0, tableView.getWidth() - verticalScrollbarWidth - TABLE_CHROME_WIDTH);
    }

    /**
     * Measures text as the table is expected to draw it: default font family at the
     * theme {@code body} size (or the default font size without a theme). It does not
     * read the actual cell CSS, so it is an estimate.
     *
     * @param value text to measure
     * @param bold  whether to measure with a bold weight, as in headers
     * @return the width in px, rounded up
     */
    private double textWidth(String value, boolean bold) {
        var text = new javafx.scene.text.Text(value);
        var theme = ThemeManager.theme();
        double fontSize = theme != null ? theme.typography().body() : Font.getDefault().getSize();
        text.setFont(Font.font(Font.getDefault().getFamily(),
                bold ? FontWeight.BOLD : FontWeight.NORMAL, fontSize));
        return Math.ceil(text.getLayoutBounds().getWidth());
    }

    /**
     * Measures text with the regular (non-bold) weight.
     *
     * @param value text to measure
     * @return the width in px, rounded up
     */
    private double textWidth(String value) {
        return textWidth(value, false);
    }

    /**
     * A column whose width is computed from its content.
     *
     * @param column         the JavaFX column to resize
     * @param title          header text, measured in bold
     * @param valueExtractor produces the cell value measured for each displayed row
     * @param <T>            type of the row objects
     */
    private record AutoSizedColumn<T>(TableColumn<T, String> column, String title,
                                      Function<T, Object> valueExtractor) {
    }

    /**
     * A column included in {@link #exportData()}.
     *
     * @param title          header in the export
     * @param valueExtractor produces the exported value for a row
     * @param <T>            type of the row objects
     */
    private record ExportableColumn<T>(String title, Function<T, Object> valueExtractor) {
    }

    /**
     * Metadados de uma coluna criada pelo builder.
     *
     * <p>{@code valueExtractor} é a fonte da prévia visual da célula. O
     * {@code identification} é opcional e fica disponível para consumidores que
     * projetam a tabela em uma definição JSONC; a tabela nativa não depende dele
     * para renderizar o valor.</p>
     *
     * @param title título visível da coluna
     * @param identification identificação opcional para o consumidor
     * @param valueExtractor função que produz o valor exibido na prévia
     * @param <T> type of the row objects
     */
    public record ColumnDefinition<T>(String title, String identification,
                                      Function<T, Object> valueExtractor) {
    }

    /**
     * Retorna uma fotografia imutável das colunas declaradas pelo builder.
     * Only text columns ({@code column(...)}) are included; image and editable
     * columns are not.
     *
     * @return colunas na mesma ordem em que foram adicionadas
     */
    public List<ColumnDefinition<T>> columnDefinitions() {
        return List.copyOf(columnDefinitions);
    }

    /**
     * Snapshot independente de JavaFX com todas as linhas atualmente filtradas.
     * A paginação e a coluna de seleção não alteram a saída.
     *
     * @param headers column titles, in column order
     * @param rows    cell texts per row, in the same order as {@code headers}
     */
    public record ExportData(List<String> headers, List<List<String>> rows) {
        /**
         * Stores immutable copies, so later table changes do not alter the snapshot.
         *
         * @throws NullPointerException if a list, a row or a cell is {@code null}
         */
        public ExportData {
            headers = List.copyOf(headers);
            rows = rows.stream().map(List::copyOf).toList();
        }
    }

    /**
     * Builds an export of every row (all pages) and every exportable column, i.e. text,
     * image (exporting the path) and editable columns, but not the checkbox column.
     *
     * <p>The rows come from {@link #fromData(ReadableState)}; when that list is empty
     * but rows were added imperatively, the displayed rows are exported instead.
     * Values use {@code toString()}; {@code null} values and extractor errors become
     * empty strings.</p>
     *
     * @return an immutable snapshot of headers and rows
     */
    public ExportData exportData() {
        var headers = exportableColumns.stream().map(ExportableColumn::title).toList();
        var source = fullData.isEmpty() && !items.isEmpty() ? List.copyOf(items) : fullData;
        var rows = source.stream()
                .map(item -> exportableColumns.stream()
                        .map(column -> exportValue(column.valueExtractor(), item))
                        .toList())
                .toList();
        return new ExportData(headers, rows);
    }

    /**
     * Converts one cell for export without letting a faulty extractor abort the export.
     *
     * @param valueExtractor column extractor
     * @param item           row object
     * @return the value's text, or {@code ""} for {@code null} or on error
     */
    private String exportValue(Function<T, Object> valueExtractor, T item) {
        try {
            Object value = valueExtractor.apply(item);
            return value != null ? value.toString() : "";
        } catch (Exception ignored) {
            return "";
        }
    }

    /**
     * Number of pages: {@code ceil(rows / pageSize)}, e.g. 60 rows at 25 per page
     * give 3. Returns 0 for an empty list when paginated (callers display at least 1)
     * and 1 when pagination is disabled.
     *
     * @return the page count
     */
    private int totalPages() {
        return pageSize <= 0 ? 1 : (int) Math.ceil(fullData.size() / (double) pageSize);
    }

    /** Moves to the next page; does nothing on the last page or without pagination. */
    public void nextPage() {
        if (currentPage.get() + 1 < totalPages()) currentPage.set(currentPage.get() + 1);
    }

    /** Moves to the previous page; does nothing on the first page. */
    public void previousPage() {
        if (currentPage.get() > 0) currentPage.set(currentPage.get() - 1);
    }

    /**
     * Jumps to the 1-based page typed in the page field. Out-of-range numbers are
     * clamped to the first or last page (typing 9 with 3 pages shows page 3);
     * non-numeric input restores the field to the current page.
     */
    private void goToPage() {
        try {
            int requestedPage = Integer.parseInt(pageInput.get().trim());
            int targetPage = Math.clamp(requestedPage, 1, Math.max(1, totalPages())) - 1;
            if (targetPage == currentPage.get()) refreshPage();
            else currentPage.set(targetPage);
        } catch (NumberFormatException ignored) {
            pageInput.set(String.valueOf(currentPage.get() + 1));
        }
    }

    /**
     * Row pronta com Anterior/Próxima + rótulo "Página X de Y" — adicione ao lado da tabela.
     *
     * <p>Also contains a page number field; pressing Enter in it jumps to that page.
     * The buttons are disabled at the first and last page. Each call builds a new row
     * bound to the same pagination states. Labels are in Portuguese; a theme must be
     * set.</p>
     *
     * @return the navigation row
     */
    public Component paginationControls() {
        var previousButton = new megalodonte.components.Button("< Anterior").onClick(this::previousPage);
        var nextButton = new megalodonte.components.Button("Próxima >").onClick(this::nextPage);
        var pageField = new megalodonte.components.inputs.Input(pageInput,
                new megalodonte.props.InputProps().width(52).height(32).placeHolder("Pág."))
                .onEnter(this::goToPage);
        hasPreviousPage.subscribe(hasPage -> previousButton.getJavaFxNode().setDisable(!hasPage));
        hasNextPage.subscribe(hasPage -> nextButton.getJavaFxNode().setDisable(!hasPage));

        return new megalodonte.components.layout_components.Row(
                new megalodonte.props.RowProps().spacingOf(10).bottomVertically())
                .r_child(previousButton)
                .r_child(new megalodonte.components.Text("Página"))
                .r_child(pageField)
                .r_child(new megalodonte.components.Text(pageLabel,
                        new megalodonte.props.TextProps().fontSize(megalodonte.base.theme.ThemeManager.theme().typography().small())))
                .r_child(nextButton);
    }
    
    /**
     * Configurador para o cabeçalho e colunas da tabela.
     * 
     * @return HeaderBuilder para configuração das colunas
     */
    public HeaderBuilder header() {
        return new HeaderBuilder();
    }

    /**
     * Registers a callback for when the table gains or loses keyboard focus,
     * replacing the previous one.
     *
     * @param callback receives {@code true} on focus gained and {@code false} on focus lost
     * @return this table, for chaining
     */
    public SimpleTable<T> onChangeFocus(Consumer<Boolean> callback) {
        this.onChangeFocus = callback;
        return this;
    }


    /**
     * Configura o callback para mudança de seleção de item.
     * 
     * Refers to the highlighted row (single selection), not to the checkbox column.
     *
     * @param callback função chamada quando a seleção mudar; receives {@code null}
     *                 when the selection is cleared
     * @return this SimpleTable instance para method chaining
     */
    public SimpleTable<T> onItemSelectChange(Consumer<T> callback) {
        this.onItemSelectChange = callback;
        return this;
    }

    /**
     * Exibe checkboxes para seleção de várias linhas. O checkbox do cabeçalho seleciona
     * ou limpa os itens da página atualmente exibida.
     *
     * <p>Adds a fixed 42 px checkbox column at the left. Checked rows are tracked by
     * {@code equals} and survive page changes; they are unticked when they leave the
     * bound data. The header checkbox is indeterminate when only part of the page is
     * checked. Row highlighting stays single-selection. Calling it again only
     * replaces the callback.</p>
     *
     * @param callback receives a copy of all checked rows after every change
     * @return this table, for chaining
     */
    public SimpleTable<T> enableMultipleSelection(Consumer<List<T>> callback) {
        this.onItemsSelectChange = callback;
        tableView.getSelectionModel().setSelectionMode(SelectionMode.SINGLE);

        if (selectAllCheckBox != null) return this;

        var selectAllState = State.of(false);
        selectAllCheckBox = (javafx.scene.control.CheckBox) new Checkbox("", selectAllState).getJavaFxNode();
        selectAllCheckBox.setOnAction(event -> {
            if (items.isEmpty()) {
                selectAllCheckBox.setSelected(false);
                return;
            }
            if (selectAllCheckBox.isSelected()) {
                var missingItems = items.stream().filter(item -> !checkedItems.contains(item)).toList();
                checkedItems.addAll(missingItems);
            } else {
                checkedItems.removeAll(items);
            }
        });

        TableColumn<T, Boolean> selectionColumn = new TableColumn<>();
        selectionColumn.setGraphic(selectAllCheckBox);
        selectionColumn.setSortable(false);
        selectionColumn.setResizable(false);
        selectionColumn.setPrefWidth(42);
        selectionColumn.setMinWidth(42);
        selectionColumn.setMaxWidth(42);
        selectionColumn.setCellValueFactory(data -> new javafx.beans.property.SimpleBooleanProperty(
                checkedItems.contains(data.getValue())));
        selectionColumn.setCellFactory(column -> new TableCell<>() {
            /** Drives the cell's checkbox; recomputed for whichever row the recycled cell shows. */
            private final State<Boolean> selectedState = State.of(false);
            private final javafx.scene.control.CheckBox checkBox = (javafx.scene.control.CheckBox)
                    new Checkbox("", selectedState).getJavaFxNode();

            {
                checkBox.setOnAction(event -> {
                    if (getIndex() < 0 || getIndex() >= tableView.getItems().size()) return;
                    var item = tableView.getItems().get(getIndex());
                    if (checkBox.isSelected()) {
                        if (!checkedItems.contains(item)) checkedItems.add(item);
                    } else {
                        checkedItems.remove(item);
                    }
                });
                setGraphic(checkBox);
            }

            /**
             * Shows the checkbox only on non-empty rows and ticks it when the row is
             * checked. The cell value is ignored: the row is read by index because
             * cells are recycled while scrolling.
             *
             * @param ignored cell value computed by the value factory, not used
             * @param empty   whether the cell is past the last row
             */
            @Override
            protected void updateItem(Boolean ignored, boolean empty) {
                super.updateItem(ignored, empty);
                checkBox.setVisible(!empty);
                checkBox.setManaged(!empty);
                selectedState.set(!empty && checkedItems.contains(getItemForRow()));
            }

            /**
             * Row object at this cell's index in the displayed items.
             *
             * @return the row, or {@code null} when the index is out of range
             */
            private T getItemForRow() {
                return getIndex() >= 0 && getIndex() < tableView.getItems().size()
                        ? tableView.getItems().get(getIndex()) : null;
            }
        });
        tableView.getColumns().add(0, selectionColumn);
        adjustAutoSizedColumns();
        return this;
    }

    /**
     * Returns the rows ticked in the checkbox column, including rows on other pages.
     *
     * @return an immutable copy; empty when multiple selection is not enabled
     */
    public List<T> getSelectedItems() {
        return List.copyOf(checkedItems);
    }

    /**
     * Syncs the header checkbox with the displayed rows (checked when all are,
     * indeterminate when some are) and redraws the cells so row checkboxes match
     * {@link #checkedItems}. Does nothing before multiple selection is enabled.
     */
    private void refreshSelectionColumn() {
        if (selectAllCheckBox == null) return;
        long checkedOnPage = items.stream().filter(checkedItems::contains).count();
        selectAllCheckBox.setIndeterminate(checkedOnPage > 0 && checkedOnPage < items.size());
        selectAllCheckBox.setSelected(!items.isEmpty() && checkedOnPage == items.size());
        tableView.refresh();
    }
    
    /**
     * Configura o callback para double click em um item.
     * 
     * @param callback função chamada quando houver double click
     * @return this SimpleTable instance para method chaining
     */
    public SimpleTable<T> onItemDoubleClick(Consumer<T> callback) {
        this.onItemDoubleClick = callback;
        return this;
    }

//    public SimpleTable<T> onClickOutside(Runnable callback) {
//        tableView.setOnMouseClicked(event -> {
//            var target = event.getTarget();
//            // Clicou na área vazia da tabela (não em uma célula ou linha)
//            if (target instanceof TableView || target instanceof javafx.scene.control.skin.VirtualFlow) {
//                tableView.getSelectionModel().clearSelection();
//                if (callback != null) callback.run();
//            }
//        });
//        return this;
//    }
//

    /**
     * Clears the row selection and runs {@code callback} when the user clicks inside
     * the table but not on a row with data: the empty area below the rows, an empty
     * row or the column header (so clicking a header to sort also triggers it).
     *
     * <p>Installed as the table's {@code onMouseClicked} handler, replacing any
     * previous one. Clicks outside the table bounds are not detected.</p>
     *
     * @param callback action to run, or {@code null} to only clear the selection
     * @return this table, for chaining
     */
    public SimpleTable<T> onClickOutside(Runnable callback) {
        tableView.setOnMouseClicked(event -> {
            javafx.scene.Node target = (javafx.scene.Node) event.getTarget();
            // Sobe na árvore de nós a partir do target
            // Se encontrar um TableRow com item, é clique em linha — ignora
            // Se chegar no TableView sem passar por TableRow, é área vazia
            javafx.scene.Node current = target;
            while (current != null && current != tableView) {
                if (current instanceof javafx.scene.control.TableRow<?> row && !row.isEmpty()) {
                    return; // clique em linha com dado — não faz nada
                }
                current = current.getParent();
            }
            // chegou aqui = área vazia ou cabeçalho
            tableView.getSelectionModel().clearSelection();
            if (callback != null) callback.run();
        });
        return this;
    }
    /**
     * Builder para configuração das colunas da tabela.
     *
     * <p>Columns are added to the table immediately; {@code build()} only returns it.</p>
     */
    public class HeaderBuilder {
        private ColumnsBuilder columnsBuilder = new ColumnsBuilder();
        
        /**
         * Inicia a configuração das colunas.
         * 
         * @return ColumnsBuilder para adicionar colunas
         */
        public ColumnsBuilder columns() {
            return columnsBuilder;
        }
        
        /**
         * Finaliza a configuração e retorna a tabela.
         * 
         * @return SimpleTable instance
         */
        public SimpleTable<T> build() {
            return SimpleTable.this;
        }
    }
    
    /**
     * Builder para adicionar colunas à tabela.
     *
     * <p>Each method appends a column to the right of the existing ones at once.</p>
     */
    public class ColumnsBuilder {
        
        /**
         * Adiciona uma coluna simples baseada em uma propriedade do objeto.
         * 
         * @param title título da coluna
         * @param valueExtractor função para extrair o valor do objeto
         * @return ColumnsBuilder para method chaining
         */
        public ColumnsBuilder column(String title, Function<T, Object> valueExtractor) {
            return column(title, null, valueExtractor, null);
        }
        
        /**
         * Adiciona uma coluna com largura máxima específica.
         * The width is applied as the column's preferred width (the constrained
         * resize policy may still change it), not as a maximum.
         * 
         * @param title título da coluna
         * @param valueExtractor função para extrair o valor do objeto
         * @param width preferred width in px; {@code null} makes the column auto-sized
         * @return ColumnsBuilder para method chaining
         */
        public ColumnsBuilder column(String title, Function<T, Object> valueExtractor, Double width) {
            return column(title, null, valueExtractor, width);
        }

        /**
         * Adiciona uma coluna com identificação para um consumidor JSONC.
         * O extrator continua sendo a fonte do valor exibido na prévia da tabela.
         *
         * @param title título visível da coluna
         * @param identification identificação opcional interpolada pelo consumidor
         * @param valueExtractor função que produz o valor da célula
         * @return ColumnsBuilder para method chaining
         */
        public ColumnsBuilder column(String title, String identification,
                                     Function<T, Object> valueExtractor) {
            return column(title, identification, valueExtractor, null);
        }

        /**
         * Adiciona uma coluna identificada e com largura preferencial.
         *
         * <p>The cell shows {@code toString()} of the extracted value; {@code null}
         * and extractor exceptions show an empty cell. The column is also added to
         * {@link #exportData()} and {@link #columnDefinitions()}. Sorting compares the
         * displayed strings.</p>
         *
         * @param title título visível da coluna
         * @param identification identificação opcional interpolada pelo consumidor
         * @param valueExtractor função que produz o valor da célula
         * @param width largura preferencial; nulo habilita o ajuste automático
         * @return ColumnsBuilder para method chaining
         */
        public ColumnsBuilder column(String title, String identification,
                                     Function<T, Object> valueExtractor, Double width) {
            TableColumn<T, String> col = new TableColumn<>(title);
            col.setCellValueFactory(data -> {
                T item = data.getValue();
                if (item == null) {
                    return new javafx.beans.property.SimpleStringProperty("");
                }
                try {
                    Object value = valueExtractor.apply(item);
                    String displayValue = value != null ? value.toString() : "";
                    return new javafx.beans.property.SimpleStringProperty(displayValue);
                } catch (Exception e) {
                    return new javafx.beans.property.SimpleStringProperty("");
                }
            });

            if (width != null) {
                col.setPrefWidth(width);
            } else {
                autoSizedColumns.add(new AutoSizedColumn<>(col, title, valueExtractor));
            }

            tableView.getColumns().add(col);
            exportableColumns.add(new ExportableColumn<>(title, valueExtractor));
            columnDefinitions.add(new ColumnDefinition<>(title, identification, valueExtractor));
            if (width == null) adjustAutoSizedColumns();
            return this;
        }

        /**
         * Adiciona uma coluna que mostra uma miniatura de imagem em vez de texto.
         * {@code pathExtractor} deve retornar um caminho que {@link javafx.scene.image.Image}
         * aceite diretamente — URI de arquivo (ex: {@code file:///...}, o formato que
         * FileChooser.getSelectedFile().toURI() já produz), URL http(s) ou caminho de
         * recurso no classpath. Caminho nulo/vazio ou falha ao carregar deixam a célula
         * em branco (não lança exceção nem quebra a linha).
         *
         * <p>The column is not sortable and its width is the larger of the thumbnail
         * plus 16 px and the header text plus 40 px. Images are cached per table (see
         * {@link #loadImage}). The export contains the path, not the image; the column
         * is not listed in {@link #columnDefinitions()}.</p>
         *
         * @param title         título da coluna
         * @param pathExtractor função que extrai o caminho/URI da imagem do item
         * @param size          largura e altura (em px) da miniatura
         * @return ColumnsBuilder para method chaining
         */
        public ColumnsBuilder imageColumn(String title, Function<T, String> pathExtractor, double size) {
            TableColumn<T, String> col = new TableColumn<>(title);
            col.setSortable(false);
            col.setCellValueFactory(data -> {
                T item = data.getValue();
                if (item == null) return new javafx.beans.property.SimpleStringProperty("");
                try {
                    String path = pathExtractor.apply(item);
                    return new javafx.beans.property.SimpleStringProperty(path != null ? path : "");
                } catch (Exception e) {
                    return new javafx.beans.property.SimpleStringProperty("");
                }
            });

            col.setCellFactory(c -> new TableCell<T, String>() {
                private final javafx.scene.image.ImageView imageView = new javafx.scene.image.ImageView();
                {
                    imageView.setFitWidth(size);
                    imageView.setFitHeight(size);
                    imageView.setPreserveRatio(true);
                    setGraphic(imageView);
                }

                /**
                 * Shows the cached thumbnail for the row's path, or nothing for empty
                 * rows and blank paths.
                 *
                 * @param path  image path extracted from the row
                 * @param empty whether the cell is past the last row
                 */
                @Override
                protected void updateItem(String path, boolean empty) {
                    super.updateItem(path, empty);
                    imageView.setImage(empty || path == null || path.isBlank() ? null : loadImage(path, size));
                }
            });

            col.setPrefWidth(Math.max(size + 16, textWidth(title) + 40));
            tableView.getColumns().add(col);
            exportableColumns.add(new ExportableColumn<>(title, item -> pathExtractor.apply(item)));
            return this;
        }

        /**
         * Mesmo que {@link #imageColumn(String, Function, double)}, miniatura de 40px.
         *
         * @param title         column header
         * @param pathExtractor extracts the image path or URI from a row
         * @return ColumnsBuilder para method chaining
         */
        public ColumnsBuilder imageColumn(String title, Function<T, String> pathExtractor) {
            return imageColumn(title, pathExtractor, 40.0);
        }

        /**
         * Adiciona uma coluna editável.
         * Quando o usuário confirmar a edição (Enter ou perda de foco),
         * o onCommit é chamado com o item e o novo valor como String.
         *
         * <p>Cells use a {@code TextFieldTableCell} (the table is editable by default).
         * The table never writes to the row object: the cell shows the typed text
         * after the commit, but the next refresh re-reads the extractor, so
         * {@code onCommit} must update the row or the old value comes back. With a
         * {@code null} {@code onCommit} the column is read-only. The column is always
         * auto-sized and is exported, but it is not listed in
         * {@link #columnDefinitions()}.</p>
         *
         * @param title          título da coluna
         * @param valueExtractor função para extrair o valor do objeto
         * @param onCommit       chamado com (item, novoValor) ao confirmar edição
         * @return ColumnsBuilder para method chaining
         */
        public ColumnsBuilder editableColumn(String title, Function<T, Object> valueExtractor, BiConsumer<T, String> onCommit) {
            TableColumn<T, String> col = new TableColumn<>(title);

            col.setCellValueFactory(data -> {
                T item = data.getValue();
                if (item == null) return new javafx.beans.property.SimpleStringProperty("");
                try {
                    Object value = valueExtractor.apply(item);
                    return new javafx.beans.property.SimpleStringProperty(value != null ? value.toString() : "");
                } catch (Exception e) {
                    return new javafx.beans.property.SimpleStringProperty("");
                }
            });

            if (onCommit != null) {
                col.setCellFactory(javafx.scene.control.cell.TextFieldTableCell.forTableColumn());
                col.setOnEditCommit(event -> {
                    T item = event.getRowValue();
                    onCommit.accept(item, event.getNewValue());
                });
            }

            autoSizedColumns.add(new AutoSizedColumn<>(col, title, valueExtractor));
            tableView.getColumns().add(col);
            exportableColumns.add(new ExportableColumn<>(title, valueExtractor));
            adjustAutoSizedColumns();
            return this;
        }
        
        /**
         * Finaliza a configuração das colunas.
         * Returns a new builder for the same table; the columns already added are kept.
         * 
         * @return HeaderBuilder para continuar configuração
         */
        public HeaderBuilder end() {
            return new HeaderBuilder();
        }
        
        /**
         * Finaliza e constrói a tabela.
         * 
         * @return SimpleTable instance
         */
        public SimpleTable<T> build() {
            return SimpleTable.this;
        }
    }
    
    /**
     * Obtém a lista de itens da tabela.
     * These are the displayed rows (the current page when paginated); changing the
     * list changes the table directly, but it is overwritten on the next refresh of
     * data bound with {@link #fromData(ReadableState)}.
     * 
     * @return {@code ObservableList<T>} itens da tabela
     */
    public ObservableList<T> getItems() {
        return items;
    }
    
    /**
     * Obtém o item selecionado atualmente.
     * 
     * @return item selecionado ou null
     */
    public T getSelectedItem() {
        return tableView.getSelectionModel().getSelectedItem();
    }
    
    /**
     * Limpa todos os itens da tabela.
     * Also unticks every checked row. Data bound with {@link #fromData(ReadableState)}
     * is not changed and comes back on the next refresh.
     */
    public void clear() {
        checkedItems.clear();
        items.clear();
    }
    
    /**
     * Adiciona um item à tabela.
     * 
     * Appended to the displayed rows; auto-sized columns are not re-measured.
     *
     * @param item item a ser adicionado
     */
    public void addItem(T item) {
        items.add(item);
    }
    
    /**
     * Remove um item da tabela.
     * 
     * Also unticks it in the checkbox column.
     *
     * @param item item a ser removido
     * @return true se o item foi removido
     */
    public boolean removeItem(T item) {
        checkedItems.remove(item);
        return items.remove(item);
    }
}
