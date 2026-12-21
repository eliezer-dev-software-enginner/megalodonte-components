package megalodonte.components;

import javafx.scene.Cursor;
import javafx.scene.control.Label;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.Priority;
import javafx.scene.shape.Line;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Polygon;
import javafx.scene.shape.Rectangle;
import javafx.scene.input.DataFormat;
import javafx.scene.input.TransferMode;
import megalodonte.base.components.Component;
import megalodonte.base.theme.ThemeInterface;
import megalodonte.base.theme.ThemeManager;

import java.util.List;
import java.util.function.Consumer;

/**
 * Theme-aware diagram surface with independently positioned and connected nodes.
 * <p>
 * Rendered as a clipped JavaFX {@link Pane} that grows in an {@code HBox}
 * (preferred size 640 x 440 px). The canvas does not own the model: the caller
 * passes nodes and edges to {@link #show(List, List)} and reacts to the
 * callbacks (select, move, drop, connect) by updating its model and calling
 * {@code show} again. Every redraw removes and recreates all JavaFX shapes.
 * </p>
 * <p>
 * Two coordinate systems are used. <i>Model</i> coordinates are the
 * {@code x}/{@code y} stored in {@link Node}; <i>view</i> coordinates are
 * pixels on the pane. They differ by the pan offset: {@code view = model + pan}.
 * Dragging the empty background pans the view; every callback reports model
 * coordinates, so panning never changes the caller's data. Each node is a
 * 150 x 80 px card with an input handle in the middle of its left edge and an
 * output handle in the middle of its right edge; edges go from the output of
 * one card to the input of another. The canvas redraws itself whenever the
 * theme changes. Use it on the JavaFX Application Thread.
 * </p>
 */
public final class DiagramCanvas extends Component {
    /**
     * A card on the diagram.
     *
     * @param id            unique identifier used by edges and callbacks
     * @param title         main text, wrapped inside the card
     * @param kind          small caption above the title (for example the component type)
     * @param x             left edge in model px
     * @param y             top edge in model px
     * @param acceptsInput  whether the card has an input handle and can be connected to
     * @param acceptsOutput whether the card has an output handle and can start connections
     */
    public record Node(String id, String title, String kind, double x, double y,
                       boolean acceptsInput, boolean acceptsOutput) {
        /**
         * Creates a card that has both an input and an output handle.
         *
         * @param id    unique identifier
         * @param title main text
         * @param kind  caption above the title
         * @param x     left edge in model px
         * @param y     top edge in model px
         */
        public Node(String id, String title, String kind, double x, double y) {
            this(id, title, kind, x, y, true, true);
        }
    }
    /**
     * A directed connection from the output of one card to the input of another.
     *
     * @param id   identifier reported by {@link #onEdgeSelect(Consumer)}
     * @param from id of the source card
     * @param to   id of the target card
     * @param kind {@code "IF"} draws a dotted line, {@code "ELSE"} a dashed
     *             line, anything else a solid line
     */
    public record Edge(String id, String from, String to, String kind) {
        /**
         * Creates an edge whose id is {@code from + "->" + to}, so there can be
         * only one edge per ordered pair of cards.
         *
         * @param from id of the source card
         * @param to   id of the target card
         * @param kind line style, see {@link Edge}
         */
        public Edge(String from, String to, String kind) { this(from + "->" + to, from, to, kind); }
    }
    /**
     * A card dragged to a new position.
     *
     * @param id card id
     * @param x  new left edge in model px
     * @param y  new top edge in model px
     */
    public record Move(String id, double x, double y) { }
    /**
     * A palette entry dropped on the canvas.
     *
     * @param type component type carried by the {@link DiagramPaletteItem}
     * @param x    drop point in model px (the pointer, not a card corner)
     * @param y    drop point in model px
     */
    public record Drop(String type, double x, double y) { }
    /**
     * A connection drawn by dragging from an output handle to an input handle.
     *
     * @param from id of the card whose output was dragged
     * @param to   id of the card whose input received it
     */
    public record Connection(String from, String to) { }
    /** Drag-and-drop format shared with {@link DiagramPaletteItem}; the content is the component type. */
    static final DataFormat COMPONENT_TYPE = new DataFormat("application/x-megalodonte-diagram-component");

