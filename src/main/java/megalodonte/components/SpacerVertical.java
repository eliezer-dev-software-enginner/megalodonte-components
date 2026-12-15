package megalodonte.components;


import javafx.scene.layout.Region;
import megalodonte.base.scale.ScaleProvider;
import megalodonte.base.state.ReadableState;

import java.util.Objects;
import megalodonte.base.components.Component;

public class SpacerVertical extends Component  {
    private final Region region;
    private Double percentRatio;

    public SpacerVertical(){
        super(new Region());
        this.region = (Region) this.node;
    }

    public SpacerVertical(int spacingUnits){
        super(new Region());
        this.region = (Region) this.node;
        applyHeight(spacingUnits);
    }

    /** Creates a spacer whose preferred height is a percentage of its parent height.
     * @param percent percentage string such as {@code "80%"}
     */
    public SpacerVertical(String percent) {
        super(new Region());
        this.region = (Region) this.node;
        this.percentRatio = parsePercent(percent);
        region.parentProperty().addListener((obs, oldParent, newParent) -> bindPercentHeight());
        bindPercentHeight();
    }

    public SpacerVertical(ReadableState<Integer> spacingUnitsState){
        super(new Region());
        this.region = (Region) this.node;

        Objects.requireNonNull(spacingUnitsState);

        spacingUnitsState.subscribe(this::applyHeight);
    }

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

    private void bindPercentHeight() {
        if (percentRatio == null) return;
        if (region.getParent() instanceof Region parent) {
            region.minHeightProperty().bind(parent.heightProperty().multiply(percentRatio));
            region.prefHeightProperty().bind(parent.heightProperty().multiply(percentRatio));
            region.maxHeightProperty().bind(parent.heightProperty().multiply(percentRatio));
        }
    }

    private static double parsePercent(String percent) {
        String value = Objects.requireNonNull(percent, "percent").trim();
        if (!value.endsWith("%")) throw new IllegalArgumentException("Percent must end with '%': " + percent);
        double parsed = Double.parseDouble(value.substring(0, value.length() - 1).trim());
        if (parsed < 0) throw new IllegalArgumentException("Percent must not be negative: " + percent);
        return parsed / 100.0;
    }

    private void applyHeight(int v) {
        double scaled = ScaleProvider.scale(v);
        region.setMinHeight(scaled);
        region.setPrefHeight(scaled);
        region.setMaxHeight(scaled);
    }
}
