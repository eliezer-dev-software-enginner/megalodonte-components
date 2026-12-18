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
/**
 * Appearance, size and behavior of the text inputs: {@link megalodonte.components.inputs.Input},
 * {@link megalodonte.components.inputs.PasswordInput} and friends (a
 * {@link TextInputControl} wrapped in a {@link StackPane} that also holds the
 * optional icons) and {@link megalodonte.components.inputs.TextAreaInput} (a bare
 * {@link TextArea}).
 * <p>
 * Lengths are in px before {@link ScaleProvider} scaling; size options {@code <= 0}
 * are ignored. Unset values fall back to the theme: background {@code background},
 * border {@code border} color / {@code width} / {@code radiusMd}, padding
 * {@code padding().xs()}, font size {@code body}, text color from the
 * {@link TextTone}, placeholder color {@code placeholder}. For single-line inputs
 * the border is drawn on the StackPane, not on the field, so it always lines up
 * with the outer box.
 */
public class InputProps extends TextComponentProps<InputProps> implements Paddable<InputProps>, megalodonte.contracts.InputPropsContract<InputProps> {

    //TODO: mover para InputProps
    @Deprecated(forRemoval = true)
    private String placeholder;
    // 0 = not set for every size field below.
    private int height;
    private int width;
    private boolean fillWidth;
    private int maxWidth;
    private int minHeight;
    private int maxHeight;

    private TextTone tone = TextTone.PRIMARY;

    /**
     * Chooses the theme color role of the typed text when no explicit color is set.
     *
     * @param tone the color role; must not be {@code null}
     * @return these props, for chaining
     */
    public InputProps tone(TextTone tone) {
        this.tone = tone;
        return this;
    }

    /**
     * Returns the text color role.
     *
     * @return the tone; {@link TextTone#PRIMARY} by default
     */
    public TextTone getTone() {
        return tone;
    }

    /**
     * Fixes the height of the field (preferred, minimum and maximum). For a TextArea it
     * also disables the grow-with-content and fill-height modes.
     *
     * @param height px before scaling; {@code <= 0} keeps the natural height
     * @return these props, for chaining
     */
    public InputProps height(int height){
        this.height = height;
        return this;
    }

    /**
     * Fixes the width of the input box (preferred, minimum and maximum). Combined with
     * {@link #fillWidth()} it becomes the minimum width of a growing input instead.
     *
     * @param width px before scaling; {@code <= 0} keeps the natural width
     * @return these props, for chaining
     */
    public InputProps width(int width){
        this.width = width;
        return this;
    }

    /**
     * Expande o campo para ocupar a largura disponível no contêiner.
     * Sets {@code HBox.setHgrow(ALWAYS)} and an unlimited max width (or
     * {@link #maxWidth(int)} when set). Single-line inputs only; without it they hug
     * their natural width even inside a stretching VBox.
     *
     * @return these props, for chaining
     */
    public InputProps fillWidth() {
        this.fillWidth = true;
        return this;
    }

