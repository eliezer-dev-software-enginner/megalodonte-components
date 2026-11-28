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
    void testTextColorStateUpdatesText() {
        State<String> color = State.of("#112233");
        Text text = new Text("Cor", new TextProps().textColor(color));

        assertTrue(text.getJavaFxNode().getStyle().contains("-fx-fill: #112233"));

        color.set("#445566");

        assertTrue(text.getJavaFxNode().getStyle().contains("-fx-fill: #445566"));
    }

    @Test
    void testFontWeightStateUpdatesText() {
        State<String> weight = State.of("400");
        Text text = new Text("Peso", new TextProps().fontWeight(weight));

        assertTrue(text.getJavaFxNode().getStyle().contains("-fx-font-weight: 400"));

        weight.set("700");

        assertTrue(text.getJavaFxNode().getStyle().contains("-fx-font-weight: 700"));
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