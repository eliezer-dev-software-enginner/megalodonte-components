package megalodonte.props;

import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import megalodonte.base.scale.ScaleProvider;
import megalodonte.base.theme.ThemeInterface;
import megalodonte.styles.util.StyleUtils;

/**
 * Options of a {@link megalodonte.components.layout_components.FlowRow}, rendered
 * as a JavaFX {@link FlowPane} that wraps its children onto new lines.
 * <p>
 * {@code spacingOf} sets the horizontal gap and, unless {@link #verticalSpacing(double)}
 * is given, the vertical gap between lines too.
 */
public class FlowRowProps extends LayoutProps<FlowRowProps> implements megalodonte.contracts.FlowRowPropsContract<FlowRowProps> {
    /** Explicit background color, or {@code null} to use the fallback described on the setter. */
    protected String bgColor;
    // -1 = not set: the vertical gap reuses spacingOf; 0 or more is an explicit gap in px.
    /** Vertical gap between lines in px before scaling; -1 = reuse {@code spacingOf}. */
    protected double vSpacing = -1;
    /** Whether the layout asks an HBox parent for the free width. */
    protected boolean fillWidth = false;

    /**
     * Sets the background color. Unset means transparent; a blank string uses the
     * theme {@code background} color.
     *
     * @param bgColor any JavaFX CSS color
     * @return these props, for chaining
     */
    public FlowRowProps bgColor(String bgColor) {
        this.bgColor = bgColor;
        return this;
    }

    /**
     * Espaçamento vertical entre linhas quando o conteúdo quebra.
     * Applied as the scaled {@code FlowPane.vgap}; overrides the {@code spacingOf}
     * value for the vertical direction only.
     *
     * @param spacing gap in px before scaling; 0 or more (negative keeps the default)
     * @return these props, for chaining
     */
    public FlowRowProps verticalSpacing(double spacing) {
        this.vSpacing = spacing;
        return this;
    }

    /**
     * Faz o FlowRow crescer horizontalmente dentro do Row/HBox pai,
     * ocupando o espaço disponível ao invés de ficar preso ao
     * prefWrapLength padrão do FlowPane (400px).
     * Sets {@code HBox.setHgrow(ALWAYS)}; has no effect inside a Column/VBox,
     * where the FlowPane already follows the parent width.
     *
     * @return these props, for chaining
     */
    public FlowRowProps fillWidth() {
        this.fillWidth = true;
        return this;
    }

    /**
     * Applies the layout to the {@link FlowPane}: shared size/padding/click options, spacing
     * (scaled, only when {@code > 0}), horizontal and vertical gaps,
     * the alignment and the background color. Also lets the pane take any width
     * and binds {@code prefWrapLength} to the actual width so lines wrap at the real
     * width instead of the 400px FlowPane default. The binding is created on every
     * theme application; rebinding replaces the previous one.
     * Ignores other node types.
     *
     * @param node  the layout box
     * @param props these props
     * @param theme the current theme; a blank background color falls back to the theme {@code background}
     */
    @Override
    protected void applyTheme(Node node, Props props, ThemeInterface theme) {
        if (node instanceof FlowPane flowPane) {
            applyBaseLayout(node, theme);

            flowPane.setMaxWidth(Double.MAX_VALUE); // <- garante que aceita a largura do pai

            // Faz o cálculo de wrap (e, portanto, de altura preferida) usar a largura
            // real do FlowPane em vez do prefWrapLength padrão (400px). Sem isso, quando
            // o pai é uma VBox (HBox.setHgrow abaixo não tem efeito nesse caso), o FlowPane
            // superestima quantas linhas precisa, inflando sua altura preferida.
            flowPane.prefWrapLengthProperty().bind(flowPane.widthProperty());

            if (fillWidth) {
                HBox.setHgrow(flowPane, Priority.ALWAYS);
            }

            if (spacingUnits > 0) {
                flowPane.setHgap(ScaleProvider.scale(spacingUnits));
            }
            if (vSpacing >= 0) {
                flowPane.setVgap(ScaleProvider.scale(vSpacing));
            } else if (spacingUnits > 0) {
                flowPane.setVgap(ScaleProvider.scale(spacingUnits)); // usa o mesmo valor por padrão
            }

            if (alignment == Alignment.CENTER_HORIZONTALLY) {
                flowPane.setAlignment(Pos.CENTER);
            }

            if (bgColor != null) {
                StyleUtils.applyBackgroundStyling(node, theme, bgColor);
            }
        }
    }

    // null = FlowPane default (TOP_LEFT).
    private enum Alignment {CENTER_HORIZONTALLY}
    private Alignment alignment;

    /**
     * Centers each line of children ({@code Pos.CENTER}, both axes).
     *
     * @return these props, for chaining
     */
    public FlowRowProps centerHorizontally() {
        alignment = Alignment.CENTER_HORIZONTALLY;
        return this;
    }
}
