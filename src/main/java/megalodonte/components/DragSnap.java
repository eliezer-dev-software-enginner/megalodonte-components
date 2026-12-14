package megalodonte.components;

import java.util.List;
import java.util.Objects;

/** Pure edge and center snapping for movable rectangles in canvas pixels. */
public final class DragSnap {
    /** Default maximum distance in canvas pixels for an alignment candidate. */
    public static final double SNAP_THRESHOLD = 4.0;

    /** Untransformed rectangle in the draggable surface's coordinate system. */
    public record Rect(double x, double y, double width, double height) {
        public Rect {
            if (!Double.isFinite(x) || !Double.isFinite(y) || !Double.isFinite(width)
                    || !Double.isFinite(height) || width < 0 || height < 0)
                throw new IllegalArgumentException("Rectangle needs finite coordinates and nonnegative size");
        }
        /** @return right edge in canvas pixels */
        public double right() { return x + width; }
        /** @return bottom edge in canvas pixels */
        public double bottom() { return y + height; }
        /** @return horizontal center in canvas pixels */
        public double centerX() { return x + width / 2; }
        /** @return vertical center in canvas pixels */
        public double centerY() { return y + height / 2; }
    }

    /** A transient line spanning the moving element and one alignment target. */
    public record Guide(double x1, double y1, double x2, double y2) { }
    /** A vertical guide corresponds to an x snap; a horizontal guide to a y snap. */
    public record Result(double x, double y, Guide verticalGuide, Guide horizontalGuide) { }
    private record Match(double position, double distance, double alignedPoint, Rect target) { }

    private DragSnap() { }

    /** @return nearest alignment within {@link #SNAP_THRESHOLD} */
    public static Result snapToNearest(Rect moving, List<Rect> neighbors) {
        return snapToNearest(moving, neighbors, SNAP_THRESHOLD);
    }

    /** @return nearest alignment within the supplied distance in canvas pixels */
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
        for (Rect target : neighbors) {
            double[] targetX = {target.x(), target.centerX(), target.right()};
            double[] targetY = {target.y(), target.centerY(), target.bottom()};
            for (double own : movingX) for (double other : targetX) {
                double distance = Math.abs(other - own);
                double proposed = moving.x() + other - own;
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
        Guide xGuide = horizontal == null ? null : new Guide(
                horizontal.alignedPoint(), Math.min(placed.y(), horizontal.target().y()),
                horizontal.alignedPoint(), Math.max(placed.bottom(), horizontal.target().bottom()));
        Guide yGuide = vertical == null ? null : new Guide(
                Math.min(placed.x(), vertical.target().x()), vertical.alignedPoint(),
                Math.max(placed.right(), vertical.target().right()), vertical.alignedPoint());
        return new Result(x, y, xGuide, yGuide);
    }
}
