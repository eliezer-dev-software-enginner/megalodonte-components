package megalodonte.components;

import javafx.scene.image.Image;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Package-private helper that loads images from the local file system for
 * previews and thumbnails (used by {@code ImagePreview} and {@code ImageSequence}).
 *
 * <p>Every failure is reported as {@code null} instead of an exception, so callers
 * can show a placeholder for missing or unreadable files.</p>
 */
final class LocalImages {
    /** Not instantiable: only static helpers. */
    private LocalImages() {}
    /**
     * Loads a local image scaled to fit the requested box.
     *
     * <p>The image is decoded synchronously ({@code backgroundLoading = false}),
     * scaled with its aspect ratio preserved and smooth filtering. Only regular
     * files are accepted; URLs and directories return {@code null}.</p>
     *
     * @param source file path of the image; blank or {@code null} yields {@code null}
     * @param width  bounding width in px used to scale the decoded image
     * @param height bounding height in px used to scale the decoded image
     * @return the decoded image, or {@code null} when the path is blank, invalid,
     *         not a regular file, or the file cannot be decoded
     */
    static Image load(String source, double width, double height) {
        if (source == null || source.isBlank()) return null;
        try {
            Path path = Path.of(source);
            if (!Files.isRegularFile(path)) return null;
            var image = new Image(path.toUri().toString(), width, height, true, true, false);
            return image.isError() ? null : image;
        } catch (RuntimeException exception) { return null; }
    }
}