    /** Card width in px; also the x offset of the output handle. */
    private static final double WIDTH = 150;
    /** Card height in px; handles and edges attach at half of it. */
    private static final double HEIGHT = 80;
    private final Pane surface;
    private List<Node> nodes = List.of();
    private List<Edge> edges = List.of();
    private String selectedId;
    private Consumer<String> onSelect = ignored -> { };
    private Consumer<String> onEdgeSelect = ignored -> { };
    private Consumer<Move> onMove = ignored -> { };
    private Consumer<Drop> onDrop = ignored -> { };
    private Consumer<Connection> onConnect = ignored -> { };
    /** Pan offset in px added to model coordinates to get view coordinates. */
    private double panX;
    private double panY;
    /** Pointer position at the previous pan event, in scene px. */
    private double lastSceneX;
    private double lastSceneY;

    /**
     * Creates an empty canvas and wires panning, palette drops and theme redraws.
     * <p>
     * A clip bound to the pane size hides cards panned outside the visible
     * area. Background panning reacts only when the primary button is pressed
     * on the pane itself (not on a card or handle). The theme subscription
     * draws immediately and stays registered for the lifetime of the theme state.
     * </p>
     */
    public DiagramCanvas() {
        super(new Pane(), null);
        surface = (Pane) getJavaFxNode();
        surface.setMinSize(0, 0);
        surface.setPrefSize(640, 440);
        surface.setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE);
        HBox.setHgrow(surface, Priority.ALWAYS);
        Rectangle clip = new Rectangle();
        clip.widthProperty().bind(surface.widthProperty());
        clip.heightProperty().bind(surface.heightProperty());
        surface.setClip(clip);
        surface.setCursor(Cursor.OPEN_HAND);
        surface.setOnMousePressed(event -> {
            if (event.getTarget() != surface || !event.isPrimaryButtonDown()) return;
            lastSceneX = event.getSceneX(); lastSceneY = event.getSceneY();
            surface.setCursor(Cursor.CLOSED_HAND);
        });
        surface.setOnMouseDragged(event -> {
            if (event.getTarget() != surface || !event.isPrimaryButtonDown()) return;
            // Pan by the pointer movement since the previous event; scene deltas
            // equal pane deltas because the pane is not scaled.
            double dx = event.getSceneX() - lastSceneX, dy = event.getSceneY() - lastSceneY;
            panX += dx; panY += dy;
            lastSceneX = event.getSceneX(); lastSceneY = event.getSceneY();
            draw();
        });
        surface.setOnMouseReleased(event -> surface.setCursor(Cursor.OPEN_HAND));
        surface.setOnDragOver(event -> {
            if (event.getDragboard().hasContent(COMPONENT_TYPE)) event.acceptTransferModes(TransferMode.COPY);
            event.consume();
        });
        surface.setOnDragDropped(event -> {
            Object type = event.getDragboard().getContent(COMPONENT_TYPE);
            boolean accepted = type instanceof String && !((String) type).isBlank();
            if (accepted) {
                // Convert the drop point to view px, then subtract the pan to report model px.
                var point = surface.sceneToLocal(event.getSceneX(), event.getSceneY());
                onDrop.accept(new Drop((String) type, point.getX() - panX, point.getY() - panY));
            }
            event.setDropCompleted(accepted);
            event.consume();
        });
        ThemeManager.state().subscribe(theme -> { if (theme != null) draw(); });
    }

    /**
     * Sets the action run when a card is clicked without being moved; the card
     * is already highlighted when it runs.
     *
     * @param callback receives the card id; must not be {@code null}
     * @return this component, for chaining
     */
    public DiagramCanvas onSelect(Consumer<String> callback) { onSelect = callback; return this; }
    /**
     * Sets the action run when an edge or its arrow head is clicked. The edge
     * is not highlighted by the canvas.
     *
     * @param callback receives the edge id; must not be {@code null}
     * @return this component, for chaining
     */
    public DiagramCanvas onEdgeSelect(Consumer<String> callback) { onEdgeSelect = callback; return this; }
    /**
     * Sets the action run when a card is released more than 1 px away from
     * where it was pressed. The canvas does not redraw: edges keep pointing to
     * the old position until the caller updates its model and calls {@link #show(List, List)}.
     *
     * @param callback receives the card id and its new top-left corner in model px; must not be {@code null}
     * @return this component, for chaining
     */
    public DiagramCanvas onMove(Consumer<Move> callback) { onMove = callback; return this; }
    /**
     * Sets the action run when a {@link DiagramPaletteItem} is dropped on the canvas.
     *
     * @param callback receives the component type and the drop point in model px; must not be {@code null}
     * @return this component, for chaining
     */
    public DiagramCanvas onDrop(Consumer<Drop> callback) { onDrop = callback; return this; }
    /**
     * Sets the action run when an output handle is dragged onto another card's input.
     * The canvas does not add the edge itself.
     *
     * @param callback receives the source and target card ids; must not be {@code null}
     * @return this component, for chaining
     */
    public DiagramCanvas onConnect(Consumer<Connection> callback) { onConnect = callback; return this; }
    /**
     * Replaces the diagram content and redraws it with the current pan and selection.
     *
     * @param nodes cards, copied; drawn in order, so later cards are on top
     * @param edges connections, copied; edges whose ends are missing are skipped
     * @throws NullPointerException when a list or one of its elements is {@code null}
     */
    public void show(List<Node> nodes, List<Edge> edges) {
        this.nodes = List.copyOf(nodes); this.edges = List.copyOf(edges); draw();
    }
    /**
     * Highlights one card with a thicker border, without calling {@link #onSelect(Consumer)}.
     *
     * @param id card to highlight, or {@code null} to clear the highlight
     */
    public void select(String id) { selectedId = id; draw(); }
    /** Moves the view back to the origin, so model and view coordinates match again. */
    public void resetView() { panX = 0; panY = 0; draw(); }

    /**
     * Rebuilds every shape from the stored model, pan and theme.
     * <p>
     * Edges are drawn first so cards cover their ends. Each edge is a line from
     * the middle of the source card's right edge to the middle of the target
     * card's left edge, with a 9 x 10 px arrow head pointing right at the target
     * (it assumes edges go left to right). A transparent 16 px wide copy of the
     * line sits on top as an easier click target. Each card then gets its kind
     * caption at (12, 9), its title at (12, 29) wrapped to 126 px, and a 2 px
     * primary border (3 px when selected).
     * </p>
     * <p>
     * Card drag: the press stores the pointer offset inside the card and the
     * start position; drags move the card so that offset stays under the
     * pointer, and the handles follow because they are bound to the card
     * position. On release, a movement over 1 px on either axis is a move,
     * reported in model px; otherwise it is a click that selects the card.
     * Does nothing when no theme is set.
     * </p>
     */
    private void draw() {
        surface.getChildren().clear();
        ThemeInterface theme = ThemeManager.theme();
        if (theme == null) return;
        surface.setStyle("-fx-background-color: " + theme.colors().background() + ";");
        for (var edge : edges) {
            Node from = nodes.stream().filter(node -> node.id().equals(edge.from())).findFirst().orElse(null);
            Node to = nodes.stream().filter(node -> node.id().equals(edge.to())).findFirst().orElse(null);
            if (from == null || to == null) continue;
            // From the output handle (right edge, half height) to the input handle (left edge, half height).
            double x1 = from.x() + WIDTH + panX, y1 = from.y() + HEIGHT / 2 + panY;
            double x2 = to.x() + panX, y2 = to.y() + HEIGHT / 2 + panY;
            Line line = new Line(x1, y1, x2, y2);
            line.setStroke(javafx.scene.paint.Color.web(theme.colors().primary()));
            line.setStrokeWidth(2);
            if ("IF".equals(edge.kind())) line.getStrokeDashArray().setAll(2d, 4d);
            if ("ELSE".equals(edge.kind())) line.getStrokeDashArray().setAll(10d, 5d);
            // Fixed right-pointing triangle: tip at the input, base 9 px to the left, 10 px tall.
            Polygon arrow = new Polygon(x2, y2, x2 - 9, y2 - 5, x2 - 9, y2 + 5);
            arrow.setFill(javafx.scene.paint.Color.web(theme.colors().primary()));
            Line hitArea = new Line(x1, y1, x2, y2);
            hitArea.setId("diagram-edge-" + edge.id());
            hitArea.setStroke(javafx.scene.paint.Color.TRANSPARENT);
            hitArea.setStrokeWidth(16);
            hitArea.setCursor(Cursor.HAND);
            hitArea.setOnMouseClicked(event -> { onEdgeSelect.accept(edge.id()); event.consume(); });
            arrow.setCursor(Cursor.HAND);
            arrow.setOnMouseClicked(event -> { onEdgeSelect.accept(edge.id()); event.consume(); });
            surface.getChildren().addAll(line, hitArea, arrow);
        }
        for (var node : nodes) {
            Pane card = new Pane();
            card.setId("diagram-" + node.id());
            card.setPrefSize(WIDTH, HEIGHT);
            card.setLayoutX(node.x() + panX); card.setLayoutY(node.y() + panY);
            card.setStyle("-fx-background-color: " + theme.colors().surface()
                    + "; -fx-background-radius: 9; -fx-border-radius: 9; -fx-border-width: "
                    + (node.id().equals(selectedId) ? "3" : "2") + "; -fx-border-color: "
                    + theme.colors().primary() + ";");
            Label kind = new Label(node.kind());
            kind.setLayoutX(12); kind.setLayoutY(9);
            kind.setStyle("-fx-font-size: 10px; -fx-font-weight: bold; -fx-text-fill: "
                    + theme.colors().textSecondary() + ";");
            Label title = new Label(node.title());
            title.setLayoutX(12); title.setLayoutY(29); title.setPrefWidth(WIDTH - 24);
            title.setWrapText(true);
            title.setStyle("-fx-font-size: 14px; -fx-text-fill: " + theme.colors().textPrimary() + ";");
            card.getChildren().addAll(kind, title);
            card.setCursor(Cursor.HAND);
            // anchor = pointer offset inside the card (scene px); start = layout position at press.
            final double[] anchor = new double[2], start = new double[2];
            card.setOnMousePressed(event -> {
                anchor[0] = event.getSceneX() - card.getLayoutX();
                anchor[1] = event.getSceneY() - card.getLayoutY();
                start[0] = card.getLayoutX(); start[1] = card.getLayoutY();
            });
            card.setOnMouseDragged(event -> {
                card.setLayoutX(event.getSceneX() - anchor[0]);
                card.setLayoutY(event.getSceneY() - anchor[1]);
            });
            card.setOnMouseReleased(event -> {
                // More than 1 px on either axis is a move; less is treated as a click (selection).
                if (Math.abs(card.getLayoutX() - start[0]) > 1 || Math.abs(card.getLayoutY() - start[1]) > 1)
                    onMove.accept(new Move(node.id(), card.getLayoutX() - panX, card.getLayoutY() - panY));
                else { select(node.id()); onSelect.accept(node.id()); }
            });
            surface.getChildren().add(card);
            if (node.acceptsInput()) addHandle(node, card, false, theme);
            if (node.acceptsOutput()) addHandle(node, card, true, theme);
        }
    }

    /**
     * Adds an input or output handle (radius 7 px) to a card.
     * <p>
     * The handle center is bound to the card position, at the middle of its
     * left edge (input) or right edge (output), so it follows the card while
     * it is dragged. An input handle is only a visual target. An output handle
     * starts a connection: press shows a preview line with an arrow head;
     * drag moves the line end to the pointer; release removes the preview and
     * reports a connection to the first other card whose input handle is within
     * 12 px of the pointer. The hit test uses the cards' model positions plus
     * the pan, so it matches what is drawn as long as no card is mid-drag.
     * Handle events are consumed, so the card does not move while connecting.
     * </p>
     *
     * @param node   model of the card
     * @param card   card pane the handle is bound to
     * @param output {@code true} for the output (right) handle, {@code false} for the input (left)
     * @param theme  theme used for colors
     */
    private void addHandle(Node node, Pane card, boolean output, ThemeInterface theme) {
        Circle handle = new Circle(7);
        handle.setId("diagram-" + (output ? "output-" : "input-") + node.id());
        handle.centerXProperty().bind(card.layoutXProperty().add(output ? WIDTH : 0));
        handle.centerYProperty().bind(card.layoutYProperty().add(HEIGHT / 2));
        handle.setFill(javafx.scene.paint.Color.web(theme.colors().surface()));
        handle.setStroke(javafx.scene.paint.Color.web(theme.colors().primary()));
        handle.setStrokeWidth(2);
        handle.setCursor(output ? Cursor.CROSSHAIR : Cursor.HAND);
        Tooltip.install(handle, new Tooltip(output ? "Arraste até a entrada de outro componente" : "Entrada do componente"));
        if (output) {
            Line preview = new Line();
            preview.setStroke(javafx.scene.paint.Color.web(theme.colors().primary()));
            preview.setStrokeWidth(2);
            preview.setMouseTransparent(true);
            Polygon arrow = new Polygon();
            arrow.setFill(javafx.scene.paint.Color.web(theme.colors().primary()));
            arrow.setMouseTransparent(true);
            handle.setOnMousePressed(event -> {
                if (!event.isPrimaryButtonDown()) return;
                preview.setStartX(handle.getCenterX()); preview.setStartY(handle.getCenterY());
                preview.setEndX(handle.getCenterX()); preview.setEndY(handle.getCenterY());
                surface.getChildren().addAll(preview, arrow);
                event.consume();
            });
            handle.setOnMouseDragged(event -> {
                if (!surface.getChildren().contains(preview)) return;
                var point = surface.sceneToLocal(event.getSceneX(), event.getSceneY());
                preview.setEndX(point.getX()); preview.setEndY(point.getY());
                // Arrow head along the line direction: tip at the pointer, base 10 px back,
                // corners 5 px to each side. (sin, -cos) is the unit normal of the angle,
                // e.g. a line pointing right (angle 0) gives corners at (x-10, y-5) and (x-10, y+5).
                double angle = Math.atan2(point.getY() - preview.getStartY(), point.getX() - preview.getStartX());
                double backX = point.getX() - 10 * Math.cos(angle), backY = point.getY() - 10 * Math.sin(angle);
                arrow.getPoints().setAll(point.getX(), point.getY(), backX + 5 * Math.sin(angle),
                        backY - 5 * Math.cos(angle), backX - 5 * Math.sin(angle), backY + 5 * Math.cos(angle));
                event.consume();
            });
            handle.setOnMouseReleased(event -> {
                // remove() returns false when no drag was started (e.g. a secondary-button press).
                boolean dragging = surface.getChildren().remove(preview);
                surface.getChildren().remove(arrow);
                if (dragging) {
                    var point = surface.sceneToLocal(event.getSceneX(), event.getSceneY());
                    // Input handle of a target is at (x + pan, y + HEIGHT / 2 + pan) in view px.
                    nodes.stream().filter(target -> target.acceptsInput() && !target.id().equals(node.id()))
                            .filter(target -> Math.hypot(point.getX() - (target.x() + panX),
                                    point.getY() - (target.y() + HEIGHT / 2 + panY)) <= 12)
                            .findFirst().ifPresent(target -> onConnect.accept(new Connection(node.id(), target.id())));
                }
                event.consume();
            });
        }
        surface.getChildren().add(handle);
    }
}
