package megalodonte.props;

import javafx.scene.Node;
import megalodonte.base.scale.ScaleProvider;
import megalodonte.base.state.ReadableState;
import megalodonte.base.state.State;
import megalodonte.base.theme.Fonts;
import megalodonte.styles.util.StyleUtils;

import static megalodonte.styles.util.StyleUtils.applyStyleProperty;
import static megalodonte.styles.util.StyleUtils.updateFontSize;

/**
 * Font and text color options shared by the text-bearing props ({@link TextProps},
 * {@link ButtonProps}, {@link InputProps}, {@link CheckboxProps}, ...).
 * <p>
 * Each option has a static form and a reactive form ({@link ReadableState}). When
 * both are set, a non-null value of the state wins; a {@code null} state value
 * falls back to the static value and then to the theme default chosen by the
 * subclass. Sizes are in px before {@link ScaleProvider} scaling. The reactive
 * forms are subscribed once in {@link #bindStates(Node)} and update the node
 * directly on every change, without waiting for a theme change.
 *
 * @param <T> the concrete props type returned by the fluent setters
 */
public abstract class TextComponentProps<T extends TextComponentProps<T>> extends Props implements megalodonte.contracts.TextPropsContract<T> {
    /** Static font size in px before scaling, or {@code null} for the subclass default. */
    protected Integer fontSize;
    /** Reactive font size, or {@code null} when not bound. */
    protected ReadableState<Integer> fontSizeState;
    /** Static CSS font weight, or {@code null} when not set. */
    protected String fontWeight;
    /** Reactive font weight, or {@code null} when not bound. */
    protected ReadableState<String> fontWeightState;
    /** Static text color, or {@code null} for the subclass theme color. */
    protected String textColor;
    /** Reactive text color, or {@code null} when not bound. */
    protected ReadableState<String> textColorState;
    /** CSS font family, or {@code null} to inherit it. */
    protected String fontFamily;

    /**
     * Sets a fixed font size. Without it the subclass uses a theme size (normally
     * {@code typography().body()}).
     *
     * @param fontSize size in px before scaling
     * @return these props, for chaining
     */
    public T fontSize(int fontSize) {
        this.fontSize = fontSize;
        return (T) this;
    }

    /**
     * Makes the font size follow a state: each non-null value is scaled and written
     * to {@code -fx-font-size} of {@link #fontSizeTarget(Node)}. A {@code null} value
     * leaves the current size unchanged until the next theme application, which then
     * uses the static size or the theme size.
     *
     * @param state font size in px before scaling
     * @return these props, for chaining
     */
    public T fontSize(ReadableState<Integer> state) {
        this.fontSizeState = state;
        return (T) this;
    }

    /**
     * Convenience overload: {@link State} is a {@link ReadableState}.
     *
     * @param state font size in px before scaling; see {@link #fontSize(ReadableState)}
     * @return these props, for chaining
     */
    public T fontSize(State<Integer> state) {
        return fontSize((ReadableState<Integer>) state);
    }

    /**
     * Subscribes the reactive font size, weight and color. Size and color handlers
     * ignore {@code null} values; a weight change re-runs {@link #applyFontStyling(Node)}
     * on the font-size target, which also re-resolves the font family.
     *
     * @param node the node passed to {@code apply}; the handlers write to
     *             {@link #fontSizeTarget(Node)} / {@link #textColorTarget(Node)}
     */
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

    /**
     * Node that receives {@code -fx-font-size}; inputs target their inner text control.
     *
     * @param node the node passed to {@code apply}
     * @return the node itself by default
     */
    protected Node fontSizeTarget(Node node) {
        return node;
    }

    /**
     * Scaled reactive font size, or the already scaled fallback when no value is available.
     *
     * @param scaledFallback the static or theme size, already in final px
     * @return the font size in final (scaled) px
     */
    protected int resolveFontSize(int scaledFallback) {
        if (fontSizeState == null) return scaledFallback;
        Integer value = fontSizeState.get();
        return value != null ? ScaleProvider.scale(value) : scaledFallback;
    }

    /**
     * Node that receives the reactive text color; text nodes use {@code -fx-fill}.
     *
     * @param node the node passed to {@code apply}
     * @return the same target as {@link #fontSizeTarget(Node)} by default
     */
    protected Node textColorTarget(Node node) {
        return fontSizeTarget(node);
    }

    /**
     * Applies the reactive text color with the CSS property used by the target node.
     * The default writes {@code -fx-text-fill} (controls); {@link TextProps} overrides
     * it to write {@code -fx-fill}.
     *
     * @param node  the color target
     * @param color the non-null value received from the color state
     */
    protected void applyReactiveTextColor(Node node, String color) {
        applyStyleProperty(node, color, StyleUtils.FX_TEXT_FILL);
    }

    /**
     * Reactive text color, or the themed fallback when no value is available.
     *
     * @param fallback the static or theme color
     * @return the state value when set and non-null, otherwise {@code fallback}
     */
    protected String resolveTextColor(String fallback) {
        if (textColorState == null) return fallback;
        String value = textColorState.get();
        return value != null ? value : fallback;
    }

    /**
     * Reactive font weight, or the static fallback when no value is available.
     *
     * @param fallback the static weight, possibly {@code null}
     * @return the state value when set and non-null, otherwise {@code fallback}
     */
    protected String resolveFontWeight(String fallback) {
        if (fontWeightState == null) return fallback;
        String value = fontWeightState.get();
        return value != null ? value : fallback;
    }

