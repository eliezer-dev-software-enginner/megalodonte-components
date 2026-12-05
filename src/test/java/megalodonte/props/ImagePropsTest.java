package megalodonte.props;

import javafx.scene.image.ImageView;
import megalodonte.base.scale.ScaleProvider;
import megalodonte.base.state.State;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ImagePropsTest {

    /** Confirma que largura e altura acompanham os estados textuais após a montagem. */
    @Test
    void reactiveDimensionsResizeTheExistingImage() {
        State<String> width = State.of("120");
        State<String> height = State.of("80");
        ImageView image = new ImageView();

        new ImageProps().width(width).height(height).apply(image);

        assertEquals(ScaleProvider.scale(120), image.getFitWidth());
        assertEquals(ScaleProvider.scale(80), image.getFitHeight());

        width.set("240");
        height.set("160");

        assertEquals(ScaleProvider.scale(240), image.getFitWidth());
        assertEquals(ScaleProvider.scale(160), image.getFitHeight());
    }

    /** Confirma que texto inválido não substitui a última dimensão válida. */
    @Test
    void invalidReactiveDimensionKeepsTheLastValidSize() {
        State<String> width = State.of("100");
        ImageView image = new ImageView();

        new ImageProps().width(width).apply(image);
        width.set("largura inválida");

        assertEquals(ScaleProvider.scale(100), image.getFitWidth());
    }
}
