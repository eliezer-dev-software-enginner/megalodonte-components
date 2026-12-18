package megalodonte.components;

import javafx.scene.Cursor;
import javafx.scene.layout.Pane;
import javafx.scene.layout.VBox;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.control.Label;
import javafx.scene.shape.Line;
import javafx.scene.shape.Rectangle;
import megalodonte.base.components.Component;
import megalodonte.base.theme.ThemeManager;
import megalodonte.base.theme.ThemeInterface;

import java.util.List;
import java.util.function.Consumer;

/**
 * Reusable visual trigger-to-action graph; dragging a card updates the caller's model.
 * <p>
 * Rendered as a clipped JavaFX {@link Pane} that grows in an {@code HBox}
 * (preferred size 640 x 440 px). Each {@link Node} is drawn as a 294 x 88 px
 * group: a "GATILHO" card (trigger, primary border) on the left, a short
 * connector line and an "AÇÃO JAVA" card (action, secondary border) on the
 * right. The canvas does not own the model: the caller passes nodes to
 * {@link #show(List)} and reacts to {@link #onMove(Consumer)} and
 * {@link #onSelect(Consumer)}.
 * </p>
 * <p>
 * Model coordinates (stored in {@link Node}) and view coordinates (pane px)
 * differ by the pan offset: {@code view = model + pan}. Dragging the empty
 * background pans the view, and callbacks always report model coordinates.
 * The canvas redraws itself when the theme changes. Use it on the JavaFX
 * Application Thread. See also {@link DiagramCanvas}, the general version
 * with free edges.
 * </p>
 */
public final class FlowCanvas extends Component {
    /**
     * One trigger-action pair on the canvas.
     *
     * @param id      unique identifier reported by the callbacks
     * @param title   action text shown in the right card; {@code null} shows nothing
     * @param trigger trigger text shown in the left card; {@code null} shows nothing
     * @param x       left edge of the group in model px
     * @param y       top edge of the group in model px
     */
    public record Node(String id, String title, String trigger, double x, double y) { }
    /**
     * A group dragged to a new position.
     *
     * @param id group id
     * @param x  new left edge in model px
     * @param y  new top edge in model px
     */
    public record Move(String id, double x, double y) { }

    private final Pane surface;
    private Consumer<String> onSelect = ignored -> { };
    private Consumer<Move> onMove = ignored -> { };
    private List<Node> nodes = List.of();
    private String selectedId;
    /** Pan offset in px added to model coordinates to get view coordinates. */
    private double panX;
    private double panY;
    /** Pointer position at the previous pan event, in scene px. */
    private double lastSceneX;
    private double lastSceneY;

