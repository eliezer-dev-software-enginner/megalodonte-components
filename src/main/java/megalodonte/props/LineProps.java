package megalodonte.props;

import javafx.scene.Node;
import javafx.scene.layout.Region;
import megalodonte.base.scale.ScaleProvider;
import megalodonte.base.state.ReadableState;
import megalodonte.base.theme.ThemeInterface;

import static megalodonte.styles.util.StyleUtils.updateBackgroundColor;
import static megalodonte.styles.util.StyleUtils.applyStyleProperty;

/**
 * Configura dimensões estáticas ou reativas de uma linha horizontal.
 * <p>
 * The line is a {@link Region} painted with {@code -fx-background-color}. Defaults:
 * 100px wide, 1px thick, theme {@code border} color, fixed width. Lengths are in px
 * before {@link ScaleProvider} scaling. Invalid values (zero, negative, NaN or
 * infinite) are ignored without an exception, keeping the previous value. The
 * region is always at least 8px tall so it is easy to hit with the mouse; the
 * painted stripe stays at the requested thickness, centered by
 * {@code -fx-background-insets}.
 */
public class LineProps extends Props {
    private double width = 100;
    private double height = 1;
    private boolean fillWidth;
    private String color;
    private ReadableState<? extends Number> widthState;
    private ReadableState<? extends Number> heightState;
    private ReadableState<Boolean> fillWidthState;
    private ReadableState<String> colorState;

    /**
     * Define uma largura fixa em pixels lógicos.
     *
     * @param width largura positiva da linha
     * @return estas propriedades para permitir encadeamento
     */
    public LineProps width(double width) {
        this.width = validDimension(width, this.width);
        this.widthState = null;
        return this;
    }

    /**
     * Vincula a largura a um estado numérico. Valores nulos, negativos ou não
     * finitos são ignorados, preservando a última largura válida.
     *
     * @param widthState estado que fornece a largura em pixels lógicos
     * @return estas propriedades para permitir encadeamento
     */
    public LineProps width(ReadableState<? extends Number> widthState) {
        this.widthState = widthState;
        return this;
    }

    /**
     * Define a espessura fixa da linha em pixels lógicos.
     *
     * @param height espessura positiva da linha
     * @return estas propriedades para permitir encadeamento
     */
    public LineProps height(double height) {
        this.height = validDimension(height, this.height);
        this.heightState = null;
        return this;
    }

    /**
     * Vincula a espessura a um estado numérico. Por exemplo, mudar o estado de
     * {@code 1.0} para {@code 2.0} duplica a espessura da linha existente.
     *
     * @param heightState estado que fornece a espessura em pixels lógicos
     * @return estas propriedades para permitir encadeamento
     */
    public LineProps height(ReadableState<? extends Number> heightState) {
        this.heightState = heightState;
        return this;
    }

    /**
     * Define se a linha pode ocupar toda a largura oferecida pelo componente pai.
     *
     * @param fillWidth {@code true} para permitir expansão horizontal
     * @return estas propriedades para permitir encadeamento
     */
    public LineProps fillWidth(boolean fillWidth) {
        this.fillWidth = fillWidth;
        this.fillWidthState = null;
        return this;
    }

    /**
     * Vincula a expansão horizontal a um estado booleano. Ao voltar para
     * {@code false}, a última largura fixa ou reativa volta a ser aplicada.
     *
     * @param fillWidthState estado que controla a expansão horizontal
     * @return estas propriedades para permitir encadeamento
     */
    public LineProps fillWidth(ReadableState<Boolean> fillWidthState) {
        this.fillWidthState = fillWidthState;
        return this;
    }

    /**
     * Define uma cor estática no formato aceito pelo JavaFX, como {@code #1F2937}.
     *
     * @param color cor da linha ou {@code null} para usar a borda do tema
     * @return estas propriedades para permitir encadeamento
     */
    public LineProps color(String color) {
        this.color = color;
        this.colorState = null;
        return this;
    }

