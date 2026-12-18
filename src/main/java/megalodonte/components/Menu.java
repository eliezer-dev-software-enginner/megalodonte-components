package megalodonte.components;

import javafx.geometry.Point2D;
import javafx.scene.Node;
import javafx.scene.layout.Region;
import javafx.stage.Popup;
import megalodonte.base.components.Component;
import megalodonte.base.components.IconInterface;
import megalodonte.base.theme.ThemeInterface;
import megalodonte.base.theme.ThemeManager;
import megalodonte.components.layout_components.Column;
import megalodonte.components.layout_components.Container;
import megalodonte.components.layout_components.Row;
import megalodonte.props.ColumnProps;
import megalodonte.props.ContainerProps;
import megalodonte.props.RowProps;
import megalodonte.props.TextProps;

import java.util.ArrayList;
import java.util.List;

import static megalodonte.styles.util.StyleUtils.updateBackgroundColor;
import static megalodonte.styles.util.StyleUtils.updateBorderColor;
import static megalodonte.styles.util.StyleUtils.updateBorderRadius;
import static megalodonte.styles.util.StyleUtils.updateBorderWidth;
import static megalodonte.styles.util.StyleUtils.updateTextColor;

/**
 * Menu suspenso (dropdown) próprio, sem depender de javafx.scene.control.Menu —
 * o menu nativo usa Label internamente com uma área de clique que às vezes não
 * cobre a linha inteira (é preciso acertar o texto). Aqui cada linha é um
 * Clickable de bounds cheios (StackPane com pickOnBounds), e tudo é construído
 * com os componentes temáticos da lib (Container/Card/Text), então segue o tema
 * da aplicação em vez do look nativo do SO.
 *
 * <p>A menu is either a <em>group</em> (its title opens a dropdown {@link Popup}
 * listing its {@link MenuItem}s) or an <em>action menu</em> (its title runs a
 * {@link Runnable} directly and it cannot hold items). The dropdown content is
 * rebuilt from the current item list each time it opens, so items added later
 * show up on the next opening. At most one dropdown is open at a time across all
 * menus. Colors are read from {@code ThemeManager.theme()} when the trigger and
 * the dropdown are built, so the theme must be set before creating a menu.</p>
 */
public class Menu {
    private static Popup currentlyOpen;

    private final List<MenuItem> items = new ArrayList<>();
    private final javafx.scene.text.Text triggerLabel;
    private final Clickable trigger;
    private final Popup popup = new Popup();
    private final Runnable action;

    /**
     * Creates a group menu whose title opens a dropdown.
     *
     * @param title text of the trigger in the {@link MenuBar}
     */
    public Menu(String title) {
        this(title, null);
    }

    /**
     * Creates the bold title trigger (padding 8 px top/right/bottom and 0 left, so
     * the first title lines up with sibling content) with a hover highlight.
     *
     * @param title   text of the trigger, also used as its accessible text
     * @param onClick action run when the title is clicked, turning this into an
     *                action menu without dropdown; {@code null} makes it a group
     *                menu whose click toggles the dropdown
     */
    public Menu(String title, Runnable onClick) {
        var theme = ThemeManager.theme();
        this.action = onClick;

        Text label = new Text(title, new TextProps().textColor(theme.colors().textPrimary()).bold());
        this.triggerLabel = (javafx.scene.text.Text) label.getJavaFxNode();

        var triggerContainer = new Container(new ContainerProps()
                .paddingTop(8)
                .paddingRight(8)
                .paddingDown(8)
                .paddingLeft(0)).children(label);
        addHoverHighlight(triggerContainer.getJavaFxNode(), theme);

        this.trigger = new Clickable(triggerContainer).onClick(action == null ? this::toggle : action);
        this.trigger.getJavaFxNode().setAccessibleText(title);

        popup.setAutoHide(true);
        popup.setOnAutoHide(e -> {
            if (currentlyOpen == popup) currentlyOpen = null;
        });
    }

    /**
     * Appends an item to the dropdown.
     *
     * @param item item to append
     * @return this menu, for chaining
     * @throws IllegalStateException if this is an action menu
     */
    public Menu addItem(MenuItem item) {
        if (action != null) throw new IllegalStateException("An action Menu cannot contain items");
        items.add(item);
        return this;
    }

    /**
     * Tells whether this is an action menu.
     *
     * @return {@code true} when created with a non-null {@code onClick}
     */
    public boolean hasAction() {
        return action != null;
    }

