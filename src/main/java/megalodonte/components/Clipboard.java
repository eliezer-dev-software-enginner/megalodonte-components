package megalodonte.components;

import javafx.scene.input.ClipboardContent;

/** Native text clipboard access for Megalodonte applications. */
public final class Clipboard {
    /** Static helpers only; not instantiable. */
    private Clipboard() {}

    /**
     * Replaces the system clipboard content with plain text.
     * <p>
     * Any other format previously on the clipboard (images, files, HTML) is
     * discarded. JavaFX requires this call on the JavaFX Application Thread.
     * </p>
     *
     * @param text text to copy; {@code null} copies an empty string
     */
    public static void copyText(String text) {
        var content = new ClipboardContent();
        content.putString(text == null ? "" : text);
        javafx.scene.input.Clipboard.getSystemClipboard().setContent(content);
    }
}
