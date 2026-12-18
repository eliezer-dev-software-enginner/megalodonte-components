package megalodonte.components;

import javafx.scene.chart.PieChart;
import javafx.application.Platform;
import javafx.scene.control.Label;
import javafx.scene.paint.Color;
import megalodonte.base.theme.ThemeManager;
import megalodonte.base.components.Component;
import megalodonte.base.state.ReadableState;

import java.util.List;
import java.util.Objects;

/**
 * A native pie chart whose slices come from framework state.
 *
 * <p>Backed by a JavaFX {@link PieChart} with the legend hidden (each slice has its
 * own label) and a preferred size of 320 x 260 px. Slice colors come from the
 * default Modena chart palette; the chart background and the title/label text use
 * the active theme's surface and primary text colors. Those theme colors are applied
 * when the chart enters a scene and after each data change, not when the theme
 * itself changes.</p>
 */
public final class PieChartView extends Component {
    /**
     * One slice of the pie. Its angle is proportional to its share of the sum of
     * all values, so a value of 0 produces an empty slice.
     *
     * @param label text shown next to the slice; not blank
     * @param value slice size; finite and not negative
     */
    public record Slice(String label, double value) {
        /**
         * Validates the slice.
         *
         * @throws IllegalArgumentException if the label is blank or the value is
         *                                  negative, NaN or infinite
         */
        public Slice {
            if (label == null || label.isBlank()) throw new IllegalArgumentException("Slice label is blank");
            if (!Double.isFinite(value) || value < 0) throw new IllegalArgumentException("Slice value must be nonnegative and finite");
        }
    }

    private final PieChart chart;

    /**
     * Creates an empty chart whose data is supplied later via {@link #setSlices(List)}.
     *
     * @param title chart title shown above the pie
     * @throws NullPointerException if {@code title} is {@code null}
     */
    public PieChartView(String title) {
        super(new PieChart());
        chart = (PieChart) node;
        chart.setTitle(Objects.requireNonNull(title, "title"));
        chart.setLegendVisible(false);
        chart.setPrefSize(320, 260);
        chart.sceneProperty().addListener((observable, oldScene, newScene) -> {
            if (newScene != null) Platform.runLater(this::applyTheme);
        });
    }

    /**
     * Creates a chart that redraws its slices whenever {@code slices} changes; the
     * subscription runs immediately with the current list.
     *
     * @param title  chart title shown above the pie
     * @param slices state holding the slices; must be changed on the JavaFX
     *               Application Thread once the chart is showing
     * @throws NullPointerException if an argument is {@code null}
     */
    public PieChartView(String title, ReadableState<List<Slice>> slices) {
        this(title);
        Objects.requireNonNull(slices, "slices").subscribe(this::setSlices);
    }

    /**
     * Replaces all chart data with the given slices, in order.
     *
     * <p>New {@code PieChart.Data} objects are created each time, so JavaFX
     * re-creates the slice and label nodes; the theme colors are therefore
     * re-applied on the next pulse when the chart is in a scene.</p>
     *
     * @param slices slices to show; an empty list leaves only the title
     * @throws NullPointerException if {@code slices} is {@code null}
     */
    public void setSlices(List<Slice> slices) {
        Objects.requireNonNull(slices, "slices");
        chart.getData().setAll(slices.stream().map(slice -> new PieChart.Data(slice.label(), slice.value())).toList());
        if (chart.getScene() != null) Platform.runLater(this::applyTheme);
    }

    /**
     * Paints the chart background with the theme surface color and the title and
     * slice labels with the primary text color.
     *
     * <p>It looks up the {@code .chart-title} and {@code .chart-pie-label} nodes
     * created by the chart skin, which is why callers defer it with
     * {@code Platform.runLater}: those nodes only exist after the skin and layout
     * have run. Replaces any inline style previously set on the chart node.</p>
     */
    private void applyTheme() {
        var colors = ThemeManager.theme().colors();
        chart.setStyle("-fx-background-color:" + colors.surface() + ";");
        Color text = Color.web(colors.textPrimary());
        var title = chart.lookup(".chart-title");
        if (title instanceof Label label) label.setTextFill(text);
        chart.lookupAll(".chart-pie-label").stream().filter(Label.class::isInstance)
                .map(Label.class::cast).forEach(label -> label.setTextFill(text));
    }
}
