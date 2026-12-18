package megalodonte.components;

import javafx.scene.Node;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import megalodonte.base.components.IconInterface;

import java.util.Objects;

/**
 * Square-bounded icon loaded from a classpath image, for use in buttons and
 * date pickers ({@link Button#icon(IconInterface)}).
 * <p>
 * Rendered as a JavaFX {@link ImageView}. The image is decoded synchronously
 * at its natural size and then scaled to fit a {@code size} x {@code size} box
 * keeping its aspect ratio, so a 64 x 32 image with size 16 is shown at
 * 16 x 8 px. The node is created once, so one instance should be placed in
 * only one parent at a time.
 * </p>
 */
public class Icon extends IconInterface {
    private final ImageView imageView;

    /**
     * Loads an icon from the classpath.
     *
     * @param path resource path; an absolute path such as {@code "/icons/add.png"}
     *             is read from the classpath root, a relative one from this
     *             class's package ({@code megalodonte/components})
     * @param size width and height of the bounding box, in px
     * @throws NullPointerException when the resource does not exist (the
     *                              message is "Ícone não encontrado: " plus the path)
     */
    public Icon(String path, double size) {
        var image = new Image(Objects.requireNonNull(
                getClass().getResourceAsStream(path),
                "Ícone não encontrado: " + path
        ));
        this.imageView = new ImageView(image);
        this.imageView.setFitWidth(size);
        this.imageView.setFitHeight(size);
        this.imageView.setPreserveRatio(true);
    }

    /**
     * Returns the image view that displays the icon.
     *
     * @return the same {@link ImageView} on every call
     */
    @Override
    public Node getJavaFxNode() {
        return imageView;
    }
}