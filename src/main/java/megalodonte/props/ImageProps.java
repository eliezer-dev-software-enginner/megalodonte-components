package megalodonte.props;

import javafx.scene.Node;
import javafx.scene.image.ImageView;
import megalodonte.base.scale.ScaleProvider;
import megalodonte.base.state.ReadableState;
import megalodonte.base.theme.ThemeInterface;

/**
 * Display size and aspect handling of an image rendered as a JavaFX
 * {@link ImageView}.
 * <p>
 * Width and height map to {@code fitWidth}/{@code fitHeight}: the bounding box the
 * image is scaled into, in px before {@link ScaleProvider} scaling. The default box
 * is 100x100 with the aspect ratio preserved, so a 400x200 image is shown as
 * 100x50. A value of 0 disables fitting on that axis (JavaFX then uses the image's
 * own size). Each option has a static form and a reactive form; setting the static
 * form discards a previously bound state, but binding a state keeps the static
 * value as a stored fallback that is no longer applied.
 */
public class ImageProps extends Props implements megalodonte.contracts.ImagePropsContract<ImageProps> {
    private double width = 100;
    private double height = 100;
    private ReadableState<String> widthState;
    private ReadableState<String> heightState;
    private Boolean preserveRatio = true;
    private ReadableState<Boolean> preserveRatioState;

    /**
     * Define a mesma largura e altura estáticas para a imagem.
     *
     * @param size tamanho em pixels lógicos
     * @return estas propriedades para permitir encadeamento
     */
    public ImageProps size(double size){
        this.width(size);
        this.height(size);
        return this;
    }

    /**
     * Define a largura estática da imagem.
     *
     * @param width largura em pixels lógicos
     * @return estas propriedades para permitir encadeamento
     */
    public ImageProps width(double width){
        this.width = width;
        this.widthState = null;
        return this;
    }

    /**
     * Vincula a largura da imagem a um estado textual, útil para valores vindos de
     * inputs. Por exemplo, o valor {@code "120"} aplica uma largura de 120 pixels
     * lógicos e atualizações posteriores redimensionam a mesma imagem.
     *
     * @param widthState estado textual que fornece a largura
     * @return estas propriedades para permitir encadeamento
     */
    public ImageProps width(ReadableState<String> widthState) {
        this.widthState = widthState;
        return this;
    }

    /**
     * Define a altura estática da imagem.
     *
     * @param height altura em pixels lógicos
     * @return estas propriedades para permitir encadeamento
     */
    public ImageProps height(double height){
        this.height = height;
        this.heightState = null;
        return this;
    }

    /**
     * Vincula a altura da imagem a um estado textual, útil para valores vindos de
     * inputs. Por exemplo, o valor {@code "80"} aplica uma altura de 80 pixels
     * lógicos e atualizações posteriores redimensionam a mesma imagem.
     *
     * @param heightState estado textual que fornece a altura
     * @return estas propriedades para permitir encadeamento
     */
    public ImageProps height(ReadableState<String> heightState) {
        this.heightState = heightState;
        return this;
    }

    /**
     * Define se a imagem preserva sua proporção ao ser redimensionada.
     *
     * @param preserve {@code true} para preservar a proporção original
     * @return estas propriedades para permitir encadeamento
     */
    public ImageProps preserveRatio(boolean preserve){
        this.preserveRatio = preserve;
        this.preserveRatioState = null;
        return this;
    }

    /**
     * Vincula a preservação da proporção a um estado booleano. O valor atual
     * é aplicado na montagem e alterações posteriores atualizam o mesmo nó visual.
     *
     * @param preserveRatioState estado que informa se a proporção deve ser preservada
     * @return estas propriedades para permitir encadeamento
     */
    public ImageProps preserveRatio(ReadableState<Boolean> preserveRatioState) {
        this.preserveRatioState = preserveRatioState;
        return this;
    }

    /**
     * Registra os estados de largura, altura e preservação de proporção no nó
     * visual da imagem. Dimensões nulas, vazias, não numéricas ou negativas e
     * valores booleanos nulos são ignorados para manter o último valor válido.
     *
     * @param node nó que receberá as atualizações reativas
     */
    @Override
    protected void bindStates(Node node) {
        super.bindStates(node);
        if (!(node instanceof ImageView image)) return;

        bind(node, widthState, value -> applyReactiveSize(value, image::setFitWidth));
        bind(node, heightState, value -> applyReactiveSize(value, image::setFitHeight));
        bind(node, preserveRatioState, value -> {
            if (value != null) image.setPreserveRatio(value);
        });
    }

    /**
     * Aplica dimensões estáticas e preservação de proporção ao nó da imagem.
     * Propriedades controladas por estado são deixadas para
     * {@link #bindStates(Node)}, evitando sobrescrever o valor reativo inicial.
     *
     * @param node nó visual do componente
     * @param props propriedades aplicadas
     * @param theme tema atual
     */
    @Override
    protected void applyTheme(Node node, Props props, ThemeInterface theme) {
        if (node instanceof ImageView image) {
            if (widthState == null && width >= 0) {
                image.setFitWidth(ScaleProvider.scale(width));
            }
            if (heightState == null && height >= 0) {
                image.setFitHeight(ScaleProvider.scale(height));
            }
            if (preserveRatioState == null) image.setPreserveRatio(preserveRatio);
        }
    }

    /**
     * Converte uma dimensão textual válida, aplica a escala da interface e a envia
     * ao setter correspondente. Por exemplo, {@code "120"} vira 120 pixels lógicos
     * antes da escala configurada pelo aplicativo.
     *
     * @param value dimensão textual recebida do estado
     * @param setter setter de largura ou altura do {@link ImageView}
     */
    private void applyReactiveSize(String value, java.util.function.DoubleConsumer setter) {
        if (value == null || value.isBlank()) return;
        try {
            double size = Double.parseDouble(value.trim());
            if (Double.isFinite(size) && size >= 0) setter.accept(ScaleProvider.scale(size));
        } catch (NumberFormatException ignored) {
            // Um input temporariamente inválido não deve apagar o último tamanho válido.
        }
    }
}
