package megalodonte.props;

import javafx.scene.Node;
import javafx.scene.text.Text;
import megalodonte.base.scale.ScaleProvider;
import megalodonte.base.theme.ThemeInterface;

import static megalodonte.styles.util.StyleUtils.updateFontSize;
import static megalodonte.styles.util.StyleUtils.updateFontWeight;
import static megalodonte.styles.util.StyleUtils.updateTextColor;

/**
 * Styling of a {@link megalodonte.components.Text}, rendered as a JavaFX
 * {@link Text} node (so color goes to {@code -fx-fill}, not {@code -fx-text-fill}).
 * <p>
 * Color resolution, from highest priority: reactive {@code textColor(State)} value,
 * static {@code textColor(String)}, then the theme color of the {@link TextTone}
 * (default {@link TextTone#PRIMARY}). Font size defaults to the theme {@code body} size.
 */
public class TextProps extends TextComponentProps<TextProps> {
    private TextTone tone = TextTone.PRIMARY;

    /**
     * Chooses the theme color role used when no explicit text color is set.
     *
     * @param tone the color role; must not be {@code null}, since the color switch
     *             would then fail with a {@link NullPointerException} when the theme is applied
     * @return these props, for chaining
     */
    public TextProps tone(TextTone tone) {
        this.tone = tone;
        return this;
    }

    /**
     * Returns the theme color role of the text.
     *
     * @return the tone; {@link TextTone#PRIMARY} by default
     */
    public TextTone getTone() {
        return tone;
    }


    /**
     * Writes a reactive color as {@code -fx-fill}, the property {@link Text} nodes
     * read (the inherited default writes {@code -fx-text-fill}, which a Text ignores).
     *
     * @param node  the text node
     * @param color the new color from the bound state
     */
    @Override
    protected void applyReactiveTextColor(Node node, String color) {
        updateTextColor(node, color);
    }

    /**
     * Applies font family/weight, then color and size. Ignores nodes that are not a
     * JavaFX {@link Text}.
     *
     * @param node  the text node
     * @param props these props, cast to {@link TextProps}
     * @param theme the current theme
     */
    @Override
    protected void applyTheme(Node node, Props props, ThemeInterface theme) {
        if (!(node instanceof Text t)) return;

        applyFontStyling(t);

        applyTextStyling(t, theme, (TextProps) props);
    }

    /**
     * Applies text styling for Text components: the resolved color as
     * {@code -fx-fill} and the font size (explicit size scaled with
     * {@link ScaleProvider}, else theme {@code typography().body()}, both replaced
     * by the reactive size when one is bound and holds a value).
     *
     * @param textNode the node to style
     * @param theme    the current theme
     * @param props    the props holding the size and tone (normally {@code this})
     */
    protected void applyTextStyling(javafx.scene.text.Text textNode, ThemeInterface theme, megalodonte.props.TextProps props) {
        String finalTextColor = getFinalTextColor(theme, props);
        updateTextColor(textNode, finalTextColor);

        int fontSize = props.getFontSize() != null ?
                ScaleProvider.scale(props.getFontSize()) :
                theme.typography().body();
        updateFontSize(textNode, resolveFontSize(fontSize));
    }

    /**
     * Gets the final text color based on tone with custom color fallback.
     * A non-blank static {@code textColor} wins over the tone; a value from the
     * reactive color state wins over both. PRIMARY maps to {@code textPrimary},
     * SECONDARY and DISABLED to {@code textSecondary}, INVERTED to {@code background}.
     *
     * @param theme the current theme
     * @param props the props holding the tone (normally {@code this}); the static
     *              color is read from {@code this}, not from {@code props}
     * @return the CSS color to write as {@code -fx-fill}
     */
    protected String getFinalTextColor(ThemeInterface theme, TextProps props) {
        String fallback = textColor != null && !textColor.isBlank()
                ? textColor
                : switch (props.getTone()) {
                    case PRIMARY -> theme.colors().textPrimary();
                    case SECONDARY, DISABLED -> theme.colors().textSecondary();
                    case INVERTED -> theme.colors().background();
                };
        return resolveTextColor(fallback);
    }
}
