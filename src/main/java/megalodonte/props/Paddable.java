package megalodonte.props;

import javafx.geometry.Insets;
import megalodonte.base.scale.ScaleProvider;
import megalodonte.base.theme.ThemeInterface;

/**
 * Per-side padding shared by the desktop layout props.
 * <p>
 * Each side is stored as "units": px before {@link ScaleProvider} scaling, or the
 * {@link #UNSET} sentinel, in which case the theme padding ({@code padding().xs()})
 * is used for that side. Unlike Android, there is no separate base value: a
 * {@link #paddingAll(int)} call simply overwrites the four sides, so the call
 * order matters ({@code paddingTop(4).paddingAll(16)} leaves the top at 16).
 * Values are not validated; any negative value behaves like {@link #UNSET}.
 *
 * @param <T> the concrete props type returned by the fluent setters
 */
public interface Paddable<T extends Paddable<T>> {

    /** Sentinel for "side not set": the side falls back to the theme padding. */
    int UNSET = -1;

    /**
     * Returns the stored top padding.
     *
     * @return px before scaling, or {@link #UNSET}
     */
    int getPaddingUnitsTop();

    /**
     * Returns the stored right padding.
     *
     * @return px before scaling, or {@link #UNSET}
     */
    int getPaddingUnitsRight();

    /**
     * Returns the stored bottom padding.
     *
     * @return px before scaling, or {@link #UNSET}
     */
    int getPaddingUnitsDown();

    /**
     * Returns the stored left padding.
     *
     * @return px before scaling, or {@link #UNSET}
     */
    int getPaddingUnitsLeft();

    /**
     * Stores the top padding without returning the props; the storage primitive
     * behind the fluent setters.
     *
     * @param units px before scaling, or {@link #UNSET} for the theme padding
     */
    void setPaddingUnitsTop(int units);

    /**
     * Stores the right padding; see {@link #setPaddingUnitsTop(int)}.
     *
     * @param units px before scaling, or {@link #UNSET} for the theme padding
     */
    void setPaddingUnitsRight(int units);

    /**
     * Stores the bottom padding; see {@link #setPaddingUnitsTop(int)}.
     *
     * @param units px before scaling, or {@link #UNSET} for the theme padding
     */
    void setPaddingUnitsDown(int units);

    /**
     * Stores the left padding; see {@link #setPaddingUnitsTop(int)}.
     *
     * @param units px before scaling, or {@link #UNSET} for the theme padding
     */
    void setPaddingUnitsLeft(int units);

    /**
     * Sets the same padding on the four sides, replacing any per-side value set before.
     *
     * @param units px before scaling; {@link #UNSET} restores the theme padding
     * @return these props, for chaining
     */
    @SuppressWarnings("unchecked")
    default T paddingAll(int units) {
        setPaddingUnitsTop(units);
        setPaddingUnitsRight(units);
        setPaddingUnitsDown(units);
        setPaddingUnitsLeft(units);
        return (T) this;
    }

    /**
     * Sets the top padding only.
     *
     * @param units px before scaling; {@link #UNSET} restores the theme padding
     * @return these props, for chaining
     */
    @SuppressWarnings("unchecked")
    default T paddingTop(int units) {
        setPaddingUnitsTop(units);
        return (T) this;
    }

    /**
     * Sets the right padding only.
     *
     * @param units px before scaling; {@link #UNSET} restores the theme padding
     * @return these props, for chaining
     */
    @SuppressWarnings("unchecked")
    default T paddingRight(int units) {
        setPaddingUnitsRight(units);
        return (T) this;
    }

    /**
     * Sets the bottom padding only ("down", the name shared with Android).
     *
     * @param units px before scaling; {@link #UNSET} restores the theme padding
     * @return these props, for chaining
     */
    @SuppressWarnings("unchecked")
    default T paddingDown(int units) {
        setPaddingUnitsDown(units);
        return (T) this;
    }

    /**
     * Sets the left padding only.
     *
     * @param units px before scaling; {@link #UNSET} restores the theme padding
     * @return these props, for chaining
     */
    @SuppressWarnings("unchecked")
    default T paddingLeft(int units) {
        setPaddingUnitsLeft(units);
        return (T) this;
    }

    /**
     * Resolves the final {@code Insets} padding for each side independently:
     * <ul>
     *   <li>If the value was set (>= 0), scales with {@link ScaleProvider#scale(int)}.</li>
     *   <li>If the value is {@code UNSET} (-1), uses {@code theme.padding().xs()}
     *       (already scaled internally by {@code ThemePadding}).</li>
     * </ul>
     * Each scaling source is applied exactly once — never twice.
     * <p>
     * Example at scale 1.5 with a theme {@code xs} of 6px: {@code paddingTop(8)}
     * and nothing else gives top 12px and 6px on the other three sides.
     *
     * @param theme the current theme, source of the fallback padding
     * @return a new {@link Insets} in final (scaled) px
     */
    default Insets resolvePadding(ThemeInterface theme) {
        int top = getPaddingUnitsTop();
        int right = getPaddingUnitsRight();
        int down = getPaddingUnitsDown();
        int left = getPaddingUnitsLeft();

        int paddingTheme = theme.padding().xs();

        return new Insets(
                top >= 0 ? ScaleProvider.scale(top) : paddingTheme,
                right >= 0 ? ScaleProvider.scale(right) : paddingTheme,
                down >= 0 ? ScaleProvider.scale(down) : paddingTheme,
                left >= 0 ? ScaleProvider.scale(left) : paddingTheme
        );
    }

    /**
     * Formata o Insets resolvido como valor CSS pronto pra "-fx-padding" via
     * applyStyleProperty. Necessário em vez de node.setPadding() sempre que o node
     * tiver um stylesheet (user-agent OU author) que também declare -fx-padding —
     * toda passada de CSS (troca de pseudo-classe como :focused, troca de tema,
     * etc.) reaplica o valor resolvido pela stylesheet por cima do que foi setado
     * via Java. Estilo inline (setStyle/applyStyleProperty) tem prioridade máxima
     * no cascade e sobrevive a esses recálculos. Locale.ROOT evita separador
     * decimal errado (vírgula) em locales pt-BR.
     * <p>
     * Example: {@code Insets(8, 12, 8, 12)} becomes {@code "8.0px 12.0px 8.0px 12.0px"}
     * (CSS order top, right, bottom, left).
     *
     * @param insets the already resolved and scaled padding
     * @return the CSS value for {@code -fx-padding}
     */
    default String toCssInsets(Insets insets) {
        return String.format(java.util.Locale.ROOT, "%.1fpx %.1fpx %.1fpx %.1fpx",
                insets.getTop(), insets.getRight(), insets.getBottom(), insets.getLeft());
    }
}
