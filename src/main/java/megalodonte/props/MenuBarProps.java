package megalodonte.props;

import javafx.scene.Node;
import javafx.scene.layout.HBox;
import megalodonte.base.theme.ThemeInterface;

/**
 * Layout properties for {@link megalodonte.components.MenuBar}, rendered as an
 * {@link HBox} of menus.
 * <p>
 * Only padding is meant to be configured: the gap between menus always comes from
 * the theme ({@code spacing().sm()}), overriding any {@code spacingOf} value.
 * Padding defaults to 0 on every side (instead of the theme {@code padding().xs()}
 * used by other layouts), so the bar sits flush with the window edges.
 */
public final class MenuBarProps extends LayoutProps<MenuBarProps>
        implements megalodonte.contracts.MenuBarPropsContract<MenuBarProps> {

    /** Creates menu bar props with zero padding on all four sides. */
    public MenuBarProps() {
        paddingAll(0);
    }

    /**
     * Sets the top padding. Overridden only to satisfy both {@code Paddable} and
     * {@code MenuBarPropsContract}, which declare the same method.
     *
     * @param units padding in px before scaling; {@code -1} restores the theme padding
     * @return these props, for chaining
     */
    @Override public MenuBarProps paddingTop(int units) {
        setPaddingUnitsTop(units);
        return this;
    }

    /**
     * Sets the right padding; see {@link #paddingTop(int)} for why it is overridden.
     *
     * @param units padding in px before scaling; {@code -1} restores the theme padding
     * @return these props, for chaining
     */
    @Override public MenuBarProps paddingRight(int units) {
        setPaddingUnitsRight(units);
        return this;
    }

    /**
     * Sets the bottom padding; see {@link #paddingTop(int)} for why it is overridden.
     *
     * @param units padding in px before scaling; {@code -1} restores the theme padding
     * @return these props, for chaining
     */
    @Override public MenuBarProps paddingDown(int units) {
        setPaddingUnitsDown(units);
        return this;
    }

    /**
     * Sets the left padding; see {@link #paddingTop(int)} for why it is overridden.
     *
     * @param units padding in px before scaling; {@code -1} restores the theme padding
     * @return these props, for chaining
     */
    @Override public MenuBarProps paddingLeft(int units) {
        setPaddingUnitsLeft(units);
        return this;
    }

    /**
     * Applies size and padding and sets the gap between menus to the theme
     * {@code spacing().sm()}. Ignores nodes that are not an {@link HBox}.
     *
     * @param node  the menu bar box
     * @param props these props
     * @param theme the current theme
     */
    @Override
    protected void applyTheme(Node node, Props props, ThemeInterface theme) {
        if (node instanceof HBox bar) {
            applyBaseLayout(bar, theme);
            bar.setSpacing(theme.spacing().sm());
        }
    }
}
