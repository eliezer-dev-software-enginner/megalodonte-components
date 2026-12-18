package megalodonte.components.layout_components;

import javafx.scene.control.ScrollPane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import megalodonte.base.components.Component;
import megalodonte.components.SpacerVertical;
import megalodonte.props.ColumnProps;
import megalodonte.base.state.ForEachState;

import java.util.List;

/**
 * Lays children out top to bottom in a JavaFX {@link VBox} styled by {@link ColumnProps}.
 * <p>
 * A {@link SpacerVertical} child without a percentage absorbs the free height. Reactive
 * lists go into a nested VBox, which may be wrapped in a vertical ScrollPane.
 */
public class Column extends Component implements LayoutComponent {
    private final VBox vBox;
    private VBox itemsVBox = null;
    private final ColumnProps columnProps;

    /** Creates a column with default props. */
    public Column(){
        this(new ColumnProps());
    }

    /**
     * Creates a column and applies the props immediately.
     *
     * @param props layout options
     */
    public Column(ColumnProps props){
        this(props, true);
    }

    /**
     * Creates the column and optionally applies the props.
     *
     * @param props            layout options; also returned by {@link #props()}
     * @param applyImmediately {@code true} to apply the props to the VBox now (and on every
     *                         theme change); with {@code false} they are stored but never
     *                         applied by this class
     */
    public Column(ColumnProps props, boolean applyImmediately){
        super(new VBox(), applyImmediately ? props : null);
        this.props = props;
        this.vBox = (VBox) this.node;
        this.columnProps = props;
    }

    /**
     * Appends one child. A {@link SpacerVertical} without a percentage gets
     * {@code VBox.setVgrow(ALWAYS)} so it pushes the following children down.
     *
     * @param component the child
     * @return this column, for chaining
     */
    public Column c_child(Component component){
        this.vBox.getChildren().add(component.getJavaFxNode());

        if (component instanceof SpacerVertical c) {
            if (!c.hasPercent()) VBox.setVgrow(c.getJavaFxNode(), Priority.ALWAYS);
        }

//        if (component.props instanceof ButtonProps buttonProps) {
//            Insets margins = buttonProps.getMargins();
//            if (margins != null) {
//                VBox.setMargin(component.getJavaFxNode(), margins);
//            }
//        }

        return this;
    }

    /**
     * Removes a direct child; does nothing if the component is not a direct child
     * (items inside the nested reactive box are not reached).
     *
     * @param component the child to remove
     * @return this column, for chaining
     */
    public Column remove(Component component) {
        vBox.getChildren().remove(component.getJavaFxNode());
        return this;
    }

    /**
     * Removes every direct child, including the nested reactive box. A later
     * {@code items(ForEachState...)} call still fails, because the box reference is kept.
     *
     * @return this column, for chaining
     */
    public Column clearChildren() {
        vBox.getChildren().clear();
        return this;
    }

    /**
     * Appends a plain (non-reactive) list of children; see {@link #c_child(Component)}.
     *
     * @param components the children
     * @return this column, for chaining
     */
    @Override
    public Column items(List<? extends Component> components) {
        for (Component c : components) {
            c_child(c);
        }
        return this;
    }

    /**
     * Constrói os filhos a partir de uma lista comum (não reativa), aplicando
     * {@code mapper} a cada item. Use {@link #items(ForEachState)} quando a lista
     * precisar reagir a mudanças de estado.
     *
     * @param data   the items, rendered in order
     * @param mapper builds the component of one item
     * @param <T>    item type
     * @return this column, for chaining
     */
    public <T> Column items(List<T> data, java.util.function.Function<T, ? extends Component> mapper) {
        for (T item : data) {
            c_child(mapper.apply(item));
        }
        return this;
    }

