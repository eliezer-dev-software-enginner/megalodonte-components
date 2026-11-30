package megalodonte.props;

import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextInputControl;
import javafx.scene.layout.Priority;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import megalodonte.base.scale.ScaleProvider;
import megalodonte.base.theme.ThemeInterface;

import static megalodonte.styles.util.StyleUtils.*;

//TODO: criar placeholderSize
public class InputProps extends TextComponentProps<InputProps> implements Paddable<InputProps>, megalodonte.contracts.InputPropsContract<InputProps> {

    //TODO: mover para InputProps
    @Deprecated(forRemoval = true)
    private String placeholder;
    private int height;
    private int width;
    private boolean fillWidth;
    private int maxWidth;
    private int minHeight;
    private int maxHeight;

    private TextTone tone = TextTone.PRIMARY;

    public InputProps tone(TextTone tone) {
        this.tone = tone;
        return this;
    }

    public TextTone getTone() {
        return tone;
    }

    public InputProps height(int height){
        this.height = height;
        return this;
    }

    public InputProps width(int width){
        this.width = width;
        return this;
    }

    /** Expande o campo para ocupar a largura disponível no contêiner. */
    public InputProps fillWidth() {
        this.fillWidth = true;
        return this;
    }

    public InputProps maxWidth(int maxWidth) {
        this.maxWidth = maxWidth;
        return this;
    }

    /**
     * Só tem efeito em {@link megalodonte.components.inputs.TextAreaInput} (TextArea
     * de várias linhas) e só quando {@link #height(int)} NÃO for usado — os dois são
     * modos alternativos: {@code height} trava um tamanho fixo, {@code minHeight}/
     * {@link #maxHeight(int)} deixam a caixa crescer com o conteúdo dentro desse
     * intervalo (rola por dentro só depois de passar do máximo).
     */
    public InputProps minHeight(int minHeight){
        this.minHeight = minHeight;
        return this;
    }

    /** Ver {@link #minHeight(int)}. */
    public InputProps maxHeight(int maxHeight){
        this.maxHeight = maxHeight;
        return this;
    }

    public InputProps placeHolder(String text){
        this.placeholder = text;
        return this;
    }

    boolean disabled;
    public InputProps disable(){
        this.disabled = true;
        return this;
    }

    private boolean editable = true;

    /** {@code false} deixa o texto só-leitura (selecionável/copiável, mas não editável). */
    public InputProps editable(boolean editable) {
        this.editable = editable;
        return this;
    }

    private boolean fillHeight;

    /**
     * Só tem efeito em {@link megalodonte.components.inputs.TextAreaInput} — estica pra
     * preencher a altura que o pai oferecer (VBox.setVgrow ALWAYS + sem teto de altura),
     * em vez de travar na altura preferida do conteúdo. Alternativa a {@link #height(int)}/
     * {@link #maxHeight(int)}, pro caso de um viewer que deve ocupar o espaço disponível da
     * tela (ex.: um log inteiro) em vez de crescer/rolar com um teto fixo.
     */
    public InputProps fillHeight() {
        this.fillHeight = true;
        return this;
    }

    protected String bgColor;
    protected String borderColor;
    protected int borderWidth;
    protected int borderRadius;

    protected int paddingUnitsTop = UNSET;
    protected int paddingUnitsRight = UNSET;
    protected int paddingUnitsDown = UNSET;
    protected int paddingUnitsLeft = UNSET;

    // Fluent API methods — padding inherited from Paddable<InputProps>
    @Override public InputProps paddingAll(int units) { return Paddable.super.paddingAll(units); }
    @Override public InputProps paddingTop(int units) { return Paddable.super.paddingTop(units); }
    @Override public InputProps paddingRight(int units) { return Paddable.super.paddingRight(units); }
    @Override public InputProps paddingDown(int units) { return Paddable.super.paddingDown(units); }
    @Override public InputProps paddingLeft(int units) { return Paddable.super.paddingLeft(units); }
    public InputProps bgColor(String bgColor) {
        this.bgColor = bgColor;
        return  this;
    }

    public InputProps borderColor(String borderColor) {
        this.borderColor = borderColor;
        return this;
    }

    public InputProps borderWidth(int borderWidth) {
        this.borderWidth = borderWidth;
        return this;
    }

    public InputProps borderRadius(int borderRadius) {
        this.borderRadius = borderRadius;
        return this;
    }

    @Override
    public int getPaddingUnitsTop() { return paddingUnitsTop; }

    @Override
    public int getPaddingUnitsRight() { return paddingUnitsRight; }

    @Override
    public int getPaddingUnitsDown() { return paddingUnitsDown; }

