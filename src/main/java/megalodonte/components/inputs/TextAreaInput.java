package megalodonte.components.inputs;

import javafx.scene.control.TextArea;
import javafx.geometry.NodeOrientation;
import javafx.scene.text.TextAlignment;
import megalodonte.components.FocusableFieldInterface;
import megalodonte.components.Scroll;
import megalodonte.props.InputProps;
import megalodonte.base.state.State;

import megalodonte.base.components.Component;

import java.util.function.Consumer;

/**
 * Multi-line text input backed by a JavaFX {@link TextArea}, styled by
 * {@link InputProps} (height modes, border, background) and by {@code text-area.css}.
 * <p>
 * Optionally bound two-way to a {@code State<String>}. Wheel events are confined to the
 * text area so the page does not scroll with it. The preview helpers
 * ({@link #alignment}, {@link #typography}, {@link #width}, {@link #fitContentHeight})
 * serve editors that show a live preview of formatted text.
 */
public class TextAreaInput extends Component implements FocusableFieldInterface<TextAreaInput> {

    private final TextArea textArea;
    // Preview typography written by updateTypography(); these defaults (11px, normal,
    // #1F2937) are written as soon as alignment() or typography() is used.
    private String textAlignment = "LEFT";
    private String textSize = "11";
    private boolean textBold;
    private String textColor = "#1F2937";

    /**
     * Creates the text area, applies the props and binds it to a state.
     * <p>
     * The props are applied twice: once by the {@code Component} constructor and again
     * right after the stylesheet is attached, which also doubles their theme subscriptions.
     * Text alignment is re-applied whenever a new skin is installed.
     *
     * @param state the text state, or {@code null} for an unbound area; {@code null}
     *              values from the state show as empty text
     * @param props appearance and size options; may be {@code null}
     */
    public TextAreaInput(State<String> state, InputProps props) {
        super(new TextArea(), props);
        this.textArea = (TextArea) node;

        // Fix dos cantos arredondados via stylesheet
        textArea.getStylesheets().add(
                getClass().getResource("/text-area.css").toExternalForm()
        );

        if (props != null) props.apply(textArea);
        textArea.skinProperty().addListener((ignored, previous, current) -> {
            updateAlignmentNode();
            javafx.application.Platform.runLater(this::updateAlignmentNode);
        });

        // Sem isso, rolar o mouse dentro do TextArea depois que ele já rolou até o
        // limite do próprio conteúdo continua propagando o evento pro ScrollPane da
        // tela (todo CRUD screen já fica dentro de um, ver Components.ScrollPaneDefault)
        // — a página inteira "pula" junto com o texto. addEventHandler roda depois do
        // TextArea já ter processado o scroll normalmente, então só precisamos consumir
        // o evento aqui pra travar a propagação, sem reimplementar rolagem nenhuma.
        Scroll.confineScrollEvents(textArea);

        if (state == null) return;

        // Bind bidirecional
        state.subscribe(v -> {
            if (!textArea.getText().equals(v)) {
                textArea.setText(v == null ? "" : v);
            }
        });

        textArea.textProperty().addListener((obs, old, v) -> {
            if (!v.equals(state.get())) {
                state.set(v);
            }
        });
    }

    /**
     * Creates an unbound text area.
     *
     * @param props appearance and size options
     */
    public TextAreaInput(InputProps props) { this(null, props); }

    /**
     * Binds paragraph alignment while preserving normal left-to-right text direction.
     * Accepted values (case-insensitive) are {@code LEFT}, {@code CENTER} and
     * {@code RIGHT}; anything else, or {@code null}, means left. Each change also
     * rewrites the preview typography, so without {@link #typography} the defaults
     * 11px / normal / #1F2937 replace the themed font size and color.
     *
     * @param alignment the alignment name
     * @return this input, for chaining
     */
    public TextAreaInput alignment(megalodonte.base.state.ReadableState<String> alignment) {
        alignment.subscribe(value -> {
            String normalized = value == null ? "LEFT" : value.toUpperCase(java.util.Locale.ROOT);
            textAlignment = normalized;
            textArea.setNodeOrientation(NodeOrientation.LEFT_TO_RIGHT);
            updateTypography();
            updateAlignmentNode();
        });
        return this;
    }

    /**
     * Keeps the visible wrapping boundary in sync with an editor's width.
     *
     * @param width width in px, not scaled, applied as min, preferred and max width;
     *              {@code null} or values below 1 become 1
     * @return this input, for chaining
     */
    public TextAreaInput width(megalodonte.base.state.ReadableState<Double> width) {
        width.subscribe(value -> {
            double pixels = value == null ? 1 : Math.max(1, value);
            textArea.setMinWidth(pixels);
            textArea.setPrefWidth(pixels);
            textArea.setMaxWidth(pixels);
        });
        return this;
    }

    /**
     * Enables line wrapping for a fixed width editor preview.
     *
     * @return this input, for chaining
     */
    public TextAreaInput wrapText() {
        textArea.setWrapText(true);
        return this;
    }

    /**
     * Removes the skin's inner content padding without changing other text areas.
     * Adds the {@code zero-content-padding} style class, handled by {@code text-area.css}.
     *
     * @return this input, for chaining
     */
    public TextAreaInput zeroContentPadding() {
        textArea.getStyleClass().add("zero-content-padding");
        return this;
    }

