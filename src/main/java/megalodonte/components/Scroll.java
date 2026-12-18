package megalodonte.components;

import javafx.event.Event;
import javafx.scene.Cursor;
import javafx.scene.Node;
import javafx.scene.control.ScrollPane;
import javafx.scene.input.MouseEvent;
import javafx.scene.input.ScrollEvent;
import javafx.scene.layout.Priority;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import megalodonte.base.components.Component;
import megalodonte.base.theme.ThemeManager;

import static megalodonte.styles.util.StyleUtils.applyStyleProperty;
import static megalodonte.styles.util.StyleUtils.updateBackgroundColor;
import static megalodonte.styles.util.StyleUtils.updateBorderColor;

/**
 * Scroll area with one child, backed by a JavaFX {@link ScrollPane}.
 *
 * <p>By default the child is stretched to the viewport width (vertical scrolling
 * only in practice), the pane grows vertically inside a {@code VBox}, the border is
 * hidden and the background follows {@code theme.colors().background()}. Unlike
 * the Android counterpart, horizontal scrolling and canvas panning are available
 * through the fluent options, and the scroll position is not bound to a State.</p>
 *
 * <p>Every {@code Scroll} consumes the wheel events it receives (see
 * {@link #confineScrollEvents(Node)}), so nested scroll areas never scroll their
 * ancestors.</p>
 */
public class Scroll extends Component  {

    private final ScrollPane scrollPane;

    /**
     * Wraps {@code component} in a themed scroll pane.
     *
     * <p>The background color is read once here; when no theme is set it is
     * transparent. A later theme change does not repaint it.</p>
     *
     * @param component scrollable content; its node becomes the pane's content
     */
    public Scroll(Component component) {
        //super(new ScrollPane(), new CardProps(), new CardStyler());
        super(new ScrollPane(), null);
        this.scrollPane = (ScrollPane) node;

        String background = ThemeManager.theme() != null
                ? ThemeManager.theme().colors().background() : "transparent";
        updateBackgroundColor(scrollPane, background);
        updateBorderColor(scrollPane, "transparent");
        // Modena's ".scroll-pane .viewport" rule paints its own opaque
        // background (-fx-control-inner-background, white by default),
        // independent of the ScrollPane's own -fx-background-color above - so
        // without this, the ScrollPane's content area stays hardcoded white/light
        // regardless of theme no matter what color the ScrollPane control itself
        // is given. "-fx-background" is the looked-up color several of Modena's
        // built-in skins (including the viewport) fall back to; making the skin
        // apply it here is an explicit override. themeViewport additionally
        // targets ".viewport" directly once the skin exists, in case
        // a given JavaFX version's viewport rule doesn't chain through it.
        applyStyleProperty(scrollPane, background, "-fx-background");
        themeViewport(scrollPane, background);
        VBox.setVgrow(scrollPane, Priority.ALWAYS);
        this.scrollPane.setFitToWidth(true);
        //this.scrollPane.setFitToHeight(true);
        this.scrollPane.setContent(component.getJavaFxNode());
        confineScrollEvents(scrollPane);
    }

    /**
     * Allow the scroll pane to shrink inside constrained rows and fill available height.
     *
     * <p>A zero minimum height lets the parent give the pane less than the content
     * height (so the bar appears instead of the window growing), and
     * {@code fitToHeight} stretches short content to the viewport height.</p>
     *
     * @return this scroll, for chaining
     */
    public Scroll fillAvailableHeight() {
        scrollPane.setMinHeight(0);
        scrollPane.setMaxHeight(Double.MAX_VALUE);
        scrollPane.setFitToHeight(true);
        return this;
    }

    /**
     * Keep a wide scrollable child from expanding a horizontal layout.
     *
     * <p>Minimum and preferred widths of 0 stop the content width from propagating
     * to the parent {@code HBox}; {@code Priority.ALWAYS} then gives the pane the
     * remaining width.</p>
     *
     * @return this scroll, for chaining
     */
    public Scroll fillAvailableWidth() {
        scrollPane.setMinWidth(0);
        scrollPane.setPrefWidth(0);
        scrollPane.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(scrollPane, Priority.ALWAYS);
        return this;
    }

    /**
     * Keeps a canvas scrollable vertically without showing a horizontal bar.
     *
     * @return this scroll, for chaining
     */
    public Scroll verticalOnly() {
        scrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        return this;
    }

    /**
     * Reserves the requested viewport width even beside flexible siblings.
     *
     * @param width desired content width in logical pixels
     * @return this scroll component for fluent composition
     * @throws IllegalArgumentException if {@code width} is not positive and finite
     */
    public Scroll fixedViewportWidth(double width) {
        if (!Double.isFinite(width) || width <= 0)
            throw new IllegalArgumentException("Viewport width must be positive and finite");
        scrollPane.setPrefViewportWidth(width);
        // Reserve room for the vertical bar so the page itself keeps its width.
        // A 476 px A4 preview needs about 496 px with the standard scrollbar.
        double outerWidth = width + 20;
        scrollPane.setMinWidth(outerWidth);
        scrollPane.setPrefWidth(outerWidth);
        scrollPane.setMaxWidth(outerWidth);
        return this;
    }

