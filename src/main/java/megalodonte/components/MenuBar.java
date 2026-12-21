package megalodonte.components;

import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import megalodonte.base.components.Component;
import megalodonte.base.theme.ThemeManager;
import megalodonte.props.MenuBarProps;

import java.util.ArrayList;
import java.util.List;

import static megalodonte.styles.util.StyleUtils.updateBackgroundColor;

/**
 * Horizontal application menu bar built on an {@link HBox}.
 *
 * <p>Each {@link Menu} contributes its clickable title (trigger); clicking it opens
 * the menu's own themed dropdown popup. Arbitrary components can also be placed in
 * the bar. Children are appended in call order and are never re-created.</p>
 *
 * <p>Theme: the background is set once from {@code theme.colors().surface()} at
 * construction (a later theme change does not repaint it), and
 * {@link MenuBarProps} applies the padding and the {@code theme.spacing().sm()} gap
 * between children. Unlike Android, where menus become a native Toolbar, the
 * desktop bar shows every menu title side by side.</p>
 */
public class MenuBar extends Component {
    private final HBox bar;
    private final List<Menu> menus;
    private final MenuBarProps menuBarProps;

    /** Creates an empty bar with zero padding and theme colors. */
    public MenuBar() {
        this(new MenuBarProps());
    }

    /**
     * Creates an empty bar that stretches horizontally.
     *
     * @param props layout options such as padding; the theme must already be set
     *              through {@code ThemeManager}
     */
    public MenuBar(MenuBarProps props) {
        super(new HBox(), props);
        this.bar = (HBox) this.node;
        this.menus = new ArrayList<>();
        this.menuBarProps = props;

        var theme = ThemeManager.theme();
        updateBackgroundColor(bar, theme.colors().surface());
        bar.setMaxWidth(Double.MAX_VALUE);
    }

    /**
     * Returns the layout properties given at construction.
     *
     * @return the props of this bar
     */
    public MenuBarProps props() {
        return menuBarProps;
    }

    /**
     * Appends a menu: it is remembered in {@link #getMenus()} and its title
     * trigger is added to the end of the bar.
     *
     * @param menu menu to append
     * @return this bar, for chaining
     */
    public MenuBar addMenu(Menu menu) {
        this.menus.add(menu);
        this.bar.getChildren().add(menu.getTrigger().getJavaFxNode());
        return this;
    }

    /**
     * Appends an arbitrary component to the end of the bar. It is not a menu, so
     * it is not listed by {@link #getMenus()}.
     *
     * @param component component whose node is added to the bar
     * @return this bar, for chaining
     */
    public MenuBar addComponent(Component component) {
        //this.menus.add(menu);
        this.bar.getChildren().add(component.getJavaFxNode());
        return this;
    }

    /**
     * Fluent alias of {@link #addMenu(Menu)}.
     *
     * @param menu menu to append
     * @return this bar, for chaining
     */
    public MenuBar menu(Menu menu) {
        return addMenu(menu);
    }

    /**
     * Adiciona o menu somente quando a condição for verdadeira, preservando a API fluida.
     * Quando falsa, o menu não entra na lista interna nem é renderizado na barra.
     *
     * @param condition whether to append the menu
     * @param menu      menu to append; it is still built by the caller even when skipped
     * @return this bar, for chaining
     */
    public MenuBar menuIf(boolean condition, Menu menu) {
        return condition ? addMenu(menu) : this;
    }

    /**
     * Fluent alias of {@link #addComponent(Component)}.
     *
     * @param component component appended to the end of the bar
     * @return this bar, for chaining
     */
    public MenuBar menu(Component component) {
        return addComponent(component);
    }

    /**
     * Sobrescreve o fundo padrão ({@code theme.colors().surface()}) — útil pra combinar com outra área da UI (ex.: sidebar escura).
     *
     * @param color CSS color applied as the bar background (e.g. {@code "#1e1e1e"})
     * @return this bar, for chaining
     */
    public MenuBar bgColor(String color) {
        updateBackgroundColor(bar, color);
        return this;
    }

    /**
     * Builds a dropdown menu from the given items and appends it in one call.
     *
     * @param title title shown in the bar
     * @param items commands of the dropdown, in display order
     * @return this bar, for chaining
     */
    public MenuBar menu(String title, MenuItem... items) {
        Menu menu = new Menu(title);
        for (MenuItem item : items) {
            menu.addItem(item);
        }
        return addMenu(menu);
    }

    /**
     * Returns the menus added through {@link #addMenu(Menu)} and its aliases.
     *
     * @return a defensive copy, in insertion order; components added with
     *         {@link #addComponent(Component)} or {@link #trailing(Component)} are excluded
     */
    public List<Menu> getMenus() {
        return new ArrayList<>(menus);
    }

    /**
     * Docks an arbitrary component (e.g. a theme-toggle icon) at the far right of the bar, after every menu added so far.
     *
     * <p>It inserts a horizontal spacer with {@code Priority.ALWAYS} that absorbs
     * the free width, then the component. Each call adds another spacer, so calling
     * it twice splits the free space between the two spacers instead of grouping
     * both components on the right; anything appended afterwards lands after the
     * trailing component.</p>
     *
     * @param component component pushed to the right edge
     * @return this bar, for chaining
     */
    public MenuBar trailing(Component component) {
        SpacerHorizontal spacer = new SpacerHorizontal().fill();
        HBox.setHgrow(spacer.getJavaFxNode(), Priority.ALWAYS);
        this.bar.getChildren().addAll(spacer.getJavaFxNode(), component.getJavaFxNode());
        return this;
    }

    /**
     * Factory for an empty bar with default props.
     *
     * @return a new bar
     */
    public static MenuBar of() {
        return new MenuBar();
    }
}
