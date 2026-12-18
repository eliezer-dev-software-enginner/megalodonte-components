package megalodonte.components;

import javafx.scene.Node;
import javafx.scene.Cursor;
import javafx.geometry.Bounds;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.Pane;
import javafx.scene.text.Text;
import javafx.scene.text.TextBoundsType;
import megalodonte.base.components.Component;
import megalodonte.base.components.Ref;

import java.util.List;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.function.Supplier;

/**
 * Moves a component within a canvas or creates a temporary drag preview.
 * <p>
 * Unlike {@link DragSource}, this does not use the platform drag-and-drop
 * gesture: it reacts to plain mouse press/drag/release events on the wrapped
 * node, which must be inside a {@link Pane} referenced by {@code dad}. The
 * wrapper does not create a new JavaFX node; it reuses the target's node, so
 * the handlers are installed directly on it. Two modes exist:
 * </p>
 * <ul>
 *   <li><b>preview</b> ({@link #Draggable(Component, Ref, Supplier)}): a new
 *   component from the supplier follows the pointer while the button is held
 *   and is removed on release; the target itself does not move;</li>
 *   <li><b>move</b> ({@link #Draggable(Component, Ref)}): the target is
 *   relocated, kept inside the parent's bounds and optionally snapped to its
 *   neighbors (see {@link #snapping(Supplier, SnapGuides, double)}).</li>
 * </ul>
 * <p>
 * All positions are in the parent pane's local px. Events arrive on the
 * JavaFX Application Thread.
 * </p>
 */
public class Draggable extends Component {
    /** Preview component shown during a drag in preview mode; {@code null} when idle. */
    private Component visualTempComponent;
    private final Ref<Component> dad;
    private Consumer<MouseEvent> onMouseDragging = ignored-> {};
    private Consumer<MouseEvent> onMousePressed = ignored-> {};
    private Consumer<MouseEvent> onMouseReleased = ignored-> {};
    private BiConsumer<Double, Double> onPositionChanged = (x, y) -> {};
    private Supplier<List<Node>> snapNeighbors = List::of;
    private SnapGuides snapGuides;
    private double snapThreshold = DragSnap.SNAP_THRESHOLD;

    //diferencas
    /**
     * Pointer position inside the node's visual box at press time, in px. Keeping
     * it constant while dragging makes the node move with the pointer instead of
     * jumping so its corner sits under the cursor.
     */
    private double offsetX, offsetY;

    /**
     * Cria um arrastável que exibe um componente visual temporário durante o arraste.
     * O componente temporário é inserido no contêiner ao pressionar o mouse e removido
     * quando o botão é solto.
     *
     * @param currentTarget componente que recebe os eventos do mouse
     * @param dad referência do contêiner que receberá o componente temporário
     * @param supplyComponent fábrica do componente visual temporário
     *
     * <p>The preview's top-left corner is placed at the pointer (no offset), so it
     * appears to the lower right of the cursor. Any mouse button starts it. In
     * this mode the {@link #setOnMousePressed(Consumer)} callback is never
     * called and snapping does not apply. The handlers use
     * {@code setOnMouse*}, replacing handlers previously set on the node.</p>
     */
    public Draggable(Component currentTarget, Ref<Component> dad, Supplier<Component> supplyComponent) {
        super(currentTarget.getJavaFxNode());
        this.dad = dad;

        super.node.setOnMousePressed(ev->{
            final var dad_ = (Pane) dad.current().getJavaFxNode();

            var componentSpawned = supplyComponent.get();
            this.visualTempComponent = componentSpawned;

            var local = dad_.sceneToLocal(ev.getSceneX(), ev.getSceneY());
            componentSpawned.getJavaFxNode().relocate(local.getX(), local.getY());

            dad_.getChildren().add(componentSpawned.getJavaFxNode());
        });

        super.node.setOnMouseDragged(ev->{
            if (visualTempComponent == null) return;
            var local = ((Pane) dad.current().getJavaFxNode()).sceneToLocal(ev.getSceneX(), ev.getSceneY());
            visualTempComponent.getJavaFxNode().relocate(local.getX(), local.getY());

            onMouseDragging.accept(ev);
        });

        super.node.setOnMouseReleased(ev->{
            final var dad_ = (Pane) dad.current().getJavaFxNode();
            if (visualTempComponent != null) {
                dad_.getChildren().remove(visualTempComponent.getJavaFxNode());
                visualTempComponent = null;
            }

            onMouseReleased.accept(ev);
        });
    }

