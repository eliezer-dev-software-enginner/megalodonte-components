package megalodonte.components;

import javafx.scene.control.Button;
import javafx.scene.input.ClipboardContent;
import javafx.scene.input.TransferMode;
import megalodonte.base.components.Component;
import megalodonte.props.ButtonProps;

/**
 * A themed component palette entry that can be dropped on a DiagramCanvas.
 * <p>
 * Rendered as a JavaFX button styled with default {@link ButtonProps} that
 * stretches to the width of its container. Dragging it starts a copy
 * drag-and-drop carrying the component type in
 * the canvas's private component-type data format; a {@link DiagramCanvas} that receives it
 * reports a {@link DiagramCanvas.Drop}. Clicking without dragging does nothing.
 * </p>
 */
public final class DiagramPaletteItem extends Component {
    /**
     * Creates a palette entry.
     *
     * @param label text shown on the button
     * @param type  component type delivered to the canvas on drop; must not be
     *              {@code null} (JavaFX rejects null drag content when the drag
     *              starts), and a blank type is refused by the canvas on drop
     */
    public DiagramPaletteItem(String label, String type) {
        super(new Button(label), new ButtonProps());
        Button button = (Button) node;
        button.setMaxWidth(Double.MAX_VALUE);
        button.setOnDragDetected(event -> {
            var board = button.startDragAndDrop(TransferMode.COPY);
            var content = new ClipboardContent();
            content.put(DiagramCanvas.COMPONENT_TYPE, type);
            board.setContent(content);
            event.consume();
        });
    }
}
