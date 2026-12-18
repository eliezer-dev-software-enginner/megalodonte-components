package megalodonte.components;

import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.Text;
import javafx.scene.text.TextAlignment;
import megalodonte.base.components.Component;

import java.util.ArrayList;
import java.util.List;

/**
 * Draws a sample PDF table at the editor's page scale.
 *
 * <p>The table is painted on a JavaFX {@link Canvas} that is resized to fit it.
 * Sizes in {@link Style} and the page width are PDF points; each is multiplied by
 * {@code scale} (canvas px per point) before drawing, so the preview matches the
 * proportions of the generated PDF. Nothing is redrawn automatically: callers
 * invoke {@code show}/{@link #showRows} again after each change, on the JavaFX
 * Application Thread.</p>
 */
public final class PdfTablePreview extends Component {
    /**
     * A column's visible sample, relative width, and wrapping behavior.
     *
     * @param header header text; {@code null} is drawn empty
     * @param value  sample value used by {@link #show} for the example row
     * @param weight relative width; values below 0.01 count as 0.01
     * @param align  {@code "LEFT"}, {@code "CENTER"} or {@code "RIGHT"}
     *               (case-insensitive); anything else, or {@code null}, is left
     * @param wrap   whether body text breaks into lines that grow the row; when
     *               {@code false} it stays on one line, compressed to fit
     */
    public record Column(String header, String value, double weight, String align, boolean wrap) {
        /**
         * Creates a column whose content is never wrapped (one line, compressed to fit).
         *
         * @param header header text
         * @param value  sample value shown in the example row
         * @param weight relative width; values below 0.01 count as 0.01
         * @param align  {@code "LEFT"}, {@code "CENTER"} or {@code "RIGHT"}
         *               (case-insensitive); anything else, or {@code null}, is left
         */
        public Column(String header, String value, double weight, String align) {
            this(header, value, weight, align, false);
        }
    }

    /**
     * Table appearance expressed in PDF points and colors.
     *
     * @param rowHeight             header height and minimum body row height, in pt
     * @param cellPadding           inner padding of every cell, in pt
     * @param fontSize              body font size, in pt
     * @param headerFontSize        bold header font size, in pt
     * @param headerBackgroundColor header fill; invalid values fall back to {@code #EEEEEE}
     * @param headerTextColor       header text color; invalid values fall back to black
     * @param textColor             body text color; invalid values fall back to black
     * @param borderColor           cell border color; invalid values fall back to black
     * @param borderWidth           border width in pt; drawn at least 0.3 px wide
     */
    public record Style(double rowHeight, double cellPadding, double fontSize, double headerFontSize,
                        String headerBackgroundColor, String headerTextColor, String textColor,
                        String borderColor, double borderWidth) {
        /**
         * Returns the default appearance: 22 pt rows, 4 pt padding, 9 pt fonts,
         * black text on a light gray ({@code #EEEEEE}) header and 0.5 pt black borders.
         *
         * @return the default style
         */
        public static Style defaults() {
            return new Style(22, 4, 9, 9, "#EEEEEE", "#000000", "#000000", "#000000", .5);
        }
    }

    private final Canvas canvas;

    /** Creates the canvas used by the document editor. */
    public PdfTablePreview() {
        super(new Canvas());
        canvas = (Canvas) node;
    }

    /**
     * Draws a table with the default PDF appearance and one example row built from
     * each column's {@link Column#value()}.
     *
     * @param columns   visible columns in document order
     * @param pageWidth table width in PDF points
     * @param scale     canvas pixels per PDF point
     */
    public void show(List<Column> columns, double pageWidth, double scale) {
        show(columns, pageWidth, scale, Style.defaults());
    }

    /**
     * Draws a header and one example row, growing the row for wrapped content.
     *
     * @param columns visible columns in document order
     * @param pageWidth table width in PDF points
     * @param scale canvas pixels per PDF point
     * @param style font sizes, padding, row height, and colors
     */
    public void show(List<Column> columns, double pageWidth, double scale, Style style) {
        showRows(columns, List.of(columns.stream().map(Column::value).toList()), pageWidth, scale, style);
    }

