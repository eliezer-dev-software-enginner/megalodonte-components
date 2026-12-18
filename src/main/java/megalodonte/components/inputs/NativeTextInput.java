package megalodonte.components.inputs;

import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.control.Button;
import javafx.scene.Group;
import javafx.scene.shape.Line;
import javafx.scene.shape.SVGPath;
import javafx.scene.paint.Color;
import javafx.scene.input.MouseEvent;
import megalodonte.props.InputProps;

/**
 * Megalodonte's native single-line field for declarative, session-owned bindings.
 * <p>
 * A plain or password {@link TextField} in the {@link InputBase} box, styled with
 * {@code text-field.css} when the resource is present. The caller binds it (the
 * control is exposed through {@link #control()}). Password fields can get a
 * show/hide toggle that keeps the bound PasswordField in place.
 */
public final class NativeTextInput extends InputBase {
    private TextField revealedField;
    private Button visibilityButton;
    // Selection captured before focus moves to the toggle button, restored on the field
    // that becomes visible; hasSavedSelection marks it as pending.
    private int savedAnchor;
    private int savedCaret;
    private boolean hasSavedSelection;

    /**
     * Creates the field.
     *
     * @param password {@code true} for a {@link PasswordField} that masks the text
     * @param props    appearance and size options
     */
    public NativeTextInput(boolean password, InputProps props) {
        super(password ? new PasswordField() : new TextField(), props);
        var stylesheet = getClass().getResource("/text-field.css");
        if (stylesheet != null) field.getStylesheets().add(stylesheet.toExternalForm());
    }

    /**
     * Returns the bound text control (a {@link PasswordField} for password inputs).
     *
     * @return the field that holds the value
     */
    public TextField control() { return (TextField) field; }

    /**
     * The bound PasswordField stays in place; the revealed field mirrors its text.
     * <p>
     * Adds a hidden TextField whose text is bound bidirectionally to the password field
     * and whose prompt, inline style and heights follow it, plus an eye button on the
     * right. Each click shows one field and hides the other, moves the focus to it and
     * restores the previous selection; the accessible text switches between "Mostrar
     * senha" and "Ocultar senha". The icon color is the theme {@code secondary} read
     * once here, so a theme must be set and later theme changes do not recolor it.
     * Calling it again does nothing.
     *
     * @return this input, for chaining
     * @throws IllegalStateException if the input is not a password field
     */
    public NativeTextInput enableVisibilityToggle() {
        if (!(field instanceof PasswordField)) throw new IllegalStateException("Visibility toggle requires a password field");
        if (visibilityButton != null) return this;
        var stylesheet = getClass().getResource("/text-field.css");
        revealedField = new TextField();
        if (stylesheet != null) revealedField.getStylesheets().add(stylesheet.toExternalForm());
        revealedField.textProperty().bindBidirectional(field.textProperty());
        revealedField.promptTextProperty().bind(field.promptTextProperty());
        revealedField.styleProperty().bind(field.styleProperty());
        revealedField.minHeightProperty().bind(field.minHeightProperty());
        revealedField.prefHeightProperty().bind(field.prefHeightProperty());
        revealedField.maxHeightProperty().bind(field.maxHeightProperty());
        revealedField.setVisible(false);
        revealedField.setManaged(false);
        container.getChildren().add(revealedField);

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
        visibilityButton = new Button();
        visibilityButton.setGraphic(new Group(eye, slash));
        visibilityButton.setStyle("-fx-background-color: transparent; -fx-border-color: transparent; -fx-padding: 4;");
        visibilityButton.setFocusTraversable(true);
        visibilityButton.setAccessibleText("Mostrar senha");
        field.focusedProperty().addListener((ignored, wasFocused, focused) -> {
            if (wasFocused && !focused && field.isVisible() && !hasSavedSelection)
                rememberSelection((TextField) field);
        });
        revealedField.focusedProperty().addListener((ignored, wasFocused, focused) -> {
            if (wasFocused && !focused && revealedField.isVisible() && !hasSavedSelection)
                rememberSelection(revealedField);
        });
        visibilityButton.addEventFilter(MouseEvent.MOUSE_PRESSED,
                event -> rememberSelection(revealedField.isVisible() ? revealedField : (TextField) field));
        visibilityButton.setOnAction(event -> {
            boolean show = !revealedField.isVisible();
            TextField source = show ? (TextField) field : revealedField;
            int anchor = hasSavedSelection ? savedAnchor : source.getAnchor();
            int caret = hasSavedSelection ? savedCaret : source.getCaretPosition();
            revealedField.setVisible(show);
            revealedField.setManaged(show);
            field.setVisible(!show);
            field.setManaged(!show);
            slash.setVisible(show);
            visibilityButton.setAccessibleText(show ? "Ocultar senha" : "Mostrar senha");
            TextField target = show ? revealedField : (TextField) field;
            target.requestFocus();
            target.selectRange(Math.min(anchor, target.getLength()), Math.min(caret, target.getLength()));
            hasSavedSelection = false;
        });
        right(visibilityButton);
        return this;
    }

    /**
     * Returns the plain-text twin used while the password is visible.
     *
     * @return the revealed field, or {@code null} before {@link #enableVisibilityToggle()}
     */
    public TextField revealedControl() { return revealedField; }
    /**
     * Returns the eye button.
     *
     * @return the toggle button, or {@code null} before {@link #enableVisibilityToggle()}
     */
    public Button visibilityControl() { return visibilityButton; }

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
