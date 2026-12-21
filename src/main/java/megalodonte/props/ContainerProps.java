package megalodonte.props;

import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import megalodonte.base.scale.ScaleProvider;
import megalodonte.base.theme.ThemeInterface;

import java.util.Objects;

import static megalodonte.styles.util.StyleUtils.applyBackgroundStyling;

/**
 * Options of a {@link megalodonte.components.layout_components.Container}, a
 * vertical box ({@link VBox}) that hugs its content by default.
 * <p>
 * Background sources are mutually exclusive and resolved in this order: image,
 * gradient, theme background, theme surface, solid color; without any of them
 * the container stays transparent. Theme-based backgrounds are re-applied on
 * every theme change, so they follow light/dark switches at runtime.
 */
public class ContainerProps extends LayoutProps<ContainerProps> implements megalodonte.contracts.ContainerPropsContract<ContainerProps>,
        megalodonte.contracts.GradientBackgroundContract<ContainerProps> {

    /** Explicit background color, or {@code null} to use the fallback described on the setter. */
    protected String bgColor;
    /** Classpath path of the background image, or {@code null}; wins over every other background. */
    protected String bgImage;
    private boolean themeBackground;
    private boolean themeSurface;
    /** Gradient background, or {@code null}; wins over {@code bgColor}. */
    protected megalodonte.common_platform.LinearGradient bgGradient;

    /**
     * Takes precedence over bgColor and theme backgrounds; a bgImage still wins.
     * Converted to a CSS {@code linear-gradient} by {@code StyleUtils.toFxPaint}.
     *
     * @param gradient the gradient angle and colors
     * @return these props, for chaining
     * @throws NullPointerException if {@code gradient} is null
     */
    @Override
    public ContainerProps bgGradient(megalodonte.common_platform.LinearGradient gradient) {
        this.bgGradient = Objects.requireNonNull(gradient);
        return this;
    }

    /**
     * Returns the gradient background.
     *
     * @return the gradient, or {@code null} when not set
     */
    @Override
    public megalodonte.common_platform.LinearGradient getBgGradient() {
        return bgGradient;
    }

    private boolean fillWidth = false;
    private boolean fillHeight = false;

    /**
     * Lets the container grow horizontally inside a Row/HBox: unlimited max width and
     * {@code HBox.setHgrow(ALWAYS)}.
     *
     * @return these props, for chaining
     */
    @Override
    public ContainerProps fillWidth() {
        this.fillWidth = true;
        return this;
    }

    /**
     * Reports whether {@link #fillWidth()} was requested; read by components that
     * wrap their content in a container, such as {@code Card}.
     *
     * @return {@code true} after {@link #fillWidth()}
     */
    public boolean hasFillWidth() {
        return fillWidth;
    }

    /**
     * Lets the container take the vertical space left by its siblings in a
     * Column/VBox: unlimited max height and {@code VBox.setVgrow(ALWAYS)}. Without it
     * the Container constructor pins its height to the preferred size; since that
     * check runs in the constructor, call this before passing the props.
     *
     * @return these props, for chaining
     */
    public ContainerProps fillHeight() {
        this.fillHeight = true;
        return this;
    }

    /**
     * Reports whether {@link #fillHeight()} was requested; read by the Container and
     * Card constructors.
     *
     * @return {@code true} after {@link #fillHeight()}
     */
    public boolean hasFillHeight() {
        return fillHeight;
    }

    // Fluent API methods
    /**
     * Sets a solid background color, used only when no image, gradient or theme
     * background is set. A blank string falls back to the theme {@code background}.
     *
     * @param bgColor any JavaFX CSS color
     * @return these props, for chaining
     * @throws NullPointerException if {@code bgColor} is null
     */
    @SuppressWarnings("unchecked")
    public ContainerProps bgColor(String bgColor) {
        Objects.requireNonNull(bgColor);
        this.bgColor = bgColor;
        return this;
    }

    /**
     * Follow the active theme's main background when it changes at runtime.
     * Cancels {@link #themeSurface()}; image and gradient still win over it.
     *
     * @return these props, for chaining
     */
    public ContainerProps themeBackground() {
        this.themeBackground = true;
        this.themeSurface = false;
        return this;
    }

    /**
     * Follow the active theme's elevated surface when it changes at runtime.
     * Cancels {@link #themeBackground()}; image and gradient still win over it.
     *
     * @return these props, for chaining
     */
    public ContainerProps themeSurface() {
        this.themeSurface = true;
        this.themeBackground = false;
        return this;
    }

    /**
     * Has priority over bgColor (and over every other background option).
     * The image is loaded with {@code getClass().getResource(url)}, so {@code url} is a
     * classpath resource path (use a leading {@code /} for an absolute path), not a
     * file or http URL; a resource that cannot be found is silently ignored and the
     * container then gets no background at all. It is scaled to cover the whole
     * container (keeping the aspect ratio), centered and not repeated, through
     * {@code Region.setBackground} rather than inline CSS.
     *
     * @param url classpath resource path of the image
     * @return these props, for chaining
     * @throws NullPointerException if {@code url} is null
     */
    public ContainerProps bgImage(String url) {
        Objects.requireNonNull(url);
        this.bgImage = url;
        return this;
    }

    /**
     * Applies size/padding/click, the spacing between children (only when the node
     * is a VBox), the grow flags and the background, in the priority order described
     * on the class. Ignores nodes that are not a {@link Pane}. The image is reloaded
     * on every theme change.
     *
     * @param node  the container pane
     * @param props these props
     * @param theme the current theme, source of the theme backgrounds
     */
    @Override
    protected void applyTheme(Node node, Props props, ThemeInterface theme) {
        if (node instanceof Pane node_) {
            applyBaseLayout(node, theme);

            // applyBaseLayout() não aplica spacingUnits — cada Props que estica de
            // LayoutProps (Column/Row/FlowRow) seta o gap por conta própria depois,
            // e Container esquecia de fazer o mesmo, então spacingOf(...) era
            // guardado no field mas nunca chegava no VBox de verdade.
            if (spacingUnits > 0 && node_ instanceof VBox vBox) {
                vBox.setSpacing(ScaleProvider.scale(spacingUnits));
            }

            if (fillHeight) {
                node_.setMaxHeight(Double.MAX_VALUE);
                VBox.setVgrow(node, Priority.ALWAYS);
            }

            if (fillWidth) {
                node_.setMaxWidth(Double.MAX_VALUE);
                HBox.setHgrow(node, Priority.ALWAYS);
            }

            if (bgImage != null) {
                var url = getClass().getResource(bgImage);
                if (url != null) {
                    var image = new javafx.scene.image.Image(url.toExternalForm());
                    var bgImg = new javafx.scene.layout.BackgroundImage(
                            image,
                            javafx.scene.layout.BackgroundRepeat.NO_REPEAT,
                            javafx.scene.layout.BackgroundRepeat.NO_REPEAT,
                            javafx.scene.layout.BackgroundPosition.CENTER,
                            new javafx.scene.layout.BackgroundSize(
                                    1.0, 1.0,
                                    true, true,
                                    false, true  // cover
                            )
                    );
                    node_.setBackground(new javafx.scene.layout.Background(bgImg));
                }
            } else if (bgGradient != null) {
                applyBackgroundStyling(node, theme, megalodonte.styles.util.StyleUtils.toFxPaint(bgGradient));
            } else if (themeBackground) {
                applyBackgroundStyling(node, theme, theme.colors().background());
            } else if (themeSurface) {
                applyBackgroundStyling(node, theme, theme.colors().surface());
            } else if (bgColor != null) {
                applyBackgroundStyling(node, theme, bgColor);
            }
        }
    }

//    @Override
//    protected void applyTheme(Node node, Props props, ThemeInterface theme) {
//        if (node instanceof Pane node_) {
//            applyBaseLayout(node);
//
//            if (fillHeight) {
//                VBox.setVgrow(node, Priority.ALWAYS);
//            }
//
//            byte type = (byte) (bgImage != null? 1 : 0);
//            // Apply all common theme-aware styling
//            applyBackgroundStyling(node, theme,  bgImage != null? bgImage : bgColor, type);
//        }
//    }
}
