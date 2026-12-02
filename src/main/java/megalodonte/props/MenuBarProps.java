package megalodonte.props;

import javafx.scene.Node;
import javafx.scene.layout.HBox;
import megalodonte.base.theme.ThemeInterface;

/** Layout properties for {@link megalodonte.components.MenuBar}. */
public final class MenuBarProps extends LayoutProps<MenuBarProps>
        implements megalodonte.contracts.MenuBarPropsContract<MenuBarProps> {

    public MenuBarProps() {
        paddingAll(0);
    }

    @Override public MenuBarProps paddingTop(int units) {
        setPaddingUnitsTop(units);
        return this;
    }

    @Override public MenuBarProps paddingRight(int units) {
        setPaddingUnitsRight(units);
        return this;
    }

    @Override public MenuBarProps paddingDown(int units) {
        setPaddingUnitsDown(units);
        return this;
    }

    @Override public MenuBarProps paddingLeft(int units) {
        setPaddingUnitsLeft(units);
        return this;
    }

    @Override
    protected void applyTheme(Node node, Props props, ThemeInterface theme) {
        if (node instanceof HBox bar) {
            applyBaseLayout(bar, theme);
            bar.setSpacing(theme.spacing().sm());
        }
    }
}
