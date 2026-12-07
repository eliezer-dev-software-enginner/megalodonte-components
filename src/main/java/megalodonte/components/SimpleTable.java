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
public class SimpleTable<T> extends Component  {

    private final TableView<T> tableView;
    private final ObservableList<T> items;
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
    private final List<AutoSizedColumn<T>> autoSizedColumns = new java.util.ArrayList<>();
    private final List<ExportableColumn<T>> exportableColumns = new java.util.ArrayList<>();
    private final List<ColumnDefinition<T>> columnDefinitions = new java.util.ArrayList<>();
    private static final double HEADER_PADDING_AND_SORT_ICON = 40;
    private static final double CELL_HORIZONTAL_PADDING = 16;
    private static final double TABLE_CHROME_WIDTH = 2;


    //pagination

    private List<T> fullData = List.of();
    private int pageSize = -1; // -1 = paginação desabilitada (comportamento atual, sem mudança)
    private final State<Integer> currentPage = State.of(0); // 0-indexed
    private final State<String> pageLabel = State.of("");
    private final State<String> pageInput = State.of("1");
    private final State<Boolean> hasPreviousPage = State.of(false);
    private final State<Boolean> hasNextPage = State.of(false);
    
    public SimpleTable() {
        this(new SimpleTableProps());
    }

    private boolean horizontalScrollEnabled = false;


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

    public SimpleTable<T> horizontalScroll() {
        this.horizontalScrollEnabled = true;
        tableView.setColumnResizePolicy(TableView.UNCONSTRAINED_RESIZE_POLICY);
        adjustAutoSizedColumns();
        return this;
    }

    private boolean allRowsFitInViewport() {
        double rowHeight = tableView.getFixedCellSize();
        if (rowHeight <= 0) return false;
        var viewport = tableView.lookup(".virtual-flow");
        return viewport != null && viewport.getLayoutBounds().getHeight() > 0
                && items.size() * rowHeight <= viewport.getLayoutBounds().getHeight() + 1;
    }


    private javafx.scene.image.Image loadImage(String path, double size) {
        return imageCache.computeIfAbsent(path, p -> {
            try {
                return new javafx.scene.image.Image(p, size, size, true, true, true);
            } catch (Exception e) {
                return null;
            }
        });
    }

    private void loadStyleSheet() {
        var css = getClass().getResource("/simple-table.css");
        if (css != null && !tableView.getStylesheets().contains(css.toExternalForm())) {
            tableView.getStylesheets().add(css.toExternalForm());
        }
    }

    public TableView<T> getTableView() {
        return tableView;
    }

    /** Limpa a seleção da linha e notifica onItemSelectChange com null. */
    public void clearSelection() {
        tableView.getSelectionModel().clearSelection();
    }
    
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

    /** Habilita paginação client-side sobre a lista completa já vinculada via fromData. */
    public SimpleTable<T> paginate(int pageSize) {
        this.pageSize = pageSize;
        refreshPage();
        return this;
    }
    
    /**
     * Vincula os dados da tabela a um State<List<T>> reativo.
     * Quando o state mudar, a tabela será atualizada automaticamente.
     * 
     * @param state o State<List<T>> contendo os dados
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

    private double textWidth(String value, boolean bold) {
        var text = new javafx.scene.text.Text(value);
        var theme = ThemeManager.theme();
        double fontSize = theme != null ? theme.typography().body() : Font.getDefault().getSize();
        text.setFont(Font.font(Font.getDefault().getFamily(),
                bold ? FontWeight.BOLD : FontWeight.NORMAL, fontSize));
        return Math.ceil(text.getLayoutBounds().getWidth());
    }

    private double textWidth(String value) {
        return textWidth(value, false);
    }

    private record AutoSizedColumn<T>(TableColumn<T, String> column, String title,
                                      Function<T, Object> valueExtractor) {
    }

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
     */
    public record ColumnDefinition<T>(String title, String identification,
                                      Function<T, Object> valueExtractor) {
    }

