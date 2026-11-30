package megalodonte.props;

import javafx.scene.Node;
import megalodonte.base.scale.ScaleProvider;
import megalodonte.base.state.ReadableState;
import megalodonte.base.state.State;
import megalodonte.base.theme.Fonts;
import megalodonte.styles.util.StyleUtils;

import static megalodonte.styles.util.StyleUtils.applyStyleProperty;
import static megalodonte.styles.util.StyleUtils.updateFontSize;

public abstract class TextComponentProps<T extends TextComponentProps<T>> extends Props implements megalodonte.contracts.TextPropsContract<T> {
    protected Integer fontSize;
    protected ReadableState<Integer> fontSizeState;
    protected String fontWeight;
    protected ReadableState<String> fontWeightState;
    protected String textColor;
    protected ReadableState<String> textColorState;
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
        bind(node, fontWeightState, value -> applyFontStyling(fontSizeTarget(node)));
        bind(node, textColorState, value -> {
            if (value != null) {
                applyReactiveTextColor(textColorTarget(node), value);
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

    /** Node that receives the reactive text color; text nodes use {@code -fx-fill}. */
    protected Node textColorTarget(Node node) {
        return fontSizeTarget(node);
    }

    /** Applies the reactive text color with the CSS property used by the target node. */
    protected void applyReactiveTextColor(Node node, String color) {
        applyStyleProperty(node, color, StyleUtils.FX_TEXT_FILL);
    }

    /** Reactive text color, or the themed fallback when no value is available. */
    protected String resolveTextColor(String fallback) {
        if (textColorState == null) return fallback;
        String value = textColorState.get();
        return value != null ? value : fallback;
    }

    /** Reactive font weight, or the static fallback when no value is available. */
    protected String resolveFontWeight(String fallback) {
        if (fontWeightState == null) return fallback;
        String value = fontWeightState.get();
        return value != null ? value : fallback;
    }

    public T bold() {
        this.fontWeight = "bold";
        return (T) this;
    }

    public T fontWeight(String weight) {
        this.fontWeight = weight;
        return (T) this;
    }

    public T fontWeight(ReadableState<String> state) {
        this.fontWeightState = state;
        return (T) this;
    }

    /** Convenience overload: {@link State} is a {@link ReadableState}. */
    public T fontWeight(State<String> state) {
        return fontWeight((ReadableState<String>) state);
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

    public ReadableState<String> getFontWeightState() {
        return fontWeightState;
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

    public T textColor(ReadableState<String> state) {
        this.textColorState = state;
        return (T) this;
    }

    /** Convenience overload: {@link State} is a {@link ReadableState}. */
    public T textColor(State<String> state) {
        return textColor((ReadableState<String>) state);
    }

    public String getTextColor() {
        return textColor;
    }

    public ReadableState<String> getTextColorState() {
        return textColorState;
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
        String weight = resolveFontWeight(fontWeight);
        if (fontFamily != null && !fontFamily.isBlank()) {
            String resolvedFamily = Fonts.resolveWeightedFamily(fontFamily, weight);
            applyStyleProperty(node, resolvedFamily, "-fx-font-family");
        }
        if (weight != null && !weight.isBlank()) {
            applyStyleProperty(node, weight, StyleUtils.FX_FONT_WEIGHT); // fallback normal/bold puro
        }
    }
}
