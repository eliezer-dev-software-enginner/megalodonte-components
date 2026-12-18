package megalodonte.components;


import megalodonte.props.ImageProps;
import megalodonte.base.state.ReadableState;
import megalodonte.base.components.Component;
/**
 * Image loaded synchronously from a URL or classpath resource.
 * <p>
 * Rendered as a JavaFX {@link javafx.scene.image.ImageView}. The source is a
 * URL ({@code file:}, {@code http:}, {@code jar:}) or a path resolved by
 * JavaFX against the classpath. Loading happens on the calling thread; use
 * {@link AsyncImage} for remote images. Size and scaling come from
 * {@link ImageProps}. The Android counterpart reads app assets and takes a
 * spoken description; this one does not.
 * </p>
 */
public class Image extends Component  {
    private final javafx.scene.image.ImageView imgview;

    /**
     * Creates an image from a fixed source, at its natural size.
     *
     * @param imgSource URL or classpath path of the image
     * @throws IllegalArgumentException when the source is {@code null}, empty or
     *                                  an invalid URL that is not a classpath resource
     */
    public Image(String imgSource){
        super(new javafx.scene.image.ImageView(imgSource));
        this.imgview = (javafx.scene.image.ImageView) this.node;
    }

    /**
     * Creates an image from a fixed source with custom sizing.
     *
     * @param imgSource URL or classpath path of the image
     * @param props     size and scaling options
     * @throws IllegalArgumentException when the source is {@code null}, empty or
     *                                  an invalid URL that is not a classpath resource
     */
    public Image(String imgSource, ImageProps props){
        super(new javafx.scene.image.ImageView(imgSource), props);
        this.imgview = (javafx.scene.image.ImageView) this.node;
    }

    /**
     * Creates an image whose source follows a state, at its natural size.
     * <p>
     * A non-blank current value is loaded immediately; afterwards every change
     * loads the new source, and {@code null} or blank clears the view. (The
     * subscription also fires once at construction, so the first image is
     * created twice.) Images are decoded synchronously on the thread that
     * publishes the change, which should be the JavaFX Application Thread. A
     * URL that cannot be read shows an empty image; a string that is neither a
     * valid URL nor a classpath resource makes JavaFX throw
     * {@link IllegalArgumentException} from the subscriber.
     * </p>
     *
     * @param imgSourceState URL or classpath path; {@code null} or blank shows nothing
     */
    public Image(ReadableState<String> imgSourceState) {
        super(new javafx.scene.image.ImageView());
        this.imgview = (javafx.scene.image.ImageView) this.node;
        
        String initialValue = imgSourceState.get();
        if (initialValue != null && !initialValue.trim().isEmpty()) {
            imgview.setImage(new javafx.scene.image.Image(initialValue));
        }

        imgSourceState.subscribe(s -> {
            if (s != null && !s.trim().isEmpty()) {
                imgview.setImage(new javafx.scene.image.Image(s));
            } else {
                imgview.setImage(null);
            }
        });
    }

    /**
     * Creates an image whose source follows a state, with custom sizing.
     * <p>
     * A non-blank current value is loaded immediately; afterwards every change
     * loads the new source, and {@code null} or blank clears the view. (The
     * subscription also fires once at construction, so the first image is
     * created twice.) Images are decoded synchronously on the thread that
     * publishes the change, which should be the JavaFX Application Thread. A
     * URL that cannot be read shows an empty image; a string that is neither a
     * valid URL nor a classpath resource makes JavaFX throw
     * {@link IllegalArgumentException} from the subscriber.
     * </p>
     *
     * @param imgSourceState URL or classpath path; {@code null} or blank shows nothing
     * @param props          size and scaling options
     */
    public Image(ReadableState<String> imgSourceState, ImageProps props) {
        super(new javafx.scene.image.ImageView(), props);
        this.imgview = (javafx.scene.image.ImageView) this.node;
        
        String initialValue = imgSourceState.get();
        if (initialValue != null && !initialValue.trim().isEmpty()) {
            imgview.setImage(new javafx.scene.image.Image(initialValue));
        }

        imgSourceState.subscribe(s -> {
            if (s != null && !s.trim().isEmpty()) {
                imgview.setImage(new javafx.scene.image.Image(s));
            } else {
                imgview.setImage(null);
            }
        });
    }
}
