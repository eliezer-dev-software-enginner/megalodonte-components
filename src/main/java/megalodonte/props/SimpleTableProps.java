package megalodonte.props;

import javafx.scene.Node;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableRow;
import javafx.scene.control.TableView;
import megalodonte.base.scale.ScaleProvider;
import megalodonte.base.theme.ThemeInterface;

import static megalodonte.styles.util.StyleUtils.*;

/**
 * Colors and size limits of a {@link megalodonte.components.SimpleTable}, rendered
 * as a JavaFX {@link TableView}.
 * <p>
 * Colors are JavaFX CSS colors; unset ({@code null}) colors fall back to the theme
 * as documented on each setter. Lengths are in px before {@link ScaleProvider}
 * scaling. Rows alternate between the even and odd colors, hovered rows use the
 * hover color and selected rows the selection color, with a 1px bottom separator.
 * The header is styled after the table skin is installed, since its cells only
 * exist inside the skin.
 */
public class SimpleTableProps extends Props implements megalodonte.contracts.SimpleTablePropsContract<SimpleTableProps> {

    /** Explicit background color, or {@code null} to use the fallback described on the setter. */
    protected String bgColor;
    /** Header background, or {@code null} for the theme {@code surface}. */
    protected String headerBgColor;
    /** Header label color, or {@code null} for the theme {@code textSecondary}. */
    protected String headerTextColor;
    /** Explicit border color, or {@code null} for the theme {@code border} color. */
    protected String borderColor;
    /** Outer border width in px before scaling; 0 = transparent border. */
    protected int borderWidth;
    /** Corner radius in px before scaling; 0 = not set (theme fallback). */
    protected int borderRadius;
    /** Stored by {@link #striped(boolean)} but not read: rows always alternate. */
    protected boolean striped = true;
    /** Background of even rows, or {@code null} for the theme {@code surface}. */
    protected String rowEvenColor;
    /** Background of odd rows, or {@code null} for the theme {@code background}. */
    protected String rowOddColor;
    /** Background of the hovered row, or {@code null} for the theme {@code hover}. */
    protected String rowHoverColor;
    /** Background of selected rows, or {@code null} for the theme {@code selection}. */
    protected String selectionColor;
    /** Stored by {@link #focusColor(String)} but not read. */
    protected String focusColor;
    /** Cell text color, or {@code null} for the theme {@code textPrimary}. */
    protected String rowTextColor;
    /** Row and header separator color, or {@code null} for the theme {@code border}. */
    protected String separatorColor;
    // striped, focusColor and headerHeight are stored but not read by applyTheme:
    // rows always alternate colors, and the focus color and header height stay at the defaults.
    /** Stored by {@link #headerHeight(int)} but not read. */
    protected int headerHeight;
    /** Maximum width in px before scaling, or {@code null} for no cap. */
    protected Double maxWidth;
    /** Maximum height in px before scaling, or {@code null} for unlimited growth. */
    protected Double maxHeight;

    /** Creates props that use the theme colors and let the table grow vertically. */
    public SimpleTableProps() {}

    /**
     * Caps the table width.
     *
     * @param maxWidth px before scaling; unset means no cap from these props
     * @return these props, for chaining
     */
    public SimpleTableProps maxWidth(double maxWidth) { this.maxWidth = maxWidth; return this; }

    /**
     * Teto de altura — sem isso a tabela cresce livremente pra preencher todo o espaço
     * vertical disponível (comportamento padrão, ver {@link #applyContainerStyling}). Acima
     * do teto a tabela rola por dentro sozinha (comportamento nativo do TableView).
     *
     * @param maxHeight px before scaling; unset means unlimited ({@code Double.MAX_VALUE})
     * @return these props, for chaining
     */
    public SimpleTableProps maxHeight(double maxHeight) { this.maxHeight = maxHeight; return this; }

