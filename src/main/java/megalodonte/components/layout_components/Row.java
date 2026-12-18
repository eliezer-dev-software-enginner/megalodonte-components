package megalodonte.components.layout_components;

import javafx.scene.control.ScrollPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import megalodonte.base.state.ForEachState;
import megalodonte.base.components.Component;
import megalodonte.components.SpacerHorizontal;
import megalodonte.props.RowProps;

import java.util.List;

/**
 * Lays children out left to right in a JavaFX {@link HBox} styled by {@link RowProps}.
 * <p>
 * By default the Row takes the full width offered by its parent and keeps its height
 * at the preferred height of its children (a VBox parent never stretches it);
 * {@code RowProps.hugWidth()} and {@code RowProps.fillHeight()} change those defaults.
 * A {@link SpacerHorizontal} child without a percentage absorbs the free width.
 */
public class Row extends Component  implements LayoutComponent {
    private final HBox nodeInternal;
    private HBox itemsHBox = null;
    private RowProps rowProps;

    /** Creates a row with default props. */
    public Row(){
        this(new RowProps());
    }

    /**
     * Creates a row and applies the props immediately.
     *
     * @param props layout options, read here for the width/height defaults
     */
    public Row(RowProps props){
        this(props, true);
    }

    /**
     * Creates the row and optionally applies the props. The width/height defaults
     * described on the class are set here in both cases, from {@code hugWidth} and
     * {@code fillHeight} as they are at construction time.
     *
     * @param props            layout options; also returned by {@link #props()}
     * @param applyImmediately {@code true} to apply the props to the HBox now (and on every
     *                         theme change); with {@code false} they are stored but never
     *                         applied by this class
     */
    public Row(RowProps props, boolean applyImmediately){
        super(new HBox(), applyImmediately ? props : null);
        this.props = props;
        this.nodeInternal = (HBox) this.node;
        this.rowProps = props;

//        // 1. Ocupa toda a largura disponível (Largura Máxima Infinita)
//        this.nodeInternal.setMaxWidth(Double.MAX_VALUE);

        // 1. Por padrão ocupa toda a largura disponível. Quando hugWidth() foi
        // pedido, mantemos o comportamento nativo do HBox (largura = soma dos
        // filhos) em vez de travar em MAX_VALUE.
//        if (!rowProps.hasHugWidth()) {
//            this.nodeInternal.setMaxWidth(Double.MAX_VALUE);
//        } else {
//            HBox.setHgrow(this.nodeInternal, Priority.NEVER);
//        }

        if (!rowProps.hasHugWidth()) {
            this.nodeInternal.setMaxWidth(Double.MAX_VALUE);
        } else {
            this.nodeInternal.setMinWidth(Region.USE_PREF_SIZE);
            this.nodeInternal.setMaxWidth(Region.USE_PREF_SIZE);
            HBox.setHgrow(this.nodeInternal, Priority.NEVER);
        }


        // 2/3. Por padrão, trava a altura vertical estritamente no tamanho calculado
        // dos filhos e garante que, se o pai for uma VBox, ele nunca vai esticar esta
        // Row verticalmente. Quando RowProps.fillHeight() foi pedido, RowProps.applyTheme
        // já configurou o oposto (maxHeight ilimitado + Vgrow ALWAYS) durante o super(...)
        // acima — não pisamos nisso aqui.
        if (!rowProps.hasFillHeight()) {
            this.nodeInternal.setMinHeight(Region.USE_PREF_SIZE);
            this.nodeInternal.setMaxHeight(Region.USE_PREF_SIZE);
            VBox.setVgrow(this.nodeInternal, Priority.NEVER);
        }
    }

    /**
     * Appends one child. A {@link SpacerHorizontal} without a percentage gets
     * {@code HBox.setHgrow(ALWAYS)} so it pushes the following children to the right.
     *
     * @param component the child
     * @return this row, for chaining
     */
    public Row r_child(Component component){
        this.nodeInternal.getChildren().add(component.getJavaFxNode());

        if (component instanceof SpacerHorizontal c) {
            if (!c.hasPercent()) HBox.setHgrow(c.getJavaFxNode(), Priority.ALWAYS);
        }

//        if (component.props instanceof megalodonte.props.ButtonProps buttonProps) {
//            javafx.geometry.Insets margins = buttonProps.getMargins();
//            if (margins != null) {
//                HBox.setMargin(component.getJavaFxNode(), margins);
//            }
//        }

        return this;
    }

    /**
     * Returns the props given to the constructor.
     *
     * @return the row props
     */
    public RowProps props() {
        return rowProps;
    }

