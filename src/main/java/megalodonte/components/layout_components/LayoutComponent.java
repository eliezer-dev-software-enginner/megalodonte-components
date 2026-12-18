package megalodonte.components.layout_components;

import megalodonte.base.state.ForEachState;
import megalodonte.props.Props;
import megalodonte.base.components.Component;

import java.util.List;

/**
 * Common API of the layout components that accept a list of children
 * ({@link Row}, {@link Column}, {@link FlowRow}).
 */
public interface LayoutComponent {
    /**
     * Returns the props that style this layout.
     *
     * @return the props, or {@code null} when the implementation does not keep them
     */
    Props props();
    /**
     * Appends static children in order.
     *
     * @param components the children
     * @return this layout, for chaining
     */
    LayoutComponent children(Component... components);
    /**
     * Appends a plain (non-reactive) list of children.
     *
     * @param components the children
     * @return this layout, for chaining
     */
    LayoutComponent items(List<? extends Component> components);
    /**
     * Renders a reactive list and updates the children whenever its state changes.
     *
     * @param forEachState the item list and its component cache
     * @param <T>          item type
     * @param <C>          component type rendered per item
     * @return this layout, for chaining
     */
    <T, C extends Component > LayoutComponent items(ForEachState<T, C> forEachState);
    /**
     * Renders a reactive list in a nested box, optionally inside a ScrollPane.
     *
     * @param forEachState the item list and its component cache
     * @param isScrollable {@code true} to scroll when the items exceed the available space
     * @param <T>          item type
     * @param <C>          component type rendered per item
     * @return this layout, for chaining
     */
    <T, C extends Component > LayoutComponent items(ForEachState<T, C> forEachState, boolean isScrollable);
}
