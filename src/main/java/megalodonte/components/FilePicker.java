package megalodonte.components;

import javafx.stage.FileChooser;
import javafx.stage.DirectoryChooser;
import javafx.stage.Window;

import java.io.IOException;
import java.net.URI;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * Native file selection exposed through the Megalodonte component library.
 * <p>
 * The dialogs are the operating system's own choosers, shown modally with
 * {@code showOpenDialog}/{@code showSaveDialog}; the calling code blocks until
 * the user closes them, so call these methods on the JavaFX Application
 * Thread. When no owner is given, the currently focused window is used, so
 * the dialog stays on top of the application. A cancelled dialog yields an
 * empty {@link Optional}.
 * </p>
 */
public final class FilePicker {
    /** Static helpers only; not instantiable. */
    private FilePicker() {}

    /**
     * Opens an image picker without a window owner (the focused window is used).
     *
     * @return URI of the chosen PNG or JPEG file, or empty when cancelled
     */
    public static Optional<URI> chooseImage() { return chooseImage(null); }

    /**
     * Opens a picker titled "Selecionar imagem" that lists only
     * {@code .png}, {@code .jpg} and {@code .jpeg} files.
     *
     * @param owner window the dialog is modal to, or {@code null} for the focused window
     * @return {@code file:} URI of the chosen image, ready for an image view, or empty when cancelled
     */
    public static Optional<URI> chooseImage(Window owner) {
        return chooseFile(owner, "Selecionar imagem", "Imagens", List.of("*.png", "*.jpg", "*.jpeg"));
    }

    /**
     * Opens a picker for one existing file, filtered by extension.
     *
     * @param owner       window the dialog is modal to, or {@code null} for the focused window
     * @param title       dialog title
     * @param description label of the filter shown in the dialog, for example "Imagens"
     * @param extensions  glob patterns such as {@code "*.png"}; at least one
     * @return {@code file:} URI of the chosen file, or empty when cancelled
     * @throws NullPointerException     when {@code title} or {@code description} is {@code null}
     * @throws IllegalArgumentException when {@code extensions} is {@code null} or empty
     */
    public static Optional<URI> chooseFile(Window owner, String title, String description, List<String> extensions) {
        Objects.requireNonNull(title, "title");
        Objects.requireNonNull(description, "description");
        if (extensions == null || extensions.isEmpty()) throw new IllegalArgumentException("extensions must not be empty");
        var chooser = new FileChooser();
        chooser.setTitle(title);
        chooser.getExtensionFilters().add(new FileChooser.ExtensionFilter(
                description, extensions));
        var selected = chooser.showOpenDialog(resolveOwner(owner));
        return selected == null ? Optional.empty() : Optional.of(selected.toURI());
    }

    /**
     * Opens a picker for one existing directory.
     *
     * @param owner window the dialog is modal to, or {@code null} for the focused window
     * @param title dialog title
     * @return path of the chosen directory, or empty when cancelled
     * @throws NullPointerException when {@code title} is {@code null}
     */
    public static Optional<Path> chooseDirectory(Window owner, String title) {
        var chooser = new DirectoryChooser();
        chooser.setTitle(Objects.requireNonNull(title, "title"));
        var selected = chooser.showDialog(resolveOwner(owner));
        return selected == null ? Optional.empty() : Optional.of(selected.toPath());
    }

    /**
     * Opens a save picker without a window owner (the focused window is used).
     *
     * @param title       dialog title
     * @param initialName file name suggested in the dialog
     * @param description label of the extension filter
     * @param extensions  glob patterns such as {@code "*.pdf"}
     * @return path chosen by the user, or empty when cancelled
     * @throws NullPointerException     when {@code title}, {@code initialName},
     *                                  {@code description} or {@code extensions} is {@code null}
     * @throws IllegalArgumentException when {@code extensions} is empty (checked by JavaFX)
     */
    public static Optional<Path> saveFile(String title, String initialName,
                                          String description, List<String> extensions) {
        return saveFile(null, title, initialName, description, extensions);
    }

    /**
     * Opens a save picker. The file is neither created nor checked here; the
     * platform dialog usually asks before overwriting an existing file. The
     * returned name may lack the extension if the user removed it.
     *
     * @param owner       window the dialog is modal to, or {@code null} for the focused window
     * @param title       dialog title
     * @param initialName file name suggested in the dialog
     * @param description label of the extension filter
     * @param extensions  glob patterns such as {@code "*.pdf"}; at least one
     * @return path chosen by the user, or empty when cancelled
     * @throws NullPointerException     when {@code title}, {@code initialName},
     *                                  {@code description} or {@code extensions} is {@code null}
     * @throws IllegalArgumentException when {@code extensions} is empty (checked by JavaFX)
     */
    public static Optional<Path> saveFile(Window owner, String title, String initialName,
                                          String description, List<String> extensions) {
        var chooser = new FileChooser();
        chooser.setTitle(Objects.requireNonNull(title, "title"));
        chooser.setInitialFileName(Objects.requireNonNull(initialName, "initialName"));
        chooser.getExtensionFilters().add(new FileChooser.ExtensionFilter(description, extensions));
        var selected = chooser.showSaveDialog(resolveOwner(owner));
        return selected == null ? Optional.empty() : Optional.of(selected.toPath());
    }

    /**
     * Chooses the dialog owner: the given window, or else the first focused
     * window, so the dialog is modal to what the user is looking at.
     *
     * @param owner explicit owner, or {@code null}
     * @return the owner to use, or {@code null} when no window is focused
     */
    private static Window resolveOwner(Window owner) {
        if (owner != null) return owner;
        return Window.getWindows().stream().filter(Window::isFocused).findFirst().orElse(null);
    }

    /**
     * Opens a directory in the system file manager without waiting for it.
     * <p>
     * Uses {@code explorer} on Windows, {@code open} on macOS and
     * {@code xdg-open} elsewhere, chosen from the {@code os.name} property. The
     * process is started and forgotten; its exit status is not checked.
     * </p>
     *
     * @param directory directory to show; made absolute and normalized first
     * @throws NullPointerException when {@code directory} is {@code null}
     * @throws IOException          when the path is not an existing directory or
     *                              the command cannot be started
     */
    public static void openDirectory(Path directory) throws IOException {
        Path path = Objects.requireNonNull(directory, "directory").toAbsolutePath().normalize();
        if (!Files.isDirectory(path)) throw new IOException("Directory does not exist: " + path);
        String system = System.getProperty("os.name", "").toLowerCase();
        String command = system.contains("win") ? "explorer" : system.contains("mac") ? "open" : "xdg-open";
        new ProcessBuilder(command, path.toString()).start();
    }
}
