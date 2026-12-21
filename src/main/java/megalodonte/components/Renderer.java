package megalodonte.components;
import megalodonte.base.components.Component;
/**
 * Turns one data item into the component that displays it, e.g. the cell factory
 * passed to {@code GridFlow}.
 *
 * @param <T> type of the rendered items
 */
@FunctionalInterface
public interface Renderer<T> {
    /**
     * Builds the visual for one item. {@code GridFlow.items} calls it once per item,
     * synchronously, on the thread that calls {@code items} (normally the JavaFX
     * Application Thread). Each call should return a new component, because a
     * JavaFX node can have only one parent.
     *
     * @param item the item to display
     * @return the component representing {@code item}
     */
    Component render(T item);
}

