package megalodonte.components.inputs;

import javafx.geometry.Insets;
import javafx.application.Platform;
import javafx.scene.Node;
import javafx.scene.control.TextInputControl;
import javafx.scene.layout.StackPane;
import megalodonte.base.components.Component;
import megalodonte.props.InputProps;
import megalodonte.base.state.State;

import java.util.function.Consumer;
import java.util.function.Function;

/**
 * Shared behavior of the single-line inputs: a {@link TextInputControl} placed in a
 * {@link StackPane} that also holds optional left/right icons, two-way binding to a
 * {@code State<String>}, input formatting hooks and focus/enter events.
 * <p>
 * The StackPane is the component node: {@link InputProps} draws the border on it and
 * styles the field as its first child. Formatting works with {@link OnChangeResult}:
 * the text shown in the field (display value) may differ from the value stored in the
 * state, as in a currency mask where the field shows {@code "1.234,50"} and the state
 * holds {@code "1234.50"}.
 */
public abstract class InputBase extends Component {

    /** The text control; first child of {@link #container}. */
    protected final TextInputControl field;
    /** The StackPane that is the component node and holds the field and icons. */
    protected final StackPane container;

    // Optional icons; their presence decides the horizontal padding in adjustPadding().
    /** Icon shown on the left, or {@code null}. */
    protected Node left;
    /** Icon or button shown on the right, or {@code null}. */
    protected Node right;

    /** Last text typed by the user, before {@code onChange} formatting. */
    protected String rawValue = "";
    // Re-entrancy guard: true while this class writes the field or the state itself, so
    // the listeners below ignore the echo of their own update.
    /** True while this class itself writes the field or the state, so the listeners ignore the echo. */
    protected boolean internalChange = false;
    /** Whether the caret is kept at the end of the text. */
    protected boolean lockCursorToEnd = false;

    /** The bound text state, or {@code null} before {@link #bind(State)}. */
    protected State<String> state; // Armazena a referência para inicialização tardia
    /** Formatter for user edits, or {@code null} to store the text as typed. */
    protected Function<String, OnChangeResult> onChange;
    /** Formatter for values coming from the state, or {@code null} to show them as is. */
    protected Function<String, OnChangeResult> onInitialize;

//    protected InputBase(TextInputControl field, InputProps props) {
//        super(new StackPane());
//        this.container = (StackPane) node;
//        this.field = field;
//
//        container.getChildren().add(field);
//
//        if (props != null) props.apply(node);
//        field.caretPositionProperty().addListener((obs, oldPos, newPos) -> {
//            if (lockCursorToEnd && !internalChange && newPos.intValue() < field.getText().length()) {
//                field.positionCaret(field.getText().length());
//            }
//        });
//    }

    /**
     * Wraps the field in a StackPane, applies the props to it and installs the
     * "cursor locked to end" behavior.
     * <p>
     * The caret correction runs on the next pulse because moving the caret inside
     * JavaFX's own Backspace handling would invalidate the range being deleted.
     *
     * @param field the text control, becomes the first child of the StackPane
     * @param props styling options applied to the StackPane; may be {@code null}
     */
    protected InputBase(TextInputControl field, InputProps props) {
        super(new StackPane());
        this.container = (StackPane) node;
        this.field = field;
        this.props = props;

        container.getChildren().add(field);

        if (props != null) props.apply(node);
        field.caretPositionProperty().addListener((obs, oldPos, newPos) -> {
            if (lockCursorToEnd && !internalChange && newPos.intValue() < field.getText().length()) {
                // Moving the caret inside JavaFX's own Backspace handling can invalidate
                // the deletion range. Keep the end lock after that edit completes.
                Platform.runLater(() -> {
                    if (lockCursorToEnd && !internalChange && field.getCaretPosition() < field.getText().length()) {
                        field.positionCaret(field.getText().length());
                    }
                });
            }
        });
    }

    /**
     * Intercepts every edit made by the user. The handler receives the new field text and
     * returns what to show and what to store; {@code null} as result, or a {@code null}
     * part of it, leaves that side unchanged. Without a handler the text is stored as is.
     * Only takes effect for inputs bound with {@link #bind(State)}.
     *
     * @param handler maps the typed text to display/state values
     * @return this input, for chaining
     */
    public InputBase onChange(Function<String, OnChangeResult> handler) {
        this.onChange = handler;
        return this;
    }