    @Override
    public int getPaddingUnitsLeft() { return paddingUnitsLeft; }

    @Override
    public void setPaddingUnitsTop(int units) { this.paddingUnitsTop = units; }

    @Override
    public void setPaddingUnitsRight(int units) { this.paddingUnitsRight = units; }

    @Override
    public void setPaddingUnitsDown(int units) { this.paddingUnitsDown = units; }

    @Override
    public void setPaddingUnitsLeft(int units) { this.paddingUnitsLeft = units; }

    protected String placeholderColor;

    @Override
    protected void bindStates(Node node) {
        super.bindStates(node);
        bind(node, fontSizeState, value -> {
            if (value == null) return;
            Node target = fontSizeTarget(node);
            if (target instanceof TextInputControl input) {
                updatePlaceholderFontSize(input, ScaleProvider.scale(value));
            }
        });
    }

    @Override
    protected Node fontSizeTarget(Node node) {
        if (node instanceof StackPane stack && !stack.getChildren().isEmpty()) {
            return stack.getChildren().getFirst();
        }
        return node;
    }

    @Override
    protected void applyTheme(Node node, Props props, ThemeInterface theme) {

        if (node instanceof TextArea textArea) {
            applyTextAreaTheme(textArea, theme, (InputProps) props);
            return;
        }

        if (!(node instanceof StackPane stackPane)) return;

        var input = (TextInputControl) stackPane.getChildren().get(0);
        if(input == null) return;

        if(disabled){
            input.setDisable(true);
        }

        input.setEditable(editable);

        if (placeholder != null) {
            input.setPromptText(placeholder);
        }

        if(height > 0){
            double scaled = ScaleProvider.scale(height);
            input.setPrefHeight(scaled);
            input.setMinHeight(scaled);
            input.setMaxHeight(scaled);
        } else {
            // Same reasoning as the width branch below: without a cap, a fitToHeight
            // ScrollPane (e.g. Components.ScrollPaneDefault, used by every CRUD screen)
            // asks this input's wrapping StackPane to grow to the viewport height, and
            // an uncapped control inside it can drive JavaFX's layout pass into
            // unbounded recursion — StackOverflowError — instead of just hugging its
            // natural single-line height. Capping the StackPane (the node that goes into
            // the parent's layout) is enough for that; the inner field must NOT be capped,
            // or it can't fill the StackPane when a taller child (e.g. the 👁 button of
            // PasswordInput) makes the StackPane exceed the field's prefHeight — which
            // would leave the field's border visibly inset from the outer box.
            stackPane.setMaxHeight(Region.USE_PREF_SIZE);
        }

        if (fillWidth) {
            HBox.setHgrow(stackPane, Priority.ALWAYS);
            stackPane.setMaxWidth(maxWidth > 0 ? ScaleProvider.scale(maxWidth) : Double.MAX_VALUE);
            if (width > 0) stackPane.setMinWidth(ScaleProvider.scale(width));
        } else if(width > 0){
            double scaled = ScaleProvider.scale(width);
            stackPane.setPrefWidth(scaled);
            stackPane.setMinWidth(scaled);
            stackPane.setMaxWidth(scaled);
        } else {
            // TextField's own max width is unbounded by default, so without this a
            // parent VBox/HBox with fillWidth (e.g. Container) stretches the input to
            // fill all available space instead of hugging its natural/content width —
            // same "don't grow unless asked to" default Container already follows.
            stackPane.setMaxWidth(Region.USE_PREF_SIZE);
        }
        if (!fillWidth && maxWidth > 0) stackPane.setMaxWidth(ScaleProvider.scale(maxWidth));

        // Apply background styling to both stackpane and input
        String finalBgColor = getFinalBackgroundColor(theme, bgColor);
        updateBackgroundColor(stackPane, finalBgColor);
        updateBackgroundColor(input, finalBgColor);

        // Apply border styling without custom radius
        applyInputBorderStyling(stackPane, theme);

        //input.setPadding(resolvePadding(theme));
        applyStyleProperty(input, toCssInsets(compensateBorderForStackPane(resolvePadding(theme), theme)), "-fx-padding");

        // Apply text styling to input
        applyInputTextStyling(input, theme, (InputProps) props);
        applyFontStyling(input);
    }



