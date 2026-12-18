package megalodonte.components;

import javafx.scene.layout.Priority;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import megalodonte.base.components.Component;
import megalodonte.base.state.ReadableState;

import java.util.Objects;
import java.util.function.Function;

/**
 * Renders a component from state, replacing it whenever the value changes.
 *
 * <p>The host is a {@link VBox} that grows in both directions inside an
 * {@code HBox} or {@code VBox} parent and can shrink to zero width, so the rendered
 * screen gets all available space. Each change discards the previous component
 * and calls {@code render} again; nothing is cached (use {@link StateList} to keep
 * components across changes). Because {@link megalodonte.base.state.State} skips
 * equal values, setting an equal value does not re-render.</p>
 *
 * @param <T> type of the observed value
 */
public final class StateView<T> extends Component {
    /**
     * Creates the view and renders the current value immediately.
     *
     * @param state  observed value; changes must happen on the JavaFX Application Thread
     * @param render builds the component for a value (which may be {@code null});
     *               must not return {@code null}. The result is told to grow
     *               vertically
     * @throws NullPointerException if {@code state} or {@code render} is
     *                              {@code null}, or {@code render} returns {@code null}
     */
    public StateView(ReadableState<T> state, Function<T, ? extends Component> render) {
        super(new VBox());
        Objects.requireNonNull(state, "state");
        Objects.requireNonNull(render, "render");
        VBox host = (VBox) node;
        host.setMinWidth(0);
        host.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(host, Priority.ALWAYS);
        host.setMaxHeight(Double.MAX_VALUE);
        VBox.setVgrow(host, Priority.ALWAYS);
        state.subscribe(value -> {
            Component content = Objects.requireNonNull(render.apply(value), "rendered component");
            host.getChildren().setAll(content.getJavaFxNode());
            VBox.setVgrow(content.getJavaFxNode(), Priority.ALWAYS);
        });
    }
}
