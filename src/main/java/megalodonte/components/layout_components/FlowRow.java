package megalodonte.components.layout_components;

import javafx.animation.Animation;
import javafx.scene.Node;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.Region;
import megalodonte.base.state.ForEachState;
import megalodonte.base.components.Component;
import megalodonte.props.FlowRowProps;
import megalodonte.props.Props;

import java.util.ArrayList;
import java.util.List;

/**
 * Lays children out left to right and wraps them onto new lines when the width runs
 * out, backed by a JavaFX {@link FlowPane} styled by {@link FlowRowProps}.
 * <p>
 * By default the height is capped at the preferred height, so a VBox parent does not
 * stretch it. Reactive items can be added directly to the pane (wrapping together
 * with the static children) or in a nested, optionally scrollable pane.
 */
public class FlowRow extends Component implements LayoutComponent {
    private final FlowPane nodeInternal;
    // Nodes this class added for a ForEachState, kept apart from static children so a
    // reconcile only touches them; one list per target pane.
    private final List<Node> reactiveItemNodes = new ArrayList<>();
    private final List<Node> scrollableReactiveItemNodes = new ArrayList<>();
    private FlowPane itemsFlowPane = null;
    private Component.Transition transition;

    /** Creates a flow row with default props (theme padding, no gap). */
    public FlowRow() {
        this(new FlowRowProps());
    }

    /**
     * Creates a flow row and applies the props to its {@link FlowPane}.
     *
     * @param props layout options; applied immediately and on every theme change
     */
    public FlowRow(FlowRowProps props) {
        super(new FlowPane(), props);
        this.nodeInternal = (FlowPane) this.node;
        nodeInternal.setMaxHeight(Region.USE_PREF_SIZE);
    }

    /**
     * Appends one static child.
     *
     * @param component the child
     * @return this flow row, for chaining
     */
    public FlowRow r_child(Component component) {
        this.nodeInternal.getChildren().add(component.getJavaFxNode());
        return this;
    }

    /**
     * Anima a entrada/saída de itens quando o ForEachState reativo (items(ForEachState))
     * adiciona ou remove cards — sem isso, o card só aparece/some instantaneamente
     * ("pop" seco). Use as animações prontas de {@link megalodonte.base.Animations},
     * ex: .withTransition(Animations::fadeScale).
     * Must be set before {@code items(ForEachState)} for the initial items to animate.
     *
     * @param transition creates the enter/exit animation; {@code null} disables it
     * @return this flow row, for chaining
     */
    public FlowRow withTransition(Component.Transition transition) {
        this.transition = transition;
        return this;
    }

    /**
     * Always returns {@code null}: the props are applied in the constructor but not kept
     * by this class.
     *
     * @return {@code null}
     */
    @Override
    public Props props() {
        return null;
    }

    /**
     * Appends static children in order.
     *
     * @param components the children
     * @return this flow row, for chaining
     */
    @Override
    public FlowRow children(Component... components) {
        for (Component c : components) {
            r_child(c);
        }
        return this;
    }

    /**
     * Appends a plain (non-reactive) list of children.
     *
     * @param components the children
     * @return this flow row, for chaining
     */
    @Override
    public FlowRow items(List<? extends Component> components) {
        for (Component c : components) {
            r_child(c);
        }
        return this;
    }

    /**
     * Adds the reactive items as direct children of this pane, so they wrap together with
     * the static children, and keeps them in sync with the state: on each change only the
     * nodes that entered or left are added or removed (animated with the transition, if set).
     *
     * @param forEachState the item list and its component cache
     * @param <T>          item type
     * @param <C>          component type rendered per item
     * @return this flow row, for chaining
     */
    @Override
    public <T, C extends Component> FlowRow items(ForEachState<T, C> forEachState) {
        reconcileReactiveItems(nodeInternal, reactiveItemNodes, forEachState.getComponents());

        forEachState.getState().subscribe(newItems ->
                reconcileReactiveItems(nodeInternal, reactiveItemNodes, forEachState.getComponents()));

        return this;
    }

