package megalodonte.components;

import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.Timeline;
import javafx.scene.AccessibleRole;
import javafx.scene.Cursor;
import javafx.scene.input.KeyCode;
import javafx.scene.input.MouseButton;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.util.Duration;
import megalodonte.base.components.Component;

/**
 * Makes any component clickable, with opacity feedback, keyboard focus and the
 * accessibility role of a button. Same API as the Android Clickable:
 * {@code new Clickable(content).onClick(() -> ...)}.
 * <p>
 * Rendered as a JavaFX {@link StackPane} around the content's node, sized to
 * its preferred size and picked on its whole bounds, so transparent areas of
 * the content are clickable too. Where Android shows a ripple, the desktop
 * fades the opacity (100% normal, 85% hover, 65% pressed). A click fires only
 * for a primary-button press and release that both happen inside the
 * component; Enter or Space fire it while it has focus. The callback runs on
 * the JavaFX Application Thread.
 * </p>
 */
public class Clickable extends Component
        implements megalodonte.contracts.ClickableContract<Component, Clickable> {
    private static final double NORMAL_OPACITY = 1.0;
    private static final double HOVER_OPACITY = 0.85;
    private static final double PRESS_OPACITY = 0.65;

    private final StackPane container;
    private final Component content;
    /** Running opacity transition; stopped before a new one starts. */
    private Timeline opacityAnimation;
    private Runnable onClick;
    /** Whether the current primary press started on this component; a release without it is ignored. */
    private boolean mousePressed;

    /**
     * @deprecated pass {@code onClick} via the fluent {@link #onClick(Runnable)}
     * instead — {@code new Clickable(content).onClick(() -> ...)}. Use
     * {@link #Clickable(Component)} for the constructor.
     * @param content single component that becomes clickable
     * @param onClick click callback; may be {@code null}
     */
    @Deprecated
    public Clickable(Component content, Runnable onClick) {
        this(content);
        this.onClick = onClick;
    }

    /**
     * Wraps {@code content}; without {@link #onClick(Runnable)} clicks show the
     * feedback but do nothing.
     *
     * @param content single component that becomes clickable
     * @throws NullPointerException when {@code content} is {@code null}
     */
    public Clickable(Component content) {
        super(new StackPane(), null);

        this.container = (StackPane) node;
        this.content = java.util.Objects.requireNonNull(content);

        // Configurar comportamento do StackPane
        setupContainerBehavior();

        // Adicionar conteúdo
        this.container.getChildren().add(content.getJavaFxNode());

        // Configurar handlers de mouse
        setupMouseHandlers();
    }

    /**
     * Fluent — chain after the constructor: {@code new Clickable(content).onClick(() -> ...)}.
     *
     * @param onClick click callback, replacing any previous one; {@code null} disables the action
     * @return this component, for chaining
     */
    @Override
    public Clickable onClick(Runnable onClick) {
        this.onClick = onClick;
        return this;
    }

    /**
     * Makes the wrapper behave like a button: it keeps its preferred size
     * instead of stretching to the parent (so the clickable area matches the
     * content), reacts on its whole rectangle, shows a hand cursor, takes part
     * in Tab traversal and is announced as a button by screen readers.
     */
    private void setupContainerBehavior() {
        // Impedir crescimento automático do Region
        container.setMaxSize(Region.USE_PREF_SIZE, Region.USE_PREF_SIZE);

        // Tornar clicável
        container.setPickOnBounds(true);
        container.setCursor(Cursor.HAND);
        container.setFocusTraversable(true);
        container.setAccessibleRole(AccessibleRole.BUTTON);
    }

    /**
     * Installs the opacity feedback and the activation rules.
     * <p>
     * Only the primary button arms a click on press. Enter and Space activate
     * only when the key event targets the wrapper itself, so keys typed into a
     * focused child (for example a text field inside the content) do not click.
     * </p>
     */
    private void setupMouseHandlers() {
        container.setOnMouseEntered(e -> animateOpacityTo(HOVER_OPACITY, Duration.millis(150)));
        container.setOnMouseExited(e -> animateOpacityTo(NORMAL_OPACITY, Duration.millis(150)));
        container.setOnMousePressed(e -> {
            if (e.getButton() == MouseButton.PRIMARY) {
                mousePressed = true;
                animateOpacityTo(PRESS_OPACITY, Duration.millis(100));
            }
        });
        container.setOnMouseReleased(this::handleMouseReleased);
        container.setOnKeyPressed(event -> {
            if (event.getTarget() == container
                    && (event.getCode() == KeyCode.ENTER || event.getCode() == KeyCode.SPACE)) {
                performClick();
                event.consume();
            }
        });
    }

    /**
     * Ends a press: restores the hover or normal opacity and fires the click
     * when the press was armed by the primary button and the pointer is still
     * inside the wrapper (dragging out cancels the click, as in native buttons).
     * The armed flag is reset on every release.
     *
     * @param event release event; its coordinates are local to the wrapper
     */
    private void handleMouseReleased(MouseEvent event) {
        boolean stillInside = container.contains(event.getX(), event.getY());
        animateOpacityTo(stillInside ? HOVER_OPACITY : NORMAL_OPACITY, Duration.millis(150));

        // Disparar onClick apenas se o mouse ainda estiver dentro do componente
        boolean activate = mousePressed && event.getButton() == MouseButton.PRIMARY && stillInside;
        mousePressed = false;
        if (activate) performClick();
    }

    /**
     * Fades the wrapper opacity to {@code target}, stopping any running fade so
     * the new one continues from the current value.
     *
     * @param target   final opacity, from 0 to 1
     * @param duration length of the fade
     */
    private void animateOpacityTo(double target, Duration duration) {
        if (opacityAnimation != null) {
            opacityAnimation.stop();
        }
        opacityAnimation = new Timeline(
                new KeyFrame(duration, new KeyValue(container.opacityProperty(), target))
        );
        opacityAnimation.play();
    }

    /**
     * Configura manualmente o callback de clique.
     * <p>
     * Non-fluent variant of {@link #onClick(Runnable)}. The callback is read on
     * every activation, so it may be replaced at any time.
     * </p>
     *
     * @param onClick click callback; {@code null} disables the action
     */
    @Override
    public void setOnClick(Runnable onClick) {
        this.onClick = onClick;
    }

    /**
     * Configura o comportamento de feedback tátil (vibração) para dispositivos móveis.
     * No desktop, este método não tem efeito.
     */
    public void enableHapticFeedback() {
        // Futura implementação para feedback tátil em dispositivos móveis
        // No desktop, podemos adicionar som ou outro feedback visual
    }

    /**
     * Configura o delay antes de considerar um clique como longo press.
     * Útil para implementar menus de contexto ou outras ações.
     * <p>
     * Not implemented yet: the value is ignored and long presses behave like clicks.
     * </p>
     *
     * @param delay intended press duration before a long press; currently ignored
     */
    public void setLongPressDelay(Duration delay) {
        // Implementação futura para long press
    }

    /**
     * Desativa temporariamente os cliques no componente.
     * <p>
     * A disabled wrapper is JavaFX-disabled (together with its content, and
     * out of focus traversal) and also mouse-transparent, so
     * clicks reach the nodes behind it instead of the content.
     * </p>
     *
     * @param enabled {@code false} to ignore clicks and keys
     */
    @Override
    public void setEnabled(boolean enabled) {
        container.setDisable(!enabled);
        container.setMouseTransparent(!enabled);
    }

    /**
     * Tells whether clicks run the callback.
     *
     * @return {@code true} unless {@link #setEnabled(boolean)} disabled the wrapper
     */
    @Override
    public boolean isEnabled() {
        return !container.isDisable();
    }

    /**
     * Returns the wrapped component.
     *
     * @return the content given to the constructor
     */
    @Override
    public Component content() {
        return content;
    }

    /**
     * Returns the click callback.
     *
     * @return the callback, or {@code null} when none is set
     */
    @Override
    public Runnable getOnClick() {
        return onClick;
    }
}
