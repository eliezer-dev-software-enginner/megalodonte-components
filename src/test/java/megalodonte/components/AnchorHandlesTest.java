package megalodonte.components;

import javafx.geometry.Point2D;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class AnchorHandlesTest {
    @Test
    void picksNearestEdgeOnlyInsideHandleRadius() {
        var left = new AnchorHandles.Candidate("first", AnchorHandles.Side.LEFT, new Point2D(30, 40));
        var right = new AnchorHandles.Candidate("second", AnchorHandles.Side.RIGHT, new Point2D(45, 40));
        assertEquals(right, AnchorHandles.nearest(List.of(left, right), new Point2D(43, 40)));
        assertNull(AnchorHandles.nearest(List.of(left, right), new Point2D(100, 100)));
    }
}
