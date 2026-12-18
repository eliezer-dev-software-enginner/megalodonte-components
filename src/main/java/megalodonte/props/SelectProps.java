package megalodonte.props;

import javafx.scene.Node;
import javafx.scene.control.ComboBox;
import megalodonte.base.scale.ScaleProvider;
import megalodonte.base.theme.ThemeInterface;

import static megalodonte.styles.util.StyleUtils.*;

/**
 * Appearance and size of a {@link megalodonte.components.Select}, rendered as a
 * JavaFX {@link ComboBox}.
 * <p>
 * Lengths are in px before {@link ScaleProvider} scaling; size options {@code <= 0}
 * are ignored. Unset values fall back to the theme: font size {@code small},
 * background {@code background}, border {@code border} color / {@code width} /
 * {@code radiusMd}, padding {@code padding().xs()}, text color from the
 * {@link TextTone}. While focused the border uses the theme {@code focusRing}
 * color. The option list (popup) is styled by the Select itself, not here.
 */
public class SelectProps extends TextComponentProps<SelectProps> implements Paddable<SelectProps>, megalodonte.contracts.SelectPropsContract<SelectProps> {
    private double minWidth;
    private double maxWidth;
    // No setter exists for maxHeight: it stays 0 and is never applied.
    private double maxHeight;
    private boolean fillWidth;
    private int paddingUnitsDown = UNSET;
    private int paddingUnitsTop = UNSET;
    private int paddingUnitsLeft = UNSET;
    private int paddingUnitsRight = UNSET;

    /**
     * Sets the same padding on the four sides. Re-declared to resolve the clash between {@link Paddable}'s default
     * method and the abstract method of {@code SelectPropsContract}.
     *
     * @param units px before scaling; {@link Paddable#UNSET} restores the theme padding
     * @return these props, for chaining
     */
    @Override public SelectProps paddingAll(int units) { return Paddable.super.paddingAll(units); }
    /**
     * Sets the top padding. Re-declared to resolve the clash between {@link Paddable}'s default
     * method and the abstract method of {@code SelectPropsContract}.
     *
     * @param units px before scaling; {@link Paddable#UNSET} restores the theme padding
     * @return these props, for chaining
     */
    @Override public SelectProps paddingTop(int units) { return Paddable.super.paddingTop(units); }
    /**
     * Sets the right padding. Re-declared to resolve the clash between {@link Paddable}'s default
     * method and the abstract method of {@code SelectPropsContract}.
     *
     * @param units px before scaling; {@link Paddable#UNSET} restores the theme padding
     * @return these props, for chaining
     */
    @Override public SelectProps paddingRight(int units) { return Paddable.super.paddingRight(units); }
    /**
     * Sets the bottom padding. Re-declared to resolve the clash between {@link Paddable}'s default
     * method and the abstract method of {@code SelectPropsContract}.
     *
     * @param units px before scaling; {@link Paddable#UNSET} restores the theme padding
     * @return these props, for chaining
     */
    @Override public SelectProps paddingDown(int units) { return Paddable.super.paddingDown(units); }
    /**
     * Sets the left padding. Re-declared to resolve the clash between {@link Paddable}'s default
     * method and the abstract method of {@code SelectPropsContract}.
     *
     * @param units px before scaling; {@link Paddable#UNSET} restores the theme padding
     * @return these props, for chaining
     */
    @Override public SelectProps paddingLeft(int units) { return Paddable.super.paddingLeft(units); }

    private int height;

    private TextTone tone = TextTone.PRIMARY;
    private boolean searchable;

    /**
     * Makes the Select editable and filterable by typing; the Select constructor
     * reads this flag, so set it before passing the props. Equivalent to calling
     * {@code Select.searchable()}.
     *
     * @return these props, for chaining
     */
    public SelectProps searchable() {
        this.searchable = true;
        return this;
    }

    /**
     * Reports whether {@link #searchable()} was requested.
     *
     * @return {@code true} after {@link #searchable()}
     */
    public boolean isSearchable() {
        return searchable;
    }

    /**
     * Chooses the theme color role of the selected text and of the option cells when
     * no explicit text color is set (see {@link TextTone}).
     *
     * @param tone the color role; must not be {@code null}
     * @return these props, for chaining
     */
    public SelectProps tone(TextTone tone) {
        this.tone = tone;
        return this;
    }

    /**
     * Returns the text color role, also read by the Select to color its cells.
     *
     * @return the tone; {@link TextTone#PRIMARY} by default
     */
    public TextTone getTone() {
        return tone;
    }

    boolean disabled;

