package megalodonte.components;

import javafx.scene.layout.VBox;
import megalodonte.base.components.Component;
import megalodonte.base.state.ReadableState;

import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.Function;

/**
 * Reactive vertical list that preserves components for unchanged item identities.
 *
 * <p>Items are laid out in a {@link VBox}. On every state change the children are
 * replaced in the new order, but an item that is the <em>same object</em> as in the
 * previous list (compared with {@code ==}, not {@code equals}) keeps its component,
 * so its node state (focus, text being typed, animations) survives. Components of
 * removed items are dropped; new objects, even if equal to old ones, are rendered
 * again.</p>
 *
 * @param <T> type of the list items
 */
public final class StateList<T> extends Component {
    /**
     * Creates the list and renders the state's current items immediately.
     *
     * @param state   list of items; changes must happen on the JavaFX Application
     *                Thread, and the list must not be {@code null} nor contain the
     *                same object twice (one node cannot appear twice in a parent)
     * @param render  builds the component of an item; called once per new item and
     *                must not return {@code null}
     * @param spacing vertical gap between items in px
     * @throws NullPointerException if {@code state} or {@code render} is
     *                              {@code null}, or {@code render} returns {@code null}
     */
    public StateList(ReadableState<List<T>> state, Function<T, ? extends Component> render, double spacing) {
        super(new VBox(spacing));
        Objects.requireNonNull(state, "state");
        Objects.requireNonNull(render, "render");
        VBox host = (VBox) node;
        Map<T, Component> cache = new IdentityHashMap<>();
        state.subscribe(items -> {
            Set<T> present = Collections.newSetFromMap(new IdentityHashMap<>());
            present.addAll(items);
            cache.keySet().retainAll(present);
            host.getChildren().setAll(items.stream().map(item ->
                    cache.computeIfAbsent(item, key -> Objects.requireNonNull(render.apply(key), "rendered item"))
                            .getJavaFxNode()).toList());
        });
    }
}
