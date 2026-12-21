package megalodonte.components;

import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Dialog;
import javafx.scene.control.DialogPane;
import megalodonte.base.components.Component;
import megalodonte.base.theme.ThemeManager;

import java.util.Objects;

/**
 * Native desktop dialogs exposed through the component library.
 * <p>
 * Every dialog is modal and blocks the calling code with
 * {@code showAndWait()} until the user closes it, while JavaFX keeps
 * processing events in a nested loop. Call these methods on the JavaFX
 * Application Thread, outside animation and layout callbacks, where JavaFX
 * forbids {@code showAndWait()}. Dialogs have no owner window, so the
 * platform decides where they appear. Titles are in Portuguese and the look
 * comes from {@code /desktop-dialogs.css} plus the current theme colors.
 * </p>
 */
public final class DesktopDialogs {
    /** Static helpers only; not instantiable. */
    private DesktopDialogs() { }

    /**
     * Shows a message with a single OK button and waits until it is closed.
     *
     * @param message text of the dialog body
     * @throws NullPointerException when {@code /desktop-dialogs.css} is missing from the classpath
     */
    public static void information(String message) {
        Alert dialog = new Alert(Alert.AlertType.INFORMATION, message, ButtonType.OK);
        dialog.setTitle("Mensagem");
        dialog.setHeaderText(null);
        dialog.setGraphic(null);
        style(dialog.getDialogPane());
        dialog.showAndWait();
    }

    /**
     * Asks the user to confirm an action, with Cancel and OK buttons.
     *
     * @param message question shown in the dialog body
     * @return {@code true} only when OK is chosen; closing the window or pressing
     *         Escape counts as Cancel
     * @throws NullPointerException when {@code /desktop-dialogs.css} is missing from the classpath
     */
    public static boolean confirm(String message) {
        Alert dialog = new Alert(Alert.AlertType.CONFIRMATION, message, ButtonType.CANCEL, ButtonType.OK);
        dialog.setTitle("Confirmação");
        dialog.setHeaderText(null);
        dialog.setGraphic(null);
        style(dialog.getDialogPane());
        return dialog.showAndWait().orElse(ButtonType.CANCEL) == ButtonType.OK;
    }

    /**
     * Shows a component as the body of a dialog with Cancel and OK buttons.
     * <p>
     * The form's fields keep their own state bindings, so values typed are
     * already in the caller's states when this returns; the result only tells
     * whether to apply or discard them. The content node is moved into the
     * dialog, so it must not be shown elsewhere at the same time.
     * </p>
     *
     * @param title   window title
     * @param content form shown in the dialog body
     * @return {@code true} only when OK is chosen; closing the window counts as Cancel
     * @throws NullPointerException when {@code content} is {@code null} or
     *                              {@code /desktop-dialogs.css} is missing from the classpath
     */
    public static boolean form(String title, Component content) {
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle(title);
        dialog.getDialogPane().setContent(content.getJavaFxNode());
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.CANCEL, ButtonType.OK);
        style(dialog.getDialogPane());
        return dialog.showAndWait().orElse(ButtonType.CANCEL) == ButtonType.OK;
    }

    /**
     * Applies the shared dialog stylesheet and feeds it the theme through
     * looked-up CSS variables ({@code -dialog-surface}, {@code -dialog-text},
     * {@code -dialog-primary} and so on), plus body font size and medium corner
     * radius in px. Without a theme only the stylesheet's own defaults apply.
     *
     * @param pane dialog pane to style
     * @throws NullPointerException when {@code /desktop-dialogs.css} is missing from the classpath
     */
    private static void style(DialogPane pane) {
        var stylesheet = Objects.requireNonNull(DesktopDialogs.class.getResource("/desktop-dialogs.css"));
        pane.getStylesheets().add(stylesheet.toExternalForm());
        var theme = ThemeManager.theme();
        if (theme == null) return;
        var colors = theme.colors();
        pane.setStyle("-dialog-surface: " + colors.surface() + ";"
                + "-dialog-text: " + colors.textPrimary() + ";"
                + "-dialog-secondary: " + colors.textSecondary() + ";"
                + "-dialog-primary: " + colors.primary() + ";"
                + "-dialog-border: " + colors.border() + ";"
                + "-dialog-hover: " + colors.hover() + ";"
                + "-fx-font-size: " + theme.typography().body() + "px;"
                + "-fx-background-radius: " + theme.border().radiusMd() + "px;"
                + "-fx-border-radius: " + theme.border().radiusMd() + "px;");
    }
}
