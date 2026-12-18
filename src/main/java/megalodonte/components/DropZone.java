package megalodonte.components;

import javafx.scene.input.TransferMode;
import javafx.scene.layout.StackPane;
import megalodonte.base.components.Component;

import java.util.Objects;
import java.util.function.Consumer;

/**
 * Receives string payloads emitted by {@link DragSource}.
 * <p>
 * Rendered as a {@code StackPane} around the content. It accepts a drag only
 * when the dragboard carries the framework payload format and the drag did not
 * start on this zone itself; other drags (files, text) are ignored. A drop is
 * reported as completed only when the payload is a nonblank string, so the
 * source can tell a refused drop from an accepted one. Callbacks run on the
 * JavaFX Application Thread.
 * </p>
 */
public final class DropZone extends Component {
    private Consumer<String> callback = ignored -> {};

    /**
     * Wraps a component so it can receive {@link DragSource} payloads.
     *
     * @param content visible drop area
     * @throws NullPointerException when {@code content} is {@code null}
     */
    public DropZone(Component content) {
        super(new StackPane(Objects.requireNonNull(content, "content").getJavaFxNode()));
        node.setOnDragOver(event -> {
            if (event.getGestureSource() != node && event.getDragboard().hasContent(DragPayload.FORMAT)) {
                event.acceptTransferModes(TransferMode.COPY_OR_MOVE);
            }
            event.consume();
        });
        node.setOnDragDropped(event -> {
            Object payload = event.getDragboard().getContent(DragPayload.FORMAT);
            boolean accepted = payload instanceof String value && !value.isBlank();
            if (accepted) callback.accept((String) payload);
            event.setDropCompleted(accepted);
            event.consume();
        });
    }

    /**
     * Sets the action run for each accepted drop, replacing the previous one.
     * The default ignores drops (they are still reported as completed).
     *
     * @param callback receives the nonblank payload
     * @return this component, for chaining
     * @throws NullPointerException when {@code callback} is {@code null}
     */
    public DropZone onDrop(Consumer<String> callback) {
        this.callback = Objects.requireNonNull(callback, "callback");
        return this;
    }
}
