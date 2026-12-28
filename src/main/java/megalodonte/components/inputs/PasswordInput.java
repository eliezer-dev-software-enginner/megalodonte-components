package megalodonte.components.inputs;

import javafx.scene.control.PasswordField;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import megalodonte.props.InputProps;
import megalodonte.base.state.State;

/**
 * Password input with an eye button on the right, which shows the text and masks it again. The state
 * follows what is typed in both modes.
 */
public class PasswordInput extends InputBase {
    private final VisibilityToggle toggle;

    /**
     * Creates a password input bound to a state, with the visibility toggle installed.
     *
     * @param state the password state
     * @param props appearance and size options
     */
    public PasswordInput(State<String> state, InputProps props) {
        super(new PasswordField(), props);
        bind(state);
        toggle = new VisibilityToggle((PasswordField) field, container);
        right(toggle.button());
    }

    /** {@inheritDoc} Also runs while the password is visible. */
    @Override
    public InputBase onEnter(Runnable handler) {
        toggle.revealed().addEventHandler(KeyEvent.KEY_PRESSED, event -> {
            if (event.getCode() == KeyCode.ENTER) handler.run();
        });
        return super.onEnter(handler);
    }

    /** Moves the keyboard focus to the field in use, masked or visible, on the JavaFX application thread. */
    @Override
    public void requestFocus() {
        megalodonte.base.UI.runOnUi(() -> toggle.visibleField().requestFocus());
    }
}
