package megalodonte.components;

import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;
import megalodonte.base.state.State;
import megalodonte.base.theme.ThemeManager;
import megalodonte.theme.DefaultTheme;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.testfx.framework.junit5.ApplicationTest;
import org.testfx.util.WaitForAsyncUtils;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

/** Verifica o modo de valor livre do Select pesquisável. */
class SelectCustomValuesTest extends ApplicationTest {
    private StackPane root;

    @Override public void start(Stage stage) {
        ThemeManager.setTheme(new DefaultTheme());
        root = new StackPane();
        stage.setScene(new Scene(root, 320, 120));
        stage.show();
    }

    @BeforeEach void clearRoot() {
        interact(() -> root.getChildren().clear());
    }

    @Test void customTextIsKeptInStateWhileTypingAndAfterFocusLoss() {
        var selected = State.of("");
        var select = new Select<String>()
                .items(List.of("PP", "P", "M", "G", "GG"))
                .value(selected)
                .displayText(size -> size)
                .searchable()
                .allowCustomText();
        var editor = attach(select);

        interact(() -> editor.setText("G3-CUSTOM"));
        WaitForAsyncUtils.waitForFxEvents();
        assertEquals("G3-CUSTOM", selected.get());
        assertEquals("G3-CUSTOM", editor.getText());

        var other = new Button("outro");
        interact(() -> {
            root.getChildren().add(other);
            editor.requestFocus();
            other.requestFocus();
        });
        WaitForAsyncUtils.waitForFxEvents();
        assertEquals("G3-CUSTOM", selected.get());
        assertEquals("G3-CUSTOM", editor.getText());
    }

    @Test void customValueComingFromStateIsShownInEditor() {
        var selected = State.of("G3-CUSTOM");
        var select = new Select<String>()
                .items(List.of("PP", "P", "M", "G", "GG"))
                .value(selected)
                .displayText(size -> size)
                .searchable()
                .allowCustomText();
        var editor = attach(select);
        assertEquals("G3-CUSTOM", editor.getText());

        interact(() -> selected.set("99-OUTRO"));
        WaitForAsyncUtils.waitForFxEvents();
        assertEquals("99-OUTRO", editor.getText());
    }

    @Test void strictSelectStillClearsStateForUnknownText() {
        var selected = State.of("M");
        var select = new Select<String>()
                .items(List.of("PP", "P", "M", "G", "GG"))
                .value(selected)
                .displayText(size -> size)
                .searchable();
        var editor = attach(select);

        interact(() -> editor.setText("G3-CUSTOM"));
        WaitForAsyncUtils.waitForFxEvents();
        assertNull(selected.get());
        assertEquals("G3-CUSTOM", editor.getText());
    }

    @Test void customValuesMapperConvertsTypedTextToTypedValue() {
        var selected = State.of(new Size("M"));
        var select = new Select<Size>()
                .items(List.of(new Size("PP"), new Size("M"), new Size("G")))
                .value(selected)
                .displayText(Size::label)
                .searchable()
                .allowCustomValues(Size::new);
        var editor = attach(select);

        interact(() -> editor.setText("G3-CUSTOM"));
        WaitForAsyncUtils.waitForFxEvents();
        assertEquals(new Size("G3-CUSTOM"), selected.get());
        assertEquals("G3-CUSTOM", editor.getText());
    }

    private javafx.scene.control.TextField attach(Select<?> select) {
        @SuppressWarnings("unchecked")
        var comboBox = (javafx.scene.control.ComboBox<?>) select.getJavaFxNode();
        interact(() -> root.getChildren().add(comboBox));
        WaitForAsyncUtils.waitForFxEvents();
        return ((javafx.scene.control.ComboBox<String>) comboBox).getEditor();
    }

    private record Size(String label) { }
}