    /**
     * Reconcilia os filhos reativos de um FlowPane por identidade de Node em vez de
     * limpar tudo e recriar: só os itens que realmente entraram/saíram da lista são
     * adicionados/removidos (e animados, se houver transition setada); itens que
     * continuam presentes ficam intocados. Preserva filhos estáticos adicionados via
     * children()/r_child() e continuam sendo filhos diretos do pane (sem sub-pane
     * aninhado), pra não quebrar o wrap real entre eles e o restante do conteúdo.
     * <p>
     * New items are appended at the end, so a reorder of surviving items is not
     * reflected in the pane. A removed node stays in the pane until its exit animation
     * finishes.
     *
     * @param pane          the pane that holds the reactive nodes
     * @param tracked       the nodes previously added by this method; updated in place
     * @param newComponents the current components of the state, in order
     */
    private void reconcileReactiveItems(FlowPane pane, List<Node> tracked, List<? extends Component> newComponents) {
        List<Node> newNodes = new ArrayList<>(newComponents.size());
        for (Component c : newComponents) {
            newNodes.add(c.getJavaFxNode());
        }

        List<Node> removed = new ArrayList<>(tracked);
        removed.removeAll(newNodes);
        for (Node n : removed) {
            tracked.remove(n);
            if (transition != null) {
                Animation anim = transition.play(Component.CreateFromJavaFxNode(n), false);
                if (anim != null) {
                    anim.setOnFinished(e -> pane.getChildren().remove(n));
                    anim.play();
                    continue;
                }
            }
            pane.getChildren().remove(n);
        }

        for (Component c : newComponents) {
            Node n = c.getJavaFxNode();
            if (tracked.contains(n)) continue;

            tracked.add(n);
            pane.getChildren().add(n);
            playEntering(c);
        }
    }

    /**
     * Toca a animação de entrada só quando o node já estiver numa Scene viva.
     * render() roda inteiro antes da árvore ser anexada à Stage (ver Router), então
     * tocar a animação na hora — nesse momento sem Scene — faz ela rodar e terminar
     * em segundo plano antes da tela aparecer, e o usuário nunca vê nada.
     *
     * @param c the component that just entered
     */
    private void playEntering(Component c) {
        if (transition == null) return;

        Node n = c.getJavaFxNode();
        if (n.getScene() != null) {
            Animation anim = transition.play(c, true);
            if (anim != null) anim.play();
            return;
        }

        n.sceneProperty().addListener(new javafx.beans.value.ChangeListener<>() {
            /**
             * Plays the entering animation on the first non-null scene, then unregisters itself.
             *
             * @param obs      the scene property
             * @param oldScene the previous scene
             * @param newScene the new scene; {@code null} is ignored
             */
            @Override
            public void changed(javafx.beans.value.ObservableValue<? extends javafx.scene.Scene> obs,
                                 javafx.scene.Scene oldScene, javafx.scene.Scene newScene) {
                if (newScene == null) return;
                n.sceneProperty().removeListener(this);
                Animation anim = transition.play(c, true);
                if (anim != null) anim.play();
            }
        });
    }

    /**
     * Adds the reactive items inside a nested FlowPane (wrapped in a vertical ScrollPane
     * when {@code isScrollable}) and keeps them in sync like {@link #items(ForEachState)}.
     * The nested pane copies the current gaps of this pane, so call it after the props
     * were applied; later gap changes are not propagated.
     *
     * @param forEachState the item list and its component cache
     * @param <T>          item type
     * @param <C>          component type rendered per item
     * @param isScrollable {@code true} to scroll vertically when the items exceed the height
     * @return this flow row, for chaining
     * @throws IllegalStateException if called more than once on the same FlowRow
     */
    @Override
    public <T, C extends Component> FlowRow items(ForEachState<T, C> forEachState, boolean isScrollable) {
        if (this.itemsFlowPane != null) {
            throw new IllegalStateException("items() só pode ser chamado uma vez por FlowRow");
        }

        this.itemsFlowPane = new FlowPane();
        itemsFlowPane.setHgap(nodeInternal.getHgap());
        itemsFlowPane.setVgap(nodeInternal.getVgap());
        itemsFlowPane.setMaxWidth(Double.MAX_VALUE);
        itemsFlowPane.prefWrapLengthProperty().bind(itemsFlowPane.widthProperty());

        if (isScrollable) {
            ScrollPane scrollPane = new ScrollPane(itemsFlowPane);
            scrollPane.setFitToWidth(true);
            scrollPane.setFitToHeight(false);
            scrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
            scrollPane.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
            megalodonte.components.Scroll.confineScrollEvents(scrollPane);
            this.nodeInternal.getChildren().add(scrollPane);
        } else {
            this.nodeInternal.getChildren().add(itemsFlowPane);
        }

        reconcileReactiveItems(itemsFlowPane, scrollableReactiveItemNodes, forEachState.getComponents());

        forEachState.getState().subscribe(newItems ->
                reconcileReactiveItems(itemsFlowPane, scrollableReactiveItemNodes, forEachState.getComponents()));

        return this;
    }
}