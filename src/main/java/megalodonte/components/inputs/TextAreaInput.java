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

public class TextAreaInput extends Component implements FocusableFieldInterface<TextAreaInput> {

    private final TextArea textArea;
    private String textAlignment = "LEFT";
    private String textSize = "11";
    private boolean textBold;
    private String textColor = "#1F2937";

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

    public TextAreaInput(InputProps props) { this(null, props); }

    /** Binds paragraph alignment while preserving normal left-to-right text direction. */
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

    /** Keeps the visible wrapping boundary in sync with an editor's width. */
    public TextAreaInput width(megalodonte.base.state.ReadableState<Double> width) {
        width.subscribe(value -> {
            double pixels = value == null ? 1 : Math.max(1, value);
            textArea.setMinWidth(pixels);
            textArea.setPrefWidth(pixels);
            textArea.setMaxWidth(pixels);
        });
        return this;
    }

    /** Enables line wrapping for a fixed width editor preview. */
    public TextAreaInput wrapText() {
        textArea.setWrapText(true);
        return this;
    }

    /** Removes the skin's inner content padding without changing other text areas. */
    public TextAreaInput zeroContentPadding() {
        textArea.getStyleClass().add("zero-content-padding");
        return this;
    }

    /**
     * Fits the control to its wrapped text while limiting it to the available page.
     *
     * @param maxHeight maximum visual height in logical pixels
     * @return this input for fluent composition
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

    /** Binds visual typography to the text shown in an editor preview. */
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

    /** Applies the current text appearance as one style so bindings do not overwrite one another. */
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

    /** Applies alignment to the Text node created by the JavaFX TextArea skin. */
    private void updateAlignmentNode() {
        if (textArea.lookup(".text") instanceof javafx.scene.text.Text text) {
            text.setTextAlignment(switch (textAlignment) {
                case "CENTER" -> TextAlignment.CENTER;
                case "RIGHT" -> TextAlignment.RIGHT;
                default -> TextAlignment.LEFT;
            });
        }
    }

    public TextArea control() { return textArea; }

    @Override
    public void requestFocus() {
        megalodonte.base.UI.runOnUi(textArea::requestFocus);
    }

    @Override
    public TextAreaInput onChangeFocus(Consumer<Boolean> handler) {
        textArea.focusedProperty().addListener((obs, old, isFocused) -> handler.accept(isFocused));
        return this;
    }
}
