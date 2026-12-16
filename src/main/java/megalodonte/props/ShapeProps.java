package megalodonte.props;

import javafx.scene.Node;
import megalodonte.base.scale.ScaleProvider;
import megalodonte.base.theme.ThemeInterface;
import megalodonte.common_platform.LinearGradient;

import java.util.Objects;

import static megalodonte.styles.util.StyleUtils.*;

/** Fill and border of a {@link megalodonte.components.Square} or {@link megalodonte.components.Circle}. */
public class ShapeProps extends Props implements megalodonte.contracts.ShapePropsContract<ShapeProps> {
    /** Node property set by Circle so the same props draw an oval. */
    public static final String OVAL = "megalodonte.shape.oval";

    private String bgColor;
    private String borderColor;
    private int borderWidth;
    private int borderRadius;
    private LinearGradient bgGradient;

    @Override public ShapeProps bgColor(String value) { bgColor = Objects.requireNonNull(value); return this; }
    @Override public ShapeProps borderColor(String value) { borderColor = Objects.requireNonNull(value); return this; }
    @Override public ShapeProps borderWidth(int value) { borderWidth = nonnegative(value); return this; }
    /** Corner radius; only squares use it. */
    @Override public ShapeProps borderRadius(int value) { borderRadius = nonnegative(value); return this; }
    @Override public ShapeProps bgGradient(LinearGradient gradient) { bgGradient = Objects.requireNonNull(gradient); return this; }

    @Override public String getBgColor() { return bgColor; }
    @Override public String getBorderColor() { return borderColor; }
    @Override public int getBorderWidth() { return borderWidth; }
    @Override public int getBorderRadius() { return borderRadius; }
    @Override public LinearGradient getBgGradient() { return bgGradient; }

    @Override
    protected void applyTheme(Node node, Props props, ThemeInterface theme) {
        String fill = bgGradient != null ? toFxPaint(bgGradient)
                : bgColor != null ? bgColor : theme.colors().hover();
        updateBackgroundColor(node, fill);
        // Um raio maior que metade do lado vira círculo no JavaFX.
        boolean oval = Boolean.TRUE.equals(node.getProperties().get(OVAL));
        updateBorderRadius(node, oval ? 10_000 : ScaleProvider.scale(borderRadius));
        if (borderWidth > 0 || borderColor != null) {
            updateBorderColor(node, borderColor != null ? borderColor : theme.colors().border());
            updateBorderWidth(node, borderWidth > 0 ? ScaleProvider.scale(borderWidth) : Math.max(1, theme.border().width()));
        }
    }

    private static int nonnegative(int value) {
        if (value < 0) throw new IllegalArgumentException("Negative shape dimension");
        return value;
    }
}
