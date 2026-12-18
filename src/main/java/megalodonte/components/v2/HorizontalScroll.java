package megalodonte.components.v2;

import javafx.scene.Node;
import javafx.scene.input.KeyCode;
import javafx.scene.input.ScrollEvent;
import javafx.scene.layout.*;
import javafx.scene.shape.Rectangle;
import megalodonte.base.components.Component;
import megalodonte.base.theme.ThemeManager;

/**
 * Horizontal counterpart of v2 Scroll. Uses clipped panes and a draggable track, without ScrollPane.
 * <p>
 * The content fills the height left above a 14px track and is at least as wide as the
 * viewport. Scrolling: mouse wheel (horizontal or vertical delta, whichever is larger),
 * Left/Right arrows (60px), Home/End, dragging the thumb, or clicking the track (80% of
 * the width per click). The track is hidden when nothing overflows. Sizes are px, not
 * scaled. The thumb uses the theme {@code primary} read once at construction (a theme
 * must be set); the track color {@code #dce3ed} is fixed.
 */
public final class HorizontalScroll extends Component {
    // Height reserved below the content for the scroll track; the thumb is 8px tall, 3px from the top.
    private static final double TRACK_HEIGHT = 14;
    private final Pane outer, viewport, track;
    private final Region thumb = new Region();
    private final Rectangle clip = new Rectangle();
    private final Node content;
    // offset = current horizontal scroll in px (0 = left edge); dragX/dragOffset = mouse
    // scene X and offset when a thumb drag started.
    private double offset, dragX, dragOffset;
    private boolean layingOut;
    /**
     * Wraps a component in a horizontally scrollable viewport. The content node becomes
     * unmanaged and is positioned by this class; when it is a Pane, adding or removing its
     * children triggers a new layout.
     *
     * @param component the content to scroll
     */
    public HorizontalScroll(Component component) {
        super(new Surface()); outer = (Pane) node; content = component.getJavaFxNode();
        ((Surface)outer).layout = this::relayout;
        if (content instanceof Pane pane) pane.getChildren().addListener((javafx.collections.ListChangeListener<Node>) change -> outer.requestLayout());
        content.setManaged(false);
        viewport = new Pane(content); viewport.setManaged(false); viewport.setClip(clip);
        track = new Pane(thumb); track.setManaged(false); thumb.setManaged(false);
        thumb.setStyle("-fx-background-color: " + ThemeManager.theme().colors().primary() + "; -fx-background-radius: 5;");
        track.setStyle("-fx-background-color: #dce3ed; -fx-background-radius: 5;");
        outer.getChildren().addAll(viewport, track); outer.setMinSize(0,0); outer.setFocusTraversable(true);
        outer.widthProperty().addListener((obs,o,n) -> relayout()); outer.heightProperty().addListener((obs,o,n) -> relayout());
        content.layoutBoundsProperty().addListener((obs,o,n) -> relayout());
        outer.addEventHandler(ScrollEvent.SCROLL, event -> {
            double delta = Math.abs(event.getDeltaX()) > Math.abs(event.getDeltaY()) ? event.getDeltaX() : event.getDeltaY();
            scrollTo(offset - delta); event.consume();
        });
        outer.setOnKeyPressed(event -> {
            if (event.getCode() == KeyCode.RIGHT) scrollTo(offset + 60);
            else if (event.getCode() == KeyCode.LEFT) scrollTo(offset - 60);
            else if (event.getCode() == KeyCode.HOME) scrollTo(0);
            else if (event.getCode() == KeyCode.END) scrollTo(maxScroll());
            else return;
            event.consume();
        });
        thumb.setOnMousePressed(event -> { dragX = event.getSceneX(); dragOffset = offset; event.consume(); });
        thumb.setOnMouseDragged(event -> {
            double travel = track.getWidth() - thumb.getWidth();
            if (travel > 0) scrollTo(dragOffset + (event.getSceneX() - dragX) * maxScroll() / travel);
            event.consume();
        });
        track.setOnMousePressed(event -> {
            if (event.getTarget() != thumb) scrollTo(offset + (event.getX() < thumb.getLayoutX() ? -1 : 1) * outer.getWidth() * .8);
            event.consume();
        });
        relayout();
    }
    /**
     * Returns the scrolled content node.
     *
     * @return the content
     */
    public Node getContent() { return content; }
    /**
     * Returns the current horizontal scroll.
     *
     * @return offset in px from the left edge
     */
    public double getScrollX() { return offset; }
    /**
     * Scrolls to a horizontal offset, clamped between 0 and the overflow width.
     *
     * @param value desired offset in px from the left edge
     */
    public void scrollTo(double value) { offset = Math.max(0, Math.min(maxScroll(), value)); relayout(); }
    /**
     * Reveal a child after keyboard selection or playback advances.
     * Scrolls the minimum needed: aligns the child's left edge when it is cut on the left,
     * or its right edge when it is cut on the right; does nothing when already visible.
     *
     * @param child a node whose parent is the scrolled content
     */
    public void reveal(Node child) {
        double left = child.getBoundsInParent().getMinX(), right = child.getBoundsInParent().getMaxX();
        if (left < offset) scrollTo(left);
        else if (right > offset + outer.getWidth()) scrollTo(right - outer.getWidth());
    }
    /** Recomputes the layout, for content changes the listeners cannot see. */
    public void refresh() { relayout(); }
    /** Outer pane that delegates its layout pass to {@link #relayout()}. */
    private static final class Surface extends Pane {
        Runnable layout;
        /** Runs the hand-written layout instead of the default Pane layout. */
        @Override protected void layoutChildren() { if (layout != null) layout.run(); }
    }
    /**
     * Overflow width: how far the content can scroll.
     *
     * @return content width minus viewport width, never negative
     */
    private double maxScroll() { return Math.max(0, content.getLayoutBounds().getWidth() - outer.getWidth()); }
    /**
     * Positions viewport, content, track and thumb. Skipped while the outer pane has no
     * size and guarded against re-entrance (resizing the content fires its bounds listener).
     * The thumb width is proportional to the visible fraction, at least 28px: a 300px
     * viewport over 1200px of content gives a 75px thumb.
     */
    private void relayout() {
        if (layingOut || outer.getWidth() <= 0 || outer.getHeight() <= 0) return;
        layingOut = true;
        try {
            double width = outer.getWidth(), height = Math.max(0, outer.getHeight() - TRACK_HEIGHT);
            if (content instanceof Region region) region.resize(Math.max(width,region.prefWidth(height)),height);
            viewport.resizeRelocate(0,0,width,height); clip.setWidth(width); clip.setHeight(height);
            offset = Math.max(0,Math.min(maxScroll(),offset)); content.relocate(-offset,0);
            track.resizeRelocate(0,height,width,TRACK_HEIGHT);
            double max = maxScroll(); double thumbWidth = Math.min(width,Math.max(28,width * width / Math.max(width,content.getLayoutBounds().getWidth())));
            thumb.resizeRelocate(max == 0 ? 0 : (width - thumbWidth) * offset / max,3,thumbWidth,8);
            track.setVisible(max > 0);
        } finally { layingOut = false; }
    }
}
