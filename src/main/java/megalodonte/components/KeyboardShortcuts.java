package megalodonte.components;

import javafx.scene.Scene;
import javafx.scene.input.KeyEvent;
import megalodonte.base.components.Component;

import java.util.function.Consumer;

/**
 * Installs scene-wide shortcuts for the lifetime of a component tree.
 *
 * <p>This component adds no node of its own: it wraps the child's JavaFX node and
 * registers a {@link KeyEvent#KEY_PRESSED} event <em>filter</em> on whatever
 * {@link Scene} that node belongs to. Because it is a filter (capturing phase),
 * the handler sees every key press in the window before focused controls such as
 * text inputs do; call {@link KeyEvent#consume()} in the handler to stop the
 * event from reaching them.</p>
 */
public final class KeyboardShortcuts extends Component {
    /**
     * Wraps {@code child} and keeps {@code handler} registered on its current scene.
     *
     * <p>A listener on the node's {@code sceneProperty} moves the filter when the
     * node is re-parented to another scene and removes it when the node leaves the
     * scene, so a screen that is replaced stops reacting to shortcuts. If the node
     * is already in a scene, the filter is installed immediately.</p>
     *
     * @param child   component whose node is reused as this component's node
     * @param handler called on the JavaFX Application Thread for every
     *                {@code KEY_PRESSED} event in the scene
     */
    public KeyboardShortcuts(Component child, Consumer<KeyEvent> handler) {
        super(child.getJavaFxNode());
        javafx.event.EventHandler<KeyEvent> filter = handler::accept;
        node.sceneProperty().addListener((ignored, previous, current) -> {
            if (previous != null) previous.removeEventFilter(KeyEvent.KEY_PRESSED, filter);
            if (current != null) current.addEventFilter(KeyEvent.KEY_PRESSED, filter);
        });
        Scene scene = node.getScene();
        if (scene != null) scene.addEventFilter(KeyEvent.KEY_PRESSED, filter);
    }
}
