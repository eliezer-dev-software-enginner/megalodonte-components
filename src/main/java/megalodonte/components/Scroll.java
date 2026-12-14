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

public class Scroll extends Component  {

    private final ScrollPane scrollPane;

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

    /** Allow the scroll pane to shrink inside constrained rows and fill available height. */
    public Scroll fillAvailableHeight() {
        scrollPane.setMinHeight(0);
        scrollPane.setMaxHeight(Double.MAX_VALUE);
        scrollPane.setFitToHeight(true);
        return this;
    }

    /** Keep a wide scrollable child from expanding a horizontal layout. */
    public Scroll fillAvailableWidth() {
        scrollPane.setMinWidth(0);
        scrollPane.setPrefWidth(0);
        scrollPane.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(scrollPane, Priority.ALWAYS);
        return this;
    }

    /** Keeps a canvas scrollable vertically without showing a horizontal bar. */
    public Scroll verticalOnly() {
        scrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        return this;
    }

    /**
     * Reserves the requested viewport width even beside flexible siblings.
     *
     * @param width desired content width in logical pixels
     * @return this scroll component for fluent composition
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

    /** Drag empty canvas space to scroll its content in both directions. */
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
