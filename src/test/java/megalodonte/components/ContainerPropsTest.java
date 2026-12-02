package megalodonte.components;

import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import megalodonte.base.theme.ThemeManager;
import megalodonte.components.layout_components.Container;
import megalodonte.props.ContainerProps;
import megalodonte.theme.DefaultTheme;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ContainerPropsTest {
    @BeforeEach
    void setUp() {
        ThemeManager.setTheme(new DefaultTheme());
    }

    @Test
    void keepsContentWidthByDefault() {
        ContainerProps props = new ContainerProps();
        Region node = (Region) new Container(props).getJavaFxNode();

        assertFalse(props.hasFillWidth());
        assertEquals(Region.USE_COMPUTED_SIZE, node.getMaxWidth());
        assertNull(HBox.getHgrow(node));
    }

    @Test
    void fillsAvailableWidthWhenRequested() {
        ContainerProps props = new ContainerProps().fillWidth();
        Container container = new Container(props);
        Region node = (Region) container.getJavaFxNode();

        assertTrue(props.hasFillWidth());
        assertSame(props, container.props());
        assertEquals(Double.MAX_VALUE, node.getMaxWidth());
        assertEquals(Priority.ALWAYS, HBox.getHgrow(node));
    }
}
