package megalodonte.components;


import megalodonte.base.state.ReadableState;
import megalodonte.props.TextProps;

/**
 * Read-only text, static or bound to a string state.
 *
 * <p>Rendered as a JavaFX {@link javafx.scene.text.Text} node (a shape, not a
 * {@code Label}): it does not wrap or ellipsize by itself; place it in a
 * {@link TextFlow} for wrapping. Style comes from {@link TextProps}: color from the
 * props or the theme tone, and the theme body font size when none is set, in px
 * multiplied by the global {@code ScaleProvider} factor. Unlike Android, it is not
 * an accessibility live region.</p>
 */
public class Text extends TextComponent {
    private final javafx.scene.text.Text text;

    /**
     * Creates static text with the theme's default style.
     *
     * @param textContent text to show
     */
    public Text(String textContent){
        super(new javafx.scene.text.Text(textContent), new TextProps());
        this.text = (javafx.scene.text.Text) this.node;
    }

    /**
     * Creates static text with custom style.
     *
     * @param textContent text to show
     * @param props       size, color, tone and weight
     */
    public Text(String textContent, TextProps props){
        super(new javafx.scene.text.Text(textContent), props);
        this.text = (javafx.scene.text.Text) this.node;
    }


    /**
     * Creates text that follows a state, with the theme's default style. The node
     * text is updated on every change, on the thread that sets the state (the
     * JavaFX Application Thread once showing).
     *
     * @param state text to show; a {@code null} value shows nothing
     */
    public Text(ReadableState<String> state) {
        super(new javafx.scene.text.Text(), new TextProps());
        this.text = (javafx.scene.text.Text) this.node;

        state.subscribe(text::setText);
    }

    /**
     * Creates text that follows a state, with custom style.
     *
     * @param state text to show; a {@code null} value shows nothing
     * @param props size, color, tone and weight
     */
    public Text(ReadableState<String> state, TextProps props) {
        super(new javafx.scene.text.Text(), props);
        this.text = (javafx.scene.text.Text) this.node;

        state.subscribe(text::setText);
    }

    /**
     * Lets mouse events pass through the text to the node below. Currently unused.
     */
    private void disableClicks() {
        text.setMouseTransparent(true);
    }
}