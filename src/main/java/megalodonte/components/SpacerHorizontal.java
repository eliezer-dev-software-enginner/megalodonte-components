package megalodonte.components;

import javafx.scene.layout.Region;
import megalodonte.base.scale.ScaleProvider;
import megalodonte.base.state.ReadableState;

import java.util.Objects;
import megalodonte.base.components.Component;
/**
 * Horizontal gap between the children of a {@code Row} (an empty JavaFX {@link Region}).
 *
 * <p>Modes: a fixed width in logical units, multiplied by {@link ScaleProvider}
 * (reactive when built from a state); a percentage of the parent's width; or, with
 * {@link #fill()} plus an {@code HBox} grow priority set by the parent, a flexible
 * spacer that takes the remaining width. Unlike Android, where a percentage is a
 * layout weight shared with other weighted children, the desktop percentage is
 * relative to the parent's full width (padding and siblings included), so
 * {@code "50%"} is always half of the parent.</p>
 */
public class SpacerHorizontal extends Component  {

    private final Region region;
    /** Fraction of the parent width (0.8 for {@code "80%"}), or {@code null} when not a percentage spacer. */
    private Double percentRatio;

    /**
     * Creates a spacer with no fixed width: its preferred width is 0 and it only
     * widens when the parent lets it grow (e.g. {@code HBox.setHgrow}), as
     * {@code MenuBar.trailing} does.
     */
    public SpacerHorizontal(){
        super(new Region());
        this.region = (Region) this.node;
    }

    /**
     * Creates a spacer with a fixed width.
     *
     * @param widthUnits width in logical units; with a scale factor of 1.25,
     *                   16 units become 20 px
     */
    public SpacerHorizontal(int widthUnits){
        super(new Region());
        this.region = (Region) this.node;
        applyWidth(widthUnits);
    }

    /** Creates a spacer whose preferred width is a percentage of its parent width.
     *
     * <p>Min, preferred and max width are bound to {@code parentWidth * ratio} as soon
     * as the spacer has a {@link Region} parent, and rebound when it is re-parented.
     * Because the size is bound, {@link #fill()} must not be used with this mode.</p>
     *
     * @param percent percentage string such as {@code "80%"}
     * @throws IllegalArgumentException when the text does not end with {@code %}
     *                                  or the number is negative
     * @throws NumberFormatException    when the number cannot be parsed
     */
    public SpacerHorizontal(String percent) {
        super(new Region());
        this.region = (Region) this.node;
        this.percentRatio = parsePercent(percent);
        region.parentProperty().addListener((obs, oldParent, newParent) -> bindPercentWidth());
        bindPercentWidth();
    }

    /**
     * Creates a spacer whose width follows a state; each change resizes it on the
     * thread that sets the state (the JavaFX Application Thread once showing).
     *
     * @param widthUnitsState width in logical units; must not hold {@code null}
     * @throws NullPointerException if the state is {@code null}
     */
    public SpacerHorizontal(ReadableState<Integer> widthUnitsState){
        super(new Region());
        this.region = (Region) this.node;

        Objects.requireNonNull(widthUnitsState);

        widthUnitsState.subscribe(v -> applyWidth(v));
    }

    /**
     * Fixes min, preferred and max width to the scaled value so layouts can neither
     * shrink nor stretch the gap.
     *
     * @param v width in logical units, converted to px by {@link ScaleProvider#scale}
     */
    private void applyWidth(int v) {
        double scaled = ScaleProvider.scale(v);
        region.setMinWidth(scaled);
        region.setPrefWidth(scaled);
        region.setMaxWidth(scaled);
    }

    /** Returns whether this spacer uses a fixed percentage size.
     * @return {@code true} when created with a percentage
     */
    public boolean hasPercent() {
        return percentRatio != null;
    }

    /**
     * Binds the three width constraints to {@code parent.width * percentRatio}. Does
     * nothing for non-percentage spacers or while the parent is not a
     * {@link Region}; existing bindings are replaced, not removed, when the parent
     * changes.
     */
    private void bindPercentWidth() {
        if (percentRatio == null) return;
        if (region.getParent() instanceof Region parent) {
            region.minWidthProperty().bind(parent.widthProperty().multiply(percentRatio));
            region.prefWidthProperty().bind(parent.widthProperty().multiply(percentRatio));
            region.maxWidthProperty().bind(parent.widthProperty().multiply(percentRatio));
        }
    }

    /**
     * Parses text such as {@code " 80 % "} into the ratio {@code 0.8}; surrounding
     * spaces and decimals are accepted.
     *
     * @param percent text ending with {@code %}
     * @return the percentage divided by 100
     * @throws NullPointerException     when {@code percent} is {@code null}
     * @throws IllegalArgumentException when the text does not end with
     *                                  {@code %} or the number is negative
     * @throws NumberFormatException    when the number cannot be parsed
     */
    private static double parsePercent(String percent) {
        String value = Objects.requireNonNull(percent, "percent").trim();
        if (!value.endsWith("%")) throw new IllegalArgumentException("Percent must end with '%': " + percent);
        double parsed = Double.parseDouble(value.substring(0, value.length() - 1).trim());
        if (parsed < 0) throw new IllegalArgumentException("Percent must not be negative: " + percent);
        return parsed / 100.0;
    }

    /**
     * intenção: ocupar toda a largura disponível
     *
     * <p>Only lifts the maximum width; the spacer actually grows only when the parent
     * gives it the extra space (e.g. {@code HBox.setHgrow(node, Priority.ALWAYS)}).
     * Throws if used on a percentage spacer, whose max width is bound.</p>
     *
     * @return this spacer, for chaining
     */
    //o pai deve permitir
    public SpacerHorizontal fill() {
        region.setMaxWidth(Double.MAX_VALUE);
        return this;
    }
}