    /**
     * Caps the width of a single-line input, also when it fills its parent.
     *
     * @param maxWidth px before scaling; {@code <= 0} is ignored
     * @return these props, for chaining
     */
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
     * The grow mode is turned on by {@link #maxHeight(int)}; when it is on and no
     * minimum is set, the minimum defaults to 60px.
     *
     * @param minHeight px before scaling; {@code <= 0} uses the 60px default
     * @return these props, for chaining
     */
    public InputProps minHeight(int minHeight){
        this.minHeight = minHeight;
        return this;
    }

    /**
     * Ver {@link #minHeight(int)}.
     * A positive value enables the grow-with-content mode of a TextArea, which wins
     * over {@link #fillHeight()}.
     *
     * @param maxHeight px before scaling; {@code <= 0} disables the grow mode
     * @return these props, for chaining
     */
    public InputProps maxHeight(int maxHeight){
        this.maxHeight = maxHeight;
        return this;
    }

    /**
     * Sets the prompt text shown while the field is empty ({@code setPromptText}),
     * re-applied on every theme application.
     *
     * @param text the prompt; {@code null} leaves the prompt untouched
     * @return these props, for chaining
     */
    public InputProps placeHolder(String text){
        this.placeholder = text;
        return this;
    }

    boolean disabled;
    /**
     * Disables the field ({@code setDisable(true)}); there is no way to enable it again
     * through these props. See {@link #editable(boolean)} for a read-only field that
     * can still be selected and copied.
     *
     * @return these props, for chaining
     */
    public InputProps disable(){
        this.disabled = true;
        return this;
    }

    private boolean editable = true;

    /**
     * {@code false} deixa o texto só-leitura (selecionável/copiável, mas não editável).
     *
     * @param editable {@code true} by default
     * @return these props, for chaining
     */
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
     * Without a fixed width it also lets the TextArea grow to the full width.
     *
     * @return these props, for chaining
     */
    public InputProps fillHeight() {
        this.fillHeight = true;
        return this;
    }

    /** Explicit background color, or {@code null} to use the fallback described on the setter. */
    protected String bgColor;
    /** Explicit border color, or {@code null} for the theme {@code border} color. */
    protected String borderColor;
    /** Border width in px before scaling; 0 = not set. */
    protected int borderWidth;
    /** Corner radius in px before scaling; 0 = not set (theme fallback). */
    protected int borderRadius;

    /** Top padding in px before scaling, or {@link Paddable#UNSET} for the theme padding. */
    protected int paddingUnitsTop = UNSET;
    /** Right padding in px before scaling, or {@link Paddable#UNSET} for the theme padding. */
    protected int paddingUnitsRight = UNSET;
    /** Bottom padding in px before scaling, or {@link Paddable#UNSET} for the theme padding. */
    protected int paddingUnitsDown = UNSET;
    /** Left padding in px before scaling, or {@link Paddable#UNSET} for the theme padding. */
    protected int paddingUnitsLeft = UNSET;

    // Fluent API methods — padding inherited from Paddable<InputProps>
    /**
     * Sets the same padding on the four sides. Re-declared to resolve the clash between {@link Paddable}'s default
     * method and the abstract method of {@code InputPropsContract}.
     *
     * @param units px before scaling; {@link Paddable#UNSET} restores the theme padding
     * @return these props, for chaining
     */
    @Override public InputProps paddingAll(int units) { return Paddable.super.paddingAll(units); }
    /**
     * Sets the top padding. Re-declared to resolve the clash between {@link Paddable}'s default
     * method and the abstract method of {@code InputPropsContract}.
     *
     * @param units px before scaling; {@link Paddable#UNSET} restores the theme padding
     * @return these props, for chaining
     */
    @Override public InputProps paddingTop(int units) { return Paddable.super.paddingTop(units); }
    /**
     * Sets the right padding. Re-declared to resolve the clash between {@link Paddable}'s default
     * method and the abstract method of {@code InputPropsContract}.
     *
     * @param units px before scaling; {@link Paddable#UNSET} restores the theme padding
     * @return these props, for chaining
     */
    @Override public InputProps paddingRight(int units) { return Paddable.super.paddingRight(units); }
    /**
     * Sets the bottom padding. Re-declared to resolve the clash between {@link Paddable}'s default
     * method and the abstract method of {@code InputPropsContract}.
     *
     * @param units px before scaling; {@link Paddable#UNSET} restores the theme padding
     * @return these props, for chaining
     */
    @Override public InputProps paddingDown(int units) { return Paddable.super.paddingDown(units); }
    /**
     * Sets the left padding. Re-declared to resolve the clash between {@link Paddable}'s default
     * method and the abstract method of {@code InputPropsContract}.
     *
     * @param units px before scaling; {@link Paddable#UNSET} restores the theme padding
     * @return these props, for chaining
     */
    @Override public InputProps paddingLeft(int units) { return Paddable.super.paddingLeft(units); }
    /**
     * Sets the background of the field (and of its StackPane, so the icon area matches).
     *
     * @param bgColor any JavaFX CSS color; {@code null} or blank uses the theme {@code background}
     * @return these props, for chaining
     */
    public InputProps bgColor(String bgColor) {
        this.bgColor = bgColor;
        return  this;
    }

    /**
     * Sets the border color. The border is always drawn; this only overrides its color.
     *
     * @param borderColor any JavaFX CSS color; {@code null} or blank uses the theme {@code border}
     * @return these props, for chaining
     */
    public InputProps borderColor(String borderColor) {
        this.borderColor = borderColor;
        return this;
    }

    /**
     * Sets the border width.
     *
     * @param borderWidth px before scaling; {@code <= 0} uses the theme border width
     * @return these props, for chaining
     */
    public InputProps borderWidth(int borderWidth) {
        this.borderWidth = borderWidth;
        return this;
    }

    /**
     * Sets the corner radius of the box, the field background and the border.
     *
     * @param borderRadius px before scaling; {@code <= 0} uses the theme {@code radiusMd}
     * @return these props, for chaining
     */
    public InputProps borderRadius(int borderRadius) {
        this.borderRadius = borderRadius;
        return this;
    }

    /**
     * Returns the stored top padding.
     *
     * @return px before scaling, or {@link Paddable#UNSET} (the default)
     */
    @Override
    public int getPaddingUnitsTop() { return paddingUnitsTop; }

    /**
     * Returns the stored right padding.
     *
     * @return px before scaling, or {@link Paddable#UNSET} (the default)
     */
    @Override
    public int getPaddingUnitsRight() { return paddingUnitsRight; }

    /**
     * Returns the stored bottom padding.
     *
     * @return px before scaling, or {@link Paddable#UNSET} (the default)
     */
    @Override
    public int getPaddingUnitsDown() { return paddingUnitsDown; }

    /**
     * Returns the stored left padding.
     *
     * @return px before scaling, or {@link Paddable#UNSET} (the default)
     */
    @Override
    public int getPaddingUnitsLeft() { return paddingUnitsLeft; }

    /**
     * Stores the top padding.
     *
     * @param units px before scaling, or {@link Paddable#UNSET}
     */
    @Override
    public void setPaddingUnitsTop(int units) { this.paddingUnitsTop = units; }

    /**
     * Stores the right padding.
     *
     * @param units px before scaling, or {@link Paddable#UNSET}
     */
    @Override
    public void setPaddingUnitsRight(int units) { this.paddingUnitsRight = units; }

    /**
     * Stores the bottom padding.
     *
     * @param units px before scaling, or {@link Paddable#UNSET}
     */
    @Override
    public void setPaddingUnitsDown(int units) { this.paddingUnitsDown = units; }

    /**
     * Stores the left padding.
     *
     * @param units px before scaling, or {@link Paddable#UNSET}
     */
    @Override
    public void setPaddingUnitsLeft(int units) { this.paddingUnitsLeft = units; }

    // No setter exists: it stays null, so the placeholder always uses the theme color.
    /** Placeholder color; no setter exists, so the theme color is always used. */
    protected String placeholderColor;

    /**
     * Adds, to the inherited bindings, a reactive update of the prompt font size so the
     * placeholder keeps the same size as the typed text.
     *
     * @param node the input's StackPane or TextArea
     */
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

    /**
     * Targets the inner text field of a single-line input (the first child of its
     * StackPane); a TextArea is its own target.
     *
     * @param node the node passed to {@code apply}
     * @return the text control that shows the typed text
     */
    @Override
    protected Node fontSizeTarget(Node node) {
        if (node instanceof StackPane stack && !stack.getChildren().isEmpty()) {
            return stack.getChildren().getFirst();
        }
        return node;
    }

    /**
     * Styles a TextArea through {@link #applyTextAreaTheme}, or a single-line input
     * whose StackPane holds the field as its first child; other nodes are ignored.
     * <p>
     * For a single-line input: disabled/editable flags, prompt, height (or a cap at the
     * preferred height to avoid unbounded growth inside a fit-to-height ScrollPane),
     * width mode (fill, fixed or hug), background on box and field, border on the box,
     * padding as inline {@code -fx-padding} (so CSS passes do not reset it) with the
     * vertical compensation of {@link #compensateBorderForStackPane}, then text color,
     * placeholder and font.
     *
     * @param node  the input StackPane or TextArea
     * @param props these props, cast to {@link InputProps}
     * @param theme the current theme, source of every fallback
     */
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



    /**
     * Styles a multi-line TextArea: background through {@code -fx-control-inner-background}
     * (the looked-up color Modena paints the text area with), radius, border, padding,
     * font, editable flag, one height mode (fixed, grow with content up to
     * {@code maxHeight}, fill, or capped at the preferred height, in this priority),
     * width, disabled flag, prompt and text colors.
     *
     * @param textArea the text area
     * @param theme    the current theme
     * @param props    these props
     */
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
     * <p>
     * Example at scale 1: with min 60 and max 200, a text that measures 100px gets a
     * preferred height of 100 + 24 = 124px; one that measures 300px stops at 200 and
     * scrolls. The 24px vertical allowance and the 12px subtracted from the wrapping
     * width approximate the TextArea's own padding and border and are not scaled.
     * Each call registers new font, text and width listeners.
     *
     * @param textArea     the text area to resize
     * @param minHeightRaw minimum height in px before scaling; {@code <= 0} uses 60
     * @param maxHeightRaw maximum height in px before scaling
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
     *
     * @param stackPane the input box whose first child is the text field
     * @param theme     the current theme, source of the border fallbacks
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
     * <p>
     * The amount added is currently a fixed 5px per side (not scaled, and not the
     * theme border width, whose lookup is commented out); {@code theme} is unused.
     * Example: padding 6/8/6/8 becomes 11/8/11/8.
     *
     * @param themePadding the resolved padding, already scaled
     * @param theme        the current theme (currently unused)
     * @return a new {@link Insets} with the vertical sides enlarged
     */
    public static Insets compensateBorderForStackPane(Insets themePadding, ThemeInterface theme) {
       //double bw = theme.border().width();
        double bw = 5;
        if (bw <= 0) return themePadding;
        return new Insets(themePadding.getTop() + bw, themePadding.getRight(),
                themePadding.getBottom() + bw, themePadding.getLeft());
    }

    /**
     * Applies text styling for Input components: text color ({@code -fx-text-fill}),
     * placeholder color (theme {@code placeholder}) and the same font size for the
     * text and the prompt (explicit size scaled, else theme {@code body}; a reactive
     * size wins).
     *
     * @param inputNode the text field or text area
     * @param theme     the current theme
     * @param props     the props holding the size and tone (normally {@code this})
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
     * Priority: reactive color value, non-blank static {@code textColor}, then the tone
     * (PRIMARY {@code textPrimary}, SECONDARY/DISABLED {@code textSecondary},
     * INVERTED {@code background}).
     *
     * @param theme the current theme
     * @param props the props holding the tone (normally {@code this})
     * @return the CSS text color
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
