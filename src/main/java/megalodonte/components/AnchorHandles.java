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

/** Draws four edge handles and connects the selected node to an earlier node or page edge. */
public final class AnchorHandles {
    public enum Side { TOP, RIGHT, BOTTOM, LEFT;
        public boolean horizontal() { return this == LEFT || this == RIGHT; }
    }
    public record Target(String id, Node node) { }
    public record Link(Side sourceSide, String targetId, Side targetSide) { }
    public record Connection(String sourceId, Side sourceSide, String targetId, Side targetSide) { }
    record Candidate(String id, Side side, Point2D point) { }

    private static final double HIT_DISTANCE = 19;
    private final Pane surface;
    private final List<Node> visuals = new ArrayList<>();
    private final List<Node> dragVisuals = new ArrayList<>();
    private Consumer<Connection> onConnect = ignored -> { };

    public AnchorHandles(Pane surface) { this.surface = Objects.requireNonNull(surface); }
    public AnchorHandles onConnect(Consumer<Connection> callback) {
        onConnect = Objects.requireNonNull(callback);
        return this;
    }

    /** Call after the document nodes have been laid out or its selection changes. */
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

    private List<Candidate> candidates(List<Target> others, Side sourceSide, Point2D sourcePoint) {
        List<Candidate> candidates = new ArrayList<>();
        candidates.add(new Candidate("page", sourceSide, pageEdge(sourceSide, sourcePoint)));
        for (Target target : others)
            for (Side side : Side.values())
                if (side.horizontal() == sourceSide.horizontal())
                    candidates.add(new Candidate(target.id(), side, edge(target, side)));
        return candidates;
    }

    static Candidate nearest(List<Candidate> candidates, Point2D pointer) {
        Candidate nearest = null;
        double distance = HIT_DISTANCE;
        for (Candidate candidate : candidates) {
            double current = candidate.point().distance(pointer);
            if (current < distance) { nearest = candidate; distance = current; }
        }
        return nearest;
    }

    private Point2D edge(Target target, Side side) {
        Bounds bounds = target.node().getBoundsInParent();
        return switch (side) {
            case TOP -> new Point2D(bounds.getCenterX(), bounds.getMinY());
            case RIGHT -> new Point2D(bounds.getMaxX(), bounds.getCenterY());
            case BOTTOM -> new Point2D(bounds.getCenterX(), bounds.getMaxY());
            case LEFT -> new Point2D(bounds.getMinX(), bounds.getCenterY());
        };
    }

    private Point2D pageEdge(Side side, Point2D alignedWith) {
        return switch (side) {
            case TOP -> new Point2D(alignedWith.getX(), 7);
            case RIGHT -> new Point2D(surface.getWidth() - 7, alignedWith.getY());
            case BOTTOM -> new Point2D(alignedWith.getX(), surface.getHeight() - 7);
            case LEFT -> new Point2D(7, alignedWith.getY());
        };
    }

    private Circle circle(Point2D point, boolean source) {
        Circle circle = new Circle(point.getX(), point.getY(), source ? 6 : 7);
        circle.setFill(source ? surfaceColor() : primary());
        circle.setStroke(primary());
        circle.setStrokeWidth(2);
        circle.setCursor(Cursor.CROSSHAIR);
        return circle;
    }

    private static Color primary() {
        return Color.web(ThemeManager.theme().colors().primary());
    }

    private static Color surfaceColor() {
        return Color.web(ThemeManager.theme().colors().surface());
    }

    private void add(List<Node> group, Node node) {
        group.add(node);
        surface.getChildren().add(node);
    }

    private void clear(List<Node> group) {
        surface.getChildren().removeAll(group);
        group.clear();
    }
}