    /**
     * Sets the table background, also exposed to {@code simple-table.css} as the looked-up color {@code -megalodonte-table-background}.
     *
     * @param bgColor CSS color; {@code null} or blank uses the theme {@code background}
     * @return these props, for chaining
     */
    public SimpleTableProps bgColor(String bgColor) { this.bgColor = bgColor; return this; }
    /**
     * Sets the background of the column headers.
     *
     * @param headerBgColor CSS color; {@code null} uses the theme {@code surface}
     * @return these props, for chaining
     */
    public SimpleTableProps headerBgColor(String headerBgColor) { this.headerBgColor = headerBgColor; return this; }
    /**
     * Sets the color of the (bold) header labels.
     *
     * @param headerTextColor CSS color; {@code null} uses the theme {@code textSecondary}
     * @return these props, for chaining
     */
    public SimpleTableProps headerTextColor(String headerTextColor) { this.headerTextColor = headerTextColor; return this; }
    /**
     * Sets the outer border color; only used when {@link #borderWidth(int)} is positive.
     *
     * @param borderColor CSS color; {@code null} or blank uses the theme {@code border}
     * @return these props, for chaining
     */
    public SimpleTableProps borderColor(String borderColor) { this.borderColor = borderColor; return this; }
    /**
     * Sets the outer border width. With 0 (the default) the border is transparent.
     *
     * @param borderWidth px before scaling
     * @return these props, for chaining
     */
    public SimpleTableProps borderWidth(int borderWidth) { this.borderWidth = borderWidth; return this; }
    /**
     * Sets the corner radius of the table background and border.
     *
     * @param borderRadius px before scaling; {@code <= 0} uses the theme {@code radiusMd}
     * @return these props, for chaining
     */
    public SimpleTableProps borderRadius(int borderRadius) { this.borderRadius = borderRadius; return this; }
    /**
     * Stores whether rows should alternate colors. Currently not read when styling: rows always alternate.
     *
     * @param striped {@code true} by default
     * @return these props, for chaining
     */
    public SimpleTableProps striped(boolean striped) { this.striped = striped; return this; }
    /**
     * Sets the background of rows with an even index (0, 2, 4...).
     *
     * @param rowEvenColor CSS color; {@code null} uses the theme {@code surface}
     * @return these props, for chaining
     */
    public SimpleTableProps rowEvenColor(String rowEvenColor) { this.rowEvenColor = rowEvenColor; return this; }
    /**
     * Sets the background of rows with an odd index.
     *
     * @param rowOddColor CSS color; {@code null} uses the theme {@code background}
     * @return these props, for chaining
     */
    public SimpleTableProps rowOddColor(String rowOddColor) { this.rowOddColor = rowOddColor; return this; }
    /**
     * Sets the background of the row under the mouse (selection wins over hover).
     *
     * @param rowHoverColor CSS color; {@code null} uses the theme {@code hover}
     * @return these props, for chaining
     */
    public SimpleTableProps rowHoverColor(String rowHoverColor) { this.rowHoverColor = rowHoverColor; return this; }
    /**
     * Sets the background of selected rows.
     *
     * @param selectionColor CSS color; {@code null} uses the theme {@code selection}
     * @return these props, for chaining
     */
    public SimpleTableProps selectionColor(String selectionColor) { this.selectionColor = selectionColor; return this; }
    /**
     * Stores a focus color. Currently not read when styling.
     *
     * @param focusColor CSS color
     * @return these props, for chaining
     */
    public SimpleTableProps focusColor(String focusColor) { this.focusColor = focusColor; return this; }
    /**
     * Sets the text color of the cells, also exposed as {@code -megalodonte-table-text}.
     *
     * @param rowTextColor CSS color; {@code null} uses the theme {@code textPrimary}
     * @return these props, for chaining
     */
    public SimpleTableProps rowTextColor(String rowTextColor) { this.rowTextColor = rowTextColor; return this; }
    /**
     * Sets the color of the 1px line under each row and under the headers.
     *
     * @param separatorColor CSS color; {@code null} uses the theme {@code border}
     * @return these props, for chaining
     */
    public SimpleTableProps separatorColor(String separatorColor) { this.separatorColor = separatorColor; return this; }
    /**
     * Stores a header height. Currently not read when styling.
     *
     * @param headerHeight px before scaling
     * @return these props, for chaining
     */
    public SimpleTableProps headerHeight(int headerHeight) { this.headerHeight = headerHeight; return this; }

