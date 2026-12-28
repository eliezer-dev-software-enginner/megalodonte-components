package megalodonte.components.inputs;

import javafx.beans.binding.Bindings;
import javafx.scene.Group;
import javafx.scene.control.Button;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Line;
import javafx.scene.shape.SVGPath;

/**
 * Eye button that shows and masks a password. The password field stays in the box and keeps its
 * bindings; a plain-text twin mirrors its text, look and enabled state, and only one of them is visible.
 */
final class VisibilityToggle {
    private final TextField password;
    private final TextField revealed = new TextField();
    private final Button button = new Button();
    // Selection captured before focus moves to the button, restored on the field that becomes
    // visible; hasSavedSelection marks it as pending.
    private int savedAnchor;
    private int savedCaret;
    private boolean hasSavedSelection;

    /**
     * Adds the hidden twin to the box. The caller places {@link #button()}. The icon color is the theme
     * {@code secondary} read once here, so a theme must be set.
     *
     * @param password  the bound field
     * @param container the box that holds it
     */
    VisibilityToggle(PasswordField password, StackPane container) {
        this.password = password;
        Bindings.bindContent(revealed.getStylesheets(), password.getStylesheets());
        revealed.textProperty().bindBidirectional(password.textProperty());
        revealed.promptTextProperty().bind(password.promptTextProperty());
        revealed.styleProperty().bind(password.styleProperty());
        revealed.disableProperty().bind(password.disableProperty());
        revealed.editableProperty().bind(password.editableProperty());
        revealed.minHeightProperty().bind(password.minHeightProperty());
        revealed.prefHeightProperty().bind(password.prefHeightProperty());
        revealed.maxHeightProperty().bind(password.maxHeightProperty());
        revealed.setVisible(false);
        revealed.setManaged(false);
        container.getChildren().add(revealed);

        var eye = new SVGPath();
        eye.setContent("M2 12 C5 7 8 5 12 5 C16 5 19 7 22 12 C19 17 16 19 12 19 C8 19 5 17 2 12 Z M12 9 A3 3 0 1 0 12 15 A3 3 0 1 0 12 9");
        eye.setFill(Color.TRANSPARENT);
        Color iconColor = Color.web(megalodonte.base.theme.ThemeManager.theme().colors().secondary());
        eye.setStroke(iconColor);
        eye.setStrokeWidth(1.6);
        var slash = new Line(3, 21, 21, 3);
        slash.setStroke(iconColor);
        slash.setStrokeWidth(1.6);
        slash.setVisible(false);
        button.setGraphic(new Group(eye, slash));
        button.setStyle("-fx-background-color: transparent; -fx-border-color: transparent; -fx-padding: 4;");
        button.setFocusTraversable(true);
        button.setAccessibleText("Mostrar senha");
        for (TextField field : new TextField[] {password, revealed})
            field.focusedProperty().addListener((ignored, wasFocused, focused) -> {
                if (wasFocused && !focused && field.isVisible() && !hasSavedSelection) rememberSelection(field);
            });
        button.addEventFilter(MouseEvent.MOUSE_PRESSED, event -> rememberSelection(visibleField()));
        button.setOnAction(event -> {
            boolean show = !revealed.isVisible();
            TextField source = visibleField();
            int anchor = hasSavedSelection ? savedAnchor : source.getAnchor();
            int caret = hasSavedSelection ? savedCaret : source.getCaretPosition();
            revealed.setVisible(show);
            revealed.setManaged(show);
            password.setVisible(!show);
            password.setManaged(!show);
            slash.setVisible(show);
            button.setAccessibleText(show ? "Ocultar senha" : "Mostrar senha");
            TextField target = visibleField();
            target.requestFocus();
            target.selectRange(Math.min(anchor, target.getLength()), Math.min(caret, target.getLength()));
            hasSavedSelection = false;
        });
    }

    /** @return the eye button */
    Button button() { return button; }

    /** @return the plain-text twin used while the password is visible */
    TextField revealed() { return revealed; }

    /** @return the field the user sees now */
    TextField visibleField() { return revealed.isVisible() ? revealed : password; }

    /**
     * Stores the anchor and caret of a field so the selection survives the switch.
     *
     * @param source the field currently visible
     */
    private void rememberSelection(TextField source) {
        savedAnchor = source.getAnchor();
        savedCaret = source.getCaretPosition();
        hasSavedSelection = true;
    }
}