    /**
     * Appends children in order; see {@link #r_child(Component)}.
     *
     * @param components the children
     * @return this row, for chaining
     */
    @Override
    public Row children(Component... components) {
        for (Component c : components) {
            r_child(c);
        }
        return this;
    }

    /**
     * Appends a plain (non-reactive) list of children; see {@link #r_child(Component)}.
     *
     * @param components the children
     * @return this row, for chaining
     */
    @Override
    public Row items(List<? extends Component> components) {
        for (Component c : components) {
            r_child(c);
        }
        return this;
    }

    /**
     * Renders a reactive list in a nested HBox without spacing; see
     * {@link #items(ForEachState, int)}.
     *
     * @param forEachState the item list and its component cache
     * @param <T>          item type
     * @param <C>          component type rendered per item
     * @return this row, for chaining
     * @throws IllegalStateException if items were already added from a state
     */
    @Override
    public <T, C extends Component > Row items(ForEachState<T, C> forEachState) {
        return items(forEachState, 0);
    }

    /**
     * Renders a reactive list in a nested HBox appended after the current children. On
     * every state change the nested box is cleared and refilled with the current
     * components (cached per item by the {@link ForEachState}).
     *
     * @param forEachState the item list and its component cache
     * @param <T>          item type
     * @param <C>          component type rendered per item
     * @param spacing      gap between items in px, not scaled
     * @return this row, for chaining
     * @throws IllegalStateException if items were already added from a state
     */
    public <T, C extends Component> Row items(ForEachState<T, C> forEachState, int spacing) {
        if (this.itemsHBox != null) {
            throw new IllegalStateException("items() só pode ser chamado uma vez por Row");
        }

        this.itemsHBox = new HBox(spacing);
        this.nodeInternal.getChildren().add(this.itemsHBox);

        List<C> componentes = forEachState.getComponents();
        for (C component : componentes) {
            this.itemsHBox.getChildren().add(component.getJavaFxNode());
        }

        forEachState.getState().subscribe(newItems -> {
            this.itemsHBox.getChildren().clear();
            List<C> novosComponentes = forEachState.getComponents();
            for (C component : novosComponentes) {
                this.itemsHBox.getChildren().add(component.getJavaFxNode());
            }
        });

        return this;
    }

    /**
     * Renders a reactive list in a nested HBox, optionally inside a horizontal-only
     * ScrollPane (scroll bar as needed, height fitted to the row) whose scroll events do
     * not leak to outer scroll panes. Refilled on every state change, without spacing.
     *
     * @param forEachState the item list and its component cache
     * @param <T>          item type
     * @param <C>          component type rendered per item
     * @param isScrollable {@code true} to scroll horizontally when the items overflow
     * @return this row, for chaining
     * @throws IllegalStateException if items were already added from a state
     */
    @Override
    public <T, C extends Component > Row items(ForEachState<T, C> forEachState, boolean isScrollable) {
        if (this.itemsHBox != null) {
            throw new IllegalStateException("items() só pode ser chamado uma vez por Row");
        }

        this.itemsHBox = new HBox();

        if (isScrollable) {
            ScrollPane scrollPane = new ScrollPane(this.itemsHBox);
            scrollPane.setFitToHeight(true);
            scrollPane.setFitToWidth(false);
            scrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
            scrollPane.setVbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
            megalodonte.components.Scroll.confineScrollEvents(scrollPane);

            // Se a Row deve ser estática e justa, remova o Hgrow ALWAYS:
            // HBox.setHgrow(scrollPane, Priority.ALWAYS);

            this.nodeInternal.getChildren().add(scrollPane);
        }

//        if (isScrollable) {
//            ScrollPane scrollPane = new ScrollPane(this.itemsHBox);
//            scrollPane.setFitToHeight(true);
//            scrollPane.setFitToWidth(false);
//            scrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
//            scrollPane.setVbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
//            HBox.setHgrow(scrollPane, Priority.ALWAYS);
//            this.nodeInternal.getChildren().add(scrollPane);
//        }
        else {
            this.nodeInternal.getChildren().add(this.itemsHBox);
        }

        List<C> componentes = forEachState.getComponents();
        for (C component : componentes) {
            this.itemsHBox.getChildren().add(component.getJavaFxNode());
        }

        forEachState.getState().subscribe(newItems -> {
            this.itemsHBox.getChildren().clear();
            List<C> novosComponentes = forEachState.getComponents();
            for (C component : novosComponentes) {
                this.itemsHBox.getChildren().add(component.getJavaFxNode());
            }
        });

        return this;
    }
}
