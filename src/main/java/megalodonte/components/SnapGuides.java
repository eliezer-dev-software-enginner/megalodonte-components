package megalodonte.components;

import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Line;

import java.util.Objects;

/** Paints transient one-pixel snap guides on an existing canvas. */
public final class SnapGuides {
    public static final Color DEFAULT_COLOR = Color.web("#FF0080");
    private final Pane surface;
    private final Line vertical = guide("snap-guide-vertical");
    private final Line horizontal = guide("snap-guide-horizontal");

    /** @param surface canvas receiving the transient guide lines */
    public SnapGuides(Pane surface) { this(surface, DEFAULT_COLOR); }

    /**
     * @param surface canvas receiving the lines
     * @param color guide stroke
     */
    public SnapGuides(Pane surface, Color color) {
        this.surface = Objects.requireNonNull(surface);
        vertical.setStroke(Objects.requireNonNull(color));
        horizontal.setStroke(color);
    }

    /** Displays only the guides present in the current drag result. */
    public void show(DragSnap.Result result) {
        Objects.requireNonNull(result);
        update(vertical, result.verticalGuide());
        update(horizontal, result.horizontalGuide());
    }

    /** Removes both guides, for example on drag release or when Alt is held. */
    public void clear() {
        surface.getChildren().removeAll(vertical, horizontal);
    }

    /** Updates one reusable line without intercepting mouse input. */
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

    /** Creates a one-pixel, unmanaged line for the supplied lookup identifier. */
    private static Line guide(String id) {
        Line line = new Line();
        line.setId(id);
        line.setStrokeWidth(1);
        line.setMouseTransparent(true);
        line.setManaged(false);
        return line;
    }
}
