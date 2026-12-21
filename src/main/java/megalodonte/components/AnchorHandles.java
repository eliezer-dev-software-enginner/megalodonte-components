package megalodonte.components;

import javafx.geometry.Bounds;
import javafx.geometry.Point2D;
import javafx.scene.Cursor;
import javafx.scene.Node;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Line;
import megalodonte.base.theme.ThemeManager;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.function.Consumer;

/**
 * Draws four edge handles and connects the selected node to an earlier node or page edge.
 * <p>
 * This is an overlay helper, not a component: it adds its shapes directly to
 * an existing {@link Pane} (the "surface") whose children are the document
 * nodes. All coordinates are in the surface's local px. For the selected node
 * it draws dashed lines for its existing links and one handle at the middle of
 * each edge. Dragging a handle shows a preview line plus drop targets on the
 * page edge and on the matching edges of the other nodes; releasing near a
 * target reports a {@link Connection}. The caller stores the connection and
 * calls {@link #show(List, String, List)} again to redraw. Everything runs on
 * the JavaFX Application Thread; colors come from the current theme each time
 * shapes are created.
 * </p>
 */
public final class AnchorHandles {
    /** Edge of a node, or of the page, that a link attaches to. */
    public enum Side { /** Top edge, center x. */ TOP, /** Right edge, center y. */ RIGHT, /** Bottom edge, center x. */ BOTTOM, /** Left edge, center y. */ LEFT;
        /**
         * Tells whether this edge constrains the horizontal position. Only edges
         * of the same orientation can be linked: a left edge can anchor to a
         * left or right edge, never to a top edge.
         *
         * @return {@code true} for {@link #LEFT} and {@link #RIGHT}
         */
        public boolean horizontal() { return this == LEFT || this == RIGHT; }
    }
    /**
     * A node that can be selected or linked to.
     *
     * @param id   identifier used in links and connections; {@code "page"} is reserved
     * @param node laid-out JavaFX node, a direct child of the surface (its
     *             parent bounds are used as surface coordinates)
     */
    public record Target(String id, Node node) { }
    /**
     * An existing anchor of the selected node, drawn as a dashed line.
     *
     * @param sourceSide edge of the selected node
     * @param targetId   linked node id, or {@code "page"} for the page edge
     * @param targetSide edge of the linked node or page
     */
    public record Link(Side sourceSide, String targetId, Side targetSide) { }
    /**
     * A new anchor created by a completed handle drag.
     *
     * @param sourceId   id of the selected node
     * @param sourceSide dragged edge of the selected node
     * @param targetId   id of the node dropped on, or {@code "page"}
     * @param targetSide edge dropped on
     */
    public record Connection(String sourceId, Side sourceSide, String targetId, Side targetSide) { }
    /**
     * A possible drop target during a handle drag.
     *
     * @param id    target node id, or {@code "page"}
     * @param side  edge of the target
     * @param point position of that edge's midpoint in surface coordinates
     */
    record Candidate(String id, Side side, Point2D point) { }

    /** Maximum distance in px between the pointer and a candidate for the drop to hit it. */
    private static final double HIT_DISTANCE = 19;
    private final Pane surface;
    /** Link lines and handles of the current selection. */
    private final List<Node> visuals = new ArrayList<>();
    /** Preview line (always at index 0) and candidate markers of the drag in progress. */
    private final List<Node> dragVisuals = new ArrayList<>();
    private Consumer<Connection> onConnect = ignored -> { };

    /**
     * Creates handles that draw on the given surface.
     *
     * @param surface pane that contains the document nodes and receives the overlay shapes
     * @throws NullPointerException when {@code surface} is {@code null}
     */
    public AnchorHandles(Pane surface) { this.surface = Objects.requireNonNull(surface); }
    /**
     * Sets the action run when a handle drag ends on a target, replacing the previous one.
     * Runs on the JavaFX Application Thread, after the drag shapes are removed.
     *
     * @param callback receives the new connection; the default does nothing
     * @return this instance, for chaining
     * @throws NullPointerException when {@code callback} is {@code null}
     */
    public AnchorHandles onConnect(Consumer<Connection> callback) {
        onConnect = Objects.requireNonNull(callback);
        return this;
    }

