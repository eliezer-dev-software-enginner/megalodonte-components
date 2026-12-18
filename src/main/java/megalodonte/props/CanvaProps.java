package megalodonte.props;

import javafx.scene.Node;
import javafx.scene.layout.Pane;
import megalodonte.base.theme.ThemeInterface;

import static megalodonte.styles.util.StyleUtils.applyBackgroundStyling;
import static megalodonte.styles.util.StyleUtils.applyBorderStyling;

/**
 * Props for {@link megalodonte.components.layout_components.Canva}. Shares the
 * common layout knobs (width/height, padding, onClick) with every other
 * {@link LayoutProps} subclass, plus background/border color. {@code spacingOf(...)},
 * while inherited, has no effect here — a {@link Pane} positions children
 * absolutely (via {@code layoutX}/{@code layoutY}), it doesn't arrange them in a
 * line the way {@code VBox}/{@code HBox} do, so there's no "gap between items"
 * to apply.
 * <p>
 * Colors and border are applied only when set. Unlike the shape props, the
 * border width and radius are written as raw px without {@link megalodonte.base.scale.ScaleProvider}
 * scaling, and a radius of 0 falls back to the theme {@code radiusMd} once a
 * border is drawn.
 */
public class CanvaProps extends LayoutProps<CanvaProps> implements megalodonte.contracts.CanvaPropsContract<CanvaProps> {
    /** Explicit background color, or {@code null} to use the fallback described on the setter. */
    protected String bgColor;
    /** Explicit border color, or {@code null} for the theme {@code border} color. */
    protected String borderColor;
    /** Border width in px, not scaled; 0 = not set. */
    protected int borderWidth;
    /** Corner radius in px, not scaled; 0 = not set (theme fallback). */
    protected int borderRadius;

    /**
     * Sets the background color ({@code -fx-background-color}). When unset the
     * canvas keeps no background of its own (transparent).
     *
     * @param bgColor any JavaFX CSS color; {@code null} or blank means unset
     * @return these props, for chaining
     */
    public CanvaProps bgColor(String bgColor) {
        this.bgColor = bgColor;
        return this;
    }

    /**
     * Sets the border color and turns the border on (width and radius then fall
     * back to the theme when not set).
     *
     * @param borderColor any JavaFX CSS color; blank uses the theme {@code border} color
     * @return these props, for chaining
     */
    public CanvaProps borderColor(String borderColor) {
        this.borderColor = borderColor;
        return this;
    }

    /**
     * Sets the border width in px, not scaled. A positive value turns the border on;
     * 0 (the default) means "theme {@code border().width()}" when a border color is set.
     *
     * @param borderWidth width in px; not validated
     * @return these props, for chaining
     */
    public CanvaProps borderWidth(int borderWidth) {
        this.borderWidth = borderWidth;
        return this;
    }

    /**
     * Sets the corner radius in px, not scaled, applied to border and background.
     * Only used when a border is drawn; 0 (the default) falls back to the theme
     * {@code radiusMd}, so a bordered canvas cannot have square corners.
     *
     * @param borderRadius radius in px; not validated
     * @return these props, for chaining
     */
    public CanvaProps borderRadius(int borderRadius) {
        this.borderRadius = borderRadius;
        return this;
    }

    /**
     * Applies the shared layout options (size, padding, click) and then the
     * optional background and border. Does nothing unless the node is a {@link Pane}.
     *
     * @param node  the canvas pane
     * @param props these props
     * @param theme the current theme, source of the border fallbacks
     */
    @Override
    protected void applyTheme(Node node, Props props, ThemeInterface theme) {
        if (!(node instanceof Pane)) return;

        applyBaseLayout(node, theme);

        if (bgColor != null) {
            applyBackgroundStyling(node, theme, bgColor);
        }

        if (borderColor != null || borderWidth > 0) {
            applyBorderStyling(node, theme, borderColor, borderWidth, borderRadius);
        }
    }
}