    /**
     * Vincula a cor da linha a um estado textual.
     *
     * @param colorState estado que fornece a cor atual
     * @return estas propriedades para permitir encadeamento
     */
    public LineProps color(ReadableState<String> colorState) {
        this.colorState = colorState;
        return this;
    }

    /**
     * Registra os estados reativos de dimensão, preenchimento e cor no nó visual
     * e aplica imediatamente seus valores atuais.
     *
     * @param node região visual que representa a linha
     */
    @Override
    protected void bindStates(Node node) {
        super.bindStates(node);
        if (!(node instanceof Region region)) return;

        bindNumber(widthState, value -> {
            width = validDimension(value, width);
            applyWidth(region);
        });
        bindNumber(heightState, value -> {
            height = validDimension(value, height);
            applyHeight(region);
        });
        bind(node, fillWidthState, value -> {
            if (value == null) return;
            fillWidth = value;
            applyWidth(region);
        });
        bind(node, colorState, value -> {
            if (value == null || value.isBlank()) return;
            color = value;
            updateBackgroundColor(region, color);
        });
    }

    /**
     * Aplica a cor do tema e as dimensões atuais. Os estados continuam sendo os
     * donos dos valores quando estiverem vinculados.
     *
     * @param node região visual da linha
     * @param props propriedades aplicadas
     * @param theme tema usado para a cor neutra da divisória
     */
    @Override
    protected void applyTheme(Node node, Props props, ThemeInterface theme) {
        if (!(node instanceof Region region)) return;
        updateBackgroundColor(region, color == null || color.isBlank() ? theme.colors().border() : color);
        applyWidth(region);
        applyHeight(region);
    }

    /**
     * Aplica largura expansível ou fixa. Por exemplo, com largura 180 e
     * {@code fillWidth=false}, mínimo, preferido e máximo ficam em 180 escalado.
     *
     * @param region região que receberá os limites horizontais
     */
    private void applyWidth(Region region) {
        if (fillWidth) {
            region.setMinWidth(0);
            // A largura preferida também atende pais como Pane, que não esticam
            // automaticamente seus filhos; layouts responsivos ainda podem expandir até MAX_VALUE.
            region.setPrefWidth(ScaleProvider.scale(width));
            region.setMaxWidth(Double.MAX_VALUE);
            return;
        }

        double scaled = ScaleProvider.scale(width);
        region.setMinWidth(scaled);
        region.setPrefWidth(scaled);
        region.setMaxWidth(scaled);
    }

    /**
     * Mantém a espessura exata nos três limites de altura da região.
     *
     * @param region região que receberá a espessura
     */
    private void applyHeight(Region region) {
        double scaled = ScaleProvider.scale(height);
        // A linha continua visualmente fina, mas recebe 8 px de alvo de mouse.
        // Exemplo: espessura de 1 px fica centralizada em uma faixa interativa de 8 px.
        double interactiveHeight = Math.max(scaled, ScaleProvider.scale(8));
        double inset = (interactiveHeight - scaled) / 2;
        region.setMinHeight(interactiveHeight);
        region.setPrefHeight(interactiveHeight);
        region.setMaxHeight(interactiveHeight);
        applyStyleProperty(region, inset + "px 0px", "-fx-background-insets");
    }

    /**
     * Inscreve um estado numérico sem perder seu subtipo genérico.
     *
     * @param state estado numérico opcional
     * @param consumer ação executada para cada valor emitido
     */
    private static void bindNumber(ReadableState<? extends Number> state,
                                   java.util.function.DoubleConsumer consumer) {
        if (state == null) return;
        state.subscribe(value -> {
            if (value != null) consumer.accept(value.doubleValue());
        });
    }

    /**
     * Mantém a dimensão anterior quando o novo valor não é positivo e finito.
     *
     * @param value valor candidato
     * @param fallback último valor válido
     * @return valor candidato válido ou {@code fallback}
     */
    private static double validDimension(double value, double fallback) {
        return Double.isFinite(value) && value > 0 ? value : fallback;
    }
}