    /**
     * Cria um arrastável que movimenta o próprio componente dentro dos limites do pai.
     * Para textos, considera apenas os limites visuais dos glifos, permitindo encostar
     * o conteúdo na borda sem deixá-lo sair do contêiner.
     *
     * @param currentTarget componente que será reposicionado
     * @param dad referência do contêiner que limita a movimentação
     *
     * <p>The handlers are event filters, so they run before handlers of the node
     * and its children and coexist with them. Holding Alt while dragging
     * disables snapping for that event. The parent is read from {@code dad} on
     * every event, so the reference may be set after construction.</p>
     */
    public Draggable(Component currentTarget, Ref<Component> dad) {
        super(currentTarget.getJavaFxNode());
        this.dad = dad;
        node.setCursor(Cursor.HAND);

        // Textos com wrappingWidth ocupam uma caixa maior que os glifos visíveis.
        // Os limites visuais permitem encostar o conteúdo na borda sem fazê-lo sair.
        if (node instanceof Text text) {
            text.setBoundsType(TextBoundsType.VISUAL);
        }

        super.node.addEventFilter(MouseEvent.MOUSE_PRESSED, ev->{
            Node currentNode = currentTarget.getJavaFxNode();
            final var dad_ = (Pane) dad.current().getJavaFxNode();
            var local = dad_.sceneToLocal(ev.getSceneX(), ev.getSceneY());

            //cursor atual dentro do canva - posicoes x e y do componente
            // layoutX + minX is the visual left edge: for a Text with VISUAL bounds
            // minX may be a few px, so it is added to measure from the glyphs.
            Bounds bounds = currentNode.getLayoutBounds();
            offsetX = local.getX() - (currentNode.getLayoutX() + bounds.getMinX());
            offsetY = local.getY() - (currentNode.getLayoutY() + bounds.getMinY());

            onMousePressed.accept(ev);
        });

        super.node.addEventFilter(MouseEvent.MOUSE_DRAGGED, ev->{
            Node currentNode = currentTarget.getJavaFxNode();
            final var dad_ = (Pane) dad.current().getJavaFxNode();
            var local = dad_.sceneToLocal(ev.getSceneX(), ev.getSceneY());

            relocateWithinParent(
                    currentNode,
                    dad_,
                    local.getX() - offsetX,
                    local.getY() - offsetY,
                    ev.isAltDown()
            );

            onMouseDragging.accept(ev);
        });

        super.node.addEventFilter(MouseEvent.MOUSE_RELEASED, ev->{
            if (snapGuides != null) snapGuides.clear();
            onMouseReleased.accept(ev);
        });
    }

    /**
     * Define a ação executada quando o botão do mouse é pressionado sobre o nó.
     * <p>
     * Only used in move mode, after the drag offset has been recorded. The
     * event is passed as received by the filter, before the node's own handlers.
     * </p>
     *
     * @param onMousePressed ação que recebe o evento de mouse pressionado
     * @return esta instância para permitir encadeamento
     */
    public Draggable setOnMousePressed(Consumer<MouseEvent> onMousePressed){
        this.onMousePressed = onMousePressed;
        return this;
    }


    /**
     * Define a ação executada durante cada evento de arraste.
     *
     * @param onMouseDragging ação que recebe o evento de mouse atual
     * @return esta instância para permitir encadeamento
     */
    public Draggable setOnMouseDragging(Consumer<MouseEvent> onMouseDragging){
        this.onMouseDragging = onMouseDragging;
        return this;
    }

    /**
     * Define a ação executada quando o botão do mouse é solto.
     *
     * @param onMouseReleased ação que recebe o evento de mouse liberado
     * @return esta instância para permitir encadeamento
     */
    public Draggable setOnMouseReleases(Consumer<MouseEvent> onMouseReleased){
        this.onMouseReleased = onMouseReleased;
        return this;
    }

    /**
     * Define a ação que recebe a posição efetiva do canto superior esquerdo após a
     * aplicação dos limites durante o arraste. Registrar a ação não altera
     * coordenadas persistidas, mesmo quando o contêiner já está dimensionado.
     *
     * @param onPositionChanged ação que recebe as coordenadas {@code x} e {@code y}
     * @return esta instância para permitir encadeamento
     */
    public Draggable setOnPositionChanged(BiConsumer<Double, Double> onPositionChanged) {
        this.onPositionChanged = onPositionChanged;
        return this;
    }

