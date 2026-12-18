package megalodonte.props;

import javafx.scene.Node;
import javafx.scene.effect.DropShadow;
import javafx.scene.layout.Region;
import javafx.scene.paint.Color;
import megalodonte.base.scale.ScaleProvider;
import megalodonte.base.theme.ThemeInterface;

import static megalodonte.styles.util.StyleUtils.*;

/**
 * Appearance and size of a {@link megalodonte.components.Card}: background,
 * optional border, corner radius, padding and a drop shadow that deepens on hover.
 * <p>
 * Lengths are in px before {@link ScaleProvider} scaling. Unset values fall back to
 * the theme: background {@code background}, radius {@code radiusMd}, padding
 * {@code padding().xs()} per side. The size flags ({@code fillWidth},
 * {@code fillHeight}, fixed width/height) are read once by the Card constructor,
 * so they must be set before the props are passed to it.
 */
public class CardProps extends Props implements Paddable<CardProps>, megalodonte.contracts.CardPropsContract<CardProps>,
        megalodonte.contracts.GradientBackgroundContract<CardProps> {

    // Shadows for elevation 4 (blur = elevation * 2 at rest, elevation * 4 on hover);
    // replaced by elevation(int), null when the elevation is 0.
    private DropShadow normal =
            new DropShadow(8, Color.rgb(0, 0, 0, 0.15));

    private DropShadow hover =
            new DropShadow(16, Color.rgb(0, 0, 0, 0.25));

    /** Shadow depth; 4 by default, 0 = flat. */
    protected int elevation = 4;

    /**
     * Shadow depth (default 4); 0 draws a flat card without the hover shadow.
     * The blur radius is {@code elevation * 2} px at rest (15% black) and
     * {@code elevation * 4} px on hover (25% black), not scaled; for example
     * elevation 3 gives 6px and 12px. Takes effect on the next theme application.
     *
     * @param elevation shadow depth; zero or more
     * @return these props, for chaining
     * @throws IllegalArgumentException if {@code elevation} is negative
     */
    @Override
    public CardProps elevation(int elevation) {
        if (elevation < 0) throw new IllegalArgumentException("Negative card elevation");
        this.elevation = elevation;
        normal = elevation == 0 ? null : new DropShadow(elevation * 2, Color.rgb(0, 0, 0, 0.15));
        hover = elevation == 0 ? null : new DropShadow(elevation * 4, Color.rgb(0, 0, 0, 0.25));
        return this;
    }

    /**
     * Returns the shadow depth.
     *
     * @return the elevation; 4 by default
     */
    public int getElevation() {
        return elevation;
    }

    /** Explicit background color, or {@code null} to use the fallback described on the setter. */
    protected String bgColor;
    /** Gradient background, or {@code null}; wins over {@code bgColor}. */
    protected megalodonte.common_platform.LinearGradient bgGradient;

    /**
     * Takes precedence over bgColor.
     *
     * @param gradient the gradient angle and colors
     * @return these props, for chaining
     * @throws NullPointerException if {@code gradient} is null
     */
    @Override
    public CardProps bgGradient(megalodonte.common_platform.LinearGradient gradient) {
        this.bgGradient = java.util.Objects.requireNonNull(gradient);
        return this;
    }

    /**
     * Returns the gradient background.
     *
     * @return the gradient, or {@code null} when not set
     */
    @Override
    public megalodonte.common_platform.LinearGradient getBgGradient() {
        return bgGradient;
    }
    /** Explicit border color, or {@code null} for the theme {@code border} color. */
    protected String borderColor;
    /** Border width in px before scaling; 0 = not set. */
    protected int borderWidth;
    /** Corner radius in px before scaling; 0 = not set (theme fallback). */
    protected int borderRadius;

    /** Top padding in px before scaling, or {@link Paddable#UNSET} for the theme padding. */
    protected int paddingUnitsTop = UNSET;
    /** Right padding in px before scaling, or {@link Paddable#UNSET} for the theme padding. */
    protected int paddingUnitsRight = UNSET;
    /** Bottom padding in px before scaling, or {@link Paddable#UNSET} for the theme padding. */
    protected int paddingUnitsDown = UNSET;
    /** Left padding in px before scaling, or {@link Paddable#UNSET} for the theme padding. */
    protected int paddingUnitsLeft = UNSET;

    /**
     * Sets the same padding on the four sides. Re-declared to resolve the clash between {@link Paddable}'s default
     * method and the abstract method of {@code CardPropsContract}.
     *
     * @param units px before scaling; {@link Paddable#UNSET} restores the theme padding
     * @return these props, for chaining
     */
    @Override public CardProps paddingAll(int units) { return Paddable.super.paddingAll(units); }
    /**
     * Sets the top padding. Re-declared to resolve the clash between {@link Paddable}'s default
     * method and the abstract method of {@code CardPropsContract}.
     *
     * @param units px before scaling; {@link Paddable#UNSET} restores the theme padding
     * @return these props, for chaining
     */
    @Override public CardProps paddingTop(int units) { return Paddable.super.paddingTop(units); }
    /**
     * Sets the right padding. Re-declared to resolve the clash between {@link Paddable}'s default
     * method and the abstract method of {@code CardPropsContract}.
     *
     * @param units px before scaling; {@link Paddable#UNSET} restores the theme padding
     * @return these props, for chaining
     */
    @Override public CardProps paddingRight(int units) { return Paddable.super.paddingRight(units); }
    /**
     * Sets the bottom padding. Re-declared to resolve the clash between {@link Paddable}'s default
     * method and the abstract method of {@code CardPropsContract}.
     *
     * @param units px before scaling; {@link Paddable#UNSET} restores the theme padding
     * @return these props, for chaining
     */
    @Override public CardProps paddingDown(int units) { return Paddable.super.paddingDown(units); }
    /**
     * Sets the left padding. Re-declared to resolve the clash between {@link Paddable}'s default
     * method and the abstract method of {@code CardPropsContract}.
     *
     * @param units px before scaling; {@link Paddable#UNSET} restores the theme padding
     * @return these props, for chaining
     */
    @Override public CardProps paddingLeft(int units) { return Paddable.super.paddingLeft(units); }

    // 0 = not set: the card hugs its content in that direction.
    private int height;
    private int width;
    private boolean fillWidth = false;
    private boolean fillHeight = false;

    /**
     * Lets the card take the vertical space left by its siblings in a VBox and makes
     * its content grow with it. A fixed {@link #height(int)} wins over this flag.
     *
     * @return these props, for chaining
     */
    public CardProps fillHeight() {
        this.fillHeight = true;
        return this;
    }

    /**
     * Reports whether {@link #fillHeight()} was requested; read by the Card constructor.
     *
     * @return {@code true} after {@link #fillHeight()}
     */
    public boolean hasFillHeight() {
        return fillHeight;
    }

    /**
     * Lets the card grow horizontally without limit and asks an HBox parent for the
     * extra space. Disables a fixed {@link #width(int)}.
     *
     * @return these props, for chaining
     */
    public CardProps fillWidth() {
        this.fillWidth = true;
        return this;
    }

    /**
     * Reports whether {@link #fillWidth()} was requested; read by the Card constructor.
     *
     * @return {@code true} after {@link #fillWidth()}
     */
    public boolean hasFillWidth() {
        return fillWidth;
    }

    /**
     * Fixes the card height: preferred, minimum and maximum height all get the scaled value.
     *
     * @param height px before scaling; {@code <= 0} means not fixed
     * @return these props, for chaining
     */
    public CardProps height(int height){
        this.height = height;
        return this;
    }

    /**
     * Fixes the card width (preferred, minimum and maximum), unless
     * {@link #fillWidth()} is set.
     *
     * @param width px before scaling; {@code <= 0} means not fixed
     * @return these props, for chaining
     */
    public CardProps width(int width){
        this.width = width;
        return this;
    }

    /**
     * Same as {@link #width(int)}; the fraction is truncated (120.9 becomes 120).
     *
     * @param width px before scaling; {@code < 1} means not fixed
     * @return these props, for chaining
     */
    public CardProps width(double width){
        this.width = (int) width;
        return this;
    }

    // Fluent API methods
    /**
     * Sets the background color, used when no gradient is set.
     *
     * @param bgColor any JavaFX CSS color; {@code null} or blank uses the theme {@code background}
     * @return these props, for chaining
     */
    public CardProps bgColor(String bgColor) {
        this.bgColor = bgColor;
        return  this;
    }

    /**
     * Sets the border color and turns the border on; without a width the theme
     * border width (at least 1px) is used.
     *
     * @param borderColor any JavaFX CSS color; blank uses the theme {@code border} color
     * @return these props, for chaining
     */
    public CardProps borderColor(String borderColor) {
        this.borderColor = borderColor;
        return this;
    }

    /**
     * Sets the border width. A positive width turns the border on, with the theme
     * {@code border} color when no color is set.
     *
     * @param borderWidth px before scaling; 0 (the default) means no explicit width
     * @return these props, for chaining
     */
    public CardProps borderWidth(int borderWidth) {
        this.borderWidth = borderWidth;
        return this;
    }

    /**
     * Sets the corner radius of background and border.
     *
     * @param borderRadius px before scaling; {@code <= 0} uses the theme {@code radiusMd}
     * @return these props, for chaining
     */
    public CardProps borderRadius(int borderRadius) {
        this.borderRadius = borderRadius;
        return this;
    }

    /**
     * Returns the stored top padding.
     *
     * @return px before scaling, or {@link Paddable#UNSET} (the default)
     */
    @Override
    public int getPaddingUnitsTop() { return paddingUnitsTop; }

    /**
     * Returns the stored right padding.
     *
     * @return px before scaling, or {@link Paddable#UNSET} (the default)
     */
    @Override
    public int getPaddingUnitsRight() { return paddingUnitsRight; }

    /**
     * Returns the stored bottom padding.
     *
     * @return px before scaling, or {@link Paddable#UNSET} (the default)
     */
    @Override
    public int getPaddingUnitsDown() { return paddingUnitsDown; }

    /**
     * Returns the stored left padding.
     *
     * @return px before scaling, or {@link Paddable#UNSET} (the default)
     */
    @Override
    public int getPaddingUnitsLeft() { return paddingUnitsLeft; }

    /**
     * Stores the top padding.
     *
     * @param units px before scaling, or {@link Paddable#UNSET}
     */
    @Override
    public void setPaddingUnitsTop(int units) { this.paddingUnitsTop = units; }

    /**
     * Stores the right padding.
     *
     * @param units px before scaling, or {@link Paddable#UNSET}
     */
    @Override
    public void setPaddingUnitsRight(int units) { this.paddingUnitsRight = units; }

    /**
     * Stores the bottom padding.
     *
     * @param units px before scaling, or {@link Paddable#UNSET}
     */
    @Override
    public void setPaddingUnitsDown(int units) { this.paddingUnitsDown = units; }

    /**
     * Stores the left padding.
     *
     * @param units px before scaling, or {@link Paddable#UNSET}
     */
    @Override
    public void setPaddingUnitsLeft(int units) { this.paddingUnitsLeft = units; }

    /**
     * Applies padding, fixed sizes, background, border, radius and shadow to the card
     * region; ignores non-Region nodes. The inline style is first reset (white
     * background, transparent 0px border) so no JavaFX default border shows, then the
     * resolved background (gradient, color or theme {@code background}) and the
     * optional border are written. With a positive elevation a {@code hoverProperty}
     * listener swaps the rest and hover shadows; a new listener is added on every
     * theme change.
     *
     * @param node  the card region
     * @param props these props
     * @param theme the current theme, source of the fallbacks
     */
    @Override
    protected void applyTheme(Node node, Props props, ThemeInterface theme) {
        if (!(node instanceof Region r)) return;

        r.setPadding(resolvePadding(theme));

        if(height > 0){
            double scaled = ScaleProvider.scale(height);
            r.setPrefHeight(scaled);
            r.setMinHeight(scaled);
            r.setMaxHeight(scaled);
        }
        // width fixo só é aplicado se fillWidth NÃO estiver ativo
        if (width > 0 && !fillWidth) {
            double scaled = ScaleProvider.scale(width);
            r.setPrefWidth(scaled);
            r.setMinWidth(scaled);
            r.setMaxWidth(scaled);
        }

        int finalRadius = borderRadius > 0 ? ScaleProvider.scale(borderRadius) : theme.border().radiusMd();

        // Neutraliza qualquer borda padrão do JavaFX no estilo inline
        updateBackgroundColor(node, "white");
        updateBorderColor(node, "transparent"); // ← isso elimina a borda do hover
        updateBorderWidth(node, 0);
        updateBorderRadius(node, finalRadius);

        applyBackgroundStyling(node, theme, bgGradient != null ? toFxPaint(bgGradient) : bgColor);
        applyBorderStyling(node, theme);

        // Hover via hoverProperty
        node.setOnMouseEntered(null);
        node.setOnMouseExited(null);
        if (elevation > 0) {
            r.hoverProperty().addListener((obs, wasHover, isHover) ->
                    node.setEffect(isHover ? hover : normal)
            );
        }
        node.setEffect(normal);
    }

    /**
     * Applies common border styling.
     * Draws nothing when neither a width nor a color was set; otherwise writes the
     * color (theme {@code border} when unset), the scaled width (theme width, at least
     * 1px, when unset) and the radius (theme {@code radiusMd} when unset).
     *
     * @param node  the card region
     * @param theme the current theme
     */
    protected void applyBorderStyling(Node node, ThemeInterface theme) {
        // borderColor sozinho também liga a borda, com a espessura do tema.
        if (borderWidth == 0 && borderColor == null) {
            return;
        }

        String finalBorderColor = getFinalBorderColor(theme, borderColor);
        updateBorderColor(node, finalBorderColor);

        int finalBorderWidth = borderWidth > 0
                ? ScaleProvider.scale(borderWidth)
                : Math.max(1, theme.border().width());
        updateBorderWidth(node, finalBorderWidth);

        updateBorderRadius(node, borderRadius > 0 ? ScaleProvider.scale(borderRadius) : theme.border().radiusMd());
    }

    /**
     * Reports whether the card has a fixed width: a positive width without
     * {@link #fillWidth()}. Read by the Card constructor.
     *
     * @return {@code true} when the width is pinned
     */
    public boolean hasFixedWidth() { return width > 0 && !fillWidth; }
    /**
     * Reports whether a positive {@link #height(int)} was set. Read by the Card constructor.
     *
     * @return {@code true} when the height is pinned
     */
    public boolean hasFixedHeight() { return height > 0; }
}
