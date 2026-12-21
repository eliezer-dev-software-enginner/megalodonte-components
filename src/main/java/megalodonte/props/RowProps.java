package megalodonte.props;

import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import megalodonte.base.scale.ScaleProvider;
import megalodonte.base.theme.ThemeInterface;
import megalodonte.styles.util.StyleUtils;

import static megalodonte.styles.util.StyleUtils.applyBackgroundStyling;

/**
 * Options of a {@link megalodonte.components.layout_components.Row}, rendered as a
 * JavaFX {@link HBox}.
 * <p>
 * By default a Row stretches to the full available width and keeps its height at
 * the preferred height of its children; {@link #hugWidth()} and
 * {@link #fillHeight()} change those defaults, but the Row reads them in its
 * constructor, so they must be set before the props are passed to it.
 * The alignment setters are mutually exclusive: the last one called wins.
 */
public class RowProps extends LayoutProps<RowProps> implements megalodonte.contracts.RowPropsContract<RowProps> {
    /** Explicit background color, or {@code null} to use the fallback described on the setter. */
    protected String bgColor;
    /** Whether the row asks an HBox parent for the free width. */
    protected boolean fillWidth;
    private boolean fillHeight = false;

    /**
     * Sets the background color. Unset means transparent; a blank string uses the
     * theme {@code background} color.
     *
     * @param bgColor any JavaFX CSS color
     * @return these props, for chaining
     */
    public RowProps bgColor(String bgColor) {
        this.bgColor = bgColor;
        return this;
    }

    /**
     * Lets the Row grow horizontally when its parent is another Row/HBox
     * ({@code HBox.setHgrow(ALWAYS)}). Inside a Column the Row already takes the full
     * width unless {@link #hugWidth()} is set.
     *
     * @return these props, for chaining
     */
    public RowProps fillWidth(){
        fillWidth = true;
        return this;
    }

    /**
     * Deixa a Row esticar verticalmente se o pai (uma VBox) oferecer mais espaço, em vez de travar na altura preferida dos filhos (comportamento padrão, ver {@link megalodonte.components.layout_components.Row}).
     * Sets unlimited max height and {@code VBox.setVgrow(ALWAYS)}.
     *
     * @return these props, for chaining
     */
    public RowProps fillHeight() {
        this.fillHeight = true;
        return this;
    }

    /**
     * Tells the Row constructor whether to skip locking its height to the preferred size.
     *
     * @return {@code true} after {@link #fillHeight()}
     */
    public boolean hasFillHeight() {
        return fillHeight;
    }

    // Read by the Row constructor: false = stretch to the parent width (max width = MAX_VALUE).
    private boolean hugWidth = false;

    /**
     * Faz a Row não ocupar toda a largura disponível: a largura fica limitada à soma da largura dos filhos (comportamento padrão do HBox é ser esticado pela Row, ver {@link megalodonte.components.layout_components.Row}).
     * The Row then pins min and max width to the preferred width and sets
     * {@code HBox.setHgrow(NEVER)}.
     *
     * @return these props, for chaining
     */
    public RowProps hugWidth() {
        this.hugWidth = true;
        return this;
    }

    /**
     * Tells the Row constructor whether to keep the width at the children's size.
     *
     * @return {@code true} after {@link #hugWidth()}
     */
    public boolean hasHugWidth() {
        return hugWidth;
    }

    /**
     * Applies the layout to the {@link HBox}: shared size/padding/click options, spacing
     * (scaled, only when {@code > 0}), the alignment, grow flags and the
     * background color. The alignment maps to {@code Pos}: bottom-vertically to
     * BOTTOM_LEFT, center-horizontally to CENTER (both axes), center-vertically to
     * CENTER_LEFT, left to TOP_LEFT and right to TOP_RIGHT; without one the HBox
     * keeps its default TOP_LEFT.
     * Ignores other node types.
     *
     * @param node  the layout box
     * @param props these props
     * @param theme the current theme; a blank background color falls back to the theme {@code background}
     */
    @Override
    protected void applyTheme(Node node, Props props, ThemeInterface theme) {
        if (node instanceof HBox hBox) {
            applyBaseLayout(node, theme);

            if (spacingUnits > 0) {
                hBox.setSpacing(ScaleProvider.scale(spacingUnits));
            }

            if (alignment == Alignment.BOTTOM_VERTICALLY) {
                hBox.setAlignment(Pos.BOTTOM_LEFT);
            }
            if (alignment == Alignment.CENTER_HORIZONTALLY) {
                hBox.setAlignment(Pos.CENTER);
            }
            if (alignment == Alignment.CENTER_VERTICALLY) {
                hBox.setAlignment(Pos.CENTER_LEFT);
            }
            if (alignment == Alignment.LEFT_HORIZONTALLY) {
                hBox.setAlignment(Pos.TOP_LEFT);
            }
            if (alignment == Alignment.RIGHT_HORIZONTALLY) {
                hBox.setAlignment(Pos.TOP_RIGHT);
            }

            if(fillWidth){
                HBox.setHgrow(hBox, Priority.ALWAYS);
            }

            if (fillHeight) {
                hBox.setMaxHeight(Double.MAX_VALUE);
                VBox.setVgrow(hBox, Priority.ALWAYS);
            }

            if(bgColor != null){
                StyleUtils.applyBackgroundStyling(node, theme, bgColor);
            }
        }
    }

    // Single alignment slot: each setter below overwrites the previous choice.
    private enum Alignment {BOTTOM_VERTICALLY, CENTER_HORIZONTALLY, CENTER_VERTICALLY, LEFT_HORIZONTALLY, RIGHT_HORIZONTALLY}
    private Alignment alignment;

    /**
     * Places the children at the bottom-left ({@code Pos.BOTTOM_LEFT}).
     *
     * @return these props, for chaining
     */
    public RowProps bottomVertically() {
        alignment = Alignment.BOTTOM_VERTICALLY;
        return this;
    }

    /**
     * Places the children at the top-left ({@code Pos.TOP_LEFT}), the HBox default.
     *
     * @return these props, for chaining
     */
    public RowProps leftHorizontally() {
        alignment = Alignment.LEFT_HORIZONTALLY;
        return this;
    }

    /**
     * Centers the children on both axes ({@code Pos.CENTER}), not only horizontally.
     *
     * @return these props, for chaining
     */
    public RowProps centerHorizontally() {
        alignment = Alignment.CENTER_HORIZONTALLY;
        return this;
    }

    /**
     * Centers the children vertically and keeps them on the left ({@code Pos.CENTER_LEFT}).
     *
     * @return these props, for chaining
     */
    public RowProps centerVertically() {
        alignment = Alignment.CENTER_VERTICALLY;
        return this;
    }

    /**
     * Places the children at the top-right ({@code Pos.TOP_RIGHT}).
     *
     * @return these props, for chaining
     */
    public RowProps rightHorizontally() {
        alignment = Alignment.RIGHT_HORIZONTALLY;
        return this;
    }
}
