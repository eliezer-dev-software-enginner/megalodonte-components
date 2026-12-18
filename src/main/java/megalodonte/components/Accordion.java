package megalodonte.components;

import javafx.scene.control.TitledPane;
import megalodonte.base.components.Component;
import megalodonte.base.state.State;
import megalodonte.base.theme.ThemeManager;

import java.util.Objects;

/**
 * Expandable section with a framework component as its content.
 * <p>
 * Rendered as a JavaFX {@link TitledPane} without the expand/collapse
 * animation, so the content appears or disappears in the same frame. The title
 * text color is read once from the current theme when the section is built; a
 * later theme change does not restyle it.
 * </p>
 */
public final class Accordion extends Component {
    private final TitledPane control;

    /**
     * Creates a section whose open state can optionally follow a boolean state.
     * <p>
     * With a non-null {@code expanded}, the binding works in both directions:
     * clicking the header writes the new value to the state, and setting the
     * state opens or closes the pane. A {@code null} state value is treated as
     * closed. The pane is only touched when its open state actually differs,
     * which avoids an endless state/pane echo. The state is read immediately
     * (subscribers receive the current value), so the initial open state
     * comes from it.
     * </p>
     *
     * @param title    header text; must not be {@code null}
     * @param content  component shown when the section is open; its JavaFX node
     *                 becomes the pane's content
     * @param expanded open state kept in sync with the pane, or {@code null} to
     *                 let the pane manage it alone (starts open, the
     *                 {@code TitledPane} default)
     * @throws NullPointerException when {@code title} or {@code content} is {@code null}
     */
    public Accordion(String title, Component content, State<Boolean> expanded) {
        super(new TitledPane());
        control = (TitledPane) node;
        control.setText(Objects.requireNonNull(title, "title"));
        control.setContent(Objects.requireNonNull(content, "content").getJavaFxNode());
        control.setAnimated(false);
        control.setStyle("-fx-text-fill: " + ThemeManager.theme().colors().textPrimary() + ";");
        if (expanded != null) {
            control.expandedProperty().addListener((ignored, oldValue, value) -> expanded.set(value));
            expanded.subscribe(value -> {
                boolean open = Boolean.TRUE.equals(value);
                if (control.isExpanded() != open) control.setExpanded(open);
            });
        }
    }
}
