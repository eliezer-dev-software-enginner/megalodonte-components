package megalodonte.components;

import javafx.scene.layout.TilePane;
import megalodonte.props.GridFlowProps;
import megalodonte.base.components.Component;
//Problemático
/**
 * Grid of equally sized tiles that wraps to new rows according to the available width.
 * <p>
 * Rendered as a JavaFX {@link TilePane}. Tile size, gaps, padding, minimum
 * width and centering come from {@link GridFlowProps} (in logical px, scaled by
 * the UI scale); without a tile size every tile takes the size of the largest
 * child. Children are added once and the grid is not reactive. The Android
 * version sizes tiles to 120 x 80 dp by default instead.
 * </p>
 */
public class GridFlow extends Component  {
    private final TilePane tilePane;

    /** Creates an empty grid with the TilePane defaults (no gaps, tile size from the largest child). */
    public GridFlow(){
        super(new TilePane());
        this.tilePane = (TilePane) this.node;
    }

    /**
     * Creates an empty grid with custom layout.
     *
     * @param props tile size, gaps, padding, minimum width and centering
     */
    public GridFlow(GridFlowProps props){
        super(new TilePane(), props);
        this.tilePane = (TilePane) this.node;
    }

    /**
     * Appends one tile.
     *
     * @param component tile content; its node is moved into the grid
     * @return this component, for chaining
     */
    public GridFlow child(Component component){
        this.tilePane.getChildren().add(component.getJavaFxNode());
        return this;
    }

    /**
     * Appends one tile per item, in iteration order. The items are read once;
     * later changes to the collection are not reflected.
     *
     * @param items    data to render
     * @param renderer builds a new component for each item
     * @param <T>      item type
     * @return this component, for chaining
     */
    public <T> GridFlow items(
            Iterable<T> items,
            Renderer<T> renderer
    ) {
        for (T item : items) {
            Component c = renderer.render(item);
            tilePane.getChildren().add(c.getJavaFxNode());
        }
        return this;
    }
}