    /**
     * Styles the table container, installs the themed row factory and styles the
     * header cells. Ignores nodes that are not a {@link TableView}. The row factory is
     * replaced on every theme change, so rows created afterwards use the new colors.
     *
     * @param node  the table view
     * @param props these props
     * @param theme the current theme, source of every fallback
     */
    @Override
    @SuppressWarnings("unchecked")
    protected void applyTheme(Node node, Props props, ThemeInterface theme) {
        if (!(node instanceof TableView<?> tv)) return;

        TableView<Object> tableView = (TableView<Object>) tv;

        applyContainerStyling(tableView, theme);
        applyRowFactory(tableView, theme);
        applyHeaderStyling(tableView, theme);
    }

    /**
     * Writes background, radius, the theme {@code body} font size, the looked-up colors
     * used by {@code simple-table.css}, the size limits and the outer border (transparent
     * unless a positive width is set).
     *
     * @param tableView the table view
     * @param theme     the current theme
     */
    private void applyContainerStyling(TableView<?> tableView, ThemeInterface theme) {
        String finalBgColor = getFinalBackgroundColor(theme, bgColor);
        int finalBorderRadius = borderRadius > 0
                ? ScaleProvider.scale(borderRadius)
                : theme.border().radiusMd();
        int fontSize = theme.typography().body();

        updateBackgroundColor(tableView, finalBgColor);
        applyStyleProperty(tableView, finalBgColor, "-megalodonte-table-background");
        applyStyleProperty(tableView,
                rowTextColor != null ? rowTextColor : theme.colors().textPrimary(),
                "-megalodonte-table-text");
        updateBorderRadius(tableView, finalBorderRadius);
        updateFontSize(tableView, fontSize);


        if (maxWidth != null) {
            tableView.setMaxWidth(ScaleProvider.scale(maxWidth));
        }

        // Teto de altura customizado, ou libera crescimento vertical por padrão (mesmo
        // default que SimpleTable já tinha hardcoded no construtor — movido pra cá porque
        // Props.apply() roda no super(...) do Component, antes do resto do construtor de
        // SimpleTable: um valor fixo lá depois SEMPRE sobrescrevia o que os Props setassem).
        tableView.setMaxHeight(maxHeight != null ? ScaleProvider.scale(maxHeight) : Double.MAX_VALUE);

        if (borderWidth > 0) {
            String finalBorderColor = getFinalBorderColor(theme, borderColor);
            updateBorderColor(tableView, finalBorderColor);
            updateBorderWidth(tableView, ScaleProvider.scale(borderWidth));
        } else {
            updateBorderColor(tableView, "transparent");
        }
    }

    /**
     * Resolves the row colors once and installs a row factory whose rows restyle
     * themselves whenever their hover, selection or index changes (rows are recycled
     * while scrolling, so the index listener keeps the striping correct).
     *
     * @param tableView the table view
     * @param theme     the current theme, source of the unset colors
     */
    @SuppressWarnings("unchecked")
    private void applyRowFactory(TableView<?> tableView, ThemeInterface theme) {
        String textColor = rowTextColor != null
                ? rowTextColor : theme.colors().textPrimary();
        String hoverColor = rowHoverColor != null
                ? rowHoverColor : theme.colors().hover();
        String evenColor = rowEvenColor != null
                ? rowEvenColor : theme.colors().surface();
        String oddColor = rowOddColor != null
                ? rowOddColor : theme.colors().background();
        String separator = separatorColor != null
                ? separatorColor : theme.colors().border();
        String selection = selectionColor != null
                ? selectionColor : theme.colors().selection();

        ((TableView<Object>) tableView).setRowFactory(tv -> {
            TableRow<Object> row = new TableRow<>();

            row.hoverProperty().addListener((obs, old, isHover) -> refreshRowStyle(row, evenColor, oddColor, textColor, separator, hoverColor, selection));
            row.selectedProperty().addListener((obs, old, isSelected) -> refreshRowStyle(row, evenColor, oddColor, textColor, separator, hoverColor, selection));
            row.indexProperty().addListener((obs, old, idx) -> refreshRowStyle(row, evenColor, oddColor, textColor, separator, hoverColor, selection));

            refreshRowStyle(row, evenColor, oddColor, textColor, separator, hoverColor, selection);
            return row;
        });
    }