    /**
     * Runs the direct action of an action menu, as a click on its title would.
     *
     * @throws IllegalStateException if this is a group menu
     */
    public void run() {
        if (action == null) throw new IllegalStateException("This Menu is a group and has no direct action");
        action.run();
    }

    /**
     * Appends an item with a leading icon.
     *
     * @param icon   icon drawn before the title, or {@code null}
     * @param title  item text
     * @param action runs after the dropdown closes
     * @return this menu, for chaining
     * @throws IllegalStateException if this is an action menu
     */
    public Menu item(IconInterface icon, String title, Runnable action) {
        return addItem(new MenuItem(icon, title, action));
    }

    /**
     * Fluent alias of {@link #addItem(MenuItem)}.
     *
     * @param item item to append
     * @return this menu, for chaining
     * @throws IllegalStateException if this is an action menu
     */
    public Menu item(MenuItem item) {
        return addItem(item);
    }

    /**
     * Appends a text-only item.
     *
     * @param title  item text
     * @param action runs after the dropdown closes
     * @return this menu, for chaining
     * @throws IllegalStateException if this is an action menu
     */
    public Menu item(String title, Runnable action) {
        return addItem(new MenuItem(title, action));
    }

    /**
     * Appends a text-only item only when {@code condition} holds, so optional
     * entries (e.g. permission-dependent) can be declared inline.
     *
     * @param condition whether to append the item
     * @param title     item text
     * @param action    runs after the dropdown closes
     * @return this menu, for chaining
     * @throws IllegalStateException if the condition holds and this is an action menu
     */
    public Menu itemIf(boolean condition, String title, Runnable action) {
        if (condition) {
            item(title, action);
        }
        return this;
    }

    /**
     * Appends an item with icon only when {@code condition} holds.
     *
     * @param condition whether to append the item
     * @param icon      icon drawn before the title, or {@code null}
     * @param title     item text
     * @param action    runs after the dropdown closes
     * @return this menu, for chaining
     * @throws IllegalStateException if the condition holds and this is an action menu
     */
    public Menu itemIf(boolean condition, IconInterface icon, String title, Runnable action) {
        if (condition) {
            item(icon, title, action);
        }
        return this;
    }

    /**
     * Returns the dropdown items.
     *
     * @return a defensive copy, in insertion order
     */
    public List<MenuItem> getItems() {
        return new ArrayList<>(items);
    }

    /**
     * Returns the text currently shown by the trigger.
     *
     * @return the title
     */
    public String getTitle() {
        return triggerLabel.getText();
    }

    /**
     * Changes the trigger text and its accessible text immediately.
     *
     * @param title new title
     */
    public void setTitle(String title) {
        triggerLabel.setText(title);
        trigger.getJavaFxNode().setAccessibleText(title);
    }

    /**
     * Sobrescreve a cor padrão do título ({@code theme.colors().textPrimary()}) — útil quando a
     * MenuBar tem um fundo escuro custom. Precisa ir pelo mesmo mecanismo de estilo inline
     * ({@code -fx-fill}) que {@code TextProps} usa na construção — um {@code setFill()} direto
     * é sobrescrito de volta pelo próximo processamento de CSS do JavaFX, porque o estilo
     * inline já aplicado tem prioridade mais alta que uma propriedade setada via API.
     *
     * @param color CSS color for the title text; dropdown items keep the theme color
     * @return this menu, for chaining
     */
    public Menu textColor(String color) {
        updateTextColor(triggerLabel, color);
        return this;
    }

    /**
     * Returns the clickable title that {@link MenuBar} places in its row.
     *
     * @return the trigger component
     */
    Component getTrigger() {
        return trigger;
    }

    /**
     * Click handler of a group menu: closes the dropdown if it is showing,
     * otherwise closes any other menu's open dropdown, rebuilds this one and shows
     * it just below the trigger.
     *
     * <p>The anchor is the trigger's bottom-left corner converted to screen
     * coordinates ({@code localToScreen(0, height)}), because {@link Popup} is a
     * separate window positioned in screen space. The trigger must therefore be
     * showing in a window when clicked.</p>
     */
    private void toggle() {
        if (popup.isShowing()) {
            popup.hide();
            return;
        }
        if (currentlyOpen != null && currentlyOpen.isShowing()) {
            currentlyOpen.hide();
        }

        popup.getContent().setAll(buildDropdown().getJavaFxNode());

        Node triggerNode = trigger.getJavaFxNode();
        Point2D screenPoint = triggerNode.localToScreen(0, triggerNode.getBoundsInLocal().getHeight());
        popup.show(triggerNode, screenPoint.getX(), screenPoint.getY());
        currentlyOpen = popup;
    }

