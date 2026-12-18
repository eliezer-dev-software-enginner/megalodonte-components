package megalodonte.components.inputs;

import javafx.scene.control.Button;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.control.TextInputControl;
import megalodonte.props.InputProps;
import megalodonte.base.state.State;

/**
 * Password input with a show/hide toggle button on the right.
 * <p>
 * The toggle swaps the field shown in the box between two extra controls (a
 * PasswordField and a TextField), copying the text of the original bound field.
 * Those swapped-in controls are not bound to the state, not themed and do not get
 * {@code text-field.css}, and each toggle binds the original field to the state
 * once more. {@link NativeTextInput#enableVisibilityToggle()} implements the same
 * feature while keeping one bound field.
 */
public class PasswordInput extends InputBase {

    private final PasswordField passwordField = new PasswordField();
    private final TextField textField = new TextField();
    private boolean visible = false;

    /**
     * Creates a password input bound to a state, with the visibility toggle installed.
     *
     * @param state the password state
     * @param props appearance and size options
     */
    public PasswordInput(State<String> state, InputProps props) {
        super(new PasswordField(), props);

        bind(state);
        installToggle(state);
    }

    /**
     * Adds the eye button on the right; each click flips between the hidden and the
     * revealed control as described on the class.
     *
     * @param state the state re-bound after each toggle
     */
    private void installToggle(State<String> state) {
        Button toggle = new Button("👁");

        toggle.setOnAction(e -> {
            visible = !visible;

            container.getChildren().remove(field);

            TextInputControl newField =
                    visible ? textField : passwordField;

            newField.setText(field.getText());
            container.getChildren().add(0, newField);

            bind(state);
        });

        right(toggle);
    }
}