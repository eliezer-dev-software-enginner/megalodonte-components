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

/** Draws a sample PDF table at the editor's page scale. */
public final class PdfTablePreview extends Component {
    /** A column's visible sample, relative width, and wrapping behavior. */
    public record Column(String header, String value, double weight, String align, boolean wrap) {
        public Column(String header, String value, double weight, String align) {
            this(header, value, weight, align, false);
        }
    }

    /** Table appearance expressed in PDF points and colors. */
    public record Style(double rowHeight, double cellPadding, double fontSize, double headerFontSize,
                        String headerBackgroundColor, String headerTextColor, String textColor,
                        String borderColor, double borderWidth) {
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

    /** Draws a table with the default PDF appearance. */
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

    /** Draws every supplied data row beneath the header in the document canvas. */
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

    /** Allocates the complete width according to column weights. */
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

    /** Breaks text at words and splits a long word when no word boundary fits. */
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

    /** Measures a candidate line with the font used on the canvas. */
    private static double textWidth(String value, Font font) {
        Text measure = new Text(value);
        measure.setFont(font);
        return measure.getLayoutBounds().getWidth();
    }

    /** Paints each line inside a cell using the chosen alignment. */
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

    /** Keeps partially edited color fields from interrupting the canvas preview. */
    private static Color color(String value, Color fallback) {
        try { return Color.web(value); }
        catch (RuntimeException ignored) { return fallback; }
    }
}
