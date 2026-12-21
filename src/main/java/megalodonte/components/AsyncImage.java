package megalodonte.components;

import javafx.scene.image.ImageView;
import megalodonte.base.components.Component;
import megalodonte.props.ImageProps;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

/**
 * Image loaded in the background so remote assets never block the UI thread.
 * <p>
 * Rendered as an {@link ImageView}. The JavaFX image is created with background
 * loading enabled, so the view stays empty until the bytes arrive and then
 * paints the picture by itself. Loaded images are shared through a
 * process-wide cache keyed by the trimmed source, so several components
 * showing the same URL download it only once.
 * </p>
 */
public final class AsyncImage extends Component {
    /**
     * Images by trimmed source URL, shared by every instance for the life of
     * the process. Entries are never evicted, and an image whose download
     * failed stays cached in its error state.
     */
    private static final ConcurrentMap<String, javafx.scene.image.Image> CACHE = new ConcurrentHashMap<>();

    /**
     * Creates an image with default sizing.
     *
     * @param source URL understood by JavaFX ({@code http:}, {@code https:},
     *               {@code file:} or {@code jar:}); surrounding spaces are ignored
     * @throws IllegalArgumentException when {@code source} is {@code null} or blank
     */
    public AsyncImage(String source) {
        this(source, new ImageProps());
    }

    /**
     * Creates an image with custom sizing and starts (or reuses) its background load.
     *
     * @param source URL understood by JavaFX; surrounding spaces are ignored and
     *               the trimmed value is the cache key
     * @param props  size and scaling options applied to the {@link ImageView}
     * @throws IllegalArgumentException when {@code source} is {@code null} or blank
     */
    public AsyncImage(String source, ImageProps props) {
        super(new ImageView(), props);
        if (source == null || source.isBlank())
            throw new IllegalArgumentException("Async image source is required");
        String normalized = source.strip();
        // The second Image argument (backgroundLoading = true) is what keeps the
        // download off the JavaFX Application Thread.
        ((ImageView) node).setImage(CACHE.computeIfAbsent(normalized,
                value -> new javafx.scene.image.Image(value, true)));
    }
}