    /**
     * Call after the document nodes have been laid out or its selection changes.
     * <p>
     * Removes every shape drawn before (including an unfinished drag), then,
     * when {@code selectedId} matches a target, draws one dashed line per link
     * and the four edge handles. Links to an unknown id are skipped. A link to
     * {@code "page"} ends at the page edge, aligned with the source point. Edge positions are read from the
     * nodes' current parent bounds, so calling this before layout draws
     * everything at the origin.
     * </p>
     *
     * @param targets    all document nodes, in document order
     * @param selectedId id of the selected node, or {@code null} to only clear the overlay
     * @param links      existing anchors of the selected node
     */
    public void show(List<Target> targets, String selectedId, List<Link> links) {
        clear(visuals);
        clear(dragVisuals);
        if (selectedId == null) return;
        int selectedIndex = -1;
        for (int index = 0; index < targets.size(); index++)
            if (targets.get(index).id().equals(selectedId)) { selectedIndex = index; break; }
        if (selectedIndex < 0) return;
        Target selected = targets.get(selectedIndex);
        for (Link link : links) {
            Target target = targets.stream().filter(item -> item.id().equals(link.targetId()))
                    .findFirst().orElse(null);
            if (target == null && !"page".equals(link.targetId())) continue;
            Point2D from = edge(selected, link.sourceSide());
            Point2D to = target == null ? pageEdge(link.targetSide(), from) : edge(target, link.targetSide());
            Line line = new Line(from.getX(), from.getY(), to.getX(), to.getY());
            line.setId("anchor-link-" + link.sourceSide().name().toLowerCase());
            line.setStroke(primary());
            line.setOpacity(.55);
            line.setStrokeWidth(1.5);
            line.getStrokeDashArray().setAll(5d, 4d);
            line.setMouseTransparent(true);
            add(visuals, line);
        }
        List<Target> others = targets.stream().filter(target -> !target.id().equals(selectedId)).toList();
        for (Side side : Side.values()) addHandle(selected, side, others);
    }

    /**
     * Draws one handle on an edge of the selected node and wires its drag gesture.
     * <p>
     * Press (primary button): shows a preview line from the handle and a filled
     * marker on every candidate. Drag: moves the preview end to the pointer,
     * converted from scene to surface coordinates. Release: removes the drag
     * shapes and reports a connection to the nearest candidate within
     * {@link #HIT_DISTANCE}. A release less than 8 px from the handle counts as
     * a click, not a drag, so it never connects (the page candidate on the same
     * side may lie close to the handle). The events are consumed so the surface
     * does not also pan or deselect.
     * </p>
     *
     * @param selected node that owns the handle
     * @param side     edge where the handle is drawn
     * @param others   every other node, as possible targets
     */
    private void addHandle(Target selected, Side side, List<Target> others) {
        Point2D point = edge(selected, side);
        Circle handle = circle(point, true);
        handle.setId("anchor-" + side.name().toLowerCase() + "-" + selected.id());
        Tooltip.install(handle, new Tooltip("Arraste para ligar " + side.name().toLowerCase() + " à página ou a outro elemento"));
        handle.setOnMousePressed(event -> {
            if (!event.isPrimaryButtonDown()) return;
            clear(dragVisuals);
            Line preview = new Line(point.getX(), point.getY(), point.getX(), point.getY());
            preview.setStroke(primary());
            preview.setStrokeWidth(2);
            preview.setMouseTransparent(true);
            add(dragVisuals, preview);
            for (Candidate candidate : candidates(others, side, point)) {
                Circle target = circle(candidate.point(), false);
                target.setId("anchor-target-" + candidate.side().name().toLowerCase() + "-" + candidate.id());
                target.setMouseTransparent(true);
                add(dragVisuals, target);
            }
            event.consume();
        });
        handle.setOnMouseDragged(event -> {
            if (dragVisuals.isEmpty()) return;
            Point2D pointer = surface.sceneToLocal(event.getSceneX(), event.getSceneY());
            Line preview = (Line) dragVisuals.get(0);
            preview.setEndX(pointer.getX());
            preview.setEndY(pointer.getY());
            event.consume();
        });
        handle.setOnMouseReleased(event -> {
            if (dragVisuals.isEmpty()) return;
            Point2D pointer = surface.sceneToLocal(event.getSceneX(), event.getSceneY());
            Candidate target = pointer.distance(point) < 8 ? null : nearest(candidates(others, side, point), pointer);
            clear(dragVisuals);
            if (target != null) onConnect.accept(new Connection(selected.id(), side, target.id(), target.side()));
            event.consume();
        });
        add(visuals, handle);
    }

