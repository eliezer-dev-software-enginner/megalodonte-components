package megalodonte.components;

import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.PauseTransition;
import javafx.animation.Timeline;
import javafx.geometry.Bounds;
import javafx.scene.control.ContentDisplay;
import javafx.scene.control.Tooltip;
import javafx.util.Duration;
import megalodonte.application.ErrorReporter;
import megalodonte.base.async.RunnableThrowing;
import megalodonte.base.components.IconInterface;
import megalodonte.base.state.ReadableState;
import megalodonte.props.ButtonProps;
import megalodonte.base.components.Component;

import java.util.Objects;
//javafx
/**
 * Native push button with a text label and an optional icon.
 * <p>
 * Rendered as a JavaFX {@link javafx.scene.control.Button} with a hand cursor.
 * Instead of relying on CSS pseudo-classes, hover and press feedback is an
 * opacity animation (100% normal, 85% hover, 65% pressed), so it works with
 * any background set by the props. Clicks run the {@link #onClick(RunnableThrowing)}
 * handler on the JavaFX Application Thread; exceptions go to {@link ErrorReporter}.
 * The Android counterpart has the same API shape but uses native ripple feedback.
 * </p>
 */
public class Button extends Component  {
    private static final double NORMAL_OPACITY = 1.0;
    private static final double HOVER_OPACITY = 0.85;
    private static final double PRESS_OPACITY = 0.65;

    private final javafx.scene.control.Button btn;
    /** Running opacity transition; stopped before a new one starts so they never fight. */
    private Timeline opacityAnimation;
    private Tooltip tooltip;
    /** Hover delay before the tooltip appears; {@code null} when no tooltip is set. */
    private PauseTransition tooltipDelay;

    /**
     * Creates a button with a fixed label and default props.
     *
     * @param textContent visible text
     */
    public Button(String textContent){
        this(textContent, new ButtonProps());
    }

    /**
     * Creates a button with a fixed label and custom styling.
     *
     * @param textContent visible text
     * @param props       appearance, size and icon placement; applied to the
     *                    JavaFX node by the {@link Component} constructor
     */
    public Button(String textContent, ButtonProps props) {
        super(new javafx.scene.control.Button(textContent), props);
        this.btn = (javafx.scene.control.Button) this.node;
        setupButtonBehavior();
    }

    /**
     * Creates a button whose label follows a state, with default props.
     *
     * @param state label text; read now and on every change
     */
    public Button(ReadableState<String> state) {
       this(state, new ButtonProps());
    }

    /**
     * Creates a button whose label follows a state, with custom styling.
     * <p>
     * The state is subscribed immediately, so the current value becomes the
     * initial label. Publish changes on the JavaFX Application Thread, since the
     * label is updated synchronously.
     * </p>
     *
     * @param state label text; must not be {@code null}
     * @param props appearance, size and icon placement
     */
    public Button(ReadableState<String> state, ButtonProps props) {
        super(new javafx.scene.control.Button(), props);
        this.btn = (javafx.scene.control.Button) this.node;

        state.subscribe(btn::setText);
        setupButtonBehavior();
    }

    /**
     * Applies the behavior shared by all constructors: the hand cursor (set
     * through the Java API so inline CSS from the props cannot override it)
     * and the mouse feedback handlers.
     */
    private void setupButtonBehavior() {
        btn.setCursor(javafx.scene.Cursor.HAND); // ← API Java, não CSS inline

        setupMouseHandlers();

    }

    /**
     * Installs the hover/press opacity feedback and the tooltip timing.
     * <p>
     * Entering starts the tooltip delay; leaving or pressing hides the tooltip
     * so it never covers the button while the user clicks. On release the
     * opacity returns to the hover level only if the pointer is still over the
     * button (local coordinates of the event), otherwise to normal. These
     * replace any {@code onMouseEntered/Exited/Pressed/Released} handler set
     * on the node before.
     * </p>
     */
    private void setupMouseHandlers() {
        btn.setOnMouseEntered(e -> {
            animateOpacityTo(HOVER_OPACITY, Duration.millis(150));
            if (tooltipDelay != null) tooltipDelay.playFromStart();
        });
        btn.setOnMouseExited(e -> {
            animateOpacityTo(NORMAL_OPACITY, Duration.millis(150));
            hideTooltip();
        });
        btn.setOnMousePressed(e -> {
            animateOpacityTo(PRESS_OPACITY, Duration.millis(100));
            hideTooltip();
        });
        btn.setOnMouseReleased(e -> {
            boolean stillHovering = btn.contains(e.getX(), e.getY());
            animateOpacityTo(stillHovering ? HOVER_OPACITY : NORMAL_OPACITY, Duration.millis(150));
        });
    }

