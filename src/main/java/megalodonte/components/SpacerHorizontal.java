package megalodonte.components;

import javafx.scene.layout.Region;
import megalodonte.base.scale.ScaleProvider;
import megalodonte.base.state.ReadableState;

import java.util.Objects;
import megalodonte.base.components.Component;
public class SpacerHorizontal extends Component  {

    private final Region region;
    private Double percentRatio;

    public SpacerHorizontal(){
        super(new Region());
        this.region = (Region) this.node;
    }

    public SpacerHorizontal(int widthUnits){
        super(new Region());
        this.region = (Region) this.node;
        applyWidth(widthUnits);
    }

    /** Creates a spacer whose preferred width is a percentage of its parent width.
     * @param percent percentage string such as {@code "80%"}
     */
    public SpacerHorizontal(String percent) {
        super(new Region());
        this.region = (Region) this.node;
        this.percentRatio = parsePercent(percent);
        region.parentProperty().addListener((obs, oldParent, newParent) -> bindPercentWidth());
        bindPercentWidth();
    }

    public SpacerHorizontal(ReadableState<Integer> widthUnitsState){
        super(new Region());
        this.region = (Region) this.node;

        Objects.requireNonNull(widthUnitsState);

        widthUnitsState.subscribe(v -> applyWidth(v));
    }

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

    private void bindPercentWidth() {
        if (percentRatio == null) return;
        if (region.getParent() instanceof Region parent) {
            region.minWidthProperty().bind(parent.widthProperty().multiply(percentRatio));
            region.prefWidthProperty().bind(parent.widthProperty().multiply(percentRatio));
            region.maxWidthProperty().bind(parent.widthProperty().multiply(percentRatio));
        }
    }

    private static double parsePercent(String percent) {
        String value = Objects.requireNonNull(percent, "percent").trim();
        if (!value.endsWith("%")) throw new IllegalArgumentException("Percent must end with '%': " + percent);
        double parsed = Double.parseDouble(value.substring(0, value.length() - 1).trim());
        if (parsed < 0) throw new IllegalArgumentException("Percent must not be negative: " + percent);
        return parsed / 100.0;
    }

    /** intenção: ocupar toda a largura disponível */
    //o pai deve permitir
    public SpacerHorizontal fill() {
        region.setMaxWidth(Double.MAX_VALUE);
        return this;
    }
}
