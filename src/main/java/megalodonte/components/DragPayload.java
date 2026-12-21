package megalodonte.components;

import javafx.scene.input.DataFormat;

/**
 * Shared drag-and-drop data format between {@link DragSource} and {@link DropZone}.
 * <p>
 * A custom MIME type keeps framework payloads apart from text, files or other
 * applications' drags: a drop zone only accepts dragboards that contain this
 * format, and its content is always the nonblank {@code String} payload.
 * </p>
 */
final class DragPayload {
    /** Format under which {@link DragSource} stores its payload. JavaFX allows one instance per MIME type per JVM. */
    static final DataFormat FORMAT = new DataFormat("application/x-megalodonte-component-payload");
    /** Holder for a constant; not instantiable. */
    private DragPayload() {}
}
