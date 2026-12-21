package megalodonte.props;

import javafx.scene.layout.Region;
import megalodonte.base.scale.ScaleProvider;
import megalodonte.base.theme.ThemeManager;
import megalodonte.components.Circle;
import megalodonte.components.Square;
import megalodonte.contracts.ShapePropsContract;
import megalodonte.theme.DefaultTheme;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ShapePropsTest {
    @BeforeEach void theme() { ThemeManager.setTheme(new DefaultTheme()); }

    @Test
    void squareHasFixedSizeColorAndRadius() {
        var props = new ShapeProps().bgColor("#EEF2F7").borderRadius(14);
        var region = (Region) new Square(56, props).getJavaFxNode();
        assertInstanceOf(ShapePropsContract.class, props);
        assertEquals(ScaleProvider.scale(56), region.getPrefWidth());
        assertEquals(region.getPrefWidth(), region.getMaxHeight());
        String style = region.getStyle();
        assertTrue(style.contains("#EEF2F7"), style);
        assertTrue(style.contains(ScaleProvider.scale(14) + "px"), style);
    }

    @Test
    void circleUsesThemeHoverByDefaultAndFullRadius() {
        var region = (Region) new Circle(40).getJavaFxNode();
        String style = region.getStyle();
        assertTrue(style.contains(new DefaultTheme().colors().hover()), style);
        assertTrue(style.contains("10000px"), style);
    }
}
