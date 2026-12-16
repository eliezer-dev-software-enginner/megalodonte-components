package megalodonte.components;

import megalodonte.base.components.Component;
import megalodonte.props.ShapeProps;

/**
 * Decorative circle. To place an icon on it, layer both in a {@code Stack}:
 * {@code new Stack().children(circle, icon)}.
 */
public class Circle extends Component {
    public Circle(int diameter) { this(diameter, new ShapeProps()); }

    public Circle(int diameter, ShapeProps props) {
        super(Square.region(diameter, true), java.util.Objects.requireNonNull(props));
    }
}
