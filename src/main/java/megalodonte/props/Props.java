package megalodonte.props;

import javafx.scene.Node;
import megalodonte.base.state.ReadableState;
import megalodonte.base.components.PropsInterface;
import megalodonte.base.theme.ThemeInterface;
import megalodonte.base.theme.ThemeManager;

import java.util.function.Consumer;

/**
 * Base class of every desktop props object: the bridge between the declarative
 * options a component receives and the JavaFX node it renders.
 * <p>
 * A component calls {@link #apply(Node)} once, right after creating its node.
 * From then on the props stay attached to that node: reactive values
 * ({@link ReadableState}) are observed through {@link #bindStates(Node)} and the
 * whole theme-dependent styling is redone by {@link #applyTheme} every time
 * {@link ThemeManager#state()} publishes a new theme. Subclasses therefore must
 * write their styling so it can run more than once on the same node.
 */
public abstract class Props implements PropsInterface {

    /**
     * Attaches these props to the node: first subscribes the reactive values
     * ({@link #bindStates(Node)}), then subscribes to the theme state. Because
     * {@code State.subscribe} delivers the current value immediately, the theme
     * is applied synchronously during this call when one is already set; while
     * the theme is still {@code null} nothing is styled and the first
     * {@link ThemeManager#setTheme} triggers it. Each later theme change runs
     * {@link #applyTheme} again on the same node.
     * <p>
     * Final so every subclass keeps this order; call it only once per node,
     * since every call adds new subscriptions that are never removed by this class.
     *
     * @param node the JavaFX node created by the component that owns these props
     */
    final public void apply(Node node) {
        bindStates(node);

        ThemeManager.state().subscribe(theme -> {
            if (theme == null) return;
            applyTheme(node, this, theme);
        });
    }

    /**
     * Hook to subscribe the reactive ({@link ReadableState}) values of these
     * props to the node. Runs once, before the first theme application. The
     * default does nothing; overrides should call {@code super.bindStates(node)}
     * so the bindings of intermediate classes are kept.
     *
     * @param node the node passed to {@link #apply(Node)}
     */
    protected void bindStates(Node node) {}

    /**
     * Subscribes {@code handler} to {@code state} when the state was configured;
     * a {@code null} state (the option was not used) is silently ignored. The
     * handler also receives the current value immediately, as
     * {@code subscribe} does. {@code node} is not used by this method: it is
     * kept so call sites read as "bind this state to this node".
     *
     * @param node    the node being styled (unused here)
     * @param state   the reactive value, or {@code null} when not configured
     * @param handler code that applies each value to the node
     * @param <T>     the value type of the state
     */
    protected <T> void bind(Node node, ReadableState<T> state, Consumer<T> handler) {
        if (state != null) state.subscribe(handler);
    }

    /**
     * Applies every theme-dependent style to the node, resolving each unset
     * option to its theme fallback. Called with a non-null theme on the first
     * {@link #apply(Node)} (when a theme exists) and again on every theme change,
     * so implementations must be idempotent; most of them return early when the
     * node is not the JavaFX type they style.
     *
     * @param node  the node passed to {@link #apply(Node)}
     * @param props these same props ({@code this}); kept for implementations that
     *              cast to their concrete type
     * @param theme the current theme; never {@code null}
     */
    protected abstract void applyTheme(Node node, Props props, ThemeInterface theme);
}
