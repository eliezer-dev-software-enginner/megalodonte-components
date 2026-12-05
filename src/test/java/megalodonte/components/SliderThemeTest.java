package megalodonte.components;

import javafx.scene.Scene;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.stage.Stage;
import megalodonte.base.state.State;
import megalodonte.base.theme.ThemeColors;
import megalodonte.base.theme.ThemeManager;
import megalodonte.theme.DefaultTheme;
import org.junit.jupiter.api.Test;
import org.testfx.framework.junit5.ApplicationTest;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class SliderThemeTest extends ApplicationTest {
    private State<Double> value;
    private javafx.scene.control.Slider control;

    @Override public void start(Stage stage) {
        ThemeManager.setTheme(new DefaultTheme());
        value = State.of(25.0);
        control = (javafx.scene.control.Slider) new Slider(0, 100, value).getJavaFxNode();
        stage.setScene(new Scene(new StackPane(control), 320, 80));
        stage.show();
    }

    @Test void usesThemeColorsAndTracksState() {
        interact(() -> {
            control.applyCss();
            Region track = (Region) control.lookup(".track");
            Region thumb = (Region) control.lookup(".thumb");
            assertNotNull(track);
            assertNotNull(thumb);
            assertEquals(Color.web(ThemeManager.theme().colors().border()),
                    track.getBackground().getFills().getFirst().getFill());
            assertEquals(Color.web(ThemeManager.theme().colors().primary()),
                    thumb.getBackground().getFills().getFirst().getFill());
            assertEquals(25.0, control.getValue());
            value.set(75.0);
            assertEquals(75.0, control.getValue());
        });
    }

    @Test void restylesWhenTheThemeChanges() {
        interact(() -> {
            try {
                ThemeManager.setTheme(new PurpleTheme());
                control.applyCss();
                Region track = (Region) control.lookup(".track");
                Region thumb = (Region) control.lookup(".thumb");
                assertEquals(Color.web(PurpleTheme.PRIMARY),
                        thumb.getBackground().getFills().getFirst().getFill());
                assertEquals(Color.web(PurpleTheme.BORDER),
                        track.getBackground().getFills().getFirst().getFill());
            } finally {
                ThemeManager.setTheme(new DefaultTheme());
            }
        });
    }

    private static final class PurpleTheme extends DefaultTheme {
        static final String PRIMARY = "#7c3aed";
        static final String BORDER = "#111827";

        @Override public ThemeColors colors() {
            return new ThemeColors(
                    "#f8fafc", "#ffffff", PRIMARY, "#64748b", "#1e293b", "#64748b",
                    BORDER, "#64748b", "#ede9fe", "#5b21b6", "#f5f3ff",
                    "#10b981", "#f59e0b", "#ef4444");
        }
    }
}
