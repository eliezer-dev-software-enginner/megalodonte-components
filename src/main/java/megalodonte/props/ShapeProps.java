package megalodonte.props;

import javafx.scene.Node;
import megalodonte.base.scale.ScaleProvider;
import megalodonte.base.theme.ThemeInterface;
import megalodonte.common_platform.LinearGradient;

import java.util.Objects;

import static megalodonte.styles.util.StyleUtils.*;

/**
 * Fill and border of a {@link megalodonte.components.Square} or {@link megalodonte.components.Circle},
 * applied as inline CSS on the shape's {@code Region}.
 * <p>
 * Without a fill the shape uses the theme {@code hover} color. The border is drawn
 * only when a width or a color was given; lengths are in px and scaled with
 * {@link ScaleProvider}. Every setter rejects {@code null} or negative values.
 */
public class ShapeProps extends Props implements megalodonte.contracts.ShapePropsContract<ShapeProps> {
    /** Node property set by Circle so the same props draw an oval. */
    public static final String OVAL = "megalodonte.shape.oval";

    // Optional: null means "theme hover" (fill) or "theme border" (border color).
    private String bgColor;
    private String borderColor;
    // 0 = no explicit width; with a border color set, the theme width (at least 1px) is used.
    private int borderWidth;
    private int borderRadius;
    private LinearGradient bgGradient;

    /**
     * Sets a solid fill color. Ignored while a gradient is set: the gradient wins.
     *
     * @param value any JavaFX CSS color, such as {@code "#EEF2F7"}
     * @return these props, for chaining
     * @throws NullPointerException if {@code value} is null
     */
    @Override public ShapeProps bgColor(String value) { bgColor = Objects.requireNonNull(value); return this; }
    /**
     * Sets the border color and turns the border on; without a width the theme
     * border width is used (at least 1px).
     *
     * @param value any JavaFX CSS color
     * @return these props, for chaining
     * @throws NullPointerException if {@code value} is null
     */
    @Override public ShapeProps borderColor(String value) { borderColor = Objects.requireNonNull(value); return this; }
    /**
     * Sets the border width in px (scaled). A positive width turns the border on,
     * using the theme {@code border} color when no color was set; 0 leaves the
     * border off unless a color is set.
     *
     * @param value width in px; zero or more
     * @return these props, for chaining
     * @throws IllegalArgumentException if {@code value} is negative
     */
    @Override public ShapeProps borderWidth(int value) { borderWidth = nonnegative(value); return this; }
    /**
     * Sets the corner radius in px (scaled), applied to both the background and the
     * border. Only squares use it: a circle always gets a huge radius so it is drawn
     * as an oval. Default 0 (square corners).
     *
     * @param value radius in px; zero or more
     * @return these props, for chaining
     * @throws IllegalArgumentException if {@code value} is negative
     */
    @Override public ShapeProps borderRadius(int value) { borderRadius = nonnegative(value); return this; }
    /**
     * Fills the shape with a linear gradient, converted by {@code StyleUtils.toFxPaint}.
     * Takes precedence over {@link #bgColor(String)}.
     *
     * @param gradient the gradient angle and colors
     * @return these props, for chaining
     * @throws NullPointerException if {@code gradient} is null
     */
    @Override public ShapeProps bgGradient(LinearGradient gradient) { bgGradient = Objects.requireNonNull(gradient); return this; }

    /**
     * Returns the solid fill set with {@link #bgColor(String)}.
     *
     * @return the fill color, or {@code null} when unset (theme {@code hover} is used)
     */
    @Override public String getBgColor() { return bgColor; }
    /**
     * Returns the explicit border color.
     *
     * @return the border color, or {@code null} when unset (theme {@code border} is used if a border is drawn)
     */
    @Override public String getBorderColor() { return borderColor; }
    /**
     * Returns the explicit border width, before scaling.
     *
     * @return the width in px; 0 when unset
     */
    @Override public int getBorderWidth() { return borderWidth; }
    /**
     * Returns the corner radius, before scaling; circles ignore it.
     *
     * @return the radius in px; 0 by default
     */
    @Override public int getBorderRadius() { return borderRadius; }
    /**
     * Returns the gradient fill.
     *
     * @return the gradient, or {@code null} when the shape uses a solid color
     */
    @Override public LinearGradient getBgGradient() { return bgGradient; }

    /**
     * Writes the fill ({@code -fx-background-color}: gradient, else color, else theme
     * {@code hover}), the corner radius and, when requested, the border to the
     * shape's inline style.
     *
     * @param node  the shape region; a node flagged with {@link #OVAL} is drawn as an oval
     * @param props these props
     * @param theme the current theme, source of the fallbacks
     */
    @Override
    protected void applyTheme(Node node, Props props, ThemeInterface theme) {
        String fill = bgGradient != null ? toFxPaint(bgGradient)
                : bgColor != null ? bgColor : theme.colors().hover();
        updateBackgroundColor(node, fill);
        // Um raio maior que metade do lado vira círculo no JavaFX.
        boolean oval = Boolean.TRUE.equals(node.getProperties().get(OVAL));
        // 10_000px is a sentinel "infinite" radius: JavaFX clamps it to half of each side,
        // so a 40x40 region becomes a circle and a 80x40 one a stadium/oval.
        updateBorderRadius(node, oval ? 10_000 : ScaleProvider.scale(borderRadius));
        if (borderWidth > 0 || borderColor != null) {
            updateBorderColor(node, borderColor != null ? borderColor : theme.colors().border());
            updateBorderWidth(node, borderWidth > 0 ? ScaleProvider.scale(borderWidth) : Math.max(1, theme.border().width()));
        }
    }

    /**
     * Validates a length before storing it.
     *
     * @param value requested width or radius in px
     * @return {@code value} unchanged
     * @throws IllegalArgumentException if {@code value} is negative
     */
    private static int nonnegative(int value) {
        if (value < 0) throw new IllegalArgumentException("Negative shape dimension");
        return value;
    }
}
