package megalodonte.components.layout_components;

import javafx.scene.layout.Pane;
import megalodonte.base.components.Component;
import megalodonte.props.CanvaProps;

/**
 * Free-positioning container — its internal node is a plain {@link Pane}, not a
 * {@code VBox}/{@code HBox} like {@link Container}/{@link Row}. Children don't
 * auto-arrange; each one sits wherever it's placed via {@code layoutX}/
 * {@code layoutY}, so this is the component to reach for when you need to
 * position things freely (e.g. a drag-and-drop surface, an overlay, a simple
 * diagram) instead of flowing top-to-bottom or left-to-right.
 * <p>
 * Coordinates are in px relative to the canvas top-left corner and are not scaled by
 * {@code ScaleProvider}, unlike the sizes in the props.
 */
public class Canva extends Component {
    private final Pane pane;
    private final CanvaProps canvaProps;

    /** Creates a canvas with default props (transparent, theme padding). */
    public Canva() {
        this(new CanvaProps());
    }

    /**
     * Creates a canvas and applies the props to its {@link Pane}.
     *
     * @param props size, padding, background and border options
     */
    public Canva(CanvaProps props) {
        super(new Pane(), props);
        this.pane = (Pane) this.node;
        this.canvaProps = props;
    }

    /**
     * Adds a child at the origin (0, 0). Use {@link #child(Component, double, double)} to position it.
     *
     * @param component the child
     * @return this canvas, for chaining
     */
    public Canva child(Component component) {
        return child(component, 0, 0);
    }

    /**
     * Adds a child positioned at absolute ({@code x}, {@code y}) coordinates inside the canvas.
     * The child keeps its preferred size; the padding of the canvas does not offset it.
     *
     * @param component the child
     * @param x         {@code layoutX} in px, not scaled
     * @param y         {@code layoutY} in px, not scaled
     * @return this canvas, for chaining
     */
    public Canva child(Component component, double x, double y) {
        var node = component.getJavaFxNode();
        node.setLayoutX(x);
        node.setLayoutY(y);
        this.pane.getChildren().add(node);
        return this;
    }

    /**
     * Adds every child at the origin (0, 0) — reposition them individually via {@link #child(Component, double, double)}.
     *
     * @param components the children
     * @return this canvas, for chaining
     */
    public Canva children(Component... components) {
        for (Component c : components) {
            child(c);
        }
        return this;
    }

    /**
     * Returns the props given to the constructor.
     *
     * @return the canvas props
     */
    public CanvaProps props() {
        return canvaProps;
    }
}
