package megalodonte.components;

import javafx.scene.layout.Region;
import megalodonte.base.components.Component;
import megalodonte.props.LineProps;

/** Linha horizontal temática com dimensões estáticas ou reativas. */
public class HorizontalLine extends Component {

    /** Cria uma linha com largura de 100 e espessura de 1 pixel lógico. */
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
