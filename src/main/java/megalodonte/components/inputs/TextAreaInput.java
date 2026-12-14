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
