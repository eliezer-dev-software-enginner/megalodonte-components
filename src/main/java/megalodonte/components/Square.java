package megalodonte.components;

import javafx.scene.layout.Region;
import megalodonte.base.components.Component;
import megalodonte.base.scale.ScaleProvider;
import megalodonte.props.ShapeProps;

/**
 * Decorative square (optionally with rounded corners). To place an icon on
 * it, layer both in a {@code Stack}: {@code new Stack().children(square, icon)}.
 *
 * <p>Backed by an empty, mouse-transparent {@link Region} of fixed size; fill,
 * border and corner radius are painted by {@link ShapeProps}. {@code Circle}
 * reuses {@link #region(int, boolean)} with the oval flag.</p>
 */
public class Square extends Component {
    /**
     * Creates a square with the default shape fill.
     *
     * @param size side length in logical units, scaled by {@link ScaleProvider}
     * @throws IllegalArgumentException when {@code size} is not positive
     */
    public Square(int size) { this(size, new ShapeProps()); }

    /**
     * Creates a square with custom fill, border and corner radius.
     *
     * @param size  side length in logical units, scaled by {@link ScaleProvider}
     * @param props fill, border, dash and corner options
     * @throws IllegalArgumentException when {@code size} is not positive
     * @throws NullPointerException     when {@code props} is {@code null}
     */
    public Square(int size, ShapeProps props) {
        super(region(size, false), java.util.Objects.requireNonNull(props));
    }

    /**
     * Builds the fixed-size region shared by {@code Square} and {@code Circle}.
     *
     * <p>Min, preferred and max size are all set to the scaled size so no layout can
     * stretch it into a rectangle. It is mouse-transparent because it is
     * decorative, letting clicks reach what lies beneath (e.g. a {@code Clickable}).</p>
     *
     * @param size side length or diameter in logical units
     * @param oval {@code true} to flag the node with {@link ShapeProps#OVAL} so the
     *             props draw it as a circle
     * @return the new region
     * @throws IllegalArgumentException when {@code size} is not positive
     */
    static Region region(int size, boolean oval) {
        if (size <= 0) throw new IllegalArgumentException("Shape size must be positive");
        Region region = new Region();
        double scaled = ScaleProvider.scale(size);
        region.setMinSize(scaled, scaled);
        region.setPrefSize(scaled, scaled);
        region.setMaxSize(scaled, scaled);
        region.setMouseTransparent(true);
        if (oval) region.getProperties().put(ShapeProps.OVAL, Boolean.TRUE);
        return region;
    }
}