    /**
     * Draws every supplied data row beneath the header in the document canvas.
     *
     * <p>The canvas is resized to {@code pageWidth * scale} by the header height plus
     * the sum of row heights, then cleared and repainted. The header is always one
     * line of {@code rowHeight}; a body row is at least {@code rowHeight} and grows
     * to fit its tallest wrapped cell: {@code lines * (fontSize + 3) + 2 * padding},
     * all scaled (3 pt of leading per line). With the defaults at scale 1, a cell
     * wrapped in 3 lines makes the row {@code 3 * 12 + 8 = 44} px instead of 22.
     * Missing cells in a short row are drawn empty; extra cells are ignored.
     * Invalid color strings fall back to the default colors.</p>
     *
     * @param columns   visible columns in document order
     * @param rows      cell texts per row, in column order
     * @param pageWidth table width in PDF points
     * @param scale     canvas pixels per PDF point
     * @param style     font sizes, padding, row height, and colors, in PDF points
     */
    public void showRows(List<Column> columns, List<List<String>> rows,
                         double pageWidth, double scale, Style style) {
        double width = Math.max(1, pageWidth * scale);
        double headerHeight = Math.max(1, style.rowHeight() * scale);
        double padding = Math.max(0, style.cellPadding() * scale);
        double bodySize = Math.max(1, style.fontSize() * scale);
        double headerSize = Math.max(1, style.headerFontSize() * scale);
        Font bodyFont = Font.font("DejaVu Sans", bodySize);
        Font headerFont = Font.font("DejaVu Sans", FontWeight.BOLD, headerSize);
        double[] cellWidths = widths(columns, width);
        List<List<List<String>>> allLines = new ArrayList<>();
        List<Double> rowHeights = new ArrayList<>();
        double totalBodyHeight = 0;
        for (List<String> row : rows) {
            List<List<String>> bodyLines = new ArrayList<>();
            double bodyHeight = headerHeight;
            for (int index = 0; index < columns.size(); index++) {
                Column column = columns.get(index);
                String value = index < row.size() ? row.get(index) : "";
                List<String> lines = column.wrap()
                        ? wrap(value, bodyFont, Math.max(1, cellWidths[index] - padding * 2))
                        : List.of(value == null ? "" : value);
                bodyLines.add(lines);
                bodyHeight = Math.max(bodyHeight, lines.size() * (bodySize + 3 * scale) + padding * 2);
            }
            allLines.add(bodyLines);
            rowHeights.add(bodyHeight);
            totalBodyHeight += bodyHeight;
        }
        canvas.setWidth(width);
        canvas.setHeight(headerHeight + totalBodyHeight);
        GraphicsContext graphics = canvas.getGraphicsContext2D();
        graphics.clearRect(0, 0, width, headerHeight + totalBodyHeight);
        graphics.setFill(color(style.headerBackgroundColor(), Color.web("#EEEEEE")));
        graphics.fillRect(0, 0, width, headerHeight);
        graphics.setStroke(color(style.borderColor(), Color.BLACK));
        graphics.setLineWidth(Math.max(.3, style.borderWidth() * scale));
        double left = 0;
        for (int index = 0; index < columns.size(); index++) {
            Column column = columns.get(index);
            double cellWidth = cellWidths[index];
            graphics.strokeRect(left, 0, cellWidth, headerHeight);
            drawLines(graphics, List.of(column.header() == null ? "" : column.header()),
                    column.align(), left, 0, cellWidth, headerHeight, padding, headerFont,
                    headerSize + 3 * scale, color(style.headerTextColor(), Color.BLACK));
            double rowTop = headerHeight;
            for (int rowIndex = 0; rowIndex < rows.size(); rowIndex++) {
                double rowHeight = rowHeights.get(rowIndex);
                graphics.strokeRect(left, rowTop, cellWidth, rowHeight);
                drawLines(graphics, allLines.get(rowIndex).get(index), column.align(), left, rowTop,
                        cellWidth, rowHeight, padding, bodyFont, bodySize + 3 * scale,
                        color(style.textColor(), Color.BLACK));
                rowTop += rowHeight;
            }
            left += cellWidth;
        }
    }

    /**
     * Allocates the complete width according to column weights.
     *
     * <p>Each column gets {@code width * weight / totalWeight}, with weights below
     * 0.01 raised to 0.01 so a zero weight still leaves a visible column. The last
     * column takes whatever remains, so rounding never leaves a gap at the right
     * edge: weights 1, 1, 2 over 400 px give 100, 100, 200.</p>
     *
     * @param columns columns in display order
     * @param width   total table width in canvas px
     * @return the width of each column in px, summing to {@code width}
     */
    private static double[] widths(List<Column> columns, double width) {
        double[] result = new double[columns.size()];
        double total = columns.stream().mapToDouble(column -> Math.max(.01, column.weight())).sum();
        double used = 0;
        for (int index = 0; index < columns.size(); index++) {
            result[index] = index == columns.size() - 1 ? width - used
                    : width * Math.max(.01, columns.get(index).weight()) / total;
            used += result[index];
        }
        return result;
    }

