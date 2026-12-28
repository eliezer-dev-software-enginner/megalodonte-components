package megalodonte.components.inputs;

import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.control.Button;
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
    /** Eye button and plain-text twin, or {@code null} before {@link #enableVisibilityToggle()}. */
    private VisibilityToggle toggle;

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
        if (toggle != null) return this;
        toggle = new VisibilityToggle((PasswordField) field, container);
        right(toggle.button());
        return this;
    }

    /**
     * Returns the plain-text twin used while the password is visible.
     *
     * @return the revealed field, or {@code null} before {@link #enableVisibilityToggle()}
     */
    public TextField revealedControl() { return toggle == null ? null : toggle.revealed(); }
    /**
     * Returns the eye button.
     *
     * @return the toggle button, or {@code null} before {@link #enableVisibilityToggle()}
     */
    public Button visibilityControl() { return toggle == null ? null : toggle.button(); }
}
