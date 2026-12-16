package megalodonte.props;

import megalodonte.base.theme.ThemeManager;
import megalodonte.components.Card;
import megalodonte.components.Text;
import megalodonte.theme.DefaultTheme;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CardPropsTest {
    @BeforeEach void theme() { ThemeManager.setTheme(new DefaultTheme()); }

    /** borderColor sem borderWidth deve desenhar a borda com a espessura do tema. */
    @Test
    void borderColorAloneDrawsTheBorder() {
        var card = new Card(new Text("x"), new CardProps().borderColor("#cbd5e1"));
        String style = card.getJavaFxNode().getStyle();
        assertTrue(style.contains("-fx-border-color: #cbd5e1"), style);
        assertTrue(style.contains("-fx-border-width"), style);
    }

    @Test
    void noBorderWithoutColorOrWidth() {
        var card = new Card(new Text("x"), new CardProps());
        assertFalse(card.getJavaFxNode().getStyle().contains("#cbd5e1"));
    }

    @Test
    void zeroElevationDrawsFlatCard() {
        var flat = new Card(new Text("x"), new CardProps().elevation(0));
        var raised = new Card(new Text("x"), new CardProps());
        org.junit.jupiter.api.Assertions.assertNull(flat.getJavaFxNode().getEffect());
        org.junit.jupiter.api.Assertions.assertNotNull(raised.getJavaFxNode().getEffect());
    }
}