    /**
     * Formats values that come from the state (initial value and later external changes)
     * before they are shown, instead of the plain copy done without it. When the input is
     * already bound and the state has a value, the handler runs immediately.
     *
     * @param handler maps the state value to display/state values; a {@code null} result
     *                leaves the field unchanged
     * @return this input, for chaining
     */
    public InputBase onInitialize(Function<String, OnChangeResult> handler) {
        this.onInitialize = handler;
        // Se o bind já aconteceu, aplica a inicialização agora
        if (state != null && state.get() != null) {
            applyInitialFormat(state.get());
        }
        return this;
    }

    /**
     * Runs {@code handler} each time Enter is pressed in the field. Every call adds
     * another handler; earlier ones are kept.
     *
     * @param handler the action
     * @return this input, for chaining
     */
    public InputBase onEnter(Runnable handler) {
        field.addEventHandler(javafx.scene.input.KeyEvent.KEY_PRESSED, event -> {
            if (event.getCode() == javafx.scene.input.KeyCode.ENTER) {
                handler.run();
            }
        });
        return this;
    }

    /**
     * Binds the field text to a state in both directions.
     * <p>
     * State to field: each value is shown through {@code onInitialize} when set, otherwise
     * copied ({@code null} shows as empty). Field to state: each user edit goes through
     * {@code onChange} when set, otherwise is stored as is; a different display value is
     * written on the next pulse, and only if the user has not typed again meanwhile.
     * Calling it again adds a second set of listeners rather than replacing the first.
     *
     * @param state the text state; also kept for a later {@link #onInitialize}
     */
    public void bind(State<String> state) {
        this.state = state;

        state.subscribe(v -> {
            if (internalChange) return;

            // Se o onInitialize já existe, usa ele, senão apenas seta o texto
            if (onInitialize != null) {
                applyInitialFormat(v);
            } else {
                internalChange = true;
                try { field.setText(v == null ? "" : v); }
                finally { internalChange = false; }
            }

            if (lockCursorToEnd) {
                field.positionCaret(field.getText().length());
            }
        });

        field.textProperty().addListener((o, old, v) -> {
            if (internalChange) return;
            rawValue = v;

            if (onChange != null) {
                OnChangeResult result = onChange.apply(v);
                if (result != null) {
                    if (result.getStateValue() != null && !result.getStateValue().equals(state.get())) {
                        internalChange = true;
                        try { state.set(result.getStateValue()); }
                        finally { internalChange = false; }
                    }
                    if (result.getDisplayValue() != null && !result.getDisplayValue().equals(v)) {
                        String display = result.getDisplayValue();
                        // TextField is still processing this edit; replacing its text here
                        // can make Backspace operate on an invalid range.
                        Platform.runLater(() -> {
                            if (field.getText().equals(v)) setTextInternal(display);
                        });
                    }
                }
            } else {
                internalChange = true;
                try { state.set(v); }
                finally { internalChange = false; }
            }
        });
    }

    /**
     * Runs {@code onInitialize} on a state value and shows the display value; when the
     * handler normalizes the value (state value differs), the state is updated too.
     * Both writes are flagged as internal so they do not trigger {@code onChange}.
     *
     * @param v the value coming from the state
     */
    private void applyInitialFormat(String v) {
        if (onInitialize == null) return;

        OnChangeResult result = onInitialize.apply(v);
        if (result != null) {
            internalChange = true;
            try {
                field.setText(result.getDisplayValue());
                if (result.getStateValue() != null && !result.getStateValue().equals(v)) {
                    state.set(result.getStateValue());
                }
            } finally { internalChange = false; }
        }
    }

    /**
     * Replaces the field text without triggering the binding listeners, keeping the caret
     * at the end when locked. Does nothing when the text is already equal.
     *
     * @param value the text to show
     */
    protected void setTextInternal(String value) {
        if (value != null && value.equals(field.getText())) return;
        internalChange = true;
        try {
            field.setText(value);
            if (lockCursorToEnd) field.positionCaret(field.getText().length());
        } finally { internalChange = false; }
    }

    /**
     * Keeps the caret at the end of the text: any attempt to move it earlier (click,
     * arrow keys) is undone on the next pulse. Useful for masks that are typed from the
     * right, such as currency fields.
     *
     * @return this input, for chaining
     */
    public InputBase lockCursorToEnd() {
        this.lockCursorToEnd = true;
        return this;
    }

    /**
     * Reports whether the caret is locked to the end.
     *
     * @return {@code true} after {@link #lockCursorToEnd()}
     */
    public boolean isCursorLockedToEnd() {
        return lockCursorToEnd;
    }