    /**
     * Builds the dropdown content from the current items: one full-width row per
     * item, or a "Sem opções" placeholder when empty, inside a 4 px padded surface
     * with theme border, medium radius and a fixed drop shadow.
     *
     * @return the new dropdown root, placed in the popup by {@link #toggle()}
     */
    private Component buildDropdown() {
        var theme = ThemeManager.theme();
        var column = new Column(new ColumnProps());

        if (items.isEmpty()) {
            column.c_child(new Container(new ContainerProps().paddingAll(12))
                    .children(new Text("Sem opções", new TextProps().textColor(theme.colors().textSecondary()))));
        } else {
            for (MenuItem item : items) {
                column.c_child(menuItemRow(item, theme));
            }
        }

        // Não usa Card aqui de propósito: CardProps liga um DropShadow que troca de
        // raio (8→16) no hover, e como o Popup recalcula o próprio tamanho a cada
        // layout, isso fazia a janela do popup "pulsar"/reposicionar a cada
        // passada de mouse. Aqui a sombra é fixa (não reage a hover).
        var wrapper = new Container(new ContainerProps().paddingAll(4)).children(column);
        var wrapperNode = wrapper.getJavaFxNode();
        updateBackgroundColor(wrapperNode, theme.colors().surface());
        updateBorderRadius(wrapperNode, theme.border().radiusMd());
        updateBorderColor(wrapperNode, theme.colors().border());
        updateBorderWidth(wrapperNode, 1);
        wrapperNode.setEffect(new javafx.scene.effect.DropShadow(8, javafx.scene.paint.Color.rgb(0, 0, 0, 0.2)));

        return wrapper;
    }

    /**
     * Builds one clickable dropdown row (8 px padding, optional icon before the
     * text). Clicking it hides the popup first and then runs the item's action, so
     * the dropdown is already gone when the action opens a window or dialog.
     *
     * @param item  item rendered by the row
     * @param theme theme providing the text and hover colors
     * @return the clickable row, allowed to grow to the column width
     */
    private Component menuItemRow(MenuItem item, ThemeInterface theme) {
        Text label = new Text(item.getTitle(), new TextProps().textColor(theme.colors().textPrimary()));

        Component content = item.getIcon() != null
                ? new Row(new RowProps()).children(Component.CreateFromJavaFxNode(item.getIcon().getJavaFxNode()), label)
                : label;

        var itemContainer = new Container(new ContainerProps().paddingAll(8))
                .children(content);
        addHoverHighlight(itemContainer.getJavaFxNode(), theme);

        var clickable = new Clickable(itemContainer).onClick(() -> {
            popup.hide();
            item.run();
        });
        clickable.getJavaFxNode().setAccessibleText(item.getTitle());
        // Clickable trava o próprio node em USE_PREF_SIZE (pra não crescer sem
        // querer em outros usos) — aqui a gente quer o oposto: a linha precisa
        // esticar até a largura da Column, senão o fundo do hover só cobre o
        // texto em vez da linha inteira.
        ((Region) clickable.getJavaFxNode()).setMaxWidth(Double.MAX_VALUE);
        return clickable;
    }

    /**
     * Paints {@code theme.colors().hover()} behind the node while the mouse is over
     * it and makes the background transparent again on exit. Replaces any existing
     * enter/exit handlers of the node.
     *
     * @param node  node to highlight
     * @param theme theme providing the hover color
     */
    private void addHoverHighlight(Node node, ThemeInterface theme) {
        node.setOnMouseEntered(e -> updateBackgroundColor(node, theme.colors().hover()));
        node.setOnMouseExited(e -> updateBackgroundColor(node, "transparent"));
    }

    /**
     * Factory for a group menu.
     *
     * @param title text of the trigger
     * @return a new group menu
     */
    public static Menu of(String title) {
        return new Menu(title);
    }

    /**
     * Factory for an action menu.
     *
     * @param title  text of the trigger
     * @param action action run when the title is clicked
     * @return a new action menu
     */
    public static Menu of(String title, Runnable action) {
        return new Menu(title, action);
    }
}
