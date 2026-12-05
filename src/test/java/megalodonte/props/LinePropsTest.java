package megalodonte.props;

import javafx.scene.layout.Region;
import megalodonte.base.scale.ScaleProvider;
import megalodonte.base.state.State;
import megalodonte.components.HorizontalLine;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LinePropsTest {

    /** Confirma que largura, espessura e preenchimento acompanham seus estados. */
    @Test
    void reactivePropertiesUpdateTheExistingLine() {
        State<Boolean> fillWidth = State.of(false);
        State<Double> width = State.of(180.0);
        State<Double> height = State.of(1.0);
        State<String> color = State.of("#112233");
        var line = new HorizontalLine(new LineProps()
                .fillWidth(fillWidth)
                .width(width)
                .height(height)
                .color(color));
        var region = (Region) line.getJavaFxNode();

        assertEquals(ScaleProvider.scale(180), region.getPrefWidth());
        assertEquals(ScaleProvider.scale(1), region.getPrefHeight());
        assertTrue(region.getStyle().contains("#112233"));

        width.set(240.0);
        height.set(2.0);
        color.set("#445566");

        assertEquals(ScaleProvider.scale(240), region.getPrefWidth());
        assertEquals(ScaleProvider.scale(2), region.getPrefHeight());
        assertTrue(region.getStyle().contains("#445566"));

        fillWidth.set(true);
        assertEquals(Double.MAX_VALUE, region.getMaxWidth());
        assertEquals(ScaleProvider.scale(240), region.getPrefWidth());

        width.set(320.0);
        assertEquals(ScaleProvider.scale(320), region.getPrefWidth());
        fillWidth.set(false);
        assertEquals(ScaleProvider.scale(320), region.getPrefWidth());
        assertEquals(ScaleProvider.scale(320), region.getMaxWidth());
    }
}
