package megalodonte.components.inputs;

import javafx.scene.control.TextField;
import megalodonte.props.InputProps;
import megalodonte.base.state.State;
import javafx.scene.Node;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import java.util.function.Consumer;
import java.util.function.Function;

/**
 * usa {@code javafx.scene.control.TextField} por baixo, então herda
 * a skin do Modena (ver DECISIONS.md, 2026-08-03) — o fix de `text-field.css`
 * funciona com o estilo do tema aplicado ao campo nativo.
 * <p>
 * Single-line text input bound to a {@code State<String>}; see {@link InputBase}
 * for binding, formatting and icons, and {@link InputProps} for appearance.
 */
public class Input extends InputBase {

    /**
     * Creates an input with default props bound to a state.
     *
     * @param state the text state, updated on every edit
     */
    public Input(State<String> state) {
        this(state,  new InputProps());
    }

    /**
     * Creates an input bound to a state.
     *
     * @param state the text state, updated on every edit
     * @param props appearance and size options
     */
    public Input(State<String> state, InputProps props) {
        super(new TextField(), props);
        applyTextFieldStylesheet();
        bind(state);
    }

    /**
     * Creates an unbound input with an initial text and default props; edits are not
     * stored anywhere unless {@link #bind(State)} is called later.
     *
     * @param value the initial text
     */
    public Input(String value) {
        super(new TextField(value), new InputProps());
        applyTextFieldStylesheet();
    }

    /**
     * Same as {@link InputBase#onChange}, returning {@code Input} for chaining.
     *
     * @param handler maps the typed text to display/state values
     * @return this input
     */
    @Override public Input onChange(Function<String, OnChangeResult> handler) { super.onChange(handler); return this; }
    /**
     * Same as {@link InputBase#onInitialize}, returning {@code Input} for chaining.
     *
     * @param handler maps the state value to display/state values
     * @return this input
     */
    @Override public Input onInitialize(Function<String, OnChangeResult> handler) { super.onInitialize(handler); return this; }
    /**
     * Same as {@link InputBase#onEnter}, returning {@code Input} for chaining.
     *
     * @param handler run when Enter is pressed
     * @return this input
     */
    @Override public Input onEnter(Runnable handler) { super.onEnter(handler); return this; }
    /**
     * Same as {@link InputBase#onChangeFocus}, returning {@code Input} for chaining.
     *
     * @param handler receives the new focus state
     * @return this input
     */
    @Override public Input onChangeFocus(Consumer<Boolean> handler) { super.onChangeFocus(handler); return this; }
    /**
     * Same as {@link InputBase#lockCursorToEnd}, returning {@code Input} for chaining.
     *
     * @return this input
     */
    @Override public Input lockCursorToEnd() { super.lockCursorToEnd(); return this; }
    /**
     * Same as {@link InputBase#left}, returning {@code Input} for chaining.
     *
     * @param node the node to show on the left
     * @return this input
     */
    @Override public Input left(Node node) { super.left(node); return this; }
    /**
     * Same as {@link InputBase#right}, returning {@code Input} for chaining.
     *
     * @param node the node to show on the right
     * @return this input
     */
    @Override public Input right(Node node) { super.right(node); return this; }

    /**
     * Expande este campo para a largura disponível, inclusive dentro de um Row.
     * Applied directly to the StackPane, so a later theme application of props without
     * {@code fillWidth} caps the width again at the preferred size; prefer
     * {@code InputProps.fillWidth()}.
     *
     * @return this input, for chaining
     */
    public Input fillWidth() {
        container.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(container, Priority.ALWAYS);
        return this;
    }

    // Fix do bevel/innershadow padrão do Modena em .text-field, mesma técnica
    // já usada em TextAreaInput (text-area.css) pros cantos do TextArea.
    /**
     * Attaches {@code /text-field.css} to the field (fails with a
     * {@link NullPointerException} if the resource is missing).
     */
    private void applyTextFieldStylesheet() {
        field.getStylesheets().add(
                getClass().getResource("/text-field.css").toExternalForm()
        );
    }
}