    /**
     * Lists where a handle on {@code sourceSide} may be dropped: the page edge on
     * the same side, aligned with the handle, plus every edge of the other nodes
     * that has the same orientation (two per node: left/right for a horizontal
     * side, top/bottom for a vertical one).
     *
     * @param others      nodes other than the selected one
     * @param sourceSide  edge being dragged
     * @param sourcePoint handle position in surface coordinates
     * @return candidates in a stable order, the page first
     */
    private List<Candidate> candidates(List<Target> others, Side sourceSide, Point2D sourcePoint) {
        List<Candidate> candidates = new ArrayList<>();
        candidates.add(new Candidate("page", sourceSide, pageEdge(sourceSide, sourcePoint)));
        for (Target target : others)
            for (Side side : Side.values())
                if (side.horizontal() == sourceSide.horizontal())
                    candidates.add(new Candidate(target.id(), side, edge(target, side)));
        return candidates;
    }

    /**
     * Picks the candidate closest to the pointer, if any is strictly closer than
     * {@link #HIT_DISTANCE} (19 px). On a tie the earlier candidate wins.
     * Package-private for tests.
     *
     * @param candidates possible targets
     * @param pointer    release position in surface coordinates
     * @return the nearest candidate in range, or {@code null} when none is
     */
    static Candidate nearest(List<Candidate> candidates, Point2D pointer) {
        Candidate nearest = null;
        double distance = HIT_DISTANCE;
        for (Candidate candidate : candidates) {
            double current = candidate.point().distance(pointer);
            if (current < distance) { nearest = candidate; distance = current; }
        }
        return nearest;
    }

    /**
     * Returns the midpoint of one edge of a node, from its bounds in the parent
     * (layout position plus transforms), which are surface coordinates.
     *
     * @param target node to measure
     * @param side   edge wanted
     * @return edge midpoint in surface px
     */
    private Point2D edge(Target target, Side side) {
        Bounds bounds = target.node().getBoundsInParent();
        return switch (side) {
            case TOP -> new Point2D(bounds.getCenterX(), bounds.getMinY());
            case RIGHT -> new Point2D(bounds.getMaxX(), bounds.getCenterY());
            case BOTTOM -> new Point2D(bounds.getCenterX(), bounds.getMaxY());
            case LEFT -> new Point2D(bounds.getMinX(), bounds.getCenterY());
        };
    }

    /**
     * Returns the point on a page edge that lines up with a source point.
     * <p>
     * The page edge is drawn 7 px inside the surface border so the 7 px
     * candidate marker stays fully visible. The coordinate along the edge is
     * copied from {@code alignedWith}, so a page link is always a straight
     * horizontal or vertical line: for a 800 x 600 surface and a handle at
     * (120, 300), {@code RIGHT} gives (793, 300) and {@code TOP} gives (120, 7).
     * </p>
     *
     * @param side        page edge wanted
     * @param alignedWith point whose x (top/bottom) or y (left/right) is kept
     * @return point on the page edge in surface px
     */
    private Point2D pageEdge(Side side, Point2D alignedWith) {
        return switch (side) {
            case TOP -> new Point2D(alignedWith.getX(), 7);
            case RIGHT -> new Point2D(surface.getWidth() - 7, alignedWith.getY());
            case BOTTOM -> new Point2D(alignedWith.getX(), surface.getHeight() - 7);
            case LEFT -> new Point2D(7, alignedWith.getY());
        };
    }

    /**
     * Creates a themed marker with a crosshair cursor.
     *
     * @param point  center in surface px
     * @param source {@code true} for a draggable handle (radius 6 px, hollow:
     *               surface fill), {@code false} for a drop target (radius 7 px,
     *               filled with the primary color)
     * @return the circle, not yet added to the surface
     */
    private Circle circle(Point2D point, boolean source) {
        Circle circle = new Circle(point.getX(), point.getY(), source ? 6 : 7);
        circle.setFill(source ? surfaceColor() : primary());
        circle.setStroke(primary());
        circle.setStrokeWidth(2);
        circle.setCursor(Cursor.CROSSHAIR);
        return circle;
    }

    /**
     * Reads the theme's primary color, used for lines and marker outlines.
     *
     * @return the primary color of the current theme
     */
    private static Color primary() {
        return Color.web(ThemeManager.theme().colors().primary());
    }

    /**
     * Reads the theme's surface color, used to fill the hollow handles.
     *
     * @return the surface color of the current theme
     */
    private static Color surfaceColor() {
        return Color.web(ThemeManager.theme().colors().surface());
    }

    /**
     * Adds a shape on top of the surface and remembers it in a group so it can be removed later.
     *
     * @param group list that tracks the shape ({@link #visuals} or {@link #dragVisuals})
     * @param node  shape to add
     */
    private void add(List<Node> group, Node node) {
        group.add(node);
        surface.getChildren().add(node);
    }

    /**
     * Removes every shape of a group from the surface and empties the group.
     *
     * @param group shapes to remove
     */
    private void clear(List<Node> group) {
        surface.getChildren().removeAll(group);
        group.clear();
    }
}
