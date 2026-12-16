package megalodonte.props;

import javafx.scene.Node;
import javafx.scene.effect.DropShadow;
import javafx.scene.layout.Region;
import javafx.scene.paint.Color;
import megalodonte.base.scale.ScaleProvider;
import megalodonte.base.theme.ThemeInterface;

import static megalodonte.styles.util.StyleUtils.*;

public class CardProps extends Props implements Paddable<CardProps>, megalodonte.contracts.CardPropsContract<CardProps>,
        megalodonte.contracts.GradientBackgroundContract<CardProps> {

    private DropShadow normal =
            new DropShadow(8, Color.rgb(0, 0, 0, 0.15));

    private DropShadow hover =
            new DropShadow(16, Color.rgb(0, 0, 0, 0.25));

    protected int elevation = 4;

    /** Shadow depth (default 4); 0 draws a flat card without the hover shadow. */
    @Override
    public CardProps elevation(int elevation) {
        if (elevation < 0) throw new IllegalArgumentException("Negative card elevation");
        this.elevation = elevation;
        normal = elevation == 0 ? null : new DropShadow(elevation * 2, Color.rgb(0, 0, 0, 0.15));
        hover = elevation == 0 ? null : new DropShadow(elevation * 4, Color.rgb(0, 0, 0, 0.25));
        return this;
    }

    public int getElevation() {
        return elevation;
    }

    protected String bgColor;
    protected megalodonte.common_platform.LinearGradient bgGradient;

    /** Takes precedence over bgColor. */
    @Override
    public CardProps bgGradient(megalodonte.common_platform.LinearGradient gradient) {
        this.bgGradient = java.util.Objects.requireNonNull(gradient);
        return this;
    }

    @Override
    public megalodonte.common_platform.LinearGradient getBgGradient() {
        return bgGradient;
    }
    protected String borderColor;
    protected int borderWidth;
    protected int borderRadius;

    protected int paddingUnitsTop = UNSET;
    protected int paddingUnitsRight = UNSET;
    protected int paddingUnitsDown = UNSET;
    protected int paddingUnitsLeft = UNSET;

    @Override public CardProps paddingAll(int units) { return Paddable.super.paddingAll(units); }
    @Override public CardProps paddingTop(int units) { return Paddable.super.paddingTop(units); }
    @Override public CardProps paddingRight(int units) { return Paddable.super.paddingRight(units); }
    @Override public CardProps paddingDown(int units) { return Paddable.super.paddingDown(units); }
    @Override public CardProps paddingLeft(int units) { return Paddable.super.paddingLeft(units); }

    private int height;
    private int width;
    private boolean fillWidth = false;
    private boolean fillHeight = false;

    public CardProps fillHeight() {
        this.fillHeight = true;
        return this;
    }

    public boolean hasFillHeight() {
        return fillHeight;
    }

    public CardProps fillWidth() {
        this.fillWidth = true;
        return this;
    }

    public boolean hasFillWidth() {
        return fillWidth;
    }

    public CardProps height(int height){
        this.height = height;
        return this;
    }

    public CardProps width(int width){
        this.width = width;
        return this;
    }

    public CardProps width(double width){
        this.width = (int) width;
        return this;
    }

    // Fluent API methods
    public CardProps bgColor(String bgColor) {
        this.bgColor = bgColor;
        return  this;
    }

    public CardProps borderColor(String borderColor) {
        this.borderColor = borderColor;
        return this;
    }

    public CardProps borderWidth(int borderWidth) {
        this.borderWidth = borderWidth;
        return this;
    }

    public CardProps borderRadius(int borderRadius) {
        this.borderRadius = borderRadius;
        return this;
    }

    @Override
    public int getPaddingUnitsTop() { return paddingUnitsTop; }

    @Override
    public int getPaddingUnitsRight() { return paddingUnitsRight; }

    @Override
    public int getPaddingUnitsDown() { return paddingUnitsDown; }

    @Override
    public int getPaddingUnitsLeft() { return paddingUnitsLeft; }

    @Override
    public void setPaddingUnitsTop(int units) { this.paddingUnitsTop = units; }

    @Override
    public void setPaddingUnitsRight(int units) { this.paddingUnitsRight = units; }

    @Override
    public void setPaddingUnitsDown(int units) { this.paddingUnitsDown = units; }

    @Override
    public void setPaddingUnitsLeft(int units) { this.paddingUnitsLeft = units; }

    @Override
    protected void applyTheme(Node node, Props props, ThemeInterface theme) {
        if (!(node instanceof Region r)) return;

        r.setPadding(resolvePadding(theme));

        if(height > 0){
            double scaled = ScaleProvider.scale(height);
            r.setPrefHeight(scaled);
            r.setMinHeight(scaled);
            r.setMaxHeight(scaled);
        }
        // width fixo só é aplicado se fillWidth NÃO estiver ativo
        if (width > 0 && !fillWidth) {
            double scaled = ScaleProvider.scale(width);
            r.setPrefWidth(scaled);
            r.setMinWidth(scaled);
            r.setMaxWidth(scaled);
        }

        int finalRadius = borderRadius > 0 ? ScaleProvider.scale(borderRadius) : theme.border().radiusMd();

        // Neutraliza qualquer borda padrão do JavaFX no estilo inline
        updateBackgroundColor(node, "white");
        updateBorderColor(node, "transparent"); // ← isso elimina a borda do hover
        updateBorderWidth(node, 0);
        updateBorderRadius(node, finalRadius);

        applyBackgroundStyling(node, theme, bgGradient != null ? toFxPaint(bgGradient) : bgColor);
        applyBorderStyling(node, theme);

        // Hover via hoverProperty
        node.setOnMouseEntered(null);
        node.setOnMouseExited(null);
        if (elevation > 0) {
            r.hoverProperty().addListener((obs, wasHover, isHover) ->
                    node.setEffect(isHover ? hover : normal)
            );
        }
        node.setEffect(normal);
    }

    /**
     * Applies common border styling.
     */
    protected void applyBorderStyling(Node node, ThemeInterface theme) {
        // borderColor sozinho também liga a borda, com a espessura do tema.
        if (borderWidth == 0 && borderColor == null) {
            return;
        }

        String finalBorderColor = getFinalBorderColor(theme, borderColor);
        updateBorderColor(node, finalBorderColor);

        int finalBorderWidth = borderWidth > 0
                ? ScaleProvider.scale(borderWidth)
                : Math.max(1, theme.border().width());
        updateBorderWidth(node, finalBorderWidth);

        updateBorderRadius(node, borderRadius > 0 ? ScaleProvider.scale(borderRadius) : theme.border().radiusMd());
    }

    public boolean hasFixedWidth() { return width > 0 && !fillWidth; }
    public boolean hasFixedHeight() { return height > 0; }
}