    /**
     * Paints one row: selected color, else hover color, else even/odd color by index;
     * sets the text color of each {@code .table-cell} and draws only the bottom border
     * as a 1px separator. Empty rows (past the last item) get their inline style cleared.
     *
     * @param row            the row to paint
     * @param evenColor      background of even rows
     * @param oddColor       background of odd rows
     * @param textColor      text color of the cells
     * @param separator      color of the bottom separator
     * @param hoverColor     background of the hovered row
     * @param selectionColor background of selected rows
     */
    private void refreshRowStyle(TableRow<?> row, String evenColor, String oddColor,
                                 String textColor, String separator, String hoverColor, String selectionColor) {
        if (row.isEmpty()) {
            row.setStyle("");
            return;
        }

        String bg;
        if (row.isSelected()) {
            bg = selectionColor;
        } else if (row.isHover()) {
            bg = hoverColor;
        } else {
            bg = (row.getIndex() % 2 == 0) ? evenColor : oddColor;
        }

        updateBackgroundColor(row, bg);
        // TableCell (não Label) é o node real que renderiza o texto de cada célula —
        // sua classe CSS é "table-cell", não "label". Buscar por ".label" aqui nunca
        // encontra nada (a menos que a célula use um Label customizado como graphic),
        // deixando a cor de texto selecionado cair no branco padrão do Modena.
        for (Node cell : row.lookupAll(".table-cell")) {
            updateTextColor_Input(cell, textColor);
        }
        // Só a borda de baixo (separador entre linhas) — updateBorderColor/Width
        // aplicariam nos 4 lados, então isso vai direto via applyStyleProperty.
        applyStyleProperty(row, "transparent transparent " + separator + " transparent", FX_BORDER_COLOR);
        applyStyleProperty(row, "0 0 1px 0", FX_BORDER_WIDTH);
    }

    /**
     * Styles the header now when the skin already exists, and again (on the next pulse,
     * via {@code Platform.runLater}) whenever a new skin is installed, because the header
     * nodes are created by the skin. Each call adds one more skin listener.
     *
     * @param tableView the table view
     * @param theme     the current theme, source of the unset header colors
     */
    private void applyHeaderStyling(TableView<?> tableView, ThemeInterface theme) {
        String headerBg = headerBgColor != null
                ? headerBgColor : theme.colors().surface();
        String headerText = headerTextColor != null
                ? headerTextColor : theme.colors().textSecondary();
        String separator = separatorColor != null
                ? separatorColor : theme.colors().border();

        tableView.skinProperty().addListener((obs, oldSkin, newSkin) -> {
            if (newSkin == null) return;
            javafx.application.Platform.runLater(() ->
                    styleHeaderCells(tableView, headerBg, headerText, separator));
        });

        if (tableView.getSkin() != null) {
            styleHeaderCells(tableView, headerBg, headerText, separator);
        }
    }

    /**
     * Paints every {@code .column-header} (background, 1px bottom separator, bold label
     * text) and the {@code .column-header-background} strip behind them. Lookup errors on
     * the strip are ignored, leaving the default look.
     *
     * @param tableView      the table view whose skin holds the header
     * @param bgColor        header background
     * @param textColor      header label color
     * @param separatorColor color of the bottom separator
     */
    private void styleHeaderCells(TableView<?> tableView, String bgColor, String textColor, String separatorColor) {
        for (var child : tableView.lookupAll(".column-header")) {
            updateBackgroundColor(child, bgColor);
            applyStyleProperty(child, "transparent transparent " + separatorColor + " transparent", FX_BORDER_COLOR);
            applyStyleProperty(child, "0 0 1px 0", FX_BORDER_WIDTH);

            for (Node label : child.lookupAll(".label")) {
                updateTextColor_Input(label, textColor);
                updateFontWeight(label, "bold");
            }
        }

        try {
            var headerBg = tableView.lookup(".column-header-background");
            if (headerBg != null) {
                updateBackgroundColor(headerBg, bgColor);
            }
        } catch (Exception ignored) {}
    }
}
