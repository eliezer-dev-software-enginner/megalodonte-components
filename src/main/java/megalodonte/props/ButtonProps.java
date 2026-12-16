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

public class ButtonProps extends TextComponentProps<ButtonProps> implements Paddable<ButtonProps>, megalodonte.contracts.ButtonPropsContract<ButtonProps>,
        megalodonte.contracts.GradientBackgroundContract<ButtonProps> {
    private int height;
    private megalodonte.common_platform.LinearGradient bgGradient;

    /** Fills the button with a gradient; only the FILLED style paints it. Takes precedence over bgColor. */
    @Override
    public ButtonProps bgGradient(megalodonte.common_platform.LinearGradient gradient) {
        this.bgGradient = java.util.Objects.requireNonNull(gradient);
        return this;
    }

    @Override
    public megalodonte.common_platform.LinearGradient getBgGradient() {
        return bgGradient;
    }

    /** The gradient to paint, or null when the button is not FILLED or has none. */
    public megalodonte.common_platform.LinearGradient resolveBackgroundGradient() {
        return style == ButtonStyle.FILLED ? bgGradient : null;
    }
    private boolean fillWidth;
    protected String bgColor;
    protected String borderColor;
    protected int borderWidth;
    protected int borderRadius;
    protected boolean iconOnRight;

    protected int paddingUnitsTop = UNSET;
    protected int paddingUnitsRight = UNSET;
    protected int paddingUnitsDown = UNSET;
    protected int paddingUnitsLeft = UNSET;

    private ButtonStyle style = ButtonStyle.FILLED;
    private ButtonVariant variant = ButtonVariant.PRIMARY;

    //----------------States
    private ReadableState<String> bgColorState;


    // Fluent API methods — padding inherited from Paddable<ButtonProps>


    @Override
    public int getPaddingUnitsTop() { return paddingUnitsTop; }

    @Override
    public int getPaddingUnitsRight() { return paddingUnitsRight; }

    @Override
    public int getPaddingUnitsDown() { return paddingUnitsDown; }

    @Override
    public int getPaddingUnitsLeft() { return paddingUnitsLeft; }

    @Override
    public void setPaddingUnitsTop(int units) { this.paddingUnitsTop = units; }

    @Override
    public void setPaddingUnitsRight(int units) { this.paddingUnitsRight = units; }

    @Override
    public void setPaddingUnitsDown(int units) { this.paddingUnitsDown = units; }

    @Override
    public void setPaddingUnitsLeft(int units) { this.paddingUnitsLeft = units; }

    public ButtonProps bgColor(String bgColor) {
        this.bgColor = bgColor;
        return this;
    }

    public ButtonProps iconOnRight() {
        this.iconOnRight = true;
        return this;
    }

    public boolean isIconOnRight() {
        return iconOnRight;
    }

    public ButtonProps bgColor(ReadableState<String> bgColorState) {
        this.bgColorState = bgColorState;

        return this;
    }


    public ButtonProps borderColor(String borderColor) {
        this.borderColor = borderColor;
        return this;
    }

    public ButtonProps borderWidth(int borderWidth) {
        this.borderWidth = borderWidth;
        return this;
    }

    public ButtonProps borderRadius(int borderRadius) {
        this.borderRadius = borderRadius;
        return this;
    }

    public ButtonProps fillWidth() {
        this.fillWidth = true;
        return this;
    }

    public ButtonProps height(int height) {
        this.height = height;
        return this;
    }


    public ButtonProps outlined() {
        this.style = ButtonStyle.OUTLINED;
        return this;
    }

    public ButtonProps text() {
        this.style = ButtonStyle.TEXT;
        return this;
    }

    public ButtonProps filled() {
        this.style = ButtonStyle.FILLED;
        return this;
    }

    public ButtonProps style(ButtonStyle style) {
        this.style = style;
        return this;
    }

    public ButtonStyle getStyle() {
        return style;
    }

    public ButtonProps variant(ButtonVariant variant) {
        this.variant = variant;
        return this;
    }

    /** @deprecated use {@link #variant(ButtonVariant)}. Mantido para compatibilidade. */
    @Deprecated(forRemoval = true)
    public ButtonProps variant(String variant) {
        this.variant = ButtonVariant.valueOf(variant.toUpperCase());
        return this;
    }

    public ButtonProps primary() {
        this.variant = ButtonVariant.PRIMARY;
        return this;
    }

    public ButtonProps secondary() {
        this.variant = ButtonVariant.SECONDARY;
        return this;
    }

    public ButtonProps success() {
        this.variant = ButtonVariant.SUCCESS;
        return this;
    }

    public ButtonProps warning() {
        this.variant = ButtonVariant.WARNING;
        return this;
    }

    public ButtonProps danger() {
        this.variant = ButtonVariant.DANGER;
        return this;
    }

    public ButtonProps ghost() {
        this.variant = GHOST;
        return this;
    }

    public ButtonProps disabled() {
        this.variant = DISABLED;
        return this;
    }

    public ButtonVariant getVariant() {
        return variant;
    }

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

    private String getButtonTextColor(ButtonProps props, ThemeInterface theme) {
        return switch (props.getVariant()) {
            case GHOST, DISABLED -> theme.colors().textSecondary();
            default -> "white";
        };
    }

    /**
     * Applies common border styling.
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

    public ButtonProps size(ButtonSize size) {
        this.size = size;
        return this;
    }

    public ButtonProps small() {
        this.size = ButtonSize.SMALL;
        return this;
    }

    public ButtonProps medium() {
        this.size = ButtonSize.MEDIUM;
        return this;
    }

    public ButtonProps large() {
        this.size = ButtonSize.LARGE;
        return this;
    }

    public ButtonSize getSize() {
        return size;
    }

    private record SizePreset(int fontSize, int paddingH, int paddingV) {}

    private SizePreset resolveSizePreset() {
        return switch (size) {
            case SMALL -> new SizePreset(13, 10, 4);
            case MEDIUM -> new SizePreset(14, 16, 8);
            case LARGE -> new SizePreset(16, 22, 11);
        };
    }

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

    @Override
    protected void bindStates(Node node) {
        super.bindStates(node);
        if (resolveBackgroundGradient() == null)
            bind(node, bgColorState, color -> applyColor(node, color, FX_BG_COLOR));
    }
}
