package megalodonte.components;
import megalodonte.base.components.Component;
/**
 * Wraps text in a JavaFX {@link javafx.scene.text.TextFlow}, so long text breaks
 * into lines at the width given by the parent layout instead of overflowing like a
 * bare {@code Text} node.
 *
 * <p>The flow holds exactly one child, set at construction; no props are applied.</p>
 */
public class TextFlow extends Component {
    private final javafx.scene.text.TextFlow container;

    /**
     * Use another constructor
     *
     * <p>Accepts any component, but a {@code TextFlow} only wraps
     * {@code javafx.scene.text.Text} children; other nodes are laid out as single
     * inline boxes.</p>
     *
     * @param content component placed inside the flow
     * @deprecated use {@link #TextFlow(Text)}, which only accepts text
     */
    @Deprecated(forRemoval = true)
    public TextFlow(Component content) {
        super((new javafx.scene.text.TextFlow()), null);
        
        this.container = (javafx.scene.text.TextFlow) node;
        //setupContainerBehavior();
        
        // Adicionar conteúdo
        this.container.getChildren().add(content.getJavaFxNode());
    }

    /**
     * Creates a flow containing the node of {@code textComponent}.
     *
     * @param textComponent text to wrap
     */
    public TextFlow(Text textComponent) {
        super((new javafx.scene.text.TextFlow()), null);

        this.container = (javafx.scene.text.TextFlow) node;
        //setupContainerBehavior();

        // Adicionar conteúdo
        this.container.getChildren().add(textComponent.getJavaFxNode());
    }

//    private void setupContainerBehavior() {
//        // Impedir crescimento automático do Region
//        container.setMaxSize(Region.USE_PREF_SIZE, Region.USE_PREF_SIZE);
//
//        // Tornar clicável
//        container.setPickOnBounds(true);
//    }

}