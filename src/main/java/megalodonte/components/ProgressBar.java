package megalodonte.components;

import megalodonte.base.state.State;
import megalodonte.base.components.Component;
import megalodonte.base.theme.ThemeManager;
import megalodonte.styles.util.StyleUtils;

import java.util.Objects;

/**
 * Progress indicator styled from the active Megalodonte theme.
 *
 * <p>Horizontal determinate bar driven by an integer state from 0 to 100
 * (percent); values outside that range are clamped, e.g. 150 shows a full bar.
 * The fill uses {@code theme.colors().primary()} and the track
 * {@code theme.colors().border()}, read once at construction through the custom
 * properties of {@code progress-bar.css}. Unlike the Android counterpart, a
 * {@code null} value is rejected instead of shown as 0.</p>
 */
public class ProgressBar extends Component {

    private final javafx.scene.control.ProgressBar pb;

    /**
     * Creates a bar that stretches horizontally and follows {@code progressState}.
     *
     * <p>The state is observed immediately and on every change; changes must happen
     * on the JavaFX Application Thread. JavaFX expects a fraction, so the percent is
     * divided by 100 (e.g. 40 becomes 0.4).</p>
     *
     * @param progressState progress in percent; a {@code null} value makes the
     *                      subscription throw {@link NullPointerException}
     * @throws NullPointerException if the state is {@code null}, no theme is set or
     *                              the {@code progress-bar.css} resource is missing
     */
    public ProgressBar(State<Integer> progressState) {
        super(new javafx.scene.control.ProgressBar(0));
        Objects.requireNonNull(progressState, "progressState");
        this.pb = (javafx.scene.control.ProgressBar) this.node;
        this.pb.getStylesheets().add(Objects.requireNonNull(
                getClass().getResource("/progress-bar.css"), "progress-bar.css").toExternalForm());
        this.pb.setMaxWidth(Double.MAX_VALUE);

        var theme = Objects.requireNonNull(ThemeManager.theme(), "Megalodonte theme must be set before creating ProgressBar");
        StyleUtils.applyStyleProperty(pb, theme.colors().primary(), "-megalodonte-progress-fill");
        StyleUtils.applyStyleProperty(pb, theme.colors().border(), "-megalodonte-progress-track");

        // State → ProgressBar
        progressState.subscribe(value -> {
            double normalized = Math.max(0, Math.min(100, Objects.requireNonNull(value, "progress"))) / 100.0;
            pb.setProgress(normalized);
        });
    }
}
