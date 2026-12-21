package megalodonte.props;

import javafx.scene.Node;
import javafx.scene.layout.Region;
import megalodonte.base.scale.ScaleProvider;
import megalodonte.base.theme.ThemeInterface;

/**
 * Common sizing, padding, spacing and click options of the desktop layout props
 * ({@link RowProps}, {@link ColumnProps}, {@link ContainerProps}, {@link CanvaProps},
 * {@link FlowRowProps}, {@link MenuBarProps}, ...).
 * <p>
 * Lengths are in px and are multiplied by the {@link ScaleProvider} factor when
 * applied. Size options use {@code -1} as "not set", and any value {@code <= 0}
 * is ignored by {@link #applyBaseLayout}: unlike Android there are no
 * fill/wrap sentinels here; filling is done by subclass options such as
 * {@code fillWidth()}. None of the setters validate their argument.
 *
 * @param <T> the concrete props type returned by the fluent setters
 */
public abstract class LayoutProps<T extends LayoutProps<T>> extends Props implements Paddable<T>, megalodonte.contracts.LayoutPropsContract<T> {
    // -1 = not set; applyBaseLayout only applies sizes > 0.
    /** Minimum width in px before scaling; -1 = not set. */
    protected double minWidth = -1;
    /** Maximum width in px before scaling; -1 = not set. */
    protected double maxWidth = -1;
    /** Preferred width in px before scaling; -1 = not set. */
    protected double width = -1;
    /** Maximum height in px before scaling; -1 = not set. */
    protected double maxHeight = -1;
    /** Fixed height in px before scaling; -1 = not set. */
    protected double height = -1;
    // Gap between children in px before scaling; applied by each subclass (0 = no gap).
    /** Gap between children in px before scaling; 0 = no gap. */
    protected int spacingUnits = 0;
    /** Top padding in px before scaling, or {@link Paddable#UNSET} for the theme padding. */
    protected int paddingUnitsTop = UNSET;
    /** Right padding in px before scaling, or {@link Paddable#UNSET} for the theme padding. */
    protected int paddingUnitsRight = UNSET;
    /** Bottom padding in px before scaling, or {@link Paddable#UNSET} for the theme padding. */
    protected int paddingUnitsDown = UNSET;
    /** Left padding in px before scaling, or {@link Paddable#UNSET} for the theme padding. */
    protected int paddingUnitsLeft = UNSET;
    /** Click handler installed on the region, or {@code null}. */
    protected Runnable onClick;

    /**
     * Sets the same padding on the four sides. Re-declared only to resolve the
     * clash between {@link Paddable}'s default method and the abstract method of
     * {@code LayoutPropsContract}; behavior is {@link Paddable#paddingAll(int)}.
     *
     * @param units px before scaling; {@link Paddable#UNSET} restores the theme padding
     * @return these props, for chaining
     */
    @Override
    public T paddingAll(int units) {
        return Paddable.super.paddingAll(units);
    }

    /**
     * Sets the minimum width ({@code Region.setMinWidth}).
     *
     * @param minWidth px before scaling; values {@code <= 0} are ignored
     * @return these props, for chaining
     */
    @SuppressWarnings("unchecked")
    public T minWidth(double minWidth) {
        this.minWidth = minWidth;
        return (T) this;
    }

    /**
     * Caps the width ({@code Region.setMaxWidth}), so the layout does not grow
     * beyond it even when its parent offers more space.
     *
     * @param maxWidth px before scaling; values {@code <= 0} are ignored
     * @return these props, for chaining
     */
    @SuppressWarnings("unchecked")
    public T maxWidth(double maxWidth) {
        this.maxWidth = maxWidth;
        return (T) this;
    }

    /**
     * Sets the preferred width ({@code Region.setPrefWidth}). Unlike
     * {@link #height(double)} it does not lock min/max, so the parent may still
     * shrink or stretch the layout.
     *
     * @param width px before scaling; values {@code <= 0} are ignored
     * @return these props, for chaining
     */
    @SuppressWarnings("unchecked")
    public T width(double width) {
        this.width = width;
        return (T) this;
    }

    /**
     * Caps the height ({@code Region.setMaxHeight}). Overridden by
     * {@link #height(double)} when both are set.
     *
     * @param maxHeight px before scaling; values {@code <= 0} are ignored
     * @return these props, for chaining
     */
    @SuppressWarnings("unchecked")
    public T maxHeight(double maxHeight) {
        this.maxHeight = maxHeight;
        return (T) this;
    }

