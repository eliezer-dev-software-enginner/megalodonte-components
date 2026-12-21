package megalodonte.components;

import javafx.scene.layout.Region;
import megalodonte.base.components.Component;
import megalodonte.props.LineProps;

/**
 * Linha horizontal temática com dimensões estáticas ou reativas.
 * <p>
 * Rendered as an empty JavaFX {@link Region} whose size and background are
 * set entirely by {@link LineProps}; this class adds no behavior of its own.
 * </p>
 */
public class HorizontalLine extends Component {

    /**
     * Cria uma linha com largura de 100 e espessura de 1 pixel lógico.
     * The color is the theme's {@code border} color.
     */
    public HorizontalLine() {
        this(new LineProps());
    }

    /**
     * Cria uma linha configurada pelas propriedades fornecidas.
     *
     * @param props dimensões e comportamento de preenchimento da linha
     */
    public HorizontalLine(LineProps props) {
        super(new Region(), props);
    }
}
