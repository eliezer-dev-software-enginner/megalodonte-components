package megalodonte.styles.util;

import megalodonte.common_platform.LinearGradient;
import megalodonte.contracts.GradientBackgroundContract;
import megalodonte.props.ButtonProps;
import megalodonte.props.CardProps;
import megalodonte.props.ContainerProps;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class GradientPaintTest {
    @Test void convertsSharedGradientToJavaFxCss() {
        assertEquals("linear-gradient(to right, #07529B, #00345F)",
                StyleUtils.toFxPaint(LinearGradient.horizontal("#07529B", "#00345F")));
        assertEquals("linear-gradient(to bottom, #FFF, #EEE, #DDD)",
                StyleUtils.toFxPaint(LinearGradient.vertical("#FFF", "#EEE", "#DDD")));
        assertEquals("linear-gradient(to top right, #000, #FFF)",
                StyleUtils.toFxPaint(LinearGradient.of(45, "#000", "#FFF")));
    }

    @Test void propsShareTheGradientContract() {
        assertInstanceOf(GradientBackgroundContract.class, new CardProps());
        assertInstanceOf(GradientBackgroundContract.class, new ContainerProps());
        ButtonProps button = new ButtonProps().bgGradient("#07529B", "#00345F");
        assertEquals(0, button.resolveBackgroundGradient().angle());
        assertNull(button.outlined().resolveBackgroundGradient());
    }
}
