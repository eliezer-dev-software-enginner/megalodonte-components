package megalodonte.components;

import javafx.scene.control.ToggleButton;
import javafx.scene.control.ContentDisplay;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import megalodonte.base.components.Component;
import megalodonte.base.state.State;
import megalodonte.base.theme.ThemeManager;

import java.util.Objects;
import java.util.function.Consumer;

/**
 * A theme-aware on/off control bound bidirectionally to a boolean state.
 *
 * <p>Built on a JavaFX {@link ToggleButton} with a transparent background: the
 * label text is on the left and the graphic on the right is a 44 x 24 px pill
 * (track) holding a 16 px round thumb. On, the track uses the primary color and the
 * thumb the surface color; off, the track uses the border color and the thumb the
 * secondary text color. Theme colors are read on every state change, so a new
 * theme shows up the next time the switch changes.</p>
 */
public final class Switch extends Component {
    private final ToggleButton control;
    private final StackPane track = new StackPane();
    private final Circle thumb = new Circle(8);
    private Consumer<Boolean> onCheckedChange = ignored -> { };
    private boolean applyingState;

    /**
     * Creates the switch and applies the state's current value.
     *
     * <p>A user toggle writes the new value to the state and then calls the
     * {@link #onCheckedChange(Consumer)} handler. A state change selects or
     * deselects the button without calling the handler ({@code applyingState}
     * suppresses the button listener while the state is being applied). The thumb
     * is centered in the track by the {@link StackPane} and shifted 10 px to either
     * side: track center 22 ± 10 puts the 8 px-radius thumb 4 px from each edge.</p>
     *
     * @param accessibleLabel text shown next to the switch and announced by screen readers
     * @param state           checked value; {@code null} shows off (the state keeps
     *                        {@code null} until the user toggles); changes must
     *                        happen on the JavaFX Application Thread
     * @throws NullPointerException     when {@code state} is {@code null} or no theme is set
     * @throws IllegalArgumentException when {@code accessibleLabel} is null or blank
     */
    public Switch(String accessibleLabel, State<Boolean> state) {
        super(new ToggleButton());
        Objects.requireNonNull(state, "state");
        if (accessibleLabel == null || accessibleLabel.isBlank()) {
            throw new IllegalArgumentException("accessibleLabel must not be blank");
        }
        control = (ToggleButton) node;
        control.setAccessibleText(accessibleLabel);
        control.setText(accessibleLabel);
        control.setFocusTraversable(true);
        control.setContentDisplay(ContentDisplay.RIGHT);
        control.setGraphicTextGap(10);
        control.setMinHeight(30);
        track.setMinSize(44, 24);
        track.setPrefSize(44, 24);
        track.setMaxSize(44, 24);
        track.getChildren().add(thumb);
        control.setGraphic(track);
        control.selectedProperty().addListener((ignored, oldValue, value) -> {
            if (applyingState) return;
            state.set(value);
            onCheckedChange.accept(value);
        });
        state.subscribe(value -> {
            boolean selected = Boolean.TRUE.equals(value);
            if (control.isSelected() != selected) {
                applyingState = true;
                try { control.setSelected(selected); }
                finally { applyingState = false; }
            }
            var colors = ThemeManager.theme().colors();
            track.setStyle("-fx-background-color: " + (selected ? colors.primary() : colors.border())
                    + "; -fx-background-radius: 999;");
            thumb.setFill(Color.web(selected ? colors.surface() : colors.textSecondary()));
            thumb.setTranslateX(selected ? 10 : -10);
            control.setStyle("-fx-background-color: transparent; -fx-padding: 2 0; -fx-text-fill: "
                    + colors.textPrimary() + "; -fx-cursor: hand;");
        });
    }

    /**
     * Runs after a user interaction changes the checked state.
     *
     * <p>The handler runs after the state has been updated; programmatic changes
     * through the state do not call it. Replaces the previous handler.</p>
     *
     * @param handler receives the new checked value
     * @return this component, for chaining
     * @throws NullPointerException when {@code handler} is {@code null}
     */
    public Switch onCheckedChange(Consumer<Boolean> handler) {
        onCheckedChange = Objects.requireNonNull(handler, "handler");
        return this;
    }
}
