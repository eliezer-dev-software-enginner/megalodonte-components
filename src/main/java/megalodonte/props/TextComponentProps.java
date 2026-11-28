package megalodonte.props;

import javafx.scene.Node;
import megalodonte.base.scale.ScaleProvider;
import megalodonte.base.state.ReadableState;
import megalodonte.base.state.State;
import megalodonte.base.theme.Fonts;
import megalodonte.styles.util.StyleUtils;

import static megalodonte.styles.util.StyleUtils.applyStyleProperty;
import static megalodonte.styles.util.StyleUtils.updateFontSize;

public abstract class TextComponentProps<T extends TextComponentProps<T>> extends Props {
    protected Integer fontSize;
    protected ReadableState<Integer> fontSizeState;
    protected String fontWeight;
    protected String textColor;
    protected String fontFamily;

    public T fontSize(int fontSize) {
        this.fontSize = fontSize;
        return (T) this;
    }

    public T fontSize(ReadableState<Integer> state) {
        this.fontSizeState = state;
        return (T) this;
    }

    /** Convenience overload: {@link State} is a {@link ReadableState}. */
    public T fontSize(State<Integer> state) {
        return fontSize((ReadableState<Integer>) state);
    }

    @Override
    protected void bindStates(Node node) {
        super.bindStates(node);
        bind(node, fontSizeState, value -> {
            if (value != null) {
                updateFontSize(fontSizeTarget(node), ScaleProvider.scale(value));
            }
        });
    }

    /** Node that receives {@code -fx-font-size}; inputs target their inner text control. */
    protected Node fontSizeTarget(Node node) {
        return node;
    }

    /** Scaled reactive font size, or the already scaled fallback when no value is available. */
    protected int resolveFontSize(int scaledFallback) {
        if (fontSizeState == null) return scaledFallback;
        Integer value = fontSizeState.get();
        return value != null ? ScaleProvider.scale(value) : scaledFallback;
    }

    public T bold() {
        this.fontWeight = "bold";
        return (T) this;
    }

    public T fontWeight(String weight) {
        this.fontWeight = weight;
        return (T) this;
    }

    public Integer getFontSize() {
        return fontSize;
    }

    public ReadableState<Integer> getFontSizeState() {
        return fontSizeState;
    }

    public String getFontWeight() {
        return fontWeight;
    }

    /** Ex.: {@code "'Courier New', monospace"} — qualquer valor CSS válido de font-family. */
    public T fontFamily(String fontFamily) {
        this.fontFamily = fontFamily;
        return (T) this;
    }

    public String getFontFamily() {
        return fontFamily;
    }

    protected void applyFontFamily(Node node) {
        if (fontFamily != null && !fontFamily.isBlank()) {
            applyStyleProperty(node, fontFamily, "-fx-font-family");
        }
    }

    public T textColor(String color) {
        this.textColor = color;
        return (T) this;
    }

    public String getTextColor() {
        return textColor;
    }

    protected void applyColor(Node node, String color, String fxField) {
        applyStyleProperty(node, color, fxField);
        // Só grava em textColor quando a propriedade aplicada é de fato o texto —
        // chamadas pra outras propriedades (ex.: FX_BG_COLOR) não podem sobrescrever
        // esse campo, senão getTextColor()/resolveTextColor() passam a refletir a
        // última cor aplicada a QUALQUER propriedade, não a cor real do texto.
        if (StyleUtils.FX_TEXT_FILL.equals(fxField)) {
            this.textColor = color;
        }
    }

    protected void applyFontStyling(Node node) {
        if (fontFamily != null && !fontFamily.isBlank()) {
            String resolvedFamily = Fonts.resolveWeightedFamily(fontFamily, fontWeight);
            applyStyleProperty(node, resolvedFamily, "-fx-font-family");
        }
        if (fontWeight != null && !fontWeight.isBlank()) {
            applyStyleProperty(node, fontWeight, StyleUtils.FX_FONT_WEIGHT); // fallback normal/bold puro
        }
    }
}
