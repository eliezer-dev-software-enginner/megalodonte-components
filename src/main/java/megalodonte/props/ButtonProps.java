package megalodonte.props;

import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.ContentDisplay;
import megalodonte.base.scale.ScaleProvider;
import megalodonte.base.state.ReadableState;
import megalodonte.base.theme.ThemeInterface;
import megalodonte.common_platform.ButtonSize;
import megalodonte.common_platform.ButtonStyle;
import megalodonte.common_platform.ButtonVariant;

import static megalodonte.common_platform.ButtonVariant.DISABLED;
import static megalodonte.common_platform.ButtonVariant.GHOST;
import static megalodonte.styles.util.StyleUtils.*;

/**
 * Appearance of a {@link megalodonte.components.Button}, rendered as a JavaFX
 * {@link Button}, along three independent axes: {@link ButtonVariant} (semantic
 * accent color), {@link ButtonStyle} (how the accent is applied: filled, outlined,
 * text) and {@link ButtonSize} (default font size and padding).
 * <p>
 * Lengths are in px before {@link ScaleProvider} scaling. Explicit values win over
 * the variant/size defaults: {@code bgColor} replaces the variant color,
 * {@code textColor} the label color, a font size or any padding the size preset.
 * The DISABLED variant only changes the colors; the button still receives clicks.
 */
