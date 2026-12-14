package megalodonte.components;

import javafx.scene.Scene;
import javafx.scene.input.KeyEvent;
import megalodonte.base.components.Component;

import java.util.function.Consumer;

/** Installs scene-wide shortcuts for the lifetime of a component tree. */
public final class KeyboardShortcuts extends Component {
    /** Attaches the handler when the child enters a scene and removes it on detach. */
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
