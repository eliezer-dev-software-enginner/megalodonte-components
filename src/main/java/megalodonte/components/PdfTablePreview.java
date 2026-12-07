package megalodonte.components;

import javafx.scene.canvas.Canvas;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import megalodonte.base.components.Component;

import java.util.List;

/** Fixed document table preview, drawn in the same proportions as a PDF table. */
public final class PdfTablePreview extends Component {
    /** A column's visible sample and relative width. */
    public record Column(String header, String value, double weight, String align) { }

    private final Canvas canvas;

    /** Creates a fixed-width preview at the editor's page scale. */
    public PdfTablePreview() {
        super(new Canvas());
        canvas = (Canvas) node;
    }

    /**
     * Redraws a header and one example row using PDF points projected to pixels.
     *
     * @param columns visible columns in document order
     * @param pageWidth available PDF page width in points
     * @param scale canvas pixels per PDF point
     */
    public void show(List<Column> columns, double pageWidth, double scale) {
        double width = pageWidth * scale;
        double rowHeight = 22 * scale;
        // A canvas buffer is recreated on resize; this also discards any retained
        // drawing state from a previous preview update before the table is moved.
        canvas.setWidth(0);
        canvas.setWidth(width);
        canvas.setHeight(rowHeight * 2);
        var graphics = canvas.getGraphicsContext2D();
        graphics.clearRect(0, 0, width, rowHeight * 2);
        if (columns.isEmpty()) return;
        graphics.setFill(Color.web("#eeeeee"));
        graphics.fillRect(0, 0, width, rowHeight);
        double totalWeight = columns.stream().mapToDouble(column -> Math.max(0, column.weight())).sum();
        if (totalWeight <= 0) totalWeight = columns.size();
        double left = 0;
        for (int index = 0; index < columns.size(); index++) {
            Column column = columns.get(index);
            double cellWidth = index == columns.size() - 1 ? width - left
                    : width * (Math.max(0, column.weight()) / totalWeight);
            graphics.setStroke(Color.BLACK);
            graphics.setLineWidth(Math.max(0.5, 0.5 * scale));
            graphics.strokeRect(left, 0, cellWidth, rowHeight);
            graphics.strokeRect(left, rowHeight, cellWidth, rowHeight);
            drawText(graphics, column.header(), column.align(), left, 0, cellWidth, rowHeight, scale, true);
            drawText(graphics, column.value(), column.align(), left, rowHeight, cellWidth, rowHeight, scale, false);
            left += cellWidth;
        }
    }

    /** Places a clipped cell label at the PDF table's padding and baseline. */
    private static void drawText(javafx.scene.canvas.GraphicsContext graphics, String text, String align,
                                 double x, double y, double width, double height, double scale, boolean header) {
        graphics.setFill(Color.BLACK);
        graphics.setFont(Font.font("DejaVu Sans", header ? FontWeight.BOLD : FontWeight.NORMAL, 9 * scale));
        graphics.setTextAlign(switch (align == null ? "LEFT" : align.toUpperCase()) {
            case "CENTER" -> javafx.scene.text.TextAlignment.CENTER;
            case "RIGHT" -> javafx.scene.text.TextAlignment.RIGHT;
            default -> javafx.scene.text.TextAlignment.LEFT;
        });
        double textX = switch (align == null ? "LEFT" : align.toUpperCase()) {
            case "CENTER" -> x + width / 2;
            case "RIGHT" -> x + width - 4 * scale;
            default -> x + 4 * scale;
        };
        graphics.fillText(text == null ? "" : text, textX, y + (height + 9 * scale) / 2,
                Math.max(0, width - 8 * scale));
    }
}