    private void applyTextAreaTheme(TextArea textArea, ThemeInterface theme, InputProps props) {
        int finalRadius = borderRadius > 0 ? ScaleProvider.scale(borderRadius) : theme.border().radiusMd();
        int finalBorderWidth = borderWidth > 0 ? ScaleProvider.scale(borderWidth) : theme.border().width();
        String finalBorderColor = getFinalBorderColor(theme, borderColor);
        String finalBgColor = getFinalBackgroundColor(theme, bgColor);

        // No SW pipeline, background-color precisa de um layer explícito
        // e background-radius precisa corresponder a cada layer
        applyStyleProperty(textArea, finalBgColor, "-fx-control-inner-background");
        updateBackgroundColor(textArea, "-fx-control-inner-background");
        updateBorderRadius(textArea, finalRadius); // seta -fx-border-radius e -fx-background-radius
        updateBorderColor(textArea, finalBorderColor);
        updateBorderWidth(textArea, finalBorderWidth);
        //textArea.setPadding(resolvePadding(theme));
        applyStyleProperty(textArea, toCssInsets(resolvePadding(theme)), "-fx-padding");

        // O bevel de 3 camadas do Modena em .text-area é achatado via
        // text-area.css (author stylesheet), não aqui — inline setStyle() não
        // sobrescreve as 3 camadas de -fx-background-color/-fx-background-insets
        // de forma confiável (limitação documentada do JavaFX CSS pra
        // propriedades multi-camada; ver TextAreaInput/text-area.css).

        if (getFontSize() != null || fontSizeState != null) {
            int fontSize = getFontSize() != null ? getFontSize() : theme.typography().body();
            updateFontSize(textArea, resolveFontSize(ScaleProvider.scale(fontSize)));
        }

        applyFontStyling(textArea);
        textArea.setEditable(editable);

        if (height > 0) {
            double scaled = ScaleProvider.scale(height);
            textArea.setPrefHeight(scaled);
            textArea.setMinHeight(scaled);
            textArea.setMaxHeight(scaled);
        } else if (maxHeight > 0) {
            growWithContentUpToMax(textArea, minHeight, maxHeight);
        } else if (fillHeight) {
            textArea.setMinHeight(Region.USE_COMPUTED_SIZE);
            textArea.setMaxHeight(Double.MAX_VALUE);
            VBox.setVgrow(textArea, Priority.ALWAYS);
        } else {
            // Same reasoning as Input's height branch above.
            textArea.setMaxHeight(Region.USE_PREF_SIZE);
        }

        if(width > 0){
            double scaled = ScaleProvider.scale(width);
            textArea.setPrefWidth(scaled);
            textArea.setMinWidth(scaled);
            textArea.setMaxWidth(scaled);
        } else if (fillHeight) {
            // Ecoa o mesmo raciocínio do teto de altura acima: sem isso, um viewer em
            // fillHeight ainda fica travado na largura do conteúdo em vez de esticar
            // pra ocupar a largura real da tela.
            textArea.setMaxWidth(Double.MAX_VALUE);
        }

        if(disabled){
            textArea.setDisable(true);
        }

        if (placeholder != null) {
            textArea.setPromptText(placeholder);
        }

        applyInputTextStyling(textArea, theme, props);
    }

    /**
     * TextArea nativo não cresce sozinho com o conteúdo — sem {@code prefRowCount}
     * explícito, a altura preferida fica travada em ~2 linhas pra sempre, não importa
     * quanto texto tenha dentro (só rola por dentro). Pra imitar um textarea que
     * cresce até um teto, medimos o texto atual com um {@link Text} auxiliar (mesma
     * técnica de medição usada em campos de texto) do mesmo jeito
     * que ele vai quebrar linha dentro do TextArea (largura igual, wrapping ligado), e
     * recalculamos {@code prefHeight} a cada mudança de texto ou de largura,
     * limitado entre {@code minHeight} e {@code maxHeight}.
     */
    private void growWithContentUpToMax(TextArea textArea, int minHeightRaw, int maxHeightRaw) {
        double minH = ScaleProvider.scale(minHeightRaw > 0 ? minHeightRaw : 60);
        double maxH = ScaleProvider.scale(maxHeightRaw);
        double vPadding = 24; // borda + padding interno do TextArea (ver -fx-padding acima)

        textArea.setMinHeight(minH);
        textArea.setMaxHeight(maxH);

        var measurer = new javafx.scene.text.Text();
        measurer.setFont(textArea.getFont());
        measurer.setWrappingWidth(Math.max(0, textArea.getWidth() - 12));

        Runnable recalc = () -> {
            String value = textArea.getText();
            measurer.setText(value == null || value.isEmpty() ? " " : value);
            double needed = measurer.getLayoutBounds().getHeight() + vPadding;
            textArea.setPrefHeight(Math.max(minH, Math.min(maxH, needed)));
        };

        textArea.fontProperty().addListener((obs, old, font) -> {
            measurer.setFont(font);
            recalc.run();
        });
        textArea.textProperty().addListener((obs, old, v) -> recalc.run());
        textArea.widthProperty().addListener((obs, old, w) -> {
            measurer.setWrappingWidth(Math.max(0, w.doubleValue() - 12));
            recalc.run();
        });

        // Na primeira aplicação a largura real do TextArea ainda não existe (layout
        // do pai só roda depois) — adia o primeiro cálculo pro próximo pulse.
        javafx.application.Platform.runLater(recalc);
    }

