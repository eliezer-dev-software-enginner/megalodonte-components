package megalodonte.components;

import javafx.application.Platform;
import javafx.scene.layout.StackPane;
import megalodonte.base.components.IconInterface;
import megalodonte.base.state.State;
import megalodonte.props.DatePickerProps;

import java.time.LocalDate;
import java.util.Locale;
import java.util.Objects;
import megalodonte.base.components.Component;
/**
 * Native date picker with an editable text field and a calendar popup.
 * <p>
 * Rendered as a JavaFX {@link javafx.scene.control.DatePicker}, which formats
 * and parses the text with the default locale's short date format. Unlike the
 * Android picker, which stores ISO-8601 text, the desktop picker works directly
 * with {@link LocalDate} and can be bound to a {@code State<LocalDate>}.
 * Without a state, read the value from the JavaFX node.
 * </p>
 */
public class DatePicker extends Component  {

    /** Creates a picker showing today's date, with default props. */
    public DatePicker() {
        this(new DatePickerProps());
    }

    /**
     * Creates a picker showing today's date.
     *
     * @param props styling options applied to the JavaFX node
     */
    public DatePicker(DatePickerProps props) {
        super(new javafx.scene.control.DatePicker(LocalDate.now()), props);
    }

    /**
     * Creates a picker bound to a date state, with default props.
     *
     * @param state selected date; see {@link #DatePicker(State, DatePickerProps)}
     */
    public DatePicker(State<LocalDate> state) {
        this(state, new DatePickerProps());
    }

    /**
     * Creates a picker bound in both directions to a date state.
     * <p>
     * The picker starts with the state's date, or today when it is
     * {@code null} (the state itself is left {@code null} until the user picks
     * a date). Picking a date writes it to the state; setting the state moves
     * the picker. A {@code null} is never propagated in either direction, so
     * neither side can clear the other.
     * </p>
     *
     * @param state selected date; written on the JavaFX Application Thread
     * @param props styling options applied to the JavaFX node
     * @throws NullPointerException when {@code state} is {@code null}
     */
    public DatePicker(State<LocalDate> state, DatePickerProps props) {
        super(new javafx.scene.control.DatePicker(state.get() != null ? state.get() : LocalDate.now()), props);
        bind(state);
    }

    /**
     * Creates a picker with a fixed initial date and default props.
     *
     * @param initialValue date shown first, or {@code null} for an empty field
     */
    public DatePicker(LocalDate initialValue) {
        this(initialValue, new DatePickerProps());
    }


    /**
     * Creates a picker with a fixed initial date.
     *
     * @param initialValue date shown first, or {@code null} for an empty field
     * @param props        styling options applied to the JavaFX node
     */
    public DatePicker(LocalDate initialValue, DatePickerProps props) {
        super(new javafx.scene.control.DatePicker(initialValue), props);
    }

    /**
     * Replaces the default calendar glyph in the arrow button with a custom icon,
     * same idea as {@link Button#icon(IconInterface)}.
     * <p>
     * The change is applied asynchronously, on a later pulse after the skin
     * exists. Calling it twice adds both icons.
     * </p>
     *
     * @param icon icon placed in the arrow button
     * @return this component, for chaining
     * @throws NullPointerException when {@code icon} is {@code null}
     */
    public DatePicker icon(IconInterface icon) {
        Objects.requireNonNull(icon);
        applyIcon((javafx.scene.control.DatePicker) this.node, icon);
        return this;
    }

    /**
     * The arrow button only exists once the skin is installed, so this either runs
     * right away (skin already there) or waits for skinProperty to fire — same pattern
     * used for header cell styling in SimpleTableProps.
     * <p>
     * In both cases the work is deferred with {@link Platform#runLater(Runnable)}
     * so the skin has built its children before the lookup. The default arrow is
     * hidden and unmanaged (so it takes no space) and the icon's node is added
     * to the {@code .arrow-button} pane. If the skin is replaced later, the
     * listener runs again and moves the same icon node into the new skin.
     * </p>
     *
     * @param datePicker JavaFX picker whose arrow button is changed
     * @param icon       icon to add
     */
    private static void applyIcon(javafx.scene.control.DatePicker datePicker, IconInterface icon) {
        Runnable apply = () -> {
            var arrowButton = datePicker.lookup(".arrow-button");
            if (!(arrowButton instanceof StackPane pane)) return;

            var defaultArrow = pane.lookup(".arrow");
            if (defaultArrow != null) {
                defaultArrow.setVisible(false);
                defaultArrow.setManaged(false);
            }

            pane.getChildren().add(icon.getJavaFxNode());
        };

        if (datePicker.getSkin() != null) {
            Platform.runLater(apply);
        } else {
            datePicker.skinProperty().addListener((obs, oldSkin, newSkin) -> {
                if (newSkin != null) Platform.runLater(apply);
            });
        }
    }

    /**
     * Keeps the picker and the state in sync in both directions, ignoring
     * {@code null} on both sides. No echo loop occurs because the JavaFX
     * property and {@link State#set(Object)} both ignore unchanged values.
     *
     * @param state date state; {@code null} leaves the picker unbound
     */
    private void bind(State<LocalDate> state) {
        if (state == null) return;

        javafx.scene.control.DatePicker datePicker = (javafx.scene.control.DatePicker) this.node;

        // Set initial value
        if (state.get() != null) {
            datePicker.setValue(state.get());
        }

        // Bind state changes to DatePicker
        state.subscribe(date -> {
            if (date != null) {
                datePicker.setValue(date);
            }
        });

        // Bind DatePicker changes to state
        datePicker.valueProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null) {
                state.set(newVal);
            }
        });
    }

    /**
     * Wraps an existing JavaFX picker without props. Currently unused.
     *
     * @param datePicker picker to wrap
     */
    private DatePicker(javafx.scene.control.DatePicker datePicker) {
        super(datePicker, null);
    }

}
