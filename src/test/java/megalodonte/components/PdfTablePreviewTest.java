package megalodonte.components;

import javafx.scene.canvas.Canvas;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PdfTablePreviewTest {
    @Test
    void suppliedRowsAppearBelowHeaderAndEmptyArrayKeepsHeader() {
        PdfTablePreview preview = new PdfTablePreview();
        var columns = List.of(new PdfTablePreview.Column("Produto", "Exemplo", 1, "LEFT"));
        var style = PdfTablePreview.Style.defaults();

        preview.showRows(columns, List.of(List.of("A"), List.of("B")), 200, .8, style);
        Canvas canvas = (Canvas) preview.getJavaFxNode();
        assertEquals(3 * 22 * .8, canvas.getHeight(), .01);

        preview.showRows(columns, List.of(), 200, .8, style);
        assertEquals(22 * .8, canvas.getHeight(), .01);
    }

    @Test
    void wrappedDescriptionGrowsRowAndUsesRequestedWidth() {
        PdfTablePreview preview = new PdfTablePreview();
        var columns = List.of(
                new PdfTablePreview.Column("DESCRIÇÃO",
                        "Painel decorativo branco texturizado com acabamento especial para ambientes internos",
                        4.8, "LEFT", true),
                new PdfTablePreview.Column("QTD.", "14 peças", 1.4, "CENTER", false));

        preview.show(columns, 300, .8);
        Canvas canvas = (Canvas) preview.getJavaFxNode();
        double narrowHeight = canvas.getHeight();
        assertEquals(240, canvas.getWidth(), .01);
        assertTrue(narrowHeight > 22 * .8 * 2);

        preview.show(columns, 500, .8);
        assertEquals(400, canvas.getWidth(), .01);
        assertTrue(canvas.getHeight() <= narrowHeight);
    }
}
