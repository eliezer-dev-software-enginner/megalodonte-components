package megalodonte.components;

import java.util.List;
import java.util.Objects;

/**
 * Pure edge and center snapping for movable rectangles in canvas pixels.
 * <p>
 * Has no JavaFX dependency, so it can be unit-tested without a display.
 * {@link Draggable} uses it while dragging and {@link SnapGuides} draws the
 * resulting guides. Each axis is solved independently: the moving rectangle's
 * left edge, center and right edge are compared with the same three lines of
 * every neighbor, and the closest pair within the threshold wins. Example with
 * a 4 px threshold: a 100 px wide rectangle at x = 197 next to a neighbor whose
 * left edge is at x = 200 snaps to x = 200 (distance 3) and reports a vertical
 * guide at x = 200.
 * </p>
 */
public final class DragSnap {
    /** Default maximum distance in canvas pixels for an alignment candidate. */
    public static final double SNAP_THRESHOLD = 4.0;

    /**
     * Untransformed rectangle in the draggable surface's coordinate system.
     *
     * @param x      left edge in canvas px
     * @param y      top edge in canvas px
     * @param width  width in px, zero or more
     * @param height height in px, zero or more
     */
    public record Rect(double x, double y, double width, double height) {
        /**
         * Validates the rectangle.
         *
         * @throws IllegalArgumentException when a value is NaN or infinite, or a size is negative
         */
        public Rect {
            if (!Double.isFinite(x) || !Double.isFinite(y) || !Double.isFinite(width)
                    || !Double.isFinite(height) || width < 0 || height < 0)
                throw new IllegalArgumentException("Rectangle needs finite coordinates and nonnegative size");
        }
        /**
         * Returns the right edge ({@code x + width}).
         *
         * @return right edge in canvas pixels
         */
        public double right() { return x + width; }
        /**
         * Returns the bottom edge ({@code y + height}).
         *
         * @return bottom edge in canvas pixels
         */
        public double bottom() { return y + height; }
        /**
         * Returns the horizontal center ({@code x + width / 2}).
         *
         * @return horizontal center in canvas pixels
         */
        public double centerX() { return x + width / 2; }
        /**
         * Returns the vertical center ({@code y + height / 2}).
         *
         * @return vertical center in canvas pixels
         */
        public double centerY() { return y + height / 2; }
    }

    /**
     * A transient line spanning the moving element and one alignment target.
     * Vertical guides have {@code x1 == x2}; horizontal guides have {@code y1 == y2}.
     *
     * @param x1 start x in canvas px
     * @param y1 start y in canvas px
     * @param x2 end x in canvas px
     * @param y2 end y in canvas px
     */
    public record Guide(double x1, double y1, double x2, double y2) { }
    /**
     * A vertical guide corresponds to an x snap; a horizontal guide to a y snap.
     *
     * @param x               final left coordinate (snapped or unchanged)
     * @param y               final top coordinate (snapped or unchanged)
     * @param verticalGuide   guide for the x snap, or {@code null} when x did not snap
     * @param horizontalGuide guide for the y snap, or {@code null} when y did not snap
     */
    public record Result(double x, double y, Guide verticalGuide, Guide horizontalGuide) { }
    /**
     * Best candidate found so far on one axis.
     *
     * @param position     left or top coordinate that aligns the matched lines
     * @param distance     how far the moving line was from the target line, in px
     * @param alignedPoint coordinate of the shared line, where the guide is drawn
     * @param target       neighbor that provided the line, used for the guide length
     */
    private record Match(double position, double distance, double alignedPoint, Rect target) { }

    /** Static helpers only; not instantiable. */
    private DragSnap() { }

    /**
     * Snaps with the default 4 px threshold and no canvas limit.
     *
     * @param moving    proposed position and size in canvas pixels
     * @param neighbors other elements in the same coordinate system
     * @return nearest alignment within {@link #SNAP_THRESHOLD}
     */
    public static Result snapToNearest(Rect moving, List<Rect> neighbors) {
        return snapToNearest(moving, neighbors, SNAP_THRESHOLD);
    }

