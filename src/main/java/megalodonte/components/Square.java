package megalodonte.components;

import javafx.scene.layout.Region;
import megalodonte.base.components.Component;
import megalodonte.base.scale.ScaleProvider;
import megalodonte.props.ShapeProps;

/**
 * Decorative square (optionally with rounded corners). To place an icon on
 * it, layer both in a {@code Stack}: {@code new Stack().children(square, icon)}.
 */
public class Square extends Component {
    public Square(int size) { this(size, new ShapeProps()); }

    public Square(int size, ShapeProps props) {
        super(region(size, false), java.util.Objects.requireNonNull(props));
    }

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