    /**
     * Shortcut for {@code fontWeight("bold")}.
     *
     * @return these props, for chaining
     */
    public T bold() {
        this.fontWeight = "bold";
        return (T) this;
    }

    /**
     * Sets the CSS font weight ({@code -fx-font-weight}). When a font family is set,
     * numeric weights are also turned into a weighted face name (for example
     * {@code "Inter"} with {@code "600"} becomes {@code "Inter SemiBold"}), because
     * JavaFX only synthesizes regular and bold.
     *
     * @param weight {@code "normal"}, {@code "bold"} or {@code "100"}..{@code "900"}; blank is ignored
     * @return these props, for chaining
     */
    public T fontWeight(String weight) {
        this.fontWeight = weight;
        return (T) this;
    }

    /**
     * Makes the font weight follow a state; each change re-applies the family and weight.
     * A {@code null} value falls back to the static weight.
     *
     * @param state CSS font weight values
     * @return these props, for chaining
     */
    public T fontWeight(ReadableState<String> state) {
        this.fontWeightState = state;
        return (T) this;
    }

    /**
     * Convenience overload: {@link State} is a {@link ReadableState}.
     *
     * @param state CSS font weight; see {@link #fontWeight(ReadableState)}
     * @return these props, for chaining
     */
    public T fontWeight(State<String> state) {
        return fontWeight((ReadableState<String>) state);
    }

    /**
     * Returns the static font size.
     *
     * @return px before scaling, or {@code null} when the subclass default is used
     */
    public Integer getFontSize() {
        return fontSize;
    }

    /**
     * Returns the reactive font size.
     *
     * @return the state, or {@code null} when not configured
     */
    public ReadableState<Integer> getFontSizeState() {
        return fontSizeState;
    }

    /**
     * Returns the static font weight.
     *
     * @return the CSS weight, or {@code null} when not set
     */
    public String getFontWeight() {
        return fontWeight;
    }

    /**
     * Returns the reactive font weight.
     *
     * @return the state, or {@code null} when not configured
     */
    public ReadableState<String> getFontWeightState() {
        return fontWeightState;
    }

    /**
     * Ex.: {@code "'Courier New', monospace"} — qualquer valor CSS válido de font-family.
     * Written to {@code -fx-font-family}; with a numeric weight the family name gets
     * the matching face suffix (see {@link #fontWeight(String)}). When unset the node
     * keeps the inherited (scene/theme) family.
     *
     * @param fontFamily CSS font family; {@code null} or blank means unset
     * @return these props, for chaining
     */
    public T fontFamily(String fontFamily) {
        this.fontFamily = fontFamily;
        return (T) this;
    }

    /**
     * Returns the font family as given, without the weight suffix.
     *
     * @return the CSS font family, or {@code null} when not set
     */
    public String getFontFamily() {
        return fontFamily;
    }

    /**
     * Writes the font family as given to {@code -fx-font-family}, without the weight
     * suffix that {@link #applyFontStyling(Node)} adds. No-op when unset or blank.
     *
     * @param node the node to style
     */
    protected void applyFontFamily(Node node) {
        if (fontFamily != null && !fontFamily.isBlank()) {
            applyStyleProperty(node, fontFamily, "-fx-font-family");
        }
    }

    /**
     * Sets a fixed text color. When unset the subclass uses a theme color (for
     * example {@code textPrimary}).
     *
     * @param color any JavaFX CSS color; blank is treated as unset by the subclasses
     * @return these props, for chaining
     */
    public T textColor(String color) {
        this.textColor = color;
        return (T) this;
    }

    /**
     * Makes the text color follow a state; each non-null value is written through
     * {@link #applyReactiveTextColor(Node, String)}.
     *
     * @param state CSS color values
     * @return these props, for chaining
     */
    public T textColor(ReadableState<String> state) {
        this.textColorState = state;
        return (T) this;
    }

    /**
     * Convenience overload: {@link State} is a {@link ReadableState}.
     *
     * @param state CSS color; see {@link #textColor(ReadableState)}
     * @return these props, for chaining
     */
    public T textColor(State<String> state) {
        return textColor((ReadableState<String>) state);
    }

    /**
     * Returns the static text color; {@link #applyColor} may update it with the
     * last color written as {@code -fx-text-fill}.
     *
     * @return the CSS color, or {@code null} when not set
     */
    public String getTextColor() {
        return textColor;
    }

    /**
     * Returns the reactive text color.
     *
     * @return the state, or {@code null} when not configured
     */
    public ReadableState<String> getTextColorState() {
        return textColorState;
    }

    /**
     * Writes a color to any CSS property of the node and, only when that property is
     * {@code -fx-text-fill}, remembers it as the static text color.
     *
     * @param node    the node to style
     * @param color   the CSS color
     * @param fxField the CSS property name, such as {@code StyleUtils.FX_TEXT_FILL}
     */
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

    /**
     * Applies font family and weight using the reactive weight when available.
     * The family is written with the weight suffix (see {@link #fontWeight(String)})
     * and {@code -fx-font-weight} is also written, so regular/bold still work when
     * the weighted face does not exist. Unset values leave the node untouched.
     *
     * @param node the node to style (for inputs, the inner text control)
     */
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
