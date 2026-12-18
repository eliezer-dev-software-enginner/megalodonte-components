package megalodonte.components.layout_components;

import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import megalodonte.base.components.Component;
import megalodonte.components.SpacerVertical;
import megalodonte.props.ContainerProps;

/**
 * A vertical box ({@link VBox}) styled by {@link ContainerProps}, typically used for
 * a background, padding or a size limit around content.
 * <p>
 * By default it hugs its content vertically: min and max height are pinned to the
 * preferred height and a VBox parent never stretches it, unless
 * {@code ContainerProps.fillHeight()} was set before construction.
 */
public class Container extends Component {
    private final VBox container;
    // Never assigned: Container has no reactive items API.
    private VBox itemsVBox = null;
    private final ContainerProps containerProps;

    /** Creates a container with default props (theme padding, transparent background). */
    public Container(){
        this(new ContainerProps());
    }

    /**
     * Creates a container and applies the props immediately.
     *
     * @param props layout and background options
     */
    public Container(ContainerProps props){
        this(props, true);
    }

    /**
     * Creates the container and optionally applies the props; the hug-height default is
     * set here in both cases, from {@code fillHeight} as it is at construction time.
     *
     * @param props            layout and background options; also returned by {@link #props()}
     * @param applyImmediately {@code true} to apply the props to the VBox now (and on every
     *                         theme change); with {@code false} they are stored but never
     *                         applied by this class
     */
    public Container(ContainerProps props, boolean applyImmediately){
        super(new VBox(), applyImmediately ? props : null);
        this.props = props;
        this.container = (VBox) this.node;
        this.containerProps = props;

        // Por padrão, o Container "abraça" o conteúdo (não cresce além da altura
        // preferida dos filhos, nem aceita esticar se o pai oferecer mais espaço).
        // Quando fillHeight() foi pedido nas props, ContainerProps.applyTheme já
        // configurou o oposto (Vgrow ALWAYS + maxHeight ilimitado) — não pisamos
        // nisso aqui.
        if (!containerProps.hasFillHeight()) {
            container.setMaxHeight(Region.USE_PREF_SIZE);
            VBox.setVgrow(container, Priority.NEVER);
            container.setMinHeight(Region.USE_PREF_SIZE);
        }
    }

    /**
     * Appends one child. A {@link SpacerVertical} without a percentage gets
     * {@code VBox.setVgrow(ALWAYS)}; the container itself is kept at {@code Vgrow NEVER}
     * unless it fills the height.
     *
     * @param component the child
     * @return this container, for chaining
     */
    public Container c_child(Component component){
        this.container.getChildren().add(component.getJavaFxNode());

        if (component instanceof SpacerVertical c) {
            if (!c.hasPercent()) VBox.setVgrow(c.getJavaFxNode(), Priority.ALWAYS);
        }

        // Reforça o "não cresce" a cada filho adicionado — mas só quando fillHeight()
        // não foi pedido, senão isso desfaria o Vgrow ALWAYS aplicado nas props.
        if (!containerProps.hasFillHeight()) {
            VBox.setVgrow(this.container, Priority.NEVER);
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
     * Returns the props given to the constructor.
     *
     * @return the container props
     */
    public ContainerProps props() {
        return containerProps;
    }

    /**
     * Appends children in order; see {@link #c_child(Component)}.
     *
     * @param components the children
     * @return this container, for chaining
     */
    public Container children(Component... components) {
        for (Component c : components) {
            c_child(c);
        }
        return this;
    }
}
