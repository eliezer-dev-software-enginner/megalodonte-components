package megalodonte.components;

import megalodonte.base.components.Component;
import megalodonte.base.state.State;
import megalodonte.base.theme.ThemeInterface;
import megalodonte.base.theme.ThemeManager;
import megalodonte.styles.util.StyleUtils;

import java.util.Objects;

/** Numeric range control bound bidirectionally to a double state. */
public final class Slider extends Component {
    private final javafx.scene.control.Slider control;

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
