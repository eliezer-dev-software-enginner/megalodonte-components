package megalodonte.components.inputs;

import javafx.application.Platform;
import javafx.event.Event;
import javafx.scene.control.Button;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.StackPane;
import megalodonte.base.state.State;
import megalodonte.base.theme.ThemeManager;
import megalodonte.props.InputProps;
import megalodonte.theme.DefaultTheme;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.*;

/** Starts the JavaFX toolkit but never opens a window. */
class PasswordInputTest {
    @BeforeAll
    static void startToolkit() {
        try {
            Platform.startup(() -> { });
        } catch (IllegalStateException alreadyStarted) {
            // Another test class started it.
        }
        Platform.setImplicitExit(false);
        ThemeManager.setTheme(new DefaultTheme());
    }

    @Test
    void typingWhileVisibleReachesTheState() throws Exception {
        onFx(() -> {
            State<String> state = State.of("abc");
            StackPane box = box(new PasswordInput(state, new InputProps()));
            eye(box).fire();
            assertEquals("abc", shown(box).getText());
            assertFalse(shown(box) instanceof PasswordField);
            shown(box).appendText("d");
            assertEquals("abcd", state.get());
            state.set("outside");
            assertEquals("outside", shown(box).getText());
        });
    }

    @Test
    void togglingRepeatedlyKeepsOneVisibleFieldAndTheText() throws Exception {
        onFx(() -> {
            State<String> state = State.of("");
            AtomicInteger changes = new AtomicInteger();
            PasswordInput input = new PasswordInput(state, new InputProps());
            StackPane box = box(input);
            for (int i = 1; i <= 4; i++) {
                eye(box).fire();
                shown(box).appendText("x");
                assertEquals("x".repeat(i), state.get());
                assertEquals(i % 2 == 0, shown(box) instanceof PasswordField);
            }
            state.subscribe(value -> changes.incrementAndGet());
            changes.set(0);
            shown(box).appendText("y");
            assertEquals(1, changes.get());
        });
    }

    @Test
    void enterRunsTheHandlerInBothModes() throws Exception {
        onFx(() -> {
            AtomicInteger calls = new AtomicInteger();
            PasswordInput input = new PasswordInput(State.of("abc"), new InputProps());
            input.onEnter(calls::incrementAndGet);
            StackPane box = box(input);
            pressEnter(shown(box));
            eye(box).fire();
            pressEnter(shown(box));
            assertEquals(2, calls.get());
        });
    }

    private static void pressEnter(TextField field) {
        Event.fireEvent(field, new KeyEvent(KeyEvent.KEY_PRESSED, "", "", KeyCode.ENTER, false, false, false, false));
    }

    private static StackPane box(PasswordInput input) { return (StackPane) input.getJavaFxNode(); }

    private static Button eye(StackPane box) {
        return (Button) box.getChildren().stream().filter(Button.class::isInstance).findFirst().orElseThrow();
    }

    /** The only visible field; fails when there is none or more than one. */
    private static TextField shown(StackPane box) {
        List<TextField> fields = box.getChildren().stream().filter(node -> node instanceof TextField && node.isVisible())
                .map(TextField.class::cast).toList();
        assertEquals(1, fields.size());
        return fields.getFirst();
    }

    /** Runs on the JavaFX thread and rethrows its failures here. */
    private static void onFx(Runnable action) throws Exception {
        CompletableFuture<Void> done = new CompletableFuture<>();
        Platform.runLater(() -> {
            try { action.run(); done.complete(null); }
            catch (Throwable error) { done.completeExceptionally(error); }
        });
        done.get(20, TimeUnit.SECONDS);
    }
}
