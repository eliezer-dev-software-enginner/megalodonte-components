package megalodonte.components;

import javafx.scene.Node;
import megalodonte.props.Props;

import megalodonte.base.components.Component;

/**
 * Base class of components that display text and are styled by text props.
 *
 * <p>Keeps a typed reference to the props and an optional click handler. Today
 * only {@link Text} extends it (as a raw type).</p>
 *
 * @param <T> type of the props
 */
public abstract class TextComponent<T extends Props> extends Component {
    protected T props;
    protected Runnable onClickHandler;

    /**
     * Wraps a node without props.
     *
     * @param node JavaFX node displayed by the component
     */
    protected TextComponent(Node node) {
        super(node);
    }

    /**
     * Wraps a node and applies {@code props} to it through {@link Component}.
     *
     * @param node  JavaFX node displayed by the component
     * @param props style options, also kept in {@link #props}
     */
    protected TextComponent(Node node, T props) {
        super(node, props);
        this.props = props;
    }

    /**
     * Stores a click handler and installs it on the node.
     *
     * <p>The handler is only installed when the node is a JavaFX {@code Button};
     * for any other node (including the {@code javafx.scene.text.Text} used by
     * {@link Text}) it is stored but never called. Wrap the component in
     * {@code Clickable} to react to clicks on plain text.</p>
     *
     * @param handler action run on mouse click
     * @param <C>     concrete component type returned to the caller (unchecked cast)
     * @return this component, for chaining
     */
    public <C extends TextComponent<T>> C onClick(Runnable handler) {
        this.onClickHandler = handler;
        applyOnClick();
        return (C) this;
    }

    /**
     * Installs the stored handler as the {@code onMouseClicked} handler when the node
     * is a {@code Button}; does nothing otherwise.
     */
    private void applyOnClick() {
        if (node instanceof javafx.scene.control.Button button && onClickHandler != null) {
            button.setOnMouseClicked(e -> onClickHandler.run());
        }
    }
}
