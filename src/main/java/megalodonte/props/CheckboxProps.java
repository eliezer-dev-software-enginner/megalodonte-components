package megalodonte.props;

import javafx.application.Platform;
import javafx.scene.Node;
import javafx.scene.control.CheckBox;
import megalodonte.base.scale.ScaleProvider;
import megalodonte.base.theme.ThemeInterface;

import static megalodonte.styles.util.StyleUtils.*;

/**
 * Text and box styling of a {@link megalodonte.components.Checkbox}, rendered as
 * a JavaFX {@link CheckBox}.
 * <p>
 * Only the text options of {@link TextComponentProps} are configurable; the box
 * colors come from the theme: {@code primary} fill when checked, {@code surface}
 * when unchecked, theme {@code border} color/width and {@code radiusSm} corners,
 * with a white check mark.
 */
public class CheckboxProps extends TextComponentProps<CheckboxProps> {

    /**
     * Styles the check box: hand cursor, font size (explicit size scaled with
     * {@link ScaleProvider}, otherwise the theme {@code body} size, both replaced
     * by a reactive size when one is bound), label color ({@code -fx-text-fill},
     * falling back to theme {@code textPrimary}), font family/weight, and the box
     * colors. Also registers a listener on {@code selectedProperty} so the box
     * fill follows the checked state. Does nothing if the node is not a
     * {@link CheckBox}.
     * <p>
     * Every theme change runs this method again and adds one more selection
     * listener; each keeps the theme it was created with, but the newest one runs
     * last, so the visible result follows the current theme.
     *
     * @param node  the node to style; ignored unless it is a {@link CheckBox}
     * @param props these props
     * @param theme the current theme, source of every fallback
     */
    @Override
    protected void applyTheme(Node node, Props props, ThemeInterface theme) {
        if (!(node instanceof CheckBox checkBox)) return;

        checkBox.setCursor(javafx.scene.Cursor.HAND);

        int finalFontSize = resolveFontSize(getFontSize() != null ?
                ScaleProvider.scale(getFontSize()) : theme.typography().body());
        updateFontSize(checkBox, finalFontSize);

        String finalTextColor = resolveTextColor(getFinalColor(textColor, theme.colors().textPrimary()));
        updateTextColor_Input(checkBox, finalTextColor);
        applyFontStyling(checkBox);

        applyBoxStyling(checkBox, theme);
        checkBox.selectedProperty().addListener((obs, old, isSelected) -> applyBoxStyling(checkBox, theme));
    }

    /**
     * O box/mark do CheckBox vivem dentro do skin (não no node raiz), então só dá
     * pra fazer o lookup depois que o skin é instalado — mesmo problema resolvido em
     * DatePicker.applyIcon()/SimpleTableProps.applyHeaderStyling().
     * <p>
     * Paints the {@code .box} with theme {@code primary} when checked and
     * {@code surface} otherwise, and every {@code .mark} white. When the skin
     * already exists the styling still goes through {@code Platform.runLater},
     * so it runs after the current CSS pass instead of being overwritten by it;
     * otherwise it waits for the skin to be installed.
     *
     * @param checkBox the check box whose skin parts are styled
     * @param theme    theme supplying the box colors, border width and radius
     */
    private void applyBoxStyling(CheckBox checkBox, ThemeInterface theme) {
        Runnable apply = () -> {
            var box = checkBox.lookup(".box");
            if (box == null) return;

            String bgColor = checkBox.isSelected() ? theme.colors().primary() : theme.colors().surface();
            updateBackgroundColor(box, bgColor);
            updateBorderColor(box, theme.colors().border());
            updateBorderWidth(box, theme.border().width());
            updateBorderRadius(box, theme.border().radiusSm());

            for (Node mark : box.lookupAll(".mark")) {
                updateBackgroundColor(mark, "white");
            }
        };

        if (checkBox.getSkin() != null) {
            Platform.runLater(apply);
        } else {
            checkBox.skinProperty().addListener((obs, oldSkin, newSkin) -> {
                if (newSkin != null) Platform.runLater(apply);
            });
        }
    }
}
