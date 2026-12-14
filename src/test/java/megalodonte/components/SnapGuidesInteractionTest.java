package megalodonte.components;

import javafx.scene.Scene;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Line;
import javafx.stage.Stage;
import org.junit.jupiter.api.Test;
import org.testfx.framework.junit5.ApplicationTest;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SnapGuidesInteractionTest extends ApplicationTest {
    private Pane surface;

    @Override public void start(Stage stage) {
        surface = new Pane();
        stage.setScene(new Scene(surface, 400, 400));
        stage.show();
    }

    @Test
    void drawsOnePixelGuideAndClearsIt() {
        SnapGuides guides = new SnapGuides(surface);
        interact(() -> guides.show(new DragSnap.Result(50, 80,
                new DragSnap.Guide(50, 40, 50, 150), null)));
        Line guide = lookup("#snap-guide-vertical").queryAs(Line.class);
        assertEquals(50, guide.getStartX());
        assertEquals(40, guide.getStartY());
        assertEquals(150, guide.getEndY());
        assertEquals(1, guide.getStrokeWidth());
        assertEquals(Color.web("#FF0080"), guide.getStroke());
        assertEquals(true, guide.isMouseTransparent());
        interact(guides::clear);
        assertTrue(lookup("#snap-guide-vertical").queryAll().isEmpty());
    }
}
