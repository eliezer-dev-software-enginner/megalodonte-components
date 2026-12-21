package megalodonte.components;

import javafx.scene.control.CheckBox;
import megalodonte.base.components.Component;
import megalodonte.base.state.State;
import megalodonte.props.CheckboxProps;

/**
 * Native check box with a text label, bound in both directions to a boolean
 * state: user clicks set the state, and state changes update the box. Because
 * {@link State#set(Object)} ignores equal values and the JavaFX property does
 * not fire for an unchanged value, the two directions do not echo forever.
 * <p>
 * Rendered as a JavaFX {@link CheckBox}; font, text color and box styling come
 * from {@link CheckboxProps} and the current theme.
 * </p>
 */
public class Checkbox extends Component {

    private final CheckBox javaFxCheckbox;

    /**
     * Creates a check box with default label styling.
     *
     * @param label text shown next to the box
     * @param state checked value; written on the JavaFX Application Thread when the user clicks
     */
    public Checkbox(String label, State<Boolean> state) {
        this(label, state, new CheckboxProps());
    }

    /**
     * Creates a check box with custom label styling.
     * <p>
     * The state is read immediately, so its current value sets the initial
     * check mark. Publish state changes on the JavaFX Application Thread. A
     * {@code null} state value cannot be shown: unboxing it into
     * {@code setSelected} throws a {@link NullPointerException}.
     * </p>
     *
     * @param label text shown next to the box
     * @param state checked value; must not be {@code null} nor hold {@code null}
     * @param props label text styling and box colors
     */
    public Checkbox(String label, State<Boolean> state, CheckboxProps props) {
        super(new CheckBox(label), props);
        this.javaFxCheckbox = (CheckBox) this.node;

        javaFxCheckbox.selectedProperty().addListener((obs, old, v) -> state.set(v));
        state.subscribe(javaFxCheckbox::setSelected);
    }
}