    /**
     * Animates the button opacity from its current value to {@code target}.
     * Any running animation is stopped first, so a quick hover-press-release
     * sequence continues from wherever the previous fade stopped instead of jumping.
     *
     * @param target   final opacity, from 0 to 1
     * @param duration length of the fade
     */
    private void animateOpacityTo(double target, Duration duration) {
        if (opacityAnimation != null) {
            opacityAnimation.stop();
        }
        opacityAnimation = new Timeline(
                new KeyFrame(duration, new KeyValue(btn.opacityProperty(), target))
        );
        opacityAnimation.play();
    }

    /**
     * Sets the action run when the button fires (mouse click, or Space
     * while focused), replacing the previous one.
     * <p>
     * Runs on the JavaFX Application Thread. A checked or unchecked exception
     * thrown by the handler is caught and passed to
     * {@link ErrorReporter#handle(Throwable)} instead of reaching the JavaFX
     * event dispatcher. A {@code null} handler is ignored and keeps the current action.
     * </p>
     *
     * @param handler action to run, or {@code null} to keep the current one
     * @return this component, for chaining
     */
    public Button onClick(RunnableThrowing handler) {
        if (handler != null) {
            btn.setOnAction(e -> {
                try {
                    handler.run();
                } catch (Exception ex) {
                    ErrorReporter.handle(ex);
                }
            });
        }
        return this;
    }

    /**
     * Sets a description shown 500 ms after the pointer rests on the button.
     * <p>
     * The tooltip is shown manually (not through {@code Tooltip.install}) so the
     * delay and position are predictable: it opens 8 px below the button's
     * bottom-left corner in screen coordinates, wraps text at 360 px, and is
     * hidden when the pointer leaves or presses the button. When the delay ends
     * the button must still be hovered and attached to a window, otherwise
     * nothing is shown.
     * </p>
     *
     * @param description tooltip text; {@code null} or blank removes the tooltip
     * @return this component, for chaining
     */
    public Button tooltip(String description) {
        hideTooltip();
        tooltip = description == null || description.isBlank() ? null : new Tooltip(description);
        if (tooltip != null) {
            tooltip.setWrapText(true);
            tooltip.setMaxWidth(360);
            tooltipDelay = new PauseTransition(Duration.millis(500));
            tooltipDelay.setOnFinished(event -> {
                if (!btn.isHover() || btn.getScene() == null || btn.getScene().getWindow() == null) return;
                Bounds bounds = btn.localToScreen(btn.getBoundsInLocal());
                if (bounds != null) tooltip.show(btn, bounds.getMinX(), bounds.getMaxY() + 8);
            });
        } else {
            tooltipDelay = null;
        }
        return this;
    }

    /** Cancels a pending tooltip delay and hides the tooltip if it is showing. */
    private void hideTooltip() {
        if (tooltipDelay != null) tooltipDelay.stop();
        if (tooltip != null) tooltip.hide();
    }

    /**
     * Shows an icon next to the label, 6 px from the text.
     * <p>
     * The icon goes on the left unless the props were built with the icon on
     * the right. The icon's JavaFX node becomes the button graphic, so one icon
     * instance cannot be shown by two buttons at the same time.
     * </p>
     *
     * @param icon icon to show; must not be {@code null}
     * @return this component, for chaining
     * @throws NullPointerException when {@code icon} is {@code null}
     */
    public Button icon(IconInterface icon) {
        Objects.requireNonNull(icon);
        btn.setGraphic(icon.getJavaFxNode());
        btn.setContentDisplay(javafx.scene.control.ContentDisplay.LEFT); // default

        ButtonProps btnProps = (ButtonProps) this.props;
        if(btnProps!=null && btnProps.isIconOnRight()){
            btn.setContentDisplay(ContentDisplay.RIGHT);
        }

        btn.setGraphicTextGap(6);
        return this;
    }

    /**
     * Shows an icon that follows a state.
     * <p>
     * The current value sets placement and gap through {@link #icon(IconInterface)};
     * later values only swap the graphic, and a {@code null} icon (or one without
     * a node) removes it. Publish changes on the JavaFX Application Thread.
     * </p>
     *
     * @param iconState icon to show; its current value must not be {@code null}
     * @return this component, for chaining
     * @throws NullPointerException when the current icon is {@code null}
     */
    public Button icon(ReadableState<IconInterface> iconState) {
        this.icon(iconState.get());

        iconState.subscribe(icon -> {
            if (icon != null && icon.getJavaFxNode()!=null) {
               btn.setGraphic(icon.getJavaFxNode());
            } else {
                btn.setGraphic(null);
            }
        });
        return this;
    }

}
