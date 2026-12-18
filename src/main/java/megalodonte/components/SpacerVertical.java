package megalodonte.components;


import javafx.scene.layout.Region;
import megalodonte.base.scale.ScaleProvider;
import megalodonte.base.state.ReadableState;

import java.util.Objects;
import megalodonte.base.components.Component;

/**
 * Vertical gap between the children of a {@code Column} (an empty JavaFX {@link Region}).
 *
 * <p>Modes: a fixed height in logical units, multiplied by {@link ScaleProvider}
 * (reactive when built from a state); a percentage of the parent's height; or, with
 * {@link #fill()} plus a {@code VBox} grow priority set by the parent, a flexible
 * spacer that takes the remaining height. Unlike Android, where a percentage is a
 * layout weight, the desktop percentage is relative to the parent's full height.</p>
 */
public class SpacerVertical extends Component  {
    private final Region region;
    /** Fraction of the parent height (0.8 for {@code "80%"}), or {@code null} when not a percentage spacer. */
    private Double percentRatio;

    /**
     * Creates a spacer with no fixed height: its preferred height is 0 and it only
     * grows when the parent lets it (e.g. {@code VBox.setVgrow}).
     */
    public SpacerVertical(){
        super(new Region());
        this.region = (Region) this.node;
    }

    /**
     * Creates a spacer with a fixed height.
     *
     * @param spacingUnits height in logical units; with a scale factor of 1.25,
     *                     16 units become 20 px
     */
    public SpacerVertical(int spacingUnits){
        super(new Region());
        this.region = (Region) this.node;
        applyHeight(spacingUnits);
    }

    /** Creates a spacer whose preferred height is a percentage of its parent height.
     *
     * <p>Min, preferred and max height are bound to {@code parentHeight * ratio} as
     * soon as the spacer has a {@link Region} parent, and rebound when it is
     * re-parented. Because the size is bound, {@link #fill()} must not be used with
     * this mode.</p>
     *
     * @param percent percentage string such as {@code "80%"}
     * @throws IllegalArgumentException when the text does not end with {@code %}
     *                                  or the number is negative
     * @throws NumberFormatException    when the number cannot be parsed
     */
    public SpacerVertical(String percent) {
        super(new Region());
        this.region = (Region) this.node;
        this.percentRatio = parsePercent(percent);
        region.parentProperty().addListener((obs, oldParent, newParent) -> bindPercentHeight());
        bindPercentHeight();
    }

    /**
     * Creates a spacer whose height follows a state; each change resizes it on the
     * thread that sets the state (the JavaFX Application Thread once showing).
     *
     * @param spacingUnitsState height in logical units; must not hold {@code null}
     * @throws NullPointerException if the state is {@code null}
     */
    public SpacerVertical(ReadableState<Integer> spacingUnitsState){
        super(new Region());
        this.region = (Region) this.node;

        Objects.requireNonNull(spacingUnitsState);

        spacingUnitsState.subscribe(this::applyHeight);
    }

    /**
     * Lifts the maximum height so the spacer can take the remaining height. It
     * grows only when the parent gives it the extra space (e.g.
     * {@code VBox.setVgrow(node, Priority.ALWAYS)}). Throws if used on a
     * percentage spacer, whose max height is bound.
     *
     * @return this spacer, for chaining
     */
    public SpacerVertical fill() {
        region.setMaxHeight(Double.MAX_VALUE);
        return this;
    }

    /** Returns whether this spacer uses a fixed percentage size.
     * @return {@code true} when created with a percentage
     */
    public boolean hasPercent() {
        return percentRatio != null;
    }

    /**
     * Binds the three height constraints to {@code parent.height * percentRatio}.
     * Does nothing for non-percentage spacers or while the parent is not a
     * {@link Region}; existing bindings are replaced, not removed, when the parent
     * changes.
     */
    private void bindPercentHeight() {
        if (percentRatio == null) return;
        if (region.getParent() instanceof Region parent) {
            region.minHeightProperty().bind(parent.heightProperty().multiply(percentRatio));
            region.prefHeightProperty().bind(parent.heightProperty().multiply(percentRatio));
            region.maxHeightProperty().bind(parent.heightProperty().multiply(percentRatio));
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
     * Fixes min, preferred and max height to the scaled value so layouts can neither
     * shrink nor stretch the gap.
     *
     * @param v height in logical units, converted to px by {@link ScaleProvider#scale}
     */
    private void applyHeight(int v) {
        double scaled = ScaleProvider.scale(v);
        region.setMinHeight(scaled);
        region.setPrefHeight(scaled);
        region.setMaxHeight(scaled);
    }
}