public class ButtonProps extends TextComponentProps<ButtonProps> implements Paddable<ButtonProps>, megalodonte.contracts.ButtonPropsContract<ButtonProps>,
        megalodonte.contracts.GradientBackgroundContract<ButtonProps> {
    // 0 = not fixed: the height comes from font size + padding.
    private int height;
    private megalodonte.common_platform.LinearGradient bgGradient;

    /**
     * Fills the button with a gradient; only the FILLED style paints it. Takes precedence over bgColor.
     * It also wins over a reactive background color, which is then not bound at all.
     *
     * @param gradient the gradient angle and colors
     * @return these props, for chaining
     * @throws NullPointerException if {@code gradient} is null
     */
    @Override
    public ButtonProps bgGradient(megalodonte.common_platform.LinearGradient gradient) {
        this.bgGradient = java.util.Objects.requireNonNull(gradient);
        return this;
    }

    /**
     * Returns the gradient as configured, regardless of the style.
     *
     * @return the gradient, or {@code null} when not set
     */
    @Override
    public megalodonte.common_platform.LinearGradient getBgGradient() {
        return bgGradient;
    }

    /**
     * The gradient to paint, or null when the button is not FILLED or has none.
     *
     * @return the gradient for a FILLED button, otherwise {@code null}
     */
    public megalodonte.common_platform.LinearGradient resolveBackgroundGradient() {
        return style == ButtonStyle.FILLED ? bgGradient : null;
    }
    private boolean fillWidth;
    /** Explicit background color, or {@code null} to use the fallback described on the setter. */
    protected String bgColor;
    /** Explicit border color, or {@code null} for the theme {@code border} color. */
    protected String borderColor;
    /** Border width in px before scaling; 0 = not set. */
    protected int borderWidth;
    /** Corner radius in px before scaling; 0 = not set (theme fallback). */
    protected int borderRadius;
    /** Whether the icon is placed after the label. */
    protected boolean iconOnRight;

    /** Top padding in px before scaling, or {@link Paddable#UNSET} for the theme padding. */
    protected int paddingUnitsTop = UNSET;
    /** Right padding in px before scaling, or {@link Paddable#UNSET} for the theme padding. */
    protected int paddingUnitsRight = UNSET;
    /** Bottom padding in px before scaling, or {@link Paddable#UNSET} for the theme padding. */
    protected int paddingUnitsDown = UNSET;
    /** Left padding in px before scaling, or {@link Paddable#UNSET} for the theme padding. */
    protected int paddingUnitsLeft = UNSET;

    private ButtonStyle style = ButtonStyle.FILLED;
    private ButtonVariant variant = ButtonVariant.PRIMARY;

    //----------------States
    private ReadableState<String> bgColorState;


    // Fluent API methods — padding inherited from Paddable<ButtonProps>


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
     * Stores the top padding. Setting any side replaces the whole size-preset
     * padding: the sides left unset then use the theme {@code padding().xs()}.
     *
     * @param units px before scaling, or {@link Paddable#UNSET}
     */
    @Override
    public void setPaddingUnitsTop(int units) { this.paddingUnitsTop = units; }

    /**
     * Stores the right padding. Setting any side replaces the whole size-preset
     * padding: the sides left unset then use the theme {@code padding().xs()}.
     *
     * @param units px before scaling, or {@link Paddable#UNSET}
     */
    @Override
    public void setPaddingUnitsRight(int units) { this.paddingUnitsRight = units; }

    /**
     * Stores the bottom padding. Setting any side replaces the whole size-preset
     * padding: the sides left unset then use the theme {@code padding().xs()}.
     *
     * @param units px before scaling, or {@link Paddable#UNSET}
     */
    @Override
    public void setPaddingUnitsDown(int units) { this.paddingUnitsDown = units; }

    /**
     * Stores the left padding. Setting any side replaces the whole size-preset
     * padding: the sides left unset then use the theme {@code padding().xs()}.
     *
     * @param units px before scaling, or {@link Paddable#UNSET}
     */
    @Override
    public void setPaddingUnitsLeft(int units) { this.paddingUnitsLeft = units; }

    /**
     * Replaces the variant color as the accent: background of a FILLED button, border
     * and label color of an OUTLINED one, label color of a TEXT one.
     *
     * @param bgColor any JavaFX CSS color; {@code null} restores the variant color
     * @return these props, for chaining
     */
    public ButtonProps bgColor(String bgColor) {
        this.bgColor = bgColor;
        return this;
    }

    /**
     * Places the icon after the label ({@code ContentDisplay.RIGHT}) instead of before it.
     *
     * @return these props, for chaining
     */
    public ButtonProps iconOnRight() {
        this.iconOnRight = true;
        return this;
    }

    /**
     * Reports whether the icon goes after the label; read by the Button component.
     *
     * @return {@code true} after {@link #iconOnRight()}
     */
    public boolean isIconOnRight() {
        return iconOnRight;
    }

    /**
     * Makes the background follow a state, written to {@code -fx-background-color} on
     * every change. While bound, the static background is no longer applied, for any
     * style; a FILLED button with a gradient ignores the state entirely.
     *
     * @param bgColorState CSS color values
     * @return these props, for chaining
     */
    public ButtonProps bgColor(ReadableState<String> bgColorState) {
        this.bgColorState = bgColorState;

        return this;
    }


    /**
     * Sets the border color; drawn only when a border width is set or the style is OUTLINED.
     *
     * @param borderColor any JavaFX CSS color; blank uses the theme {@code border} color
     * @return these props, for chaining
     */
    public ButtonProps borderColor(String borderColor) {
        this.borderColor = borderColor;
        return this;
    }

    /**
     * Sets the border width. 0 (the default) means no border, except for OUTLINED
     * buttons, which then use the theme border width.
     *
     * @param borderWidth px before scaling
     * @return these props, for chaining
     */
    public ButtonProps borderWidth(int borderWidth) {
        this.borderWidth = borderWidth;
        return this;
    }

    /**
     * Sets the corner radius of background and border.
     *
     * @param borderRadius px before scaling; {@code <= 0} uses the theme {@code radiusMd}
     * @return these props, for chaining
     */
    public ButtonProps borderRadius(int borderRadius) {
        this.borderRadius = borderRadius;
        return this;
    }

    /**
     * Removes the button's max width limit (JavaFX buttons stop at their preferred
     * width), so a VBox parent stretches it; an HBox parent also needs a grow priority.
     *
     * @return these props, for chaining
     */
    public ButtonProps fillWidth() {
        this.fillWidth = true;
        return this;
    }

    /**
     * Fixes the height (preferred, minimum and maximum). Without it the height comes
     * from the font size and the vertical padding.
     *
     * @param height px before scaling; {@code <= 0} keeps the natural height
     * @return these props, for chaining
     */
    public ButtonProps height(int height) {
        this.height = height;
        return this;
    }


    /**
     * Uses the OUTLINED style: transparent background, accent-colored border and label.
     *
     * @return these props, for chaining
     */
    public ButtonProps outlined() {
        this.style = ButtonStyle.OUTLINED;
        return this;
    }

    /**
     * Uses the TEXT style: transparent background, no border, accent-colored label.
     * Not related to the button label, which is set on the component.
     *
     * @return these props, for chaining
     */
    public ButtonProps text() {
        this.style = ButtonStyle.TEXT;
        return this;
    }

    /**
     * Uses the FILLED style (the default): accent background (or gradient) and a white
     * label, or the secondary text color for GHOST/DISABLED.
     *
     * @return these props, for chaining
     */
    public ButtonProps filled() {
        this.style = ButtonStyle.FILLED;
        return this;
    }

    /**
     * Sets how the accent color is applied; see {@link ButtonStyle}.
     *
     * @param style the style; must not be {@code null}
     * @return these props, for chaining
     */
    public ButtonProps style(ButtonStyle style) {
        this.style = style;
        return this;
    }

    /**
     * Returns how the accent color is applied.
     *
     * @return the style; FILLED by default
     */
    public ButtonStyle getStyle() {
        return style;
    }

    /**
     * Sets the semantic accent color; see {@link ButtonVariant}.
     *
     * @param variant the variant; must not be {@code null}
     * @return these props, for chaining
     */
    public ButtonProps variant(ButtonVariant variant) {
        this.variant = variant;
        return this;
    }

    /**
     * Sets the variant by name, case-insensitively ({@code "danger"} becomes DANGER).
     *
     * @param variant name of a {@link ButtonVariant} constant
     * @return these props, for chaining
     * @throws IllegalArgumentException if the name matches no constant
     * @throws NullPointerException if {@code variant} is null
     * @deprecated use {@link #variant(ButtonVariant)}. Mantido para compatibilidade.
     */
    @Deprecated(forRemoval = true)
    public ButtonProps variant(String variant) {
        this.variant = ButtonVariant.valueOf(variant.toUpperCase());
        return this;
    }

    /**
     * Uses the PRIMARY (the default) variant: theme {@code primary}.
     *
     * @return these props, for chaining
     */
    public ButtonProps primary() {
        this.variant = ButtonVariant.PRIMARY;
        return this;
    }

    /**
     * Uses the SECONDARY variant: theme {@code secondary}.
     *
     * @return these props, for chaining
     */
    public ButtonProps secondary() {
        this.variant = ButtonVariant.SECONDARY;
        return this;
    }

    /**
     * Uses the SUCCESS variant: theme {@code success}.
     *
     * @return these props, for chaining
     */
    public ButtonProps success() {
        this.variant = ButtonVariant.SUCCESS;
        return this;
    }

    /**
     * Uses the WARNING variant: theme {@code warning}.
     *
     * @return these props, for chaining
     */
    public ButtonProps warning() {
        this.variant = ButtonVariant.WARNING;
        return this;
    }

    /**
     * Uses the DANGER variant: theme {@code danger}.
     *
     * @return these props, for chaining
     */
    public ButtonProps danger() {
        this.variant = ButtonVariant.DANGER;
        return this;
    }

    /**
     * Uses the GHOST variant: transparent accent; a FILLED ghost button shows its label in the theme {@code textSecondary}, while OUTLINED/TEXT ghost buttons get a transparent label and border.
     *
     * @return these props, for chaining
     */
    public ButtonProps ghost() {
        this.variant = GHOST;
        return this;
    }

    /**
     * Uses the DISABLED variant: theme {@code textSecondary}. Only the colors change; the button is not disabled and still receives clicks.
     *
     * @return these props, for chaining
     */
    public ButtonProps disabled() {
        this.variant = DISABLED;
        return this;
    }

    /**
     * Returns the semantic accent color.
     *
     * @return the variant; PRIMARY by default
     */
    public ButtonVariant getVariant() {
        return variant;
    }

    /**
     * Maps the variant to its theme accent color ({@code "transparent"} for GHOST).
     *
     * @param props the props holding the variant (normally {@code this})
     * @param theme the current theme
     * @return the CSS accent color
     */
    private String getButtonColorFromVariant(ButtonProps props, ThemeInterface theme) {
        return switch (props.getVariant()) {
            case SECONDARY -> theme.colors().secondary();
            case SUCCESS -> theme.colors().success();
            case WARNING -> theme.colors().warning();
            case DANGER -> theme.colors().danger();
            case GHOST -> "transparent";
            case DISABLED -> theme.colors().textSecondary();
            case PRIMARY -> theme.colors().primary();
        };
    }

    /**
     * Label color of a FILLED button: white on colored backgrounds, theme
     * {@code textSecondary} for GHOST and DISABLED, whose background is transparent or muted.
     *
     * @param props the props holding the variant (normally {@code this})
     * @param theme the current theme
     * @return the CSS label color
     */
    private String getButtonTextColor(ButtonProps props, ThemeInterface theme) {
        return switch (props.getVariant()) {
            case GHOST, DISABLED -> theme.colors().textSecondary();
            default -> "white";
        };
    }

    /**
     * Applies common border styling.
     * With a positive width, writes the color (theme {@code border} when unset) and the
     * scaled width; otherwise forces a transparent 0px border so the Modena default
     * border does not show. The radius always falls back to the theme {@code radiusMd}.
     *
     * @param node  the button
     * @param theme the current theme
     */
    protected void applyBorderStyling(Node node, ThemeInterface theme) {
        if (borderWidth > 0) {
            String finalBorderColor = getFinalBorderColor(theme, borderColor);
            updateBorderColor(node, finalBorderColor);
            updateBorderWidth(node, ScaleProvider.scale(borderWidth));
        } else {
            // Sem borda definida, só zera para não herdar do CSS padrão
            updateBorderColor(node, "transparent");
            updateBorderWidth(node, 0);
        }

        int finalRadius = borderRadius > 0 ? ScaleProvider.scale(borderRadius) : theme.border().radiusMd();
        updateBorderRadius(node, finalRadius);
    }

    // Adicione este método dentro de ButtonProps.java
    /**
     * Computes the label color the same way {@link #applyTheme} does, for code that
     * needs it outside the node (for example to tint an icon): explicit
     * {@code textColor}, else white/{@code textSecondary} for FILLED, else the accent
     * color for OUTLINED and TEXT. The reactive text color is not considered.
     *
     * @param theme the theme to resolve against
     * @return the CSS label color
     */
    public String resolveTextColor(ThemeInterface theme) {
        if (this.textColor != null) {
            return this.textColor;
        }
        // Caso use o estilo padrão, aplica a mesma regra do applyTheme
        return switch (this.style) {
            case FILLED -> getButtonTextColor(this, theme);
            case OUTLINED, TEXT -> bgColor != null ? bgColor : getButtonColorFromVariant(this, theme);
        };
    }

    private ButtonSize size = ButtonSize.MEDIUM;

    /**
     * Sets the size preset; see {@link ButtonSize} for the font size and padding of each.
     *
     * @param size the preset; must not be {@code null}
     * @return these props, for chaining
     */
    public ButtonProps size(ButtonSize size) {
        this.size = size;
        return this;
    }

    /**
     * Uses the SMALL preset: font 13px, padding 4px vertical / 10px horizontal (before scaling).
     *
     * @return these props, for chaining
     */
    public ButtonProps small() {
        this.size = ButtonSize.SMALL;
        return this;
    }

    /**
     * Uses the MEDIUM preset (the default): font 14px, padding 8px / 16px (before scaling).
     *
     * @return these props, for chaining
     */
    public ButtonProps medium() {
        this.size = ButtonSize.MEDIUM;
        return this;
    }

    /**
     * Uses the LARGE preset: font 16px, padding 11px / 22px (before scaling).
     *
     * @return these props, for chaining
     */
    public ButtonProps large() {
        this.size = ButtonSize.LARGE;
        return this;
    }

    /**
     * Returns the size preset.
     *
     * @return the size; MEDIUM by default
     */
    public ButtonSize getSize() {
        return size;
    }

    /**
     * Default font size and padding of a {@link ButtonSize}, in px before scaling.
     *
     * @param fontSize label font size
     * @param paddingH left and right padding
     * @param paddingV top and bottom padding
     */
    private record SizePreset(int fontSize, int paddingH, int paddingV) {}

    /**
     * Returns the defaults of the current size; values match {@link ButtonSize}.
     *
     * @return the preset of {@link #getSize()}
     */
    private SizePreset resolveSizePreset() {
        return switch (size) {
            case SMALL -> new SizePreset(13, 10, 4);
            case MEDIUM -> new SizePreset(14, 16, 8);
            case LARGE -> new SizePreset(16, 22, 11);
        };
    }

    /**
     * Styles the {@link Button}; ignores other node types. In order: fill-width, fixed
     * height, font size (explicit or preset, scaled; a reactive size wins), font
     * family/weight, background (unless a reactive background owns it), label color
     * (unless a reactive color owns it), icon position, border and padding (the preset
     * padding unless any side was set explicitly).
     * <p>
     * Side effects worth knowing: the label color written here is stored back in
     * {@code textColor} (see {@code applyColor}), and an OUTLINED button without a
     * border width stores the theme width and the accent color in {@code borderWidth}
     * and {@code borderColor}. Later theme changes therefore reuse the values resolved
     * by the first application instead of the new theme's.
     *
     * @param node  the button
     * @param props these props, cast to {@link ButtonProps}
     * @param theme the current theme, source of every fallback
     */
    @Override
    protected void applyTheme(Node node, Props props, ThemeInterface theme) {
        if (!(node instanceof Button button)) return;

        if (fillWidth) {
            button.setMaxWidth(Double.MAX_VALUE);
        }

        var preset = resolveSizePreset();

        if (height > 0) {
            double scaled = ScaleProvider.scale(height);
            button.setPrefHeight(scaled);
            button.setMinHeight(scaled);
            button.setMaxHeight(scaled);
        }

        // sem height(int) explícito: altura nasce naturalmente do padding (abaixo) + fonte,
// não é mais fixada por ButtonSize — evita texto cortado/sobrando quando a fonte
// não bate exatamente com uma altura fixa por tamanho.

        int fallbackFontSize = getFontSize() != null ? getFontSize() : preset.fontSize();
        updateFontSize(button, resolveFontSize(ScaleProvider.scale(fallbackFontSize)));

        applyFontStyling(button);

        // Cor semântica resolvida uma vez, reaproveitada nos 3 estilos abaixo.
        String accentColor = bgColor != null ? bgColor : getButtonColorFromVariant((ButtonProps) props, theme);

        // bgColor/textColor explícitos continuam tendo prioridade total — só entram
        // aqui quando NÃO há state reativo controlando (mesmo guard de antes).
        if (bgColorState == null || resolveBackgroundGradient() != null) {
            String finalBg = switch (style) {
                case FILLED -> bgGradient != null ? toFxPaint(bgGradient) : accentColor;
                case OUTLINED, TEXT -> "transparent";
            };
            applyColor(node, finalBg, FX_BG_COLOR);
        }

        // textColor só aplica estaticamente se não há state reativo controlando
        if (textColorState == null) {
            String finalTextColor = textColor != null ? textColor : switch (style) {
                case FILLED -> getButtonTextColor((ButtonProps) props, theme);
                case OUTLINED, TEXT -> accentColor;
            };
            applyColor(node, finalTextColor, FX_TEXT_FILL);
        }

        if(iconOnRight){
            button.setContentDisplay(ContentDisplay.RIGHT);
        }
        // Borda: OUTLINED usa a cor semântica como borda por padrão, a menos que
        // borderColor/borderWidth tenham sido setados manualmente (prioridade
        // já tratada dentro de applyBorderStyling via borderWidth>0).
        // theme.border().width() is already scaled; applyBorderStyling scales borderWidth
        // again, so at scale 1.5 a 1px theme border becomes round(1.5) = 2px, then 3px.
        if (style == ButtonStyle.OUTLINED && borderWidth == 0) {
            borderWidth = theme.border().width();
            if (borderColor == null) borderColor = accentColor;
        }

        applyBorderStyling(button, theme);

        //button.setPadding(resolvePadding(theme));

        boolean anyPaddingSet = getPaddingUnitsTop() != UNSET || getPaddingUnitsRight() != UNSET
                || getPaddingUnitsDown() != UNSET || getPaddingUnitsLeft() != UNSET;

        if (anyPaddingSet) {
            button.setPadding(resolvePadding(theme));
        } else {
            button.setPadding(new Insets(
                    ScaleProvider.scale(preset.paddingV()),
                    ScaleProvider.scale(preset.paddingH()),
                    ScaleProvider.scale(preset.paddingV()),
                    ScaleProvider.scale(preset.paddingH())
            ));
        }
    }

    /**
     * Adds the reactive background binding to the inherited font/color bindings,
     * except for a FILLED button with a gradient, which keeps the gradient.
     *
     * @param node the button
     */
    @Override
    protected void bindStates(Node node) {
        super.bindStates(node);
        if (resolveBackgroundGradient() == null)
            bind(node, bgColorState, color -> applyColor(node, color, FX_BG_COLOR));
    }
}
