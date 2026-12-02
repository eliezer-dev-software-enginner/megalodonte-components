package megalodonte.components;

import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import megalodonte.base.scale.ScaleProvider;
import megalodonte.base.theme.ThemeManager;
import megalodonte.props.MenuBarProps;
import megalodonte.theme.DefaultTheme;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.testfx.framework.junit5.ApplicationTest;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

class MenuBarPropsTest extends ApplicationTest {
    @Override
    public void start(Stage stage) {
        ThemeManager.setTheme(new DefaultTheme());
        stage.setScene(new Scene(new StackPane(), 320, 80));
        stage.show();
    }

    @BeforeEach
    void setUp() {
        ScaleProvider.setScale(1.0);
    }

    @Test
    void alignsFirstMenuTitleWithSiblingContentByDefault() {
        interact(() -> {
            Menu menu = new Menu("Opções");
            HBox bar = (HBox) new MenuBar().menu(menu).getJavaFxNode();

            assertEquals(Insets.EMPTY, bar.getPadding());
            StackPane trigger = (StackPane) menu.getTrigger().getJavaFxNode();
            VBox titleContainer = (VBox) trigger.getChildren().getFirst();
            assertEquals(0, titleContainer.getPadding().getLeft());
            assertEquals(8, titleContainer.getPadding().getTop());
            assertEquals(8, titleContainer.getPadding().getRight());
            assertEquals(8, titleContainer.getPadding().getBottom());
        });
    }

    @Test
    void appliesPerSidePaddingFromProps() {
        MenuBarProps props = new MenuBarProps()
                .paddingTop(1)
                .paddingRight(2)
                .paddingDown(3)
                .paddingLeft(4);

        interact(() -> {
            HBox bar = (HBox) new MenuBar(props).getJavaFxNode();

            assertEquals(new Insets(1, 2, 3, 4), bar.getPadding());
            assertSame(props, new MenuBar(props).props());
        });
    }
}
