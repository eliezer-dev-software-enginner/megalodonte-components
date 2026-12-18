package megalodonte.props;

import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import megalodonte.base.scale.ScaleProvider;
import megalodonte.base.theme.ThemeInterface;

import java.util.Objects;

import static megalodonte.styles.util.StyleUtils.applyBackgroundStyling;

/**
 * Options of a {@link megalodonte.components.layout_components.Column}, rendered
 * as a JavaFX {@link VBox}. The two alignment setters are mutually exclusive:
 * the last one called wins.
 */
public class ColumnProps extends LayoutProps<ColumnProps> implements megalodonte.contracts.ColumnPropsContract<ColumnProps> {
    private boolean fillHeight;
    private boolean fillWidth;
    /** Explicit background color, or {@code null} to use the fallback described on the setter. */
    protected String bgColor;

    // Single alignment slot: null keeps the VBox default (TOP_LEFT, children stretched to the width).
    private enum Alignment {CENTER_HORIZONTALLY, CENTER_VERTICALLY}
    private Alignment alignment;

    /**
     * Sets the background color. Unset means transparent; a blank string uses the
     * theme {@code background} color.
     *
     * @param bgColor any JavaFX CSS color
     * @return these props, for chaining
     */
    public ColumnProps bgColor(String bgColor) {
        this.bgColor = bgColor;
        return this;
    }

    /**
     * Centers the children horizontally at the top ({@code Pos.TOP_CENTER}). Also
     * turns off {@code VBox.fillWidth}, so resizable children keep their preferred
     * width instead of stretching to the column width (otherwise they could not be
     * centered).
     *
     * @return these props, for chaining
     */
    public ColumnProps centerHorizontally() {
        alignment = Alignment.CENTER_HORIZONTALLY;
        return this;
    }

    /**
     * Centers the children on both axes ({@code Pos.CENTER}); children still stretch
     * to the column width.
     *
     * @return these props, for chaining
     */
    public ColumnProps centerVertically() {
        alignment = Alignment.CENTER_VERTICALLY;
        return this;
    }

    /**
     * Lets the Column take the vertical space left by its siblings when its parent is
     * a Column/VBox ({@code VBox.setVgrow(ALWAYS)}).
     *
     * @return these props, for chaining
     */
    public ColumnProps fillHeight(){
        fillHeight = true;
        return this;
    }

    /**
     * Faz a Column crescer horizontalmente quando o pai for um Row/HBox,
     * ocupando o espaço disponível em vez de encolher pro tamanho do conteúdo.
     * Sets unlimited max width and {@code HBox.setHgrow(ALWAYS)}.
     *
     * @return these props, for chaining
     */
    public ColumnProps fillWidth(){
        fillWidth = true;
        return this;
    }

    /**
     * Applies the layout to the {@link VBox}: shared size/padding/click options, spacing
     * (scaled, only when {@code > 0}), the alignment, grow flags and the background color.
     * Ignores other node types.
     *
     * @param node  the layout box
     * @param props these props
     * @param theme the current theme; a blank background color falls back to the theme {@code background}
     */
    @Override
    protected void applyTheme(Node node, Props props, ThemeInterface theme) {
        if (node instanceof VBox vBox) {
            applyBaseLayout(node, theme);

            if (spacingUnits > 0) {
                vBox.setSpacing(ScaleProvider.scale(spacingUnits));
            }

            if (alignment != null) {
                if (alignment.equals(Alignment.CENTER_HORIZONTALLY)) {
                    vBox.setAlignment(Pos.TOP_CENTER);
                    vBox.setFillWidth(false);
                }
                if (alignment.equals(Alignment.CENTER_VERTICALLY)) {
                    vBox.setAlignment(Pos.CENTER);
                }
            }

            if(fillHeight){
                VBox.setVgrow(node, Priority.ALWAYS);
            }

            if (fillWidth) {
                vBox.setMaxWidth(Double.MAX_VALUE);
                HBox.setHgrow(node, Priority.ALWAYS);
            }

            if (bgColor != null) {
                applyBackgroundStyling(node, theme, bgColor);
            }
        }
    }
}
