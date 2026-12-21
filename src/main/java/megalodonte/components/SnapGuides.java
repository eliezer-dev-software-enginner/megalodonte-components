package megalodonte.components;

import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Line;

import java.util.Objects;

/**
 * Paints transient one-pixel snap guides on an existing canvas.
 *
 * <p>Companion of {@link DragSnap} and {@code Draggable.snapping}: during a drag,
 * {@link #show(DragSnap.Result)} draws at most one vertical and one horizontal
 * {@link Line} on the surface. The two lines are created once and only added,
 * moved or removed, so repeated drag events do not allocate nodes. The lines are
 * unmanaged (they do not affect the surface layout) and mouse-transparent (they
 * never steal the drag). Coordinates are in the surface's local px.</p>
 */
public final class SnapGuides {
    /** Magenta stroke used when no color is given, chosen to stand out on most canvases. */
    public static final Color DEFAULT_COLOR = Color.web("#FF0080");
    private final Pane surface;
    private final Line vertical = guide("snap-guide-vertical");
    private final Line horizontal = guide("snap-guide-horizontal");

    /**
     * Creates guides drawn with {@link #DEFAULT_COLOR}.
     *
     * @param surface canvas receiving the transient guide lines
     * @throws NullPointerException if {@code surface} is {@code null}
     */
    public SnapGuides(Pane surface) { this(surface, DEFAULT_COLOR); }

    /**
     * Creates guides with a custom stroke color.
     *
     * @param surface canvas receiving the lines
     * @param color guide stroke
     * @throws NullPointerException if an argument is {@code null}
     */
    public SnapGuides(Pane surface, Color color) {
        this.surface = Objects.requireNonNull(surface);
        vertical.setStroke(Objects.requireNonNull(color));
        horizontal.setStroke(color);
    }

    /**
     * Displays only the guides present in the current drag result.
     *
     * <p>A {@code null} guide in the result removes the corresponding line, so the
     * guide disappears as soon as the element moves out of snapping range.</p>
     *
     * @param result snap result computed by {@link DragSnap} for the current position
     * @throws NullPointerException if {@code result} is {@code null}
     */
    public void show(DragSnap.Result result) {
        Objects.requireNonNull(result);
        update(vertical, result.verticalGuide());
        update(horizontal, result.horizontalGuide());
    }

    /** Removes both guides, for example on drag release or when Alt is held. */
    public void clear() {
        surface.getChildren().removeAll(vertical, horizontal);
    }

    /**
     * Updates one reusable line without intercepting mouse input.
     *
     * @param line  the vertical or horizontal guide line
     * @param guide new segment endpoints, or {@code null} to remove the line
     */
    private void update(Line line, DragSnap.Guide guide) {
        if (guide == null) {
            surface.getChildren().remove(line);
            return;
        }
        line.setStartX(guide.x1());
        line.setStartY(guide.y1());
        line.setEndX(guide.x2());
        line.setEndY(guide.y2());
        if (!surface.getChildren().contains(line)) surface.getChildren().add(line);
    }

    /**
     * Creates a one-pixel, unmanaged line for the supplied lookup identifier.
     *
     * @param id node id, used by tests and CSS to find the guide
     * @return a mouse-transparent line not yet attached to any parent
     */
    private static Line guide(String id) {
        Line line = new Line();
        line.setId(id);
        line.setStrokeWidth(1);
        line.setMouseTransparent(true);
        line.setManaged(false);
        return line;
    }
}
