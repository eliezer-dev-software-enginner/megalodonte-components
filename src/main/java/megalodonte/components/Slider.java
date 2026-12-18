package megalodonte.components;

import megalodonte.base.components.Component;
import megalodonte.base.state.State;
import megalodonte.base.theme.ThemeInterface;
import megalodonte.base.theme.ThemeManager;
import megalodonte.styles.util.StyleUtils;

import java.util.Objects;

/**
 * Numeric range control bound bidirectionally to a double state.
 *
 * <p>Wraps a JavaFX {@code Slider} styled by {@code slider.css}. Unlike most
 * components, it follows theme changes: it subscribes to
 * {@code ThemeManager.state()} and re-applies the colors when a new theme is set.</p>
 */
public final class Slider extends Component {
    private final javafx.scene.control.Slider control;

    /**
     * Creates a slider over {@code [min, max]} that starts at {@code min} and then
     * follows {@code state}.
     *
     * <p>Moving the thumb writes every intermediate value to the state (many updates
     * while dragging). Setting the state moves the thumb, clamped to the range: with
     * range 0..10, setting 15 shows 10, and the slider then writes 10 back to the
     * state unless the thumb was already at 10.</p>
     *
     * @param min   lower bound, finite
     * @param max   upper bound, finite and greater than {@code min}
     * @param state current value; changes must happen on the JavaFX Application
     *              Thread, and a {@code null} value makes the subscription throw
     *              {@link NullPointerException}
     * @throws IllegalArgumentException if the range is not finite and ascending
     * @throws NullPointerException     if {@code state} is {@code null} or the
     *                                  {@code slider.css} resource is missing
     */
    public Slider(double min, double max, State<Double> state) {
        super(new javafx.scene.control.Slider(min, max, min));
        Objects.requireNonNull(state, "state");
        if (!Double.isFinite(min) || !Double.isFinite(max) || max <= min) {
            throw new IllegalArgumentException("Slider requires a finite ascending range");
        }
        control = (javafx.scene.control.Slider) node;
        control.getStylesheets().add(Objects.requireNonNull(
                getClass().getResource("/slider.css"), "slider.css").toExternalForm());
        applyTheme(ThemeManager.theme());
        ThemeManager.state().subscribe(this::applyTheme);
        control.valueProperty().addListener((ignored, oldValue, value) -> state.set(value.doubleValue()));
        state.subscribe(value -> {
            double bounded = Math.max(min, Math.min(max, Objects.requireNonNull(value, "value")));
            if (Double.compare(control.getValue(), bounded) != 0) control.setValue(bounded);
        });
    }

    /**
     * Maps the active theme palette onto the custom properties consumed by
     * {@code slider.css}, keeping the track, thumb and focus ring consistent with
     * the rest of the Megalodonte components.
     *
     * @param theme active theme, or {@code null} before one is configured; a later
     *              {@link ThemeManager#setTheme} call re-applies the styling
     */
    private void applyTheme(ThemeInterface theme) {
        if (theme == null) return;
        var colors = theme.colors();
        StyleUtils.applyStyleProperty(control, colors.primary(), "-megalodonte-slider-thumb");
        StyleUtils.applyStyleProperty(control, colors.border(), "-megalodonte-slider-track");
        StyleUtils.applyStyleProperty(control, colors.focusRing(), "-megalodonte-slider-focus");
    }
}
