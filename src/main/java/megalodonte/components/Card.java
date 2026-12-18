package megalodonte.components;

import javafx.scene.layout.*;
import megalodonte.props.CardProps;
import megalodonte.base.components.Component;

/**
 * One-child surface with theme-aware styling.
 * <p>
 * Rendered as a JavaFX {@link VBox} holding the content's node. Surface color,
 * gradient, border, radius, padding and elevation are applied by
 * {@link CardProps}; this class only decides how the card and its child grow.
 * By default the card hugs its content's height and may widen when the parent
 * offers space.
 * </p>
 */
public class Card extends Component {
    private final VBox container;
    private CardProps cardProps;

    /**
     * Creates a card with the theme's default surface and sizing.
     *
     * @param content single child shown inside the card
     */
    public Card(Component content) {
        this(content, new CardProps());
    }

    /**
     * Creates a card with custom styling and size behavior.
     *
     * @param content single child shown inside the card; its node is added once
     * @param props   surface, border and size options (fixed or fill width and
     *                height); must not be {@code null}
     */
    public Card(Component content, CardProps props) {
        super(new VBox(), props);
        this.container = (VBox) node;
        this.cardProps = props;

        this.container.getChildren().add(content.getJavaFxNode());
        applySizeConstraints(props);
    }

    /**
     * Translates the props' size mode into JavaFX min/max sizes and grow priorities.
     * <p>
     * Width: <i>fill</i> lets the card grow without limit and asks an
     * {@code HBox} parent to give it the extra space; <i>fixed</i> pins min and
     * max to the preferred width set by the props; otherwise the card may grow
     * if the parent stretches it, without asking for space.
     * </p>
     * <p>
     * Height: <i>fixed</i> pins it to the preferred height; <i>fill</i> grows
     * and asks a {@code VBox} parent for the extra space; otherwise the card
     * hugs its content, refusing to be stretched by a {@code VBox} (no vgrow)
     * or by an {@code HBox} with {@code fillHeight} (min = max = preferred).
     * </p>
     * <p>
     * The grow priorities are static layout constraints that only take effect
     * when the direct parent is an {@code HBox} or {@code VBox}. The first child,
     * when it is a {@link Region}, always fills the card's width; it also grows
     * vertically in <i>fill</i> height mode and never otherwise.
     * </p>
     *
     * @param props size mode read once; later prop changes do not re-run this
     */
    private void applySizeConstraints(CardProps props) {
        boolean fillWidth = props.hasFillWidth();
        boolean fixedWidth = props.hasFixedWidth();
        boolean fixedHeight = props.hasFixedHeight();
        boolean fillHeight = props.hasFillHeight();

        if (fillWidth) {
            this.container.setMaxWidth(Double.MAX_VALUE);
            HBox.setHgrow(this.container, Priority.ALWAYS); // se o pai do Card for HBox
        } else if (fixedWidth) {
            this.container.setMinWidth(Region.USE_PREF_SIZE);
            this.container.setMaxWidth(Region.USE_PREF_SIZE);
        } else {
            this.container.setMaxWidth(Double.MAX_VALUE); // pode crescer se o pai oferecer espaço, sem forçar
        }

        if (fixedHeight) {
            this.container.setMinHeight(Region.USE_PREF_SIZE);
            this.container.setMaxHeight(Region.USE_PREF_SIZE);
        } else if (fillHeight) {
            this.container.setMaxHeight(Double.MAX_VALUE);
            VBox.setVgrow(this.container, Priority.ALWAYS); // se o pai do Card for VBox
        }else{
            container.setMaxHeight(Region.USE_PREF_SIZE);

            // 2. Impede que uma VBox pai force este Container a crescer verticalmente
            VBox.setVgrow(container, Priority.NEVER);

            // 3. Opcional: impede que uma HBox pai force o crescimento vertical
            // (Por padrão, HBox estica a altura dos filhos se fillHeight for true)
            // 3. SOLUÇÃO PARA HBOX: Garante que o componente mantenha sua altura preferida
            // Mesmo que a HBox pai esteja configurada para esticar (fillHeight = true)
            container.setMinHeight(Region.USE_PREF_SIZE);
        }
        // hug content (nem fixedHeight nem fillHeight): não precisa setar nada,
        // VBox já reporta altura = altura do conteúdo por padrão.

        if (!container.getChildren().isEmpty()
                && container.getChildren().get(0) instanceof Region child) {
            child.setMaxWidth(Double.MAX_VALUE); // reforço defensivo, VBox.fillWidth já faz isso na maioria dos casos
            if (fillHeight) {
                child.setMaxHeight(Double.MAX_VALUE);
                VBox.setVgrow(child, Priority.ALWAYS); // conteúdo absorve o espaço extra dentro do Card
            } else {
                // AJUSTE DEFENSIVO: Se o Card é "hug content", o filho também não pode forçar crescimento
                VBox.setVgrow(child, Priority.NEVER);
            }
        }
    }

    /**
     * Returns the styling options.
     *
     * @return the props given to the constructor
     */
    public CardProps props() {
        return cardProps;
    }
}