    /**
     * Enables transient edge and center alignment against the other canvas elements.
     * The supplier is evaluated during each drag so added and removed elements are respected.
     *
     * @param neighbors current neighboring nodes, excluding this draggable node
     * @param guides overlay used only while dragging
     * @param threshold maximum alignment distance in canvas pixels
     * @return this draggable for chaining
     * @throws IllegalArgumentException when {@code threshold} is negative or not finite
     * @throws NullPointerException     when {@code neighbors} or {@code guides} is {@code null}
     */
    public Draggable snapping(Supplier<List<Node>> neighbors, SnapGuides guides, double threshold) {
        if (!Double.isFinite(threshold) || threshold < 0)
            throw new IllegalArgumentException("Invalid snap threshold");
        snapNeighbors = java.util.Objects.requireNonNull(neighbors);
        snapGuides = java.util.Objects.requireNonNull(guides);
        snapThreshold = threshold;
        return this;
    }

    /**
     * Enables snapping with the library's default threshold of four pixels.
     *
     * @param neighbors current neighboring nodes
     * @param guides transient overlay on the same canvas
     * @return this draggable for chaining
     * @throws NullPointerException when {@code neighbors} or {@code guides} is {@code null}
     */
    public Draggable snapping(Supplier<List<Node>> neighbors, SnapGuides guides) {
        return snapping(neighbors, guides, DragSnap.SNAP_THRESHOLD);
    }

    /**
     * Limita a posição solicitada à área disponível no pai, reposiciona o nó e
     * notifica a posição efetivamente aplicada.
     *
     * @param currentNode nó que será reposicionado
     * @param parent contêiner que define os limites horizontal e vertical
     * @param requestedX posição horizontal solicitada, antes da aplicação dos limites
     * @param requestedY posição vertical solicitada, antes da aplicação dos limites
     * @param altDown se verdadeiro, ignora o encaixe e remove as guias
     *
     * <p>Snapping runs after clamping and only against visible siblings in the
     * same parent; {@link DragSnap} refuses snaps that would leave
     * {@code [0, maxX]} x {@code [0, maxY]}, so the result stays inside the parent.
     * Neighbor boxes use parent bounds (with transforms) while the moving box
     * uses layout bounds (without), which differ only for transformed nodes.</p>
     */
    private void relocateWithinParent(Node currentNode, Pane parent, double requestedX, double requestedY,
                                      boolean altDown) {
        Bounds bounds = currentNode.getLayoutBounds();
        // Before the parent is laid out its size is 0, so max(0, ...) pins the node at 0.
        double maxX = Math.max(0, parent.getWidth() - bounds.getWidth());
        double maxY = Math.max(0, parent.getHeight() - bounds.getHeight());

        // Mantém x entre a borda esquerda (0) e o último ponto em que o nó ainda cabe.
        // Exemplo: pai com 500 px e nó com 100 px permitem x de 0 até 400 px.
        double x = Math.max(0, Math.min(requestedX, maxX));

        // Mantém y entre a borda superior (0) e o último ponto em que o nó ainda cabe.
        // Exemplo: pai com 700 px e nó com 50 px permitem y de 0 até 650 px.
        double y = Math.max(0, Math.min(requestedY, maxY));
        if (snapGuides != null) {
            if (altDown) snapGuides.clear();
            else {
                // Bounds are measured in the same parent coordinates as the drag.
                List<DragSnap.Rect> neighbors = snapNeighbors.get().stream()
                        .filter(other -> other != currentNode && other.isVisible() && other.getParent() == parent)
                        .map(other -> {
                            Bounds box = other.getBoundsInParent();
                            return new DragSnap.Rect(box.getMinX(), box.getMinY(),
                                    box.getWidth(), box.getHeight());
                        }).toList();
                DragSnap.Result snap = DragSnap.snapToNearest(
                        new DragSnap.Rect(x, y, bounds.getWidth(), bounds.getHeight()),
                        neighbors, snapThreshold, maxX, maxY);
                x = snap.x();
                y = snap.y();
                snapGuides.show(snap);
            }
        }
        currentNode.relocate(x, y);
        onPositionChanged.accept(x, y);
    }
}