    /**
     * Snaps with a custom threshold and no canvas limit (only negative
     * coordinates are refused).
     *
     * @param moving    proposed position and size in canvas pixels
     * @param neighbors other elements in the same coordinate system
     * @param threshold inclusive maximum distance for a candidate
     * @return nearest alignment within the supplied distance in canvas pixels
     */
    public static Result snapToNearest(Rect moving, List<Rect> neighbors, double threshold) {
        return snapToNearest(moving, neighbors, threshold, Double.POSITIVE_INFINITY, Double.POSITIVE_INFINITY);
    }

    /**
     * Chooses the closest alignment independently on each axis without leaving the canvas.
     *
     * @param moving proposed position and size in canvas pixels
     * @param neighbors other elements in the same coordinate system
     * @param threshold inclusive maximum distance for a candidate
     * @param maxX greatest permitted left coordinate
     * @param maxY greatest permitted top coordinate
     * @return adjusted position and optional guide for each snapped axis
     * @throws NullPointerException     when {@code moving} or {@code neighbors} is {@code null}
     * @throws IllegalArgumentException when the threshold is negative or not finite,
     *                                  or {@code maxX}/{@code maxY} is negative
     */
    public static Result snapToNearest(Rect moving, List<Rect> neighbors, double threshold,
                                       double maxX, double maxY) {
        Objects.requireNonNull(moving);
        Objects.requireNonNull(neighbors);
        if (!Double.isFinite(threshold) || threshold < 0 || maxX < 0 || maxY < 0)
            throw new IllegalArgumentException("Invalid snap threshold or canvas bounds");
        Match horizontal = null;
        Match vertical = null;
        double[] movingX = {moving.x(), moving.centerX(), moving.right()};
        double[] movingY = {moving.y(), moving.centerY(), moving.bottom()};
        // "horizontal" holds the best x-axis match (it produces a vertical guide), "vertical" the y-axis one.
        for (Rect target : neighbors) {
            double[] targetX = {target.x(), target.centerX(), target.right()};
            double[] targetY = {target.y(), target.centerY(), target.bottom()};
            for (double own : movingX) for (double other : targetX) {
                double distance = Math.abs(other - own);
                // Shift the rectangle by the gap between the two lines: if its right edge
                // (own = 297) should meet a left edge at 300, x moves from 197 to 200.
                double proposed = moving.x() + other - own;
                // A snap that would push the rectangle outside [0, maxX] is ignored; strict
                // "<" keeps the first candidate found when two are equally close.
                if (distance <= threshold && proposed >= 0 && proposed <= maxX
                        && (horizontal == null || distance < horizontal.distance()))
                    horizontal = new Match(proposed, distance, other, target);
            }
            for (double own : movingY) for (double other : targetY) {
                double distance = Math.abs(other - own);
                double proposed = moving.y() + other - own;
                if (distance <= threshold && proposed >= 0 && proposed <= maxY
                        && (vertical == null || distance < vertical.distance()))
                    vertical = new Match(proposed, distance, other, target);
            }
        }
        double x = horizontal == null ? moving.x() : horizontal.position();
        double y = vertical == null ? moving.y() : vertical.position();
        Rect placed = new Rect(x, y, moving.width(), moving.height());
        // Guides span from the top-most to the bottom-most (or left-most to right-most)
        // of the placed rectangle and the target, so the line touches both.
        Guide xGuide = horizontal == null ? null : new Guide(
                horizontal.alignedPoint(), Math.min(placed.y(), horizontal.target().y()),
                horizontal.alignedPoint(), Math.max(placed.bottom(), horizontal.target().bottom()));
        Guide yGuide = vertical == null ? null : new Guide(
                Math.min(placed.x(), vertical.target().x()), vertical.alignedPoint(),
                Math.max(placed.right(), vertical.target().right()), vertical.alignedPoint());
        return new Result(x, y, xGuide, yGuide);
    }
}
