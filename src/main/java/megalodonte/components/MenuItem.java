package megalodonte.components;

import megalodonte.base.components.IconInterface;

/**
 * Command shown as one row of a desktop {@link Menu} dropdown.
 *
 * <p>Plain data holder: the row node is built by {@link Menu} every time the
 * dropdown opens, so {@link #setTitle(String)} takes effect on the next opening.
 * Unlike the Android counterpart, the desktop item can carry an icon and does not
 * validate {@code null} titles or actions.</p>
 */
public class MenuItem {
    private String title;
    private final Runnable action;
    private final IconInterface icon;


    /**
     * Creates a command that does nothing when chosen, e.g. a placeholder.
     *
     * @param title text shown in the dropdown row
     */
    public MenuItem(String title) {
        this(title, () -> {});
    }

    /**
     * Creates a command without icon.
     *
     * @param title  text shown in the dropdown row
     * @param action runs on the JavaFX Application Thread after the dropdown closes
     */
    public MenuItem(String title, Runnable action) {
        this(null,title,action);
    }

    /**
     * Creates a command with an optional leading icon.
     *
     * @param icon   icon drawn before the title, or {@code null} for a text-only row
     * @param title  text shown in the dropdown row and used as accessible text
     * @param action runs on the JavaFX Application Thread after the dropdown closes;
     *               must not be {@code null}, or {@link #run()} fails
     */
    public MenuItem(IconInterface icon, String title, Runnable action) {
        this.icon = icon;
        this.title = title;
        this.action = action;
    }


    /**
     * Returns the menu text.
     *
     * @return the title
     */
    public String getTitle() {
        return title;
    }

    /**
     * Changes the menu text. A dropdown already on screen keeps the old text; the
     * new one appears the next time the menu opens.
     *
     * @param title new text
     */
    public void setTitle(String title) {
        this.title = title;
    }

    /** Runs the command's action; called by {@link Menu} when the row is clicked. */
    public void run() {
        action.run();
    }

    /**
     * Factory shared with the Android API.
     *
     * @param title text shown in the dropdown row
     * @return a command without action
     */
    public static MenuItem of(String title) {
        return new MenuItem(title);
    }

    /**
     * Factory shared with the Android API.
     *
     * @param title  text shown in the dropdown row
     * @param action runs when the item is chosen
     * @return the command
     */
    public static MenuItem of(String title, Runnable action) {
        return new MenuItem(title, action);
    }

    /**
     * Returns the icon drawn before the title.
     *
     * @return the icon, or {@code null} for a text-only row
     */
    public IconInterface getIcon() {
        return icon;
    }
}