    /**
     * Disables the ComboBox ({@code setDisable(true)}). There is no way to enable it
     * again through these props.
     *
     * @return these props, for chaining
     */
    public SelectProps disable() {
        this.disabled = true;
        return this;
    }

    /** Explicit background color, or {@code null} to use the fallback described on the setter. */
    protected String bgColor;
    /** Explicit border color, or {@code null} for the theme {@code border} color. */
    protected String borderColor;
    /** Border width in px before scaling; 0 = not set. */
    protected int borderWidth;
    /** Corner radius in px before scaling; 0 = not set (theme fallback). */
    protected int borderRadius;

    /**
     * Sets the background color.
     *
     * @param bgColor any JavaFX CSS color; {@code null} or blank uses the theme {@code background}
     * @return these props, for chaining
     */
    public SelectProps bgColor(String bgColor) {
        this.bgColor = bgColor;
        return this;
    }

    /**
     * Sets the border color shown while the Select is not focused.
     *
     * @param borderColor any JavaFX CSS color; {@code null} or blank uses the theme {@code border}
     * @return these props, for chaining
     */
    public SelectProps borderColor(String borderColor) {
        this.borderColor = borderColor;
        return this;
    }

    /**
     * Sets the border width. The border is always drawn; this only overrides its width.
     *
     * @param borderWidth px before scaling; 0 (the default) uses the theme border width
     * @return these props, for chaining
     */
    public SelectProps borderWidth(int borderWidth) {
        this.borderWidth = borderWidth;
        return this;
    }

    /**
     * Sets the corner radius of background and border.
     *
     * @param borderRadius px before scaling; 0 (the default) uses the theme {@code radiusMd}
     * @return these props, for chaining
     */
    public SelectProps borderRadius(int borderRadius) {
        this.borderRadius = borderRadius;
        return this;
    }

    /**
     * Fixes the height: preferred, minimum and maximum height all get the scaled value.
     *
     * @param height px before scaling; {@code <= 0} keeps the natural height
     * @return these props, for chaining
     */
    public SelectProps height(int height){
        this.height = height;
        return this;
    }

    /**
     * Caps the width. Applied after {@link #fillWidth()}, so it also limits a filling Select.
     *
     * @param maxWidth px before scaling; {@code <= 0} is ignored
     * @return these props, for chaining
     */
    public SelectProps maxWidth(double maxWidth){
        this.maxWidth = maxWidth;
        return this;
    }

    /**
     * Sets the minimum width.
     *
     * @param minWidth px before scaling; {@code <= 0} is ignored
     * @return these props, for chaining
     */
    public SelectProps minWidth(double minWidth){
        this.minWidth = minWidth;
        return this;
    }

    /** Lets a ComboBox expand to the width offered by its layout parent.
     * Sets an unlimited max width; the parent decides whether to stretch it
     * (a VBox does, an HBox needs its own grow priority).
     * @return this props object
     */
    public SelectProps fillWidth() {
        fillWidth = true;
        return this;
    }

    /**
     * Returns the stored top padding.
     *
     * @return px before scaling, or {@link Paddable#UNSET} (the default)
     */
    @Override
    public int getPaddingUnitsTop() { return paddingUnitsTop; }

    /**
     * Returns the stored right padding.
     *
     * @return px before scaling, or {@link Paddable#UNSET} (the default)
     */
    @Override
    public int getPaddingUnitsRight() { return paddingUnitsRight; }

    /**
     * Returns the stored bottom padding.
     *
     * @return px before scaling, or {@link Paddable#UNSET} (the default)
     */
    @Override
    public int getPaddingUnitsDown() { return paddingUnitsDown; }

    /**
     * Returns the stored left padding.
     *
     * @return px before scaling, or {@link Paddable#UNSET} (the default)
     */
    @Override
    public int getPaddingUnitsLeft() { return paddingUnitsLeft; }

    /**
     * Stores the top padding.
     *
     * @param units px before scaling, or {@link Paddable#UNSET}
     */
    @Override
    public void setPaddingUnitsTop(int units) { this.paddingUnitsTop = units; }

    /**
     * Stores the right padding.
     *
     * @param units px before scaling, or {@link Paddable#UNSET}
     */
    @Override
    public void setPaddingUnitsRight(int units) { this.paddingUnitsRight = units; }

    /**
     * Stores the bottom padding.
     *
     * @param units px before scaling, or {@link Paddable#UNSET}
     */
    @Override
    public void setPaddingUnitsDown(int units) { this.paddingUnitsDown = units; }

    /**
     * Stores the left padding.
     *
     * @param units px before scaling, or {@link Paddable#UNSET}
     */
    @Override
    public void setPaddingUnitsLeft(int units) { this.paddingUnitsLeft = units; }

