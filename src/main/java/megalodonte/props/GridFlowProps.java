package megalodonte.props;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.layout.TilePane;
import megalodonte.base.scale.ScaleProvider;
import megalodonte.base.theme.ThemeInterface;

/**
 * Options of a {@link megalodonte.components.GridFlow}, rendered as a JavaFX
 * {@link TilePane}: a grid of equally sized tiles that wraps to new rows.
 * <p>
 * Lengths are in px before {@link ScaleProvider} scaling; values {@code <= 0}
 * keep the TilePane defaults. Tiles are always aligned to the top-left of their cell.
 */
public class GridFlowProps extends Props implements megalodonte.contracts.GridFlowPropsContract<GridFlowProps> {
    private double minWidth = -1;
    // No setter exists for maxHeight or the four paddings below: they stay 0, so the
    // max height is never applied and the padding is always 0px.
    private double maxHeight;
    private int spacingVertical;
    private int spacingHorizontal;

    private int paddingUnitsDown;
    private int paddingUnitsTop;
    private int paddingUnitsLeft;
    private int paddingUnitsRight;

    /**
     * Applies tile size, minimum width, gaps, alignment and padding to the
     * {@link TilePane}; ignores other node types. Nothing depends on the theme.
     *
     * @param node  the tile pane
     * @param props these props
     * @param theme the current theme (unused)
     */
    @Override
    protected void applyTheme(Node node, Props props, ThemeInterface theme) {
        if (node instanceof TilePane tilePane) {
            //tamanho de cada tile (quadrado)
            if (tileWidth > 0) {
                tilePane.setPrefTileWidth(ScaleProvider.scale(tileWidth));
            }
            if (tileHeight > 0) {
                tilePane.setPrefTileHeight(ScaleProvider.scale(tileHeight));
            }

            //tamanho do container inteiro
            if (minWidth > 0) {
                tilePane.setMinWidth(ScaleProvider.scale(minWidth));
            }
            if (maxHeight > 0) {
                tilePane.setMaxHeight(ScaleProvider.scale(maxHeight));
            }
            
            tilePane.setTileAlignment(Pos.TOP_LEFT);

            if(spacingVertical > 0){
                tilePane.setVgap(ScaleProvider.scale(spacingVertical));
            }
            if(spacingHorizontal > 0){
                tilePane.setHgap(ScaleProvider.scale(spacingHorizontal));
            }

            if(alignment == Alignment.CENTER_HORIZONTALLY){
                tilePane.setAlignment(Pos.TOP_CENTER);
            }

            tilePane.setPadding(new Insets(
                    ScaleProvider.scale(paddingUnitsTop),
                    ScaleProvider.scale(paddingUnitsRight),
                    ScaleProvider.scale(paddingUnitsDown),
                    ScaleProvider.scale(paddingUnitsLeft)
            ));
        }
    }

    private enum Alignment {CENTER_HORIZONTALLY}
    private Alignment alignment;

    // -1 = not set: the TilePane sizes tiles from its largest child.
    private double tileWidth = -1;
    private double tileHeight = -1;

    /**
     * Sets the preferred size of every tile ({@code prefTileWidth}/{@code prefTileHeight}).
     *
     * @param width  tile width in px before scaling; {@code <= 0} keeps the automatic width
     * @param height tile height in px before scaling; {@code <= 0} keeps the automatic height
     * @return these props, for chaining
     */
    public GridFlowProps tileSize(double width, double height) {
        this.tileWidth = width;
        this.tileHeight = height;
        return this;
    }


    /**
     * Sets the minimum width of the whole grid.
     *
     * @param minWidth px before scaling; {@code <= 0} is ignored
     * @return these props, for chaining
     */
    public GridFlowProps minWidth(double minWidth){
        this.minWidth = minWidth;
        return this;
    }

    /**
     * Sets the same horizontal and vertical gap between tiles.
     *
     * @param units gap in px before scaling; {@code <= 0} means no gap
     * @return these props, for chaining
     */
    public GridFlowProps spacingOf(int units){
        spacingVertical(units);
        spacingHorizontal(units);
        return this;
    }

    /**
     * Sets the gap between rows of tiles ({@code vgap}).
     *
     * @param units gap in px before scaling; {@code <= 0} means no gap
     * @return these props, for chaining
     */
    public GridFlowProps spacingVertical(int units){
        this.spacingVertical = units;
        return this;
    }

    /**
     * Sets the gap between tiles of the same row ({@code hgap}).
     *
     * @param units gap in px before scaling; {@code <= 0} means no gap
     * @return these props, for chaining
     */
    public GridFlowProps spacingHorizontal(int units){
        this.spacingHorizontal = units;
        return this;
    }

    /**
     * Centers the rows of tiles horizontally at the top ({@code Pos.TOP_CENTER});
     * the default is TOP_LEFT.
     *
     * @return these props, for chaining
     */
    public GridFlowProps centerHorizontally(){
        alignment = Alignment.CENTER_HORIZONTALLY;
        return this;
    }
}