    /**
     * Places a node (usually an icon) inside the box on the left, 8px from the edge, and
     * widens the field's left padding to 32px so the text does not run under it.
     *
     * @param node the node to show on the left
     * @return this input, for chaining
     */
    public InputBase left(Node node) {
        this.left = node;
        StackPane.setMargin(node, new Insets(0, 0, 0, 8));
        StackPane.setAlignment(node, javafx.geometry.Pos.CENTER_LEFT);
        container.getChildren().add(node);
        adjustPadding();
        return this;
    }

    /**
     * Places a node (icon or button) inside the box on the right, 8px from the edge, and
     * widens the field's right padding to 32px.
     *
     * @param node the node to show on the right
     * @return this input, for chaining
     */
    public InputBase right(Node node) {
        this.right = node;
        StackPane.setMargin(node, new Insets(0, 8, 0, 0));
        StackPane.setAlignment(node, javafx.geometry.Pos.CENTER_RIGHT);
        container.getChildren().add(node);
        adjustPadding();
        return this;
    }

//    protected void adjustPadding() {
//        double leftPad = left != null ? 32 : 8;
//        double rightPad = right != null ? 32 : 8;
//        field.setPadding(new Insets(0, rightPad, 0, leftPad));
//    }

//    protected void adjustPadding() {
//        // Força a resolução síncrona do CSS pra garantir que field.getPadding()
//        // reflita o -fx-padding inline que InputProps.applyTheme já escreveu
//        // (resolvePadding do tema) — sem isso poderia ler um valor ainda não
//        // processado pela passada de CSS.
//        field.applyCss();
//        var current = field.getPadding();
//
//        double leftPad = left != null ? 32 : 8;
//        double rightPad = right != null ? 32 : 8;
//
//        // Preserva o padding vertical (top/bottom) já resolvido pelo tema — só o
//        // horizontal muda pra abrir espaço pro ícone. Sobrescrever top/bottom aqui
//        // de novo zeraria a altura efetiva do campo (mesmo bug que resolvePadding()
//        // via inline style já corrigiu antes).
//        String cssPadding = String.format(java.util.Locale.ROOT,
//                "%.1fpx %.1fpx %.1fpx %.1fpx",
//                current.getTop(), rightPad, current.getBottom(), leftPad);
//
//        megalodonte.styles.util.StyleUtils.applyStyleProperty(field, cssPadding, "-fx-padding");
//    }

    /**
     * Rewrites the field's inline {@code -fx-padding}: 32px on each side that has an icon,
     * 8px otherwise (not scaled), keeping the vertical padding computed the same way as
     * {@code InputProps.applyTheme}. Needs a current theme when props exist. A later
     * theme change re-runs {@code InputProps.applyTheme}, which writes the padding without
     * the icon space.
     */
    protected void adjustPadding() {
        double leftPad = left != null ? 32 : 8;
        double rightPad = right != null ? 32 : 8;

        // Não lê o padding de volta do node (field.getPadding()/applyCss()) porque,
        // nesse ponto da construção, o Input normalmente ainda não está anexado a
        // uma Scene — CSS só resolve de forma confiável com o node já na árvore
        // visual. Em vez disso, recalcula o padding vertical direto da mesma fonte
        // de verdade que InputProps.applyTheme usa (Paddable.resolvePadding +
        // compensateBorderForStackPane, pra repor a área que a borda do StackPane
        // consome), e só sobrescreve o horizontal pra abrir espaço pro ícone.
        var theme = megalodonte.base.theme.ThemeManager.theme();
        var inputprops = (InputProps) props;
        var themePadding = inputprops != null
                ? megalodonte.props.InputProps.compensateBorderForStackPane(inputprops.resolvePadding(theme), theme)
                : new Insets(0);

        String cssPadding = String.format(java.util.Locale.ROOT,
                "%.1fpx %.1fpx %.1fpx %.1fpx",
                themePadding.getTop(), rightPad, themePadding.getBottom(), leftPad);

        megalodonte.styles.util.StyleUtils.applyStyleProperty(field, cssPadding, "-fx-padding");
    }

    /**
     * Notifies focus changes of the field.
     *
     * @param eventHandler receives {@code true} when the field gains focus and
     *                     {@code false} when it loses it
     * @return this input, for chaining
     */
    public InputBase onChangeFocus(Consumer<Boolean> eventHandler) {
        this.field.focusedProperty().addListener((obs, old, newState) -> {
            eventHandler.accept(newState);
        });
        return this;
    }

    /** Moves the keyboard focus to the field, on the JavaFX application thread. */
    public void requestFocus() {
        megalodonte.base.UI.runOnUi(field::requestFocus);
    }
}
