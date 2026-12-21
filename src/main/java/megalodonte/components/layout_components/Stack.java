package megalodonte.components.layout_components;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.layout.Priority;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import megalodonte.base.components.Component;
import megalodonte.base.theme.ThemeManager;
import megalodonte.styles.util.StyleUtils;

/**
 * Empilha os filhos por cima uns dos outros — o último filho adicionado fica no
 * topo (z-order), e cada filho preenche o espaço do pai por padrão (comportamento
 * nativo de {@link StackPane}). Usado, por exemplo, pra sobrepor um
 * {@link megalodonte.components.Modal} ao conteúdo normal de uma tela, os dois
 * dentro da mesma janela — sem isso, um Modal como overlay embutido não tem onde
 * "empilhar" por cima do resto da tela.
 * <p>
 * Children are centered by default (StackPane default {@code Pos.CENTER}). A Stack
 * has no props object: sizing and background are set through its own methods.
 */
public class Stack extends Component {
    private final StackPane stackPane;

    /** Canto onde um filho fica fixado via {@link #childInCorner}, sem esticar pra preencher. */
    public enum Corner { /** Top-left corner. */ TOP_LEFT, /** Top-right corner. */ TOP_RIGHT, /** Bottom-left corner. */ BOTTOM_LEFT, /** Bottom-right corner. */ BOTTOM_RIGHT }

    /** Creates an empty stack backed by a {@link StackPane}. */
    public Stack() {
        super(new StackPane());
        this.stackPane = (StackPane) node;
    }

    /**
     * Appends children on top of the existing ones; each later child is drawn above the
     * earlier ones and, if resizable, stretched to the stack size.
     *
     * @param components the children, from bottom to top
     * @return this stack, for chaining
     */
    public Stack children(Component... components) {
        for (Component c : components) {
            stackPane.getChildren().add(c.getJavaFxNode());
        }
        return this;
    }

    /**
     * Replaces the current content, useful for navigation within a persistent shell.
     * Removes every child, including corner children added with {@link #childInCorner}.
     *
     * @param component the only child after the call
     * @return this stack, for chaining
     */
    public Stack show(Component component) {
        stackPane.getChildren().setAll(component.getJavaFxNode());
        return this;
    }

    /**
     * Lets the stack grow horizontally: unlimited max width and
     * {@code HBox.setHgrow(ALWAYS)} for an HBox parent.
     *
     * @return this stack, for chaining
     */
    public Stack fillWidth() {
        stackPane.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(stackPane, Priority.ALWAYS);
        return this;
    }

    /**
     * Adiciona um filho fixado num canto do Stack — não estica pra preencher o espaço
     * disponível (diferente de {@link #children}), fica no próprio tamanho preferido,
     * ancorado naquele canto. Útil pra um botão flutuante (FAB) por cima de um conteúdo
     * scrollável, por exemplo.
     *
     * @param component the child to pin
     * @param corner    the corner it is anchored to
     * @param margin espaçamento (mesmo valor pras duas bordas que tocam o canto escolhido),
     *               in px, not scaled; example: TOP_RIGHT with 16 gives margins
     *               top 16, right 16, bottom 0, left 0
     * @return this stack, for chaining
     */
    public Stack childInCorner(Component component, Corner corner, int margin) {
        var childNode = component.getJavaFxNode();
        StackPane.setAlignment(childNode, toPos(corner));
        StackPane.setMargin(childNode, toInsets(corner, margin));
        stackPane.getChildren().add(childNode);
        return this;
    }

    /**
     * Deixa este Stack esticar verticalmente se o pai (uma VBox) oferecer mais espaço, em
     * vez de travar na altura preferida do conteúdo — mesmo raciocínio de
     * {@code megalodonte.v2.Show#fillHeight()} (module megalodonte-reactivity-desktop, not visible here).
     *
     * @return this stack, for chaining
     */
    public Stack fillHeight() {
        stackPane.setMaxHeight(Double.MAX_VALUE);
        VBox.setVgrow(stackPane, Priority.ALWAYS);
        return this;
    }

    /**
     * Ancora os filhos no canto superior esquerdo quando a cena excede seu tamanho preferido.
     * Corner children keep their own alignment.
     *
     * @return this stack, for chaining
     */
    public Stack alignTopLeft() {
        stackPane.setAlignment(Pos.TOP_LEFT);
        return this;
    }

    /**
     * Preenche também as áreas da cena que excedem o conteúdo com o fundo do tema.
     * Reads the current theme once: the color does not follow later theme changes, and
     * the call fails with a {@link NullPointerException} if no theme has been set yet.
     *
     * @return this stack, for chaining
     */
    public Stack themeBackground() {
        StyleUtils.updateBackgroundColor(stackPane, ThemeManager.theme().colors().background());
        return this;
    }

    /**
     * Maps a corner to the matching {@link Pos}.
     *
     * @param corner the corner
     * @return the alignment for {@code StackPane.setAlignment}
     */
    private static Pos toPos(Corner corner) {
        return switch (corner) {
            case TOP_LEFT -> Pos.TOP_LEFT;
            case TOP_RIGHT -> Pos.TOP_RIGHT;
            case BOTTOM_LEFT -> Pos.BOTTOM_LEFT;
            case BOTTOM_RIGHT -> Pos.BOTTOM_RIGHT;
        };
    }

    /**
     * Builds a margin that applies {@code margin} only to the two edges touching the corner.
     *
     * @param corner the corner
     * @param margin margin in px
     * @return the insets for {@code StackPane.setMargin}
     */
    private static Insets toInsets(Corner corner, int margin) {
        double top = switch (corner) {
            case TOP_LEFT, TOP_RIGHT -> margin;
            case BOTTOM_LEFT, BOTTOM_RIGHT -> 0;
        };
        double bottom = switch (corner) {
            case BOTTOM_LEFT, BOTTOM_RIGHT -> margin;
            case TOP_LEFT, TOP_RIGHT -> 0;
        };
        double left = switch (corner) {
            case TOP_LEFT, BOTTOM_LEFT -> margin;
            case TOP_RIGHT, BOTTOM_RIGHT -> 0;
        };
        double right = switch (corner) {
            case TOP_RIGHT, BOTTOM_RIGHT -> margin;
            case TOP_LEFT, BOTTOM_LEFT -> 0;
        };
        return new Insets(top, right, bottom, left);
    }
}
