package megalodonte.props;

//Vai fazer uso da cor de tema escolhida, exemplo PRIMARY vai ser convertido para Theme.colors().primary()
/**
 * Theme color role of a {@link TextProps} text.
 * <p>
 * Used only when no explicit text color ({@code textColor(String)}) is set; see
 * {@link TextProps#getFinalTextColor} for the resolution order. A reactive
 * {@code textColor(State)} value still wins over the tone.
 */
public enum TextTone {
    /** Main text; theme {@code textPrimary}. The default tone. */
    PRIMARY,
    /** Supporting text such as captions; theme {@code textSecondary}. */
    SECONDARY,
    /**
     * Text of an unavailable element. Uses the same color as SECONDARY
     * ({@code textSecondary}); it does not disable the node.
     */
    DISABLED,
    /**
     * Text placed on dark or accent surfaces; uses the theme {@code background}
     * color so it contrasts with the colored surface behind it.
     */
    INVERTED
}