    /**
     * Breaks text at words and splits a long word when no word boundary fits.
     *
     * <p>Whitespace runs are collapsed to one space. For each line it starts with the
     * whole remaining text and moves the cut back to the previous space, or one
     * character at a time when there is none, until the line fits; at least one
     * character is always taken so the loop terminates even when nothing fits.</p>
     *
     * @param value     cell text, {@code null} treated as empty
     * @param font      font used to measure the text
     * @param available usable cell width in px (cell width minus padding)
     * @return the lines to draw; a single empty line for blank text
     */
    private static List<String> wrap(String value, Font font, double available) {
        String remaining = value == null ? "" : value.trim().replaceAll("\\s+", " ");
        if (remaining.isEmpty()) return List.of("");
        List<String> result = new ArrayList<>();
        while (!remaining.isEmpty()) {
            int cut = remaining.length();
            while (cut > 1 && textWidth(remaining.substring(0, cut), font) > available) {
                int space = remaining.lastIndexOf(' ', cut - 1);
                cut = space > 0 ? space : cut - 1;
            }
            result.add(remaining.substring(0, cut).trim());
            remaining = remaining.substring(cut).trim();
        }
        return result;
    }

    /**
     * Measures a candidate line with the font used on the canvas.
     *
     * @param value text to measure
     * @param font  font applied to the measuring {@link Text} node
     * @return the rendered width in px
     */
    private static double textWidth(String value, Font font) {
        Text measure = new Text(value);
        measure.setFont(font);
        return measure.getLayoutBounds().getWidth();
    }

    /**
     * Paints each line inside a cell using the chosen alignment.
     *
     * <p>The block of lines is centered vertically: its top is
     * {@code y + (height - lines * lineHeight) / 2}, and the first baseline sits one
     * font size below it (an approximation of the ascent). Horizontally the anchor is
     * the padded left edge, the cell center (padding ignored) or the padded right
     * edge. Lines wider than the cell minus padding are compressed horizontally by
     * {@code fillText}'s max-width argument instead of being clipped.</p>
     *
     * @param graphics   canvas context to paint on
     * @param lines      lines already wrapped for this cell
     * @param align      {@code "LEFT"}, {@code "CENTER"} or {@code "RIGHT"}, case-insensitive
     * @param x          left edge of the cell in px
     * @param y          top edge of the cell in px
     * @param width      cell width in px
     * @param height     cell height in px
     * @param padding    inner padding in px
     * @param font       font for the text
     * @param lineHeight distance between baselines in px
     * @param color      text color
     */
    private static void drawLines(GraphicsContext graphics, List<String> lines, String align,
                                  double x, double y, double width, double height, double padding,
                                  Font font, double lineHeight, Color color) {
        String alignment = align == null ? "LEFT" : align.toUpperCase();
        graphics.setTextAlign(switch (alignment) {
            case "CENTER" -> TextAlignment.CENTER;
            case "RIGHT" -> TextAlignment.RIGHT;
            default -> TextAlignment.LEFT;
        });
        double textX = switch (alignment) {
            case "CENTER" -> x + width / 2;
            case "RIGHT" -> x + width - padding;
            default -> x + padding;
        };
        graphics.setFill(color);
        graphics.setFont(font);
        double baseline = y + (height - lines.size() * lineHeight) / 2 + font.getSize();
        for (int index = 0; index < lines.size(); index++) {
            graphics.fillText(lines.get(index), textX, baseline + index * lineHeight,
                    Math.max(1, width - padding * 2));
        }
    }

    /**
     * Keeps partially edited color fields from interrupting the canvas preview.
     *
     * @param value    CSS/web color text typed by the user, possibly incomplete
     * @param fallback color used when {@code value} cannot be parsed
     * @return the parsed color, or {@code fallback}
     */
    private static Color color(String value, Color fallback) {
        try { return Color.web(value); }
        catch (RuntimeException ignored) { return fallback; }
    }
}
