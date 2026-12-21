package megalodonte.components;


import javafx.geometry.Orientation;
import javafx.scene.control.Separator;
import megalodonte.base.components.Component;
/**
 * Thin horizontal divider backed by a JavaFX {@link Separator}.
 *
 * <p>Its look comes from the default Modena separator style; it stretches to the
 * width offered by its parent layout.</p>
 */
public class LineHorizontal extends Component  {
    /** Creates the separator and forces its horizontal orientation. */
    public LineHorizontal(){
        super(new Separator());
        var separator = (Separator) this.node;

        applyAttributes(separator);
    }

    /**
     * Applies the fixed attributes of this divider.
     *
     * @param separator the separator node owned by this component
     */
    private void applyAttributes(Separator separator) {
        separator.setOrientation(Orientation.HORIZONTAL);
    }
}
