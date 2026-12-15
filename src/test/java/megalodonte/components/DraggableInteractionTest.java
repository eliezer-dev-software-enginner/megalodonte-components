package megalodonte.components;

import javafx.geometry.Point2D;
import javafx.scene.Scene;
import javafx.scene.input.KeyCode;
import javafx.scene.input.MouseButton;
import javafx.scene.layout.Pane;
import javafx.scene.shape.Rectangle;
import javafx.stage.Stage;
import megalodonte.base.components.Component;
import megalodonte.base.components.Ref;
import org.junit.jupiter.api.Test;
import org.testfx.framework.junit5.ApplicationTest;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Exercises the canvas dragging modes exposed by the shared component. */
class DraggableInteractionTest extends ApplicationTest {
    private Pane surface;
    private Rectangle moving;
    private Ref<Component> canvas;

    @Override public void start(Stage stage) {
        surface = new Pane();
        surface.setPrefSize(400, 400);
        moving = new Rectangle(20, 20);
        moving.relocate(50, 50);
        Rectangle target = new Rectangle(20, 20);
        target.relocate(100, 100);
        canvas = new Ref<>();
        canvas.setCurrent(Component.CreateFromJavaFxNode(surface));
        new Draggable(Component.CreateFromJavaFxNode(moving), canvas)
                .snapping(() -> List.of(target), new SnapGuides(surface));
        surface.getChildren().addAll(moving, target);
        stage.setScene(new Scene(surface, 400, 400));
        stage.show();
    }

    /** Snaps the dragged node to a neighbor and removes the guide on release. */
    @Test
    void snapsAndClearsGuides() {
        Point2D destination = surface.localToScreen(89, 60);
        moveTo(moving).press(MouseButton.PRIMARY).moveTo(destination);
        assertEquals(80, moving.getBoundsInParent().getMinX(), 0.2);
        assertEquals(1, lookup("#snap-guide-vertical").queryAll().size());
        release(MouseButton.PRIMARY);
        assertTrue(lookup("#snap-guide-vertical").queryAll().isEmpty());
    }

    /** Alt temporarily bypasses snapping and hides its guides. */
    @Test
    void altMovesFreely() {
        Point2D destination = surface.localToScreen(89, 60);
        moveTo(moving).press(KeyCode.ALT).press(MouseButton.PRIMARY).moveTo(destination);
        assertEquals(79, moving.getBoundsInParent().getMinX(), 0.2);
        assertTrue(lookup("#snap-guide-vertical").queryAll().isEmpty());
        release(MouseButton.PRIMARY).release(KeyCode.ALT);
    }

    /** The temporary preview follows the pointer and is removed after the drag. */
    @Test
    void previewDragCleansUpItsVisual() {
        Rectangle source = new Rectangle(20, 20);
        source.relocate(20, 150);
        interact(() -> {
            new Draggable(Component.CreateFromJavaFxNode(source), canvas, () -> {
                Rectangle preview = new Rectangle(15, 15);
                preview.setId("drag-preview");
                return Component.CreateFromJavaFxNode(preview);
            });
            surface.getChildren().add(source);
        });
        Point2D destination = surface.localToScreen(120, 160);
        moveTo(source).press(MouseButton.PRIMARY).moveTo(destination);
        assertEquals(1, lookup("#drag-preview").queryAll().size());
        release(MouseButton.PRIMARY);
        assertTrue(lookup("#drag-preview").queryAll().isEmpty());
    }
}
