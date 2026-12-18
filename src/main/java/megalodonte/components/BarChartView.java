package megalodonte.components;

import javafx.scene.chart.BarChart;
import javafx.scene.chart.CategoryAxis;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.XYChart;
import javafx.application.Platform;
import javafx.scene.control.Label;
import javafx.scene.paint.Color;
import megalodonte.base.theme.ThemeManager;
import megalodonte.base.components.Component;
import megalodonte.base.state.ReadableState;

import java.util.List;
import java.util.Objects;

/**
 * A native bar chart whose values come from framework state.
 * <p>
 * Rendered as a JavaFX {@link BarChart} with a category x axis (one category
 * per bar label) and a numeric y axis that JavaFX auto-ranges from the values.
 * All bars belong to a single series, so the legend is hidden. The preferred
 * size is 320 x 260 px. Theme colors are applied after the chart joins a scene
 * and after every data replacement, because the plot background, title and
 * grid lines are skin nodes that only exist once the chart is shown.
 * </p>
 */
public final class BarChartView extends Component {
    /**
     * One bar of the chart.
     *
     * @param label category shown under the bar; also the x-axis category, so
     *              two bars with the same label share one category slot
     * @param value bar height in y-axis units; may be negative
     * @param color optional CSS paint for this bar (for example {@code "#3366ff"});
     *              {@code null} or blank keeps the default series color
     */
    public record Bar(String label, double value, String color) {
        /**
         * Validates the bar.
         *
         * @throws IllegalArgumentException when the label is {@code null} or
         *                                  blank, or the value is NaN or infinite
         */
        public Bar {
            if (label == null || label.isBlank()) throw new IllegalArgumentException("Bar label is blank");
            if (!Double.isFinite(value)) throw new IllegalArgumentException("Bar value must be finite");
        }
    }

    private final BarChart<String, Number> chart;

    /**
     * Creates an empty chart; fill it with {@link #setBars(List)}.
     * <p>
     * Installs a scene listener that applies the theme colors on the next
     * pulse each time the chart is attached to a scene, so the skin nodes have
     * been created when they are looked up.
     * </p>
     *
     * @param title text drawn above the plot
     * @throws NullPointerException when {@code title} is {@code null}
     */
    @SuppressWarnings("unchecked")
    public BarChartView(String title) {
        super(new BarChart<String, Number>(new CategoryAxis(), new NumberAxis()));
        chart = (BarChart<String, Number>) node;
        chart.setTitle(Objects.requireNonNull(title, "title"));
        chart.setLegendVisible(false);
        chart.setPrefSize(320, 260);
        chart.sceneProperty().addListener((observable, oldScene, newScene) -> {
            if (newScene != null) Platform.runLater(this::applyTheme);
        });
    }

    /**
     * Creates a chart that redraws whenever the given state changes.
     * <p>
     * The state is read immediately and on every change; each value replaces
     * all bars through {@link #setBars(List)}. Changes must be published on
     * the JavaFX Application Thread, because the chart is updated synchronously
     * by the subscriber.
     * </p>
     *
     * @param title text drawn above the plot
     * @param bars  bars to display; its value must never be {@code null}
     * @throws NullPointerException when {@code title} or {@code bars} is {@code null}
     */
    public BarChartView(String title, ReadableState<List<Bar>> bars) {
        this(title);
        Objects.requireNonNull(bars, "bars").subscribe(this::setBars);
    }

    /**
     * Replaces every bar with the given list, in order.
     * <p>
     * A new single series is built each time. JavaFX creates the bar node of
     * each data point lazily, so a per-bar color is applied by a listener on
     * the data point's node property instead of directly. When the chart is
     * already on screen, theme colors are reapplied on the next pulse because
     * the replacement may recreate grid lines. Call on the JavaFX Application Thread.
     * </p>
     *
     * @param bars bars to show; an empty list clears the chart
     * @throws NullPointerException when {@code bars} is {@code null}
     */
    public void setBars(List<Bar> bars) {
        Objects.requireNonNull(bars, "bars");
        var series = new XYChart.Series<String, Number>();
        for (Bar bar : bars) {
            var data = new XYChart.Data<String, Number>(bar.label(), bar.value());
            if (bar.color() != null && !bar.color().isBlank()) {
                data.nodeProperty().addListener((ignored, oldNode, newNode) -> {
                    if (newNode != null) newNode.setStyle("-fx-bar-fill: " + bar.color() + ";");
                });
            }
            series.getData().add(data);
        }
        chart.getData().setAll(series);
        if (chart.getScene() != null) Platform.runLater(this::applyTheme);
    }

    /**
     * Paints the chart with the current theme: surface color behind the whole
     * chart, background color inside the plot area, primary text color for
     * tick labels and title, and grid lines faded to 18% opacity so they stay
     * visible on both light and dark themes without competing with the bars.
     * <p>
     * Skin parts are found by CSS lookup; a part that does not exist yet is
     * skipped. Runs once per call; a later theme switch is not observed.
     * </p>
     */
    private void applyTheme() {
        var colors = ThemeManager.theme().colors();
        chart.setStyle("-fx-background-color:" + colors.surface() + ";");
        var plot = chart.lookup(".chart-plot-background");
        if (plot != null) plot.setStyle("-fx-background-color:" + colors.background() + ";");
        Color text = Color.web(colors.textPrimary());
        ((CategoryAxis) chart.getXAxis()).setTickLabelFill(text);
        ((NumberAxis) chart.getYAxis()).setTickLabelFill(text);
        var title = chart.lookup(".chart-title");
        if (title instanceof Label label) label.setTextFill(text);
        chart.lookupAll(".chart-horizontal-grid-lines, .chart-vertical-grid-lines")
                .forEach(node -> node.setOpacity(0.18));
    }
}