    /**
     * Drag empty canvas space to scroll its content in both directions.
     *
     * <p>Turns off fit-to-width/height so the content keeps its own size, shows an
     * open-hand cursor and pans with the primary button. Only presses whose target is
     * the content node itself start a pan, so dragging a child (e.g. a node on a
     * diagram) keeps its own behavior.</p>
     *
     * <p>Scroll values range from 0 to 1 over the scrollable extent, i.e.
     * {@code contentSize - viewportSize} px. A drag of {@code d} px therefore moves
     * the value by {@code d / extent}, in the opposite direction so the content
     * follows the pointer: with 2000 px content in an 800 px viewport, dragging
     * 120 px left adds {@code 120 / 1200 = 0.1} to {@code hvalue}. The extent is
     * clamped to at least 1 px to avoid dividing by zero when the content fits.
     * {@code start} holds the press position (scene x, y) and the scroll values
     * (h, v) at that moment.</p>
     *
     * @return this scroll, for chaining
     */
    public Scroll pannableCanvas() {
        scrollPane.setFitToWidth(false);
        scrollPane.setFitToHeight(false);
        Node content = scrollPane.getContent();
        content.setCursor(Cursor.OPEN_HAND);
        double[] start = new double[4];
        content.addEventHandler(MouseEvent.MOUSE_PRESSED, event -> {
            if (event.getTarget() != content || !event.isPrimaryButtonDown()) return;
            start[0] = event.getSceneX(); start[1] = event.getSceneY();
            start[2] = scrollPane.getHvalue(); start[3] = scrollPane.getVvalue();
            content.setCursor(Cursor.CLOSED_HAND);
            event.consume();
        });
        content.addEventHandler(MouseEvent.MOUSE_DRAGGED, event -> {
            if (event.getTarget() != content || !event.isPrimaryButtonDown()) return;
            double width = Math.max(1, content.getLayoutBounds().getWidth() - scrollPane.getViewportBounds().getWidth());
            double height = Math.max(1, content.getLayoutBounds().getHeight() - scrollPane.getViewportBounds().getHeight());
            scrollPane.setHvalue(start[2] - (event.getSceneX() - start[0]) / width);
            scrollPane.setVvalue(start[3] - (event.getSceneY() - start[1]) / height);
            event.consume();
        });
        content.addEventHandler(MouseEvent.MOUSE_RELEASED, event -> {
            if (event.getTarget() != content) return;
            content.setCursor(Cursor.OPEN_HAND);
            event.consume();
        });
        return this;
    }

    /**
     * Paints the viewport and the scrollbar corner with {@code background}.
     *
     * <p>Those nodes exist only after the skin is created, so the paint is attempted
     * now, when the skin changes, and again on the next pulse (via
     * {@code Platform.runLater}) after the skin changes or the pane enters a scene,
     * when CSS has produced the {@code .viewport} and {@code .corner} nodes.</p>
     *
     * @param scrollPane pane whose internal nodes are painted
     * @param background CSS color to apply
     */
    private static void themeViewport(ScrollPane scrollPane, String background) {
        scrollPane.skinProperty().addListener((obs, oldSkin, newSkin) -> {
            applyViewportBackground(scrollPane, background);
            javafx.application.Platform.runLater(() -> applyViewportBackground(scrollPane, background));
        });
        scrollPane.sceneProperty().addListener((obs, oldScene, newScene) -> {
            if (newScene != null) javafx.application.Platform.runLater(() -> applyViewportBackground(scrollPane, background));
        });
        applyViewportBackground(scrollPane, background);

    }

    /**
     * Sets {@code -fx-background-color} on the {@code .viewport} and {@code .corner}
     * nodes when they exist; does nothing for nodes not created yet.
     *
     * @param scrollPane pane whose internal nodes are looked up
     * @param background CSS color to apply
     */
    private static void applyViewportBackground(ScrollPane scrollPane, String background) {
        Node viewport = scrollPane.lookup(".viewport");
        if (viewport != null) {
            applyStyleProperty(viewport, background, "-fx-background-color");
        }
        Node corner = scrollPane.lookup(".corner");
        if (corner != null) {
            applyStyleProperty(corner, background, "-fx-background-color");
        }
    }

    /**
     * Impede que o scroll de {@code scrollableNode} vaze pra um ScrollPane ancestral
     * (ex: uma lista/tabela dentro de um form que já está dentro do scroll da página).
     * Por padrão, quando um ScrollPane/TableView já rolou tudo que dava — seja por
     * estar no limite, seja porque uma rolada forte ultrapassou numa passada só o que
     * sobrava de conteúdo — o restante do evento continua se propagando pros pais, que
     * então também rolam. addEventHandler (não addEventFilter) roda depois do
     * comportamento padrão do próprio controle já ter processado o scroll, então só
     * precisamos consumir o evento aqui pra travar a propagação, sem reimplementar a
     * lógica de rolagem.
     *
     * <p>Note that every wheel event reaching the node is consumed, even when the
     * node has nothing to scroll, so the page behind it does not scroll while the
     * pointer is over it.</p>
     *
     * @param scrollableNode node (e.g. a {@code ScrollPane} or {@code TableView})
     *                       whose scroll events must stop at it
     */
    public static void confineScrollEvents(Node scrollableNode) {
        scrollableNode.addEventHandler(ScrollEvent.SCROLL, Event::consume);
    }


//    public Scroll props(CardProps props) {
//        super(new ScrollPane(), props, new CardStyler());
//        this.scrollPane = (ScrollPane) node;
//        defaultConfig();
//
//        return this;
//    }

//    public Scroll(Component content, CardProps props, CardStyler styler) {
//        super(new StackPane(), props, styler);
//        this.container = (StackPane) node;
//        impedirCrescimentoAutomaticoDoFilho();
//
//        this.container.getChildren().add(content.getJavaFxNode());
//    }

}
