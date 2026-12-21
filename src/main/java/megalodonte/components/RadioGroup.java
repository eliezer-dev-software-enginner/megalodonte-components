package megalodonte.components;

import javafx.scene.control.RadioButton;
import javafx.scene.control.ToggleGroup;
import javafx.scene.layout.VBox;
import megalodonte.base.components.Component;
import megalodonte.base.state.State;
import megalodonte.base.theme.ThemeManager;

import java.util.HashSet;
import java.util.List;
import java.util.Objects;

/**
 * An accessible, single-choice group bound to a string state.
 *
 * <p>Renders one JavaFX {@link RadioButton} per option, stacked in a {@link VBox}
 * with 8 px spacing and sharing a {@link ToggleGroup}. The buttons are created once;
 * only the selection follows the state. The radio mark uses the theme primary color
 * read at construction.</p>
 */
public final class RadioGroup extends Component {
    /**
     * One selectable value and its visible label.
     *
     * @param value value written to the state when chosen; not blank and unique
     *              within the group
     * @param label text shown next to the radio button and used as its accessible text
     */
    public record Option(String value, String label) {
        /**
         * Validates the option.
         *
         * @throws IllegalArgumentException if the value or the label is blank
         */
        public Option {
            if (value == null || value.isBlank()) throw new IllegalArgumentException("Option value is blank");
            if (label == null || label.isBlank()) throw new IllegalArgumentException("Option label is blank");
        }
    }

    private final ToggleGroup controls = new ToggleGroup();

    /**
     * Builds the group and binds it in both directions to {@code selected}.
     *
     * <p>Choosing a button writes its option value to the state. Setting the state
     * selects the matching button; {@code null}, blank or a value matching no option
     * clears the selection (the state keeps the unknown value). Clearing does not
     * write back to the state. Listeners run on the thread that changes the state,
     * which must be the JavaFX Application Thread once the group is showing.</p>
     *
     * @param accessibleLabel text read by screen readers for the whole group
     * @param options         choices in display order
     * @param selected        value of the chosen option
     * @throws IllegalArgumentException if the label is blank, the options are empty
     *                                  or two options share a value
     * @throws NullPointerException     if {@code options} or {@code selected} is
     *                                  {@code null}, or no theme is set
     */
    public RadioGroup(String accessibleLabel, List<Option> options, State<String> selected) {
        super(new VBox(8));
        if (accessibleLabel == null || accessibleLabel.isBlank()) {
            throw new IllegalArgumentException("accessibleLabel must not be blank");
        }
        Objects.requireNonNull(options, "options");
        Objects.requireNonNull(selected, "selected");
        if (options.isEmpty()) throw new IllegalArgumentException("RadioGroup requires an option");
        var values = new HashSet<String>();
        var box = (VBox) node;
        box.setAccessibleText(accessibleLabel);
        for (Option option : options) {
            if (!values.add(option.value())) throw new IllegalArgumentException("Duplicate option: " + option.value());
            var button = new RadioButton(option.label());
            button.setUserData(option.value());
            button.setToggleGroup(controls);
            button.setAccessibleText(option.label());
            button.setStyle("-fx-mark-color: " + ThemeManager.theme().colors().primary() + ";");
            box.getChildren().add(button);
        }
        controls.selectedToggleProperty().addListener((ignored, oldValue, value) -> {
            if (value != null) selected.set((String) value.getUserData());
        });
        selected.subscribe(value -> {
            if (value == null || value.isBlank()) {
                controls.selectToggle(null);
                return;
            }
            for (var toggle : controls.getToggles()) {
                if (value.equals(toggle.getUserData())) {
                    if (controls.getSelectedToggle() != toggle) controls.selectToggle(toggle);
                    return;
                }
            }
            controls.selectToggle(null);
        });
    }
}
