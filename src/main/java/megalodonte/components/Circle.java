package megalodonte.components;

import megalodonte.base.components.Component;
import megalodonte.props.ShapeProps;

/**
 * Decorative circle. To place an icon on it, layer both in a {@code Stack}:
 * {@code new Stack().children(circle, icon)}.
 * <p>
 * Rendered as a fixed-size JavaFX {@code Region} marked as oval, so
 * {@link ShapeProps} paints it with a fully rounded background (fill defaults
 * to the theme hover color). The diameter is multiplied by the application's UI
 * scale (see {@link Square}). The region is mouse-transparent, so clicks pass
 * through to whatever is underneath.
 * </p>
 */
public class Circle extends Component {
    /**
     * Creates a circle with the default shape fill.
     *
     * @param diameter diameter in logical px, before UI scaling
     * @throws IllegalArgumentException when {@code diameter} is not positive
     */
    public Circle(int diameter) { this(diameter, new ShapeProps()); }

    /**
     * Creates a circle with custom fill and border.
     *
     * @param diameter diameter in logical px, before UI scaling; min, preferred
     *                 and max size are all set to it, so layouts cannot stretch the circle
     * @param props    fill, border and dash options; must not be {@code null}
     * @throws IllegalArgumentException when {@code diameter} is not positive
     * @throws NullPointerException     when {@code props} is {@code null}
     */
    public Circle(int diameter, ShapeProps props) {
        super(Square.region(diameter, true), java.util.Objects.requireNonNull(props));
    }
}