    /**
     * Retorna uma fotografia imutável das colunas declaradas pelo builder.
     *
     * @return colunas na mesma ordem em que foram adicionadas
     */
    public List<ColumnDefinition<T>> columnDefinitions() {
        return List.copyOf(columnDefinitions);
    }

    /**
     * Snapshot independente de JavaFX com todas as linhas atualmente filtradas.
     * A paginação e a coluna de seleção não alteram a saída.
     */
    public record ExportData(List<String> headers, List<List<String>> rows) {
        public ExportData {
            headers = List.copyOf(headers);
            rows = rows.stream().map(List::copyOf).toList();
        }
    }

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

    private String exportValue(Function<T, Object> valueExtractor, T item) {
        try {
            Object value = valueExtractor.apply(item);
            return value != null ? value.toString() : "";
        } catch (Exception ignored) {
            return "";
        }
    }

    private int totalPages() {
        return pageSize <= 0 ? 1 : (int) Math.ceil(fullData.size() / (double) pageSize);
    }

    public void nextPage() {
        if (currentPage.get() + 1 < totalPages()) currentPage.set(currentPage.get() + 1);
    }

    public void previousPage() {
        if (currentPage.get() > 0) currentPage.set(currentPage.get() - 1);
    }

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

    /** Row pronta com Anterior/Próxima + rótulo "Página X de Y" — adicione ao lado da tabela. */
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

    public SimpleTable<T> onChangeFocus(Consumer<Boolean> callback) {
        this.onChangeFocus = callback;
        return this;
    }


    /**
     * Configura o callback para mudança de seleção de item.
     * 
     * @param callback função chamada quando a seleção mudar
     * @return this SimpleTable instance para method chaining
     */
    public SimpleTable<T> onItemSelectChange(Consumer<T> callback) {
        this.onItemSelectChange = callback;
        return this;
    }

    /**
     * Exibe checkboxes para seleção de várias linhas. O checkbox do cabeçalho seleciona
     * ou limpa os itens da página atualmente exibida.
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

            @Override
            protected void updateItem(Boolean ignored, boolean empty) {
                super.updateItem(ignored, empty);
                checkBox.setVisible(!empty);
                checkBox.setManaged(!empty);
                selectedState.set(!empty && checkedItems.contains(getItemForRow()));
            }

            private T getItemForRow() {
                return getIndex() >= 0 && getIndex() < tableView.getItems().size()
                        ? tableView.getItems().get(getIndex()) : null;
            }
        });
        tableView.getColumns().add(0, selectionColumn);
        adjustAutoSizedColumns();
        return this;
    }

    public List<T> getSelectedItems() {
        return List.copyOf(checkedItems);
    }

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
         * 
         * @param title título da coluna
         * @param valueExtractor função para extrair o valor do objeto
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

        /** Mesmo que {@link #imageColumn(String, Function, double)}, miniatura de 40px. */
        public ColumnsBuilder imageColumn(String title, Function<T, String> pathExtractor) {
            return imageColumn(title, pathExtractor, 40.0);
        }

        /**
         * Adiciona uma coluna editável.
         * Quando o usuário confirmar a edição (Enter ou perda de foco),
         * o onCommit é chamado com o item e o novo valor como String.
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
     * 
     * @return ObservableList<T> itens da tabela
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
     */
    public void clear() {
        checkedItems.clear();
        items.clear();
    }
    
    /**
     * Adiciona um item à tabela.
     * 
     * @param item item a ser adicionado
     */
    public void addItem(T item) {
        items.add(item);
    }
    
    /**
     * Remove um item da tabela.
     * 
     * @param item item a ser removido
     * @return true se o item foi removido
     */
    public boolean removeItem(T item) {
        checkedItems.remove(item);
        return items.remove(item);
    }
}