    /**
     * Applies sizes, the disabled flag, font size (also for the editor prompt text),
     * background, border, focus colors, text color, font family/weight, placeholder
     * color and padding to the {@link ComboBox}; ignores other node types.
     * <p>
     * Text color priority: reactive color, explicit {@code textColor}, then the tone.
     * Each call adds a {@code focusedProperty} listener that swaps the border between
     * the theme {@code focusRing} and the resolved border color; listeners from older
     * themes stay registered, the newest one runs last.
     *
     * @param node  the combo box
     * @param props these props
     * @param theme the current theme, source of every fallback
     */
    @Override
    protected void applyTheme(Node node, Props props, ThemeInterface theme) {
        if (!(node instanceof ComboBox<?> cBox)) return;

        if (fillWidth) cBox.setMaxWidth(Double.MAX_VALUE);

        if (minWidth > 0) {
            cBox.setMinWidth(ScaleProvider.scale(minWidth));
        }
        if (maxWidth > 0) {
            cBox.setMaxWidth(ScaleProvider.scale(maxWidth));
        }
        if (maxHeight > 0) {
            cBox.setMaxHeight(ScaleProvider.scale(maxHeight));
        }

        if (height > 0) {
            double scaled = ScaleProvider.scale(height);
            cBox.setPrefHeight(scaled);
            cBox.setMinHeight(scaled);
            cBox.setMaxHeight(scaled);
        }

        if (disabled) {
            cBox.setDisable(true);
        }

        int fontSize = getFontSize() != null ?
                ScaleProvider.scale(getFontSize()) : theme.typography().small();
        fontSize = resolveFontSize(fontSize);
        updateFontSize(cBox, fontSize);
        updatePlaceholderFontSize(cBox.getEditor(), fontSize);

        // Background
        String finalBgColor = getFinalBackgroundColor(theme, bgColor);
        updateBackgroundColor(cBox, finalBgColor);

        // Border
        String finalBorderColor = getFinalBorderColor(theme, borderColor);
        int finalBorderWidth = getFinalBorderWidth(theme, ScaleProvider.scale(borderWidth));
        int finalBorderRadius = getFinalBorderRadius(theme, ScaleProvider.scale(borderRadius));

        updateBorderColor(cBox, finalBorderColor);
        updateBorderWidth(cBox, finalBorderWidth);
        updateBorderRadius(cBox, finalBorderRadius);

        // Modena renderiza ComboBox com várias camadas de background/border
        // empilhadas (cada uma com seu próprio inset), mesmo problema documentado
        // em InputProps.applyInputBorderStyling/DatePickerProps — sem zerar os
        // insets, a camada padrão do Modena continua visível por baixo da nossa
        // borda, aparentando uma segunda borda escura por dentro da nossa.
        applyStyleProperty(cBox, "0", "-fx-background-insets");
        applyStyleProperty(cBox, "0", "-fx-border-insets");
        applyStyleProperty(cBox, theme.colors().focusRing(), "-fx-focus-color");
        applyStyleProperty(cBox, "transparent", "-fx-faint-focus-color");
        cBox.focusedProperty().addListener((obs, wasFocused, isFocused) ->
                updateBorderColor(cBox, isFocused ? theme.colors().focusRing() : finalBorderColor));

        // Text color via theme tone or inline
        String finalTextColor = getFinalSelectTextColor(theme);
        if (textColor != null && !textColor.isBlank()) {
            finalTextColor = textColor;
        }
        updateTextColor_Input(cBox, resolveTextColor(finalTextColor));
        applyFontStyling(cBox);

        // Placeholder color from theme
        updatePlaceholderColor(cBox, theme.colors().placeholder());

        // O popup (lista de opções) do ComboBox não dá pra estilizar por lookup
        // (roda numa Scene separada, não é descendente de cBox) — e mesmo que desse,
        // Select.displayText() é sempre chamado depois disso na prática e sobrescreve
        // o cellFactory inteiro. Por isso quem estiliza as células é o próprio Select
        // (default cellFactory + displayText compartilham o mesmo helper themado).

        cBox.setPadding(resolvePadding(theme));
    }

    /**
     * Maps the tone to a theme color: PRIMARY to {@code textPrimary}, SECONDARY and
     * DISABLED to {@code textSecondary}, INVERTED to {@code background}.
     *
     * @param theme the current theme
     * @return the CSS color of the tone
     */
    private String getFinalSelectTextColor(ThemeInterface theme) {
        return switch (tone) {
            case PRIMARY -> theme.colors().textPrimary();
            case SECONDARY, DISABLED -> theme.colors().textSecondary();
            case INVERTED -> theme.colors().background();
        };
    }
}
