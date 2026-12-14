package megalodonte.components;

import javafx.scene.Scene;
import javafx.scene.input.MouseButton;
import javafx.scene.layout.Pane;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Rectangle;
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
}
