package megalodonte.components;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class DragSnapTest {
    @Test
    void comparesLeftCenterAndRightAndChoosesNearestCandidate() {
        DragSnap.Rect moving = new DragSnap.Rect(49, 50, 20, 20);
        DragSnap.Rect target = new DragSnap.Rect(40, 100, 40, 20);
        DragSnap.Result result = DragSnap.snapToNearest(moving, List.of(target));
        assertEquals(50, result.x());
        assertEquals(50, result.y());
        assertEquals(new DragSnap.Guide(60, 50, 60, 120), result.verticalGuide());
        assertNull(result.horizontalGuide());

        result = DragSnap.snapToNearest(new DragSnap.Rect(57, 50, 40, 20),
                List.of(new DragSnap.Rect(100, 100, 40, 20)));
        assertEquals(60, result.x());
        assertEquals(100, result.verticalGuide().x1());
    }

    @Test
    void comparesTopCenterAndBottomAndExtendsHorizontalGuideAcrossBothElements() {
        DragSnap.Result result = DragSnap.snapToNearest(new DragSnap.Rect(200, 96, 40, 20),
                List.of(new DragSnap.Rect(100, 100, 40, 20)));
        assertEquals(100, result.y());
        assertEquals(new DragSnap.Guide(100, 100, 240, 100), result.horizontalGuide());
        assertNull(result.verticalGuide());

        result = DragSnap.snapToNearest(new DragSnap.Rect(200, 87, 40, 20),
                List.of(new DragSnap.Rect(100, 100, 40, 40)));
        assertEquals(90, result.y()); // moving centerY 100 aligns with target top 100

        result = DragSnap.snapToNearest(new DragSnap.Rect(200, 77, 40, 20),
                List.of(new DragSnap.Rect(100, 100, 40, 40)));
        assertEquals(80, result.y()); // moving bottom 100 aligns with target top 100
    }

    @Test
    void nearestDistanceWinsWithinInclusiveThreshold() {
        DragSnap.Rect moving = new DragSnap.Rect(98, 50, 40, 20);
        DragSnap.Result result = DragSnap.snapToNearest(moving, List.of(
                new DragSnap.Rect(102, 100, 40, 20), new DragSnap.Rect(99, 100, 40, 20)));
        assertEquals(99, result.x());
        assertEquals(99, result.verticalGuide().x1());

        result = DragSnap.snapToNearest(new DragSnap.Rect(95.9, 50, 40, 20),
                List.of(new DragSnap.Rect(100, 100, 40, 20)));
        assertEquals(95.9, result.x());
        assertNull(result.verticalGuide());
    }

    @Test
    void doesNotSnapOutsideCanvasBounds() {
        DragSnap.Result result = DragSnap.snapToNearest(new DragSnap.Rect(0, 50, 40, 20),
                List.of(new DragSnap.Rect(3, 100, 40, 20)), DragSnap.SNAP_THRESHOLD, 0.5, 500);
        assertEquals(0, result.x());
        assertNull(result.verticalGuide());
    }
}