    /**
     * A borda do campo vive SÓ no StackPane (o node externo, o que entra no layout
     * do pai) — o TextInputControl interno não recebe borda. Bordas no field eram a
     * origem da "borda interna": quando o field não preenche exatamente o StackPane
     * (ex.: ícone mais alto), a borda do field fica recuada em relação à caixa externa.
     * Com a borda no StackPane ela fica sempre alinhada à borda externa — e de quebra
     * resolve o caso do PasswordInput, em que o field trocado (PasswordField↔TextField)
     * nunca recebia o tema (nem borda) ao alternar o 👁.
     * <p>
     * Modena define .text-field com 3 camadas de background empilhadas pra simular um
     * bevel; o achatamento fica em text-field.css (author stylesheet, anexado ao próprio
     * TextField) — é isso que deixa o field sem borda (border transparente/0) e com
     * fundo flat. Aqui só complementamos: -fx-background-radius do field no mesmo raio
     * e mesma cor de fundo do StackPane, pra não aparecer canto quadrado sobre o raio.
     */
    private void applyInputBorderStyling(StackPane stackPane, ThemeInterface theme) {
        var input = (TextInputControl) stackPane.getChildren().get(0);

        String finalBorderColor = getFinalBorderColor(theme, borderColor);
        int finalBorderWidth = borderWidth > 0 ? ScaleProvider.scale(borderWidth) : theme.border().width();
        int finalRadius = borderRadius > 0 ? ScaleProvider.scale(borderRadius) : theme.border().radiusMd();

        updateBorderRadius(input, finalRadius);

        updateBorderRadius(stackPane, finalRadius);
        updateBorderColor(stackPane, finalBorderColor);
        if (finalBorderWidth > 0) {
            updateBorderWidth(stackPane, finalBorderWidth);
        }
    }

    /**
     * Compensa a largura da borda no padding vertical do TextInputControl. Como a
     * borda do input agora vive SÓ no StackPane ({@link #applyInputBorderStyling}),
     * o field interno perde {@code borderWidth} de área pintada em cada lado — sem
     * compensar, a caixa do field fica mais baixa do que era quando a borda vivia
     * no próprio field. Somar a borda no padding top/bottom devolve a mesma altura
     * de caixa visível. Horizontal NÃO compensa, pra não afastar o texto da borda
     * externa (que continua igual: borda + padding).
     * <p>
     * Tanto {@code InputProps.applyTheme} quanto {@code InputBase.adjustPadding()}
     * (ícones) passam por aqui, pra o campo com ícone não perder a compensação.
     */
    public static Insets compensateBorderForStackPane(Insets themePadding, ThemeInterface theme) {
       //double bw = theme.border().width();
        double bw = 5;
        if (bw <= 0) return themePadding;
        return new Insets(themePadding.getTop() + bw, themePadding.getRight(),
                themePadding.getBottom() + bw, themePadding.getLeft());
    }

    /**
     * Applies text styling for Input components.
     */
    protected void applyInputTextStyling(Node inputNode, ThemeInterface theme, InputProps props) {
        String finalTextColor = getFinalInputTextColor(theme, props);
        updateTextColor_Input(inputNode, finalTextColor);

        String finalPlaceholderColor = placeholderColor != null && !placeholderColor.isBlank() ?
                placeholderColor : theme.colors().placeholder();
        updatePlaceholderColor(inputNode, finalPlaceholderColor);

        int fontSize = props.getFontSize() != null ?
                ScaleProvider.scale(props.getFontSize()) :
                theme.typography().body();
        fontSize = resolveFontSize(fontSize);
        updateFontSize(inputNode, fontSize);

        // Explicitly set placeholder font size to match input font size
        updatePlaceholderFontSize(inputNode, fontSize);
    }

    /**
     * Gets the final text color for input components with custom color fallback.
     */
    protected String getFinalInputTextColor(ThemeInterface theme, InputProps props) {
        String fallback = textColor != null && !textColor.isBlank()
                ? textColor
                : switch (props.getTone()) {
                    case PRIMARY -> theme.colors().textPrimary();
                    case SECONDARY, DISABLED -> theme.colors().textSecondary();
                    case INVERTED -> theme.colors().background();
                };
        return resolveTextColor(fallback);
    }

}