    /**
     * Creates an empty canvas and wires background panning and theme redraws.
     * <p>
     * Panning reacts only to the primary button pressed on the pane itself,
     * not on a group. The theme subscription draws immediately and stays
     * registered for the lifetime of the theme state.
     * </p>
     */
    public FlowCanvas() {
        super(new Pane(), null);
        surface = (Pane) getJavaFxNode();
        surface.setMinSize(0, 0);
        surface.setPrefSize(640, 440);
        surface.setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE);
        Rectangle viewportClip = new Rectangle();
        viewportClip.widthProperty().bind(surface.widthProperty());
        viewportClip.heightProperty().bind(surface.heightProperty());
        surface.setClip(viewportClip);
        surface.setPickOnBounds(true);
        surface.setCursor(Cursor.OPEN_HAND);
        HBox.setHgrow(surface, Priority.ALWAYS);
        surface.setOnMousePressed(event -> {
            if (event.getTarget() != surface || !event.isPrimaryButtonDown()) return;
            lastSceneX = event.getSceneX();
            lastSceneY = event.getSceneY();
            surface.setCursor(Cursor.CLOSED_HAND);
        });
        surface.setOnMouseDragged(event -> {
            if (event.getTarget() != surface || !event.isPrimaryButtonDown()) return;
            double dx = event.getSceneX() - lastSceneX;
            double dy = event.getSceneY() - lastSceneY;
            panX += dx;
            panY += dy;
            // Shift the existing groups instead of rebuilding them, which keeps panning cheap.
            for (var child : surface.getChildren()) {
                child.setLayoutX(child.getLayoutX() + dx);
                child.setLayoutY(child.getLayoutY() + dy);
            }
            lastSceneX = event.getSceneX();
            lastSceneY = event.getSceneY();
        });
        surface.setOnMouseReleased(event -> {
            if (event.getTarget() == surface) surface.setCursor(Cursor.OPEN_HAND);
        });
        ThemeManager.state().subscribe(theme -> {
            if (theme != null) show(nodes);
        });
    }

    /**
     * Sets the action run when a group is clicked without being moved; the
     * group is already highlighted when it runs.
     *
     * @param callback receives the node id; must not be {@code null}
     * @return this component, for chaining
     */
    public FlowCanvas onSelect(Consumer<String> callback) {
        onSelect = callback;
        return this;
    }

    /**
     * Sets the action run when a group is released more than 1 px away from
     * where it was pressed. The canvas keeps the group where it was dropped
     * until the next {@link #show(List)}.
     *
     * @param callback receives the node id and its new position in model px; must not be {@code null}
     * @return this component, for chaining
     */
    public FlowCanvas onMove(Consumer<Move> callback) {
        onMove = callback;
        return this;
    }

    /**
     * Highlights one group with 3 px primary borders, without calling
     * {@link #onSelect(Consumer)}, and redraws the canvas.
     *
     * @param id node to highlight, or {@code null} to clear the highlight
     */
    public void select(String id) {
        selectedId = id;
        show(nodes);
    }

    /** Moves the view back to the origin, so model and view coordinates match again. */
    public void resetView() {
        panX = 0;
        panY = 0;
        show(nodes);
    }

    /**
     * Converts a horizontal pane coordinate to model space by removing the pan,
     * for example to place a new node where the user clicked.
     *
     * @param x position in pane px
     * @return the same position in model px
     */
    public double viewToModelX(double x) { return x - panX; }
    /**
     * Converts a vertical pane coordinate to model space by removing the pan.
     *
     * @param y position in pane px
     * @return the same position in model px
     */
    public double viewToModelY(double y) { return y - panY; }

    /**
     * Replaces the content and rebuilds every group with the current pan,
     * selection and theme. Does nothing visible when no theme is set.
     * <p>
     * Group drag: the press stores the pointer offset inside the group and the
     * start position; drags keep that offset under the pointer. On release a
     * movement over 1 px on either axis is reported as a move in model px;
     * otherwise it is a click that selects the group.
     * </p>
     *
     * @param nodes groups to draw, copied; later ones are drawn on top
     * @throws NullPointerException when {@code nodes} or one of its elements is {@code null}
     */
    public void show(List<Node> nodes) {
        this.nodes = List.copyOf(nodes);
        surface.getChildren().clear();
        ThemeInterface theme = ThemeManager.theme();
        if (theme == null) return;
        surface.setStyle("-fx-background-color: " + theme.colors().background() + ";");
        for (Node node : nodes) {
            double x = node.x() + panX;
            double y = node.y() + panY;
            Pane group = new Pane();
            group.setId("flow-" + node.id());
            group.setPickOnBounds(true);
            group.setPrefSize(294, 88);
            group.setLayoutX(x);
            group.setLayoutY(y);
            // Connector at mid-height (88 / 2 = 44). It starts under the trigger card
            // (0-140 px), which is added after it and covers it, so only the gap
            // between the cards (140-154 px) is visible.
            Line edge = new Line(112, 44, 154, 44);
            edge.setStyle("-fx-stroke: " + theme.colors().border() + "; -fx-stroke-width: 2;");
            group.getChildren().addAll(edge,
                    card("GATILHO", node.trigger(), 0, theme.colors().primary(), theme, node.id().equals(selectedId)),
                    card("AÇÃO JAVA", node.title(), 154, theme.colors().secondary(), theme, node.id().equals(selectedId)));
            group.setCursor(Cursor.HAND);
            final double[] anchor = new double[2];
            final double[] start = new double[2];
            group.setOnMousePressed(event -> {
                anchor[0] = event.getSceneX() - group.getLayoutX();
                anchor[1] = event.getSceneY() - group.getLayoutY();
                start[0] = group.getLayoutX();
                start[1] = group.getLayoutY();
            });
            group.setOnMouseDragged(event -> {
                group.setLayoutX(event.getSceneX() - anchor[0]);
                group.setLayoutY(event.getSceneY() - anchor[1]);
            });
            group.setOnMouseReleased(event -> {
                if (Math.abs(group.getLayoutX() - start[0]) > 1 || Math.abs(group.getLayoutY() - start[1]) > 1) {
                    onMove.accept(new Move(node.id(), group.getLayoutX() - panX, group.getLayoutY() - panY));
                } else {
                    select(node.id());
                    onSelect.accept(node.id());
                }
            });
            surface.getChildren().add(group);
        }
    }

    /**
     * Builds one fixed 140 x 88 px card with a small bold caption above a
     * wrapping 14 px title, 12 px padding and 10 px rounded border.
     *
     * @param caption  small heading, such as "GATILHO"
     * @param title    main text; {@code null} shows an empty label
     * @param x        left position inside the group, in px
     * @param accent   border color when not selected
     * @param theme    source of surface, text and primary colors
     * @param selected whether to use the 3 px primary border instead of the 2 px accent one
     * @return the card, positioned but not yet added to a parent
     */
    private VBox card(String caption, String title, double x, String accent, ThemeInterface theme, boolean selected) {
        Label heading = new Label(caption);
        heading.setStyle("-fx-font-size: 10px; -fx-font-weight: bold; -fx-text-fill: "
                + theme.colors().textSecondary() + ";");
        Label label = new Label(title == null ? "" : title);
        label.setWrapText(true);
        label.setStyle("-fx-font-size: 14px; -fx-text-fill: " + theme.colors().textPrimary() + ";");
        VBox card = new VBox(5, heading, label);
        card.setPrefSize(140, 88);
        card.setMinSize(140, 88);
        card.setMaxSize(140, 88);
        card.setLayoutX(x);
        card.setLayoutY(0);
        card.setStyle("-fx-background-color: " + theme.colors().surface() + "; -fx-background-radius: 10;"
                + " -fx-border-color: " + (selected ? theme.colors().primary() : accent) + "; -fx-border-width: " + (selected ? 3 : 2) + ";"
                + " -fx-border-radius: 10; -fx-padding: 12;");
        return card;
    }
}
