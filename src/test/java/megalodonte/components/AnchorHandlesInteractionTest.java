package megalodonte.components;

import javafx.scene.Scene;
import javafx.scene.input.MouseButton;
import javafx.scene.layout.Pane;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Rectangle;
import javafx.scene.shape.Line;
import javafx.stage.Stage;
import megalodonte.base.theme.ThemeManager;
import megalodonte.theme.DefaultTheme;
import org.junit.jupiter.api.Test;
import org.testfx.framework.junit5.ApplicationTest;

import java.util.List;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class AnchorHandlesInteractionTest extends ApplicationTest {
    private Pane surface;

    @Override public void start(Stage stage) {
        ThemeManager.setTheme(new DefaultTheme());
        surface = new Pane();
        surface.setPrefSize(595, 842);
        stage.setScene(new Scene(surface, 595, 842));
        stage.show();
    }

    @Test
    void draggingTopHandleToEarlierBottomHandleReportsConnection() {
        AtomicReference<AnchorHandles.Connection> connection = new AtomicReference<>();
        interact(() -> {
            Rectangle earlier = new Rectangle(100, 40);
            earlier.relocate(100, 30);
            Rectangle selected = new Rectangle(100, 40);
            selected.relocate(150, 100);
            surface.getChildren().addAll(earlier, selected);
            new AnchorHandles(surface).onConnect(connection::set).show(List.of(
                    new AnchorHandles.Target("earlier", earlier),
                    new AnchorHandles.Target("selected", selected)), "selected", List.of());
        });
        Circle source = lookup("#anchor-top-selected").queryAs(Circle.class);
        moveTo(source).press(MouseButton.PRIMARY);
        Circle target = lookup("#anchor-target-bottom-earlier").queryAs(Circle.class);
        moveTo(target).release(MouseButton.PRIMARY);
        assertEquals(new AnchorHandles.Connection("selected", AnchorHandles.Side.TOP,
                "earlier", AnchorHandles.Side.BOTTOM), connection.get());
    }

    @Test
    void draggingFromEarlierElementCanReachLaterElement() {
        AtomicReference<AnchorHandles.Connection> connection = new AtomicReference<>();
        interact(() -> {
            Rectangle selected = new Rectangle(100, 40);
            selected.relocate(100, 30);
            Rectangle later = new Rectangle(100, 40);
            later.relocate(150, 100);
            surface.getChildren().addAll(selected, later);
            new AnchorHandles(surface).onConnect(connection::set).show(List.of(
                    new AnchorHandles.Target("selected", selected),
                    new AnchorHandles.Target("later", later)), "selected", List.of());
        });
        Circle source = lookup("#anchor-bottom-selected").queryAs(Circle.class);
        moveTo(source).press(MouseButton.PRIMARY);
        Circle target = lookup("#anchor-target-top-later").queryAs(Circle.class);
        moveTo(target).release(MouseButton.PRIMARY);
        assertEquals(new AnchorHandles.Connection("selected", AnchorHandles.Side.BOTTOM,
                "later", AnchorHandles.Side.TOP), connection.get());
    }

    @Test
    void clickingAHandleWithoutDraggingDoesNotCreateAConnection() {
        AtomicReference<AnchorHandles.Connection> connection = new AtomicReference<>();
        interact(() -> {
            Rectangle selected = new Rectangle(100, 40);
            selected.relocate(150, 100);
            surface.getChildren().add(selected);
            new AnchorHandles(surface).onConnect(connection::set).show(List.of(
                    new AnchorHandles.Target("selected", selected)), "selected", List.of());
        });
        Circle source = lookup("#anchor-top-selected").queryAs(Circle.class);
        moveTo(source).press(MouseButton.PRIMARY).release(MouseButton.PRIMARY);
        assertNull(connection.get());
    }

    @Test
    void pageLinksAndDropTargetsStayAlignedWithTheSelectedEdge() {
        interact(() -> {
            Rectangle selected = new Rectangle(100, 40);
            selected.relocate(150, 100);
            surface.getChildren().add(selected);
            new AnchorHandles(surface).show(List.of(new AnchorHandles.Target("selected", selected)),
                    "selected", List.of(
                            new AnchorHandles.Link(AnchorHandles.Side.LEFT, "page", AnchorHandles.Side.LEFT),
                            new AnchorHandles.Link(AnchorHandles.Side.TOP, "page", AnchorHandles.Side.TOP),
                            new AnchorHandles.Link(AnchorHandles.Side.RIGHT, "page", AnchorHandles.Side.RIGHT),
                            new AnchorHandles.Link(AnchorHandles.Side.BOTTOM, "page", AnchorHandles.Side.BOTTOM)));
        });
        Line left = lookup("#anchor-link-left").queryAs(Line.class);
        Line top = lookup("#anchor-link-top").queryAs(Line.class);
        Line right = lookup("#anchor-link-right").queryAs(Line.class);
        Line bottom = lookup("#anchor-link-bottom").queryAs(Line.class);
        assertEquals(left.getStartY(), left.getEndY(), .01);
        assertEquals(7, left.getEndX(), .01);
        assertEquals(top.getStartX(), top.getEndX(), .01);
        assertEquals(7, top.getEndY(), .01);
        assertEquals(right.getStartY(), right.getEndY(), .01);
        assertEquals(bottom.getStartX(), bottom.getEndX(), .01);

        Circle source = lookup("#anchor-left-selected").queryAs(Circle.class);
        moveTo(source).press(MouseButton.PRIMARY);
        Circle page = lookup("#anchor-target-left-page").queryAs(Circle.class);
        assertEquals(source.getCenterY(), page.getCenterY(), .01);
        release(MouseButton.PRIMARY);
    }
}
