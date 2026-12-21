package megalodonte.components;

import javafx.scene.input.ClipboardContent;
import javafx.scene.input.TransferMode;
import javafx.scene.layout.StackPane;
import megalodonte.base.components.Component;

import java.util.Objects;

/**
 * Starts a typed JavaFX drag-and-drop operation for a matching {@link DropZone}.
 * <p>
 * Rendered as a {@code StackPane} around the content. Unlike {@link Draggable},
 * which moves a node inside a canvas with mouse events, this uses the platform
 * drag-and-drop gesture: the content stays in place, the system shows the drag
 * cursor, and the payload is delivered to whichever {@link DropZone} accepts it.
 * The drag offers both copy and move; the drop zone accepts either.
 * </p>
 */
public final class DragSource extends Component {
    /**
     * Wraps a component and places a textual payload on the dragboard when dragging begins.
     *
     * @param payload nonblank value to deliver to a drop zone
     * @param content visible component that starts the drag
     * @throws NullPointerException     when {@code payload} or {@code content} is {@code null}
     * @throws IllegalArgumentException when {@code payload} is blank
     */
    public DragSource(String payload, Component content) {
        super(new StackPane(Objects.requireNonNull(content, "content").getJavaFxNode()));
        String value = Objects.requireNonNull(payload, "payload");
        if (value.isBlank()) throw new IllegalArgumentException("payload must not be blank");
        node.setOnDragDetected(event -> {
            var board = node.startDragAndDrop(TransferMode.COPY_OR_MOVE);
            var clipboard = new ClipboardContent();
            clipboard.put(DragPayload.FORMAT, value);
            board.setContent(clipboard);
            event.consume();
        });
    }
}