    /**
     * Fits the control to its wrapped text while limiting it to the available page.
     *
     * <p>
     * The text is measured with an off-screen {@code Text} using the area's font and
     * the inner width (area width minus its insets and the content padding); the
     * preferred height is that text height plus the same insets and 2px, capped at
     * {@code maxHeight}. Recomputed on text, width, font and scene changes.
     *
     * @param maxHeight maximum visual height in logical pixels
     * @return this input for fluent composition
     * @throws IllegalArgumentException if {@code maxHeight} is not positive and finite
     */
    public TextAreaInput fitContentHeight(double maxHeight) {
        if (!Double.isFinite(maxHeight) || maxHeight <= 0)
            throw new IllegalArgumentException("Maximum text area height must be positive and finite");
        textArea.setPrefRowCount(1);
        textArea.setMinHeight(0);
        textArea.setMaxHeight(maxHeight);
        javafx.scene.text.Text measure = new javafx.scene.text.Text();
        Runnable update = () -> {
            measure.setFont(textArea.getFont());
            measure.setText(textArea.getText().isEmpty() ? " " : textArea.getText());
            javafx.scene.layout.Region content = textArea.lookup(".content") instanceof javafx.scene.layout.Region region
                    ? region : null;
            javafx.geometry.Insets outer = textArea.getInsets();
            javafx.geometry.Insets inner = content == null ? javafx.geometry.Insets.EMPTY : content.getPadding();
            double actualWidth = textArea.getWidth() > 0 ? textArea.getWidth() : textArea.getPrefWidth();
            double textWidth = Math.max(1, actualWidth - outer.getLeft() - outer.getRight()
                    - inner.getLeft() - inner.getRight());
            measure.setWrappingWidth(textArea.isWrapText() ? textWidth : 0);
            // The two extra pixels keep the final glyph row clear of the skin's clip.
            double height = Math.ceil(measure.getLayoutBounds().getHeight()
                    + outer.getTop() + outer.getBottom() + inner.getTop() + inner.getBottom() + 2);
            textArea.setPrefHeight(Math.min(maxHeight, height));
        };
        textArea.textProperty().addListener((ignored, before, after) -> update.run());
        textArea.widthProperty().addListener((ignored, before, after) -> update.run());
        textArea.fontProperty().addListener((ignored, before, after) -> update.run());
        textArea.sceneProperty().addListener((ignored, before, after) -> {
            if (after != null) javafx.application.Platform.runLater(update);
        });
        update.run();
        return this;
    }

    /**
     * Binds visual typography to the text shown in an editor preview.
     * Any change re-reads the three states and rewrites font size, weight, color and
     * alignment in one go.
     *
     * @param size  font size as a number string, written with a {@code px} suffix
     *              (a {@code null} value would produce an invalid {@code "nullpx"})
     * @param bold  {@code true} for bold; {@code null} means normal
     * @param color CSS text color
     * @return this input, for chaining
     */
    public TextAreaInput typography(megalodonte.base.state.ReadableState<String> size,
                                   megalodonte.base.state.ReadableState<Boolean> bold,
                                   megalodonte.base.state.ReadableState<String> color) {
        Runnable update = () -> {
            textSize = size.get();
            textBold = Boolean.TRUE.equals(bold.get());
            textColor = color.get();
            updateTypography();
        };
        size.subscribe(_ -> update.run());
        bold.subscribe(_ -> update.run());
        color.subscribe(_ -> update.run());
        return this;
    }

    /**
     * Applies the current text appearance as one style so bindings do not overwrite one another.
     * Writes {@code -fx-font-size}, {@code -fx-font-weight}, {@code -fx-text-fill} and
     * {@code -fx-text-alignment} into the existing inline style.
     */
    private void updateTypography() {
        String cssAlignment = switch (textAlignment) {
            case "CENTER" -> "center";
            case "RIGHT" -> "right";
            default -> "left";
        };
        // InputProps owns the themed border and background; merge text rules into
        // that existing style so a preview does not erase its visible outline.
        megalodonte.styles.util.StyleUtils.applyStyleProperty(textArea, textSize + "px", "-fx-font-size");
        megalodonte.styles.util.StyleUtils.applyStyleProperty(textArea,
                textBold ? "bold" : "normal", "-fx-font-weight");
        megalodonte.styles.util.StyleUtils.applyStyleProperty(textArea, textColor, "-fx-text-fill");
        megalodonte.styles.util.StyleUtils.applyStyleProperty(textArea, cssAlignment, "-fx-text-alignment");
    }

    /**
     * Applies alignment to the Text node created by the JavaFX TextArea skin.
     * Does nothing until the skin has created its {@code .text} node.
     */
    private void updateAlignmentNode() {
        if (textArea.lookup(".text") instanceof javafx.scene.text.Text text) {
            text.setTextAlignment(switch (textAlignment) {
                case "CENTER" -> TextAlignment.CENTER;
                case "RIGHT" -> TextAlignment.RIGHT;
                default -> TextAlignment.LEFT;
            });
        }
    }

    /**
     * Returns the underlying JavaFX text area.
     *
     * @return the text area
     */
    public TextArea control() { return textArea; }

    /** Moves the keyboard focus to the text area, on the JavaFX application thread. */
    @Override
    public void requestFocus() {
        megalodonte.base.UI.runOnUi(textArea::requestFocus);
    }

    /**
     * Notifies focus changes of the text area.
     *
     * @param handler receives {@code true} on focus gain and {@code false} on focus loss
     * @return this input, for chaining
     */
    @Override
    public TextAreaInput onChangeFocus(Consumer<Boolean> handler) {
        textArea.focusedProperty().addListener((obs, old, isFocused) -> handler.accept(isFocused));
        return this;
    }
}