    /**
     * Renders a reactive list in a nested VBox appended after the current children. On
     * every state change the nested box is cleared and refilled with the current
     * components (cached per item by the {@link ForEachState}).
     *
     * @param forEachState the item list and its component cache
     * @param <T>          item type
     * @param <C>          component type rendered per item
     * @param spacing      gap between items in px, not scaled
     * @return this column, for chaining
     * @throws IllegalStateException if items were already added from a state
     */
    public <T, C extends Component > Column items(ForEachState<T, C> forEachState, int spacing) {
        // Só pode ser chamado uma vez por Column
        if (this.itemsVBox != null) {
            throw new IllegalStateException("items() só pode ser chamado uma vez por Column");
        }
        
        // Cria VBox separado para os itens dinâmicos
        this.itemsVBox = new VBox(spacing);
        this.vBox.getChildren().add(this.itemsVBox);
        
        // Adiciona os componentes iniciais
        List<C> componentes = forEachState.getComponents();
        for (C component : componentes) {
            this.itemsVBox.getChildren().add(component.getJavaFxNode());
        }
        
        // Se inscreve para atualizar automaticamente quando o estado mudar
        forEachState.getState().subscribe(newItems -> {
            // Limpa completamente o VBox dos itens
            this.itemsVBox.getChildren().clear();
            
            // Adiciona os componentes atualizados
            List<C> novosComponentes = forEachState.getComponents();
            for (C component : novosComponentes) {
                this.itemsVBox.getChildren().add(component.getJavaFxNode());
            }
        });
        
        return this;
    }

    /**
     * Renders a reactive list without spacing; see {@link #items(ForEachState, int)}.
     *
     * @param forEachState the item list and its component cache
     * @param <T>          item type
     * @param <C>          component type rendered per item
     * @return this column, for chaining
     * @throws IllegalStateException if items were already added from a state
     */
    public <T, C extends Component > Column items(ForEachState<T, C> forEachState) {
     return this.items(forEachState,0);
    }

    /**
     * Renders a reactive list in a nested VBox, optionally inside a vertical-only
     * ScrollPane that takes the remaining height of the column ({@code Vgrow ALWAYS}) and
     * keeps its scroll events from leaking to outer scroll panes. Refilled on every state
     * change, without spacing.
     *
     * @param forEachState the item list and its component cache
     * @param <T>          item type
     * @param <C>          component type rendered per item
     * @param isScrollable {@code true} to scroll vertically when the items overflow
     * @return this column, for chaining
     * @throws IllegalStateException if items were already added from a state
     */
    @Override
    public <T, C extends Component > Column items(ForEachState<T, C> forEachState, boolean isScrollable) {
        if (this.itemsVBox != null) {
            throw new IllegalStateException("items() só pode ser chamado uma vez por Column");
        }

        this.itemsVBox = new VBox();

        if (isScrollable) {
            ScrollPane scrollPane = new ScrollPane(this.itemsVBox);
            scrollPane.setFitToWidth(true);    // itemsVBox ocupa a largura total do ScrollPane
            scrollPane.setFitToHeight(false);  // altura livre para rolar verticalmente
            scrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
            scrollPane.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
            VBox.setVgrow(scrollPane, Priority.ALWAYS); // ScrollPane expande dentro da Column pai
            megalodonte.components.Scroll.confineScrollEvents(scrollPane);
            this.vBox.getChildren().add(scrollPane);
        } else {
            this.vBox.getChildren().add(this.itemsVBox);
        }

        // Adiciona os componentes iniciais
        List<C> componentes = forEachState.getComponents();
        for (C component : componentes) {
            this.itemsVBox.getChildren().add(component.getJavaFxNode());
        }

        // Atualiza automaticamente quando o estado mudar
        forEachState.getState().subscribe(newItems -> {
            this.itemsVBox.getChildren().clear();

            List<C> novosComponentes = forEachState.getComponents();
            for (C component : novosComponentes) {
                this.itemsVBox.getChildren().add(component.getJavaFxNode());
            }
        });

        return this;
    }
    /**
     * Returns the props given to the constructor.
     *
     * @return the column props
     */
    public ColumnProps props() {
        return columnProps;
    }

    /**
     * Appends children in order; see {@link #c_child(Component)}.
     *
     * @param components the children
     * @return this column, for chaining
     */
    @Override
    public Column children(Component... components) {
        for (Component c : components) {
            c_child(c);
        }
        return this;
    }
}
