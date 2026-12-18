package megalodonte.styles.util;

import javafx.scene.Node;
import javafx.scene.paint.Color;
import megalodonte.base.theme.ThemeInterface;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Single, centralized place for styling JavaFX nodes across megalodonte-components:
 * reading/writing inline styles ({@code Node.setStyle(String)}) and resolving a
 * prop value against the current theme's fallback.
 * <p>
 * JavaFX has no API to set a single CSS property on a node's inline style without
 * touching the rest of the style string, so every property update has to read the
 * current style, merge the new value in, and write the whole string back. This
 * class owns that merge logic ({@link #setStyleProperty}) and exposes named,
 * semantic helpers (background color, border, text color, font size, ...) on top
 * of it, plus the {@code getFinalXxx}/{@code applyXxxStyling} helpers that resolve
 * an explicit prop value against a theme fallback. Nothing else in the library
 * should call {@code node.getStyle()}/{@code node.setStyle()} directly — go
 * through the helpers here instead, even for one-off properties that don't have a
 * named helper yet (use {@link #applyStyleProperty} directly in that case).
 * <p>
 * This used to be two classes ({@code Utils} and {@code StyleUtils}); merged into
 * one so there's a single place to look for any style-related helper.
 */
public class StyleUtils {

    // ---------------------------------------------------------------------
    // Inline-style CSS property names
    // ---------------------------------------------------------------------

    /** Font size; written by {@link #updateFontSize} as a bare number, which JavaFX reads as px. */
    public static final String FX_FONT_SIZE = "-fx-font-size";

    /** Used by Text: shape fill, the property a {@code javafx.scene.text.Text} paints its glyphs with. */
    public static final String FX_FILL = "-fx-fill";

    /** Used by Button and other text-bearing controls (Labeled and text inputs); a Text node ignores it. */
    public static final String FX_TEXT_FILL = "-fx-text-fill";

    /** Background paint of a Region: a color, a gradient or a looked-up color. */
    public static final String FX_BG_COLOR = "-fx-background-color";
    /** Corner radius of the background; kept equal to {@link #FX_BORDER_RADIUS} so corners do not show through. */
    public static final String FX_BG_RADIUS = "-fx-background-radius";
    /** Border width; one value for all sides or four values (top, right, bottom, left). */
    public static final String FX_BORDER_WIDTH = "-fx-border-width";
    /** Border color; one value for all sides or four values (top, right, bottom, left). */
    public static final String FX_BORDER_COLOR = "-fx-border-color";
    /** Corner radius of the border. */
    public static final String FX_BORDER_RADIUS = "-fx-border-radius";
    /** Font weight: {@code normal}, {@code bold} or 100..900. */
    public static final String FX_FONT_WEIGHT = "-fx-font-weight";
    /** Prompt (placeholder) text color of text inputs. */
    public static final String FX_PLACEHOLDER_COLOR = "-fx-prompt-text-fill";
    /**
     * Prompt font size. Not a JavaFX CSS property and not read by any stylesheet of
     * this library, so JavaFX ignores it; the prompt actually follows {@code -fx-font-size}.
     */
    public static final String FX_PLACEHOLDER_FONT_SIZE = "-fx-prompt-font-size";
    /** Mouse cursor shown over the node, such as {@code hand}. */
    public static final String FX_CURSOR = "-fx-cursor";

    // ---------------------------------------------------------------------
    // Named inline-style helpers — one per CSS property
    // ---------------------------------------------------------------------

    /**
     * Sets the node's background image, stretched to cover and centered.
     * Writes {@code -fx-background-image}, {@code -fx-background-size: cover} and
     * {@code -fx-background-position: center} in one style update.
     *
     * @param node the region to paint
     * @param url  image URL as CSS expects it (for example {@code file:} or a
     *             resource URL); must not contain a single quote
     */
    public static void updateBgImage(Node node, String url) {
        var updated = setStyleProperty(node.getStyle(), "-fx-background-image", String.format("url('%s')", url));
        updated = setStyleProperty(updated, "-fx-background-size", "cover");
        updated = setStyleProperty(updated, "-fx-background-position", "center");
        node.setStyle(updated);
    }

    /**
     * Text fill color — used by Text-based components ({@code -fx-fill}).
     *
     * @param node  the text node
     * @param color any JavaFX CSS color
     */
    public static void updateTextColor(Node node, String color) {
        applyStyleProperty(node, color, FX_FILL);
    }

    /**
     * Placeholder/prompt text color — used by input controls.
     *
     * @param node  the text input
     * @param color any JavaFX CSS color
     */
    public static void updatePlaceholderColor(Node node, String color) {
        applyStyleProperty(node, color, FX_PLACEHOLDER_COLOR);
    }

    /**
     * Placeholder/prompt font size, in pixels — keeps the prompt in sync with the input's own font size.
     *
     * @param node       the text input
     * @param fontSizePx final (already scaled) size in px
     */
    public static void updatePlaceholderFontSize(Node node, int fontSizePx) {
        applyStyleProperty(node, fontSizePx + "px", FX_PLACEHOLDER_FONT_SIZE);
    }

    /**
     * Text fill color for text-bearing controls ({@code -fx-text-fill}), e.g. Button, inputs.
     *
     * @param node  the control
     * @param color any JavaFX CSS color
     */
    public static void updateTextColor_Input(Node node, String color) {
        applyStyleProperty(node, color, FX_TEXT_FILL);
    }

    /**
     * Sets {@code -fx-font-size}. The value is written without a unit, which JavaFX
     * CSS treats as px.
     *
     * @param node  the node whose font changes (inherited by its children)
     * @param value final (already scaled) size in px
     */
    public static void updateFontSize(Node node, int value) {
        applyStyleProperty(node, String.valueOf(value), FX_FONT_SIZE);
    }

    /**
     * Sets {@code -fx-font-weight}.
     *
     * @param node   the node whose font changes
     * @param weight {@code normal}, {@code bold} or 100..900
     */
    public static void updateFontWeight(Node node, String weight) {
        applyStyleProperty(node, weight, FX_FONT_WEIGHT);
    }

    /**
     * Sets {@code -fx-border-color} on all four sides.
     *
     * @param node  the region
     * @param color any JavaFX CSS color
     */
    public static void updateBorderColor(Node node, String color) {
        applyStyleProperty(node, color, FX_BORDER_COLOR);
    }

    /**
     * Sets {@code -fx-border-width} on all four sides.
     *
     * @param node  the region
     * @param width final (already scaled) width in px
     */
    public static void updateBorderWidth(Node node, int width) {
        applyStyleProperty(node, width + "px", FX_BORDER_WIDTH);
    }

    /**
     * Sets both {@code -fx-border-radius} and {@code -fx-background-radius} to the same value.
     * Keeping both equal stops the background from showing square corners outside
     * a rounded border.
     *
     * @param node   the region
     * @param radius final (already scaled) radius in px
     */
    public static void updateBorderRadius(Node node, int radius) {
        applyStyleProperty(node, radius + "px", FX_BORDER_RADIUS);
        applyStyleProperty(node, radius + "px", FX_BG_RADIUS);
    }

    /**
     * Converts a shared LinearGradient into a JavaFX CSS paint, usable anywhere a
     * color is ({@code -fx-background-color}, {@link #updateBackgroundColor}).
     * <p>
     * The angle follows the math convention (0 = to the right, counter-clockwise) and
     * only the eight multiples of 45 degrees are mapped; any other angle falls back to
     * "to right". Example: angle 90 with {@code #fff} and {@code #000} gives
     * {@code linear-gradient(to top, #fff, #000)}.
     *
     * @param gradient angle and color stops
     * @return the CSS paint expression
     */
    public static String toFxPaint(megalodonte.common_platform.LinearGradient gradient) {
        String direction = switch (gradient.angle()) {
            case 45 -> "to top right";
            case 90 -> "to top";
            case 135 -> "to top left";
            case 180 -> "to left";
            case 225 -> "to bottom left";
            case 270 -> "to bottom";
            case 315 -> "to bottom right";
            default -> "to right";
        };
        return "linear-gradient(" + direction + ", " + String.join(", ", gradient.colors()) + ")";
    }

    /**
     * Background color — can be used on any Region (Pane, VBox, HBox, controls, ...).
     *
     * @param node  the region
     * @param color any JavaFX CSS paint (color, gradient or looked-up color)
     */
    public static void updateBackgroundColor(Node node, String color) {
        applyStyleProperty(node, color, FX_BG_COLOR);
    }

    /**
     * Sets {@code -fx-cursor}.
     *
     * @param node  the node
     * @param value a CSS cursor name, such as {@code hand} or {@code default}
     */
    public static void updateCursor(Node node, String value) {
        applyStyleProperty(node, value, FX_CURSOR);
    }

    // ---------------------------------------------------------------------
    // Inline-style primitives — the merge logic everything above builds on
    // ---------------------------------------------------------------------

    /**
     * Reads {@code node.getStyle()}, merges {@code property: value;} into it via
     * {@link #setStyleProperty}, and writes the result back. This is the one place
     * in the library allowed to do a getStyle()/setStyle() round trip — everything
     * else should call this (or one of the named {@code updateXxx} helpers above)
     * instead of touching {@code getStyle()}/{@code setStyle()} directly. Also the
     * right call to make directly for a one-off property that has no named helper.
     *
     * @param node     the node whose inline style is updated
     * @param value    the CSS value; written as given
     * @param property the CSS property name, such as {@code -fx-padding}
     */
    public static void applyStyleProperty(Node node, String value, String property) {
        node.setStyle(setStyleProperty(node.getStyle(), property, value));
    }

    /**
     * Merges a single {@code property: value;} declaration into an existing inline
     * style string, replacing the property's previous value if it was already
     * present, or appending it otherwise. Pure string transform — does not touch
     * any Node, so it's also usable when the caller already has both the current
     * style string and the target node's style in hand (e.g. querying it once for
     * several updates).
     * <p>
     * Example: merging {@code -fx-font-size} = 14 into
     * {@code "-fx-fill: red; -fx-font-size: 12;"} gives
     * {@code "-fx-fill: red; -fx-font-size: 14;"}. The presence check is a plain
     * substring test while the replacement is a case-insensitive regex; the value is
     * used as a regex replacement, so a dollar sign or backslash in it would be
     * interpreted. A value containing {@code ;} would break the next merge.
     *
     * @param currentStyle the current inline style; must not be {@code null}
     * @param property     the CSS property name
     * @param value        the new CSS value
     * @return the merged style string
     */
    public static String setStyleProperty(String currentStyle, String property, String value) {
        String newDeclaration = property + ": " + value + ";";

        if (currentStyle.contains(property)) {
            currentStyle = currentStyle.replaceAll(
                    "(?i)" + property + ":\\s*[^;]+;",
                    newDeclaration);
        } else {
            if (!currentStyle.isEmpty() && !currentStyle.endsWith(" ")) {
                currentStyle += " ";
            }
            currentStyle += newDeclaration;
        }

        return currentStyle;
    }

    /**
     * Reads back the value of a single property from an inline style string, or an
     * empty string if the property isn't set.
     *
     * @param currentStyle the inline style to read; must not be {@code null}
     * @param property     the CSS property name
     * @return the value as written (without the trailing {@code ;}), or {@code ""}
     */
    public static String getStylePropertyValue(String currentStyle, String property) {
        if (currentStyle.contains(property)) {
            Pattern pattern = Pattern.compile(property + ":\\s*([^;]+);");
            Matcher matcher = pattern.matcher(currentStyle);

            if (matcher.find()) {
                return matcher.group(1);
            }
        }

        return "";
    }

    /**
     * Converts a JavaFX color to {@code #rrggbb}, dropping the alpha channel; each
     * channel is truncated, not rounded (0.5 becomes {@code 7f}).
     *
     * @param color the color
     * @return the lowercase hex string
     */
    public static String colorToHex(Color color) {
        return String.format("#%02x%02x%02x",
                (int) (color.getRed() * 255),
                (int) (color.getGreen() * 255),
                (int) (color.getBlue() * 255));
    }

    // ---------------------------------------------------------------------
    // Theme-fallback resolution — "use the explicit value, or fall back to theme"
    // ---------------------------------------------------------------------

    /**
     * Generic method to get final color with fallback.
     *
     * @param colorField    the explicit color, possibly {@code null} or blank
     * @param fallbackColor the theme color
     * @return {@code colorField} when non-blank, otherwise {@code fallbackColor}
     */
    public static String getFinalColor(String colorField, String fallbackColor) {
        return (colorField != null && !colorField.isBlank()) ? colorField : fallbackColor;
    }

    /**
     * Gets the final border color with theme fallback.
     *
     * @param theme       the current theme
     * @param borderColor the explicit color, possibly {@code null} or blank
     * @return the explicit color or the theme {@code border} color
     */
    public static String getFinalBorderColor(ThemeInterface theme, String borderColor) {
        return getFinalColor(borderColor, theme.colors().border());
    }

    /**
     * Gets the final border width with theme fallback.
     *
     * @param theme       the current theme
     * @param borderWidth the explicit width; {@code <= 0} means unset
     * @return the explicit width as given (callers scale it themselves) or the
     *         already scaled theme width
     */
    public static int getFinalBorderWidth(ThemeInterface theme, int borderWidth) {
        return borderWidth > 0 ? borderWidth : theme.border().width();
    }

    /**
     * Gets the final border radius with theme fallback.
     *
     * @param theme        the current theme
     * @param borderRadius the explicit radius; {@code <= 0} means unset
     * @return the explicit radius as given or the already scaled theme {@code radiusMd}
     */
    public static int getFinalBorderRadius(ThemeInterface theme, int borderRadius) {
        return borderRadius > 0 ? borderRadius : theme.border().radiusMd();
    }

    /**
     * Gets the final background color with theme fallback.
     *
     * @param theme   the current theme
     * @param bgColor the explicit color, possibly {@code null} or blank
     * @return the explicit color or the theme {@code background} color
     */
    public static String getFinalBackgroundColor(ThemeInterface theme, String bgColor) {
        return getFinalColor(bgColor, theme.colors().background());
    }

    // ---------------------------------------------------------------------
    // Compound styling — resolve + apply in one call
    // ---------------------------------------------------------------------

    /**
     * Applies background color or background image, theme-resolved.
     *
     * @param node  the region to paint
     * @param theme the current theme (used only for a color)
     * @param bg    the color (theme {@code background} when blank) or the image URL
     * @param type 0 for color, 1 for image url (any non-zero value means image)
     */
    public static void applyBackgroundStyling(Node node, ThemeInterface theme, String bg, byte type) {
        if (type == 0) {
            applyBackgroundStyling(node, theme, bg);
        } else {
            updateBgImage(node, bg);
        }
    }

    /**
     * Applies common background styling (color only, theme-resolved).
     *
     * @param node    the region to paint
     * @param theme   the current theme
     * @param bgColor the color; {@code null} or blank uses the theme {@code background}
     */
    public static void applyBackgroundStyling(Node node, ThemeInterface theme, String bgColor) {
        String finalBgColor = getFinalBackgroundColor(theme, bgColor);
        updateBackgroundColor(node, finalBgColor);
    }

    /**
     * Applies common border styling (color, width, radius — all theme-resolved).
     * Explicit width and radius are written as given, without scaling; callers that
     * want scaling must scale them first.
     *
     * @param node         the region
     * @param theme        the current theme
     * @param borderColor  the color; {@code null} or blank uses the theme {@code border}
     * @param borderWidth  width in px; {@code <= 0} uses the theme width
     * @param borderRadius radius in px; {@code <= 0} uses the theme {@code radiusMd}
     */
    public static void applyBorderStyling(Node node, ThemeInterface theme, String borderColor, int borderWidth, int borderRadius) {
        String finalBorderColor = getFinalBorderColor(theme, borderColor);
        updateBorderColor(node, finalBorderColor);

        int finalBorderWidth = getFinalBorderWidth(theme, borderWidth);
        if (finalBorderWidth > 0) {
            updateBorderWidth(node, finalBorderWidth);
        }

        int finalBorderRadius = getFinalBorderRadius(theme, borderRadius);
        updateBorderRadius(node, finalBorderRadius);
    }
}