    /**
     * Fixes the height: preferred, minimum and maximum height all receive the same
     * scaled value, so the layout neither grows nor shrinks vertically.
     *
     * @param height px before scaling; values {@code <= 0} are ignored
     * @return these props, for chaining
     */
    @SuppressWarnings("unchecked")
    public T height(double height) {
        this.height = height;
        return (T) this;
    }

    /**
     * Sets the gap between consecutive children (HBox/VBox {@code spacing},
     * FlowPane {@code hgap}/{@code vgap}). Layouts that position children freely,
     * such as {@link CanvaProps}, ignore it.
     *
     * @param units px before scaling; 0 (the default) or negative means no gap
     * @return these props, for chaining
     */
    @SuppressWarnings("unchecked")
    public T spacingOf(int units) {
        this.spacingUnits = units;
        return (T) this;
    }

    /**
     * Returns the stored top padding, as set by the fluent padding setters.
     *
     * @return px before scaling, or {@link Paddable#UNSET} (the default)
     */
    @Override
    public int getPaddingUnitsTop() { return paddingUnitsTop; }

    /**
     * Returns the stored right padding, as set by the fluent padding setters.
     *
     * @return px before scaling, or {@link Paddable#UNSET} (the default)
     */
    @Override
    public int getPaddingUnitsRight() { return paddingUnitsRight; }

    /**
     * Returns the stored bottom padding, as set by the fluent padding setters.
     *
     * @return px before scaling, or {@link Paddable#UNSET} (the default)
     */
    @Override
    public int getPaddingUnitsDown() { return paddingUnitsDown; }

    /**
     * Returns the stored left padding, as set by the fluent padding setters.
     *
     * @return px before scaling, or {@link Paddable#UNSET} (the default)
     */
    @Override
    public int getPaddingUnitsLeft() { return paddingUnitsLeft; }

    /**
     * Stores the top padding used by the next {@link #applyBaseLayout}.
     *
     * @param units px before scaling, or {@link Paddable#UNSET}
     */
    @Override
    public void setPaddingUnitsTop(int units) { this.paddingUnitsTop = units; }

    /**
     * Stores the right padding used by the next {@link #applyBaseLayout}.
     *
     * @param units px before scaling, or {@link Paddable#UNSET}
     */
    @Override
    public void setPaddingUnitsRight(int units) { this.paddingUnitsRight = units; }

    /**
     * Stores the bottom padding used by the next {@link #applyBaseLayout}.
     *
     * @param units px before scaling, or {@link Paddable#UNSET}
     */
    @Override
    public void setPaddingUnitsDown(int units) { this.paddingUnitsDown = units; }

    /**
     * Stores the left padding used by the next {@link #applyBaseLayout}.
     *
     * @param units px before scaling, or {@link Paddable#UNSET}
     */
    @Override
    public void setPaddingUnitsLeft(int units) { this.paddingUnitsLeft = units; }

    /**
     * Runs {@code callback} when the layout is clicked. Installed with
     * {@code setOnMouseClicked}, so it fires for any mouse button and click count
     * and replaces any click handler set before on the same node.
     *
     * @param callback the action; {@code null} keeps no handler from these props
     * @return these props, for chaining
     */
    @SuppressWarnings("unchecked")
    public T onClick(Runnable callback) {
        this.onClick = callback;
        return (T) this;
    }

    /**
     * Applies the options shared by every layout to a {@link Region}: size limits
     * (each scaled, only when {@code > 0}), the resolved padding through
     * {@code Region.setPadding} (see {@link Paddable#resolvePadding}) and the click
     * handler. {@code maxHeight} is applied before {@code height}, so a fixed height
     * wins. Spacing is left to the subclass. Does nothing for non-Region nodes.
     *
     * @param node  the layout node
     * @param theme the current theme, source of the default padding
     */
    protected void applyBaseLayout(Node node, ThemeInterface theme) {
        if (!(node instanceof Region region)) return;

        if (minWidth > 0) {
            region.setMinWidth(ScaleProvider.scale(minWidth));
        }
        if (width > 0) {
            region.setPrefWidth(ScaleProvider.scale(width));
        }
        if (maxWidth > 0) {
            region.setMaxWidth(ScaleProvider.scale(maxWidth));
        }
        if (maxHeight > 0) {
            region.setMaxHeight(ScaleProvider.scale(maxHeight));
        }
        if (height > 0) {
            double scaled = ScaleProvider.scale(height);
            region.setPrefHeight(scaled);
            region.setMinHeight(scaled);
            region.setMaxHeight(scaled);
        }

        region.setPadding(resolvePadding(theme));

        if (onClick != null) {
            region.setOnMouseClicked(ev -> onClick.run());
        }
    }
}
