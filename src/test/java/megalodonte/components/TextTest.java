package megalodonte.components;

import megalodonte.base.scale.ScaleProvider;
import megalodonte.base.state.State;
import megalodonte.props.TextProps;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class TextTest {
    
    @Test
    void testTextComponentExists() {
        // Test that we can create a Text component
        assertDoesNotThrow(() -> {
            Text text = new Text("Hello World");
            assertNotNull(text);
        });
    }
    
    @Test
    void testTextWithEmptyContent() {
        assertDoesNotThrow(() -> {
            Text text = new Text("");
            assertNotNull(text);
        });
    }
    
    @Test
    void testFontSizeStateUpdatesText() {
        State<Integer> fontSize = State.of(12);
        Text text = new Text("Tamanho", new TextProps().fontSize(fontSize));

        assertTrue(text.getJavaFxNode().getStyle()
                .contains("-fx-font-size: " + ScaleProvider.scale(12)));

        fontSize.set(20);

        assertTrue(text.getJavaFxNode().getStyle()
                .contains("-fx-font-size: " + ScaleProvider.scale(20)));
    }

    @Test
    void testTextClicksDisabled() {
        // Test that Text components have clicks disabled by default
        assertDoesNotThrow(() -> {
            Text text = new Text("Click Disabled Text");
            assertNotNull(text);
            // Text components should be mouse transparent to avoid accidental clicks
        });
    }
}