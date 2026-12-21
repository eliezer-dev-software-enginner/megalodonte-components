package megalodonte.props;

import javafx.application.Platform;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.DatePicker;
import javafx.stage.PopupWindow;
import javafx.stage.Window;
import megalodonte.base.scale.ScaleProvider;
import megalodonte.base.state.ReadableState;
import megalodonte.base.state.State;
import megalodonte.base.theme.ThemeInterface;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

import static megalodonte.styles.util.StyleUtils.*;

/**
 * Date format, binding and appearance of a {@link megalodonte.components.DatePicker},
 * rendered as a JavaFX {@link DatePicker} (an editable text field plus a calendar popup).
 * <p>
 * Lengths are in px before {@link ScaleProvider} scaling; size options {@code <= 0}
 * are ignored. Unset values fall back to the theme: background {@code background},
 * border {@code border} color / {@code width} / {@code radiusMd}, padding
 * {@code padding().xs()}, editor text {@code textPrimary}, placeholder
 * {@code textSecondary}. While focused the border uses the theme {@code focusRing}.
 * The calendar popup is themed each time it opens (header {@code primary}, cells
 * {@code surface}, selected day {@code primary}).
 */
public class DatePickerProps extends Props implements Paddable<DatePickerProps>, megalodonte.contracts.DatePickerPropsContract<DatePickerProps> {
    // null = JavaFX default converter (short date format of the default locale).
    private DateTimeFormatter formatter;
    private Locale locale;
    private String promptText;
    private Boolean editable;
    private ReadableState<LocalDate> valueState;
    private String color;
    private Integer fontSize;

    /**
     * Formats and parses the editor text with this formatter. Typed text that does not
     * match makes {@code LocalDate.parse} throw a {@code DateTimeParseException} when
     * the editor commits.
     *
     * @param formatter the formatter; {@code null} restores the JavaFX default converter
     * @return these props, for chaining
     */
    public DatePickerProps formatter(DateTimeFormatter formatter) {
        this.formatter = formatter;
        return this;
    }
    
    /**
     * Stores the locale used by a later {@link #pattern(String)} call. On its own it
     * changes nothing: it must be set before {@code pattern(String)}.
     *
     * @param locale locale for month and day names in the pattern
     * @return these props, for chaining
     */
    public DatePickerProps locale(Locale locale) {
        this.locale = locale;
        return this;
    }
    
    /**
     * Sets the prompt text shown while no date is entered.
     *
     * @param placeHolder the prompt; {@code null} leaves the prompt untouched
     * @return these props, for chaining
     */
    public DatePickerProps placeHolder(String placeHolder) {
        this.promptText = placeHolder;
        return this;
    }
    
    /**
     * Sets whether the date can be typed; when {@code false} it can only be picked in
     * the calendar.
     *
     * @param editable the flag; {@code null} keeps the JavaFX default (editable)
     * @return these props, for chaining
     */
    public DatePickerProps editable(Boolean editable) {
        this.editable = editable;
        return this;
    }
    
    /**
     * Primitive overload of {@link #editable(Boolean)}.
     *
     * @param editable {@code false} to allow picking only from the calendar
     * @return these props, for chaining
     */
    public DatePickerProps editable(boolean editable) {
        this.editable = editable;
        return this;
    }
    
    /**
     * Binds the selected date both ways: state changes set the picker value and picked
     * dates are written to the state. {@code null} is not propagated in either direction,
     * so clearing the field keeps the last date in the state.
     *
     * @param state the selected date
     * @return these props, for chaining
     */
    public DatePickerProps value(State<LocalDate> state) {
        this.valueState = state;
        return this;
    }
    
    /**
     * Shortcut for a formatter built from a pattern, such as {@code "dd/MM/yyyy"}, with
     * the locale set earlier through {@link #locale(Locale)} or the default locale.
     *
     * @param pattern a {@link DateTimeFormatter} pattern
     * @return these props, for chaining
     * @throws IllegalArgumentException if the pattern is invalid
     */
    public DatePickerProps pattern(String pattern) {
        this.formatter = DateTimeFormatter.ofPattern(pattern, locale != null ? locale : Locale.getDefault());
        return this;
    }
    
    /**
     * Builds the formatter from a pattern and a locale, and stores the locale.
     *
     * @param pattern a {@link DateTimeFormatter} pattern
     * @param locale  locale for month and day names
     * @return these props, for chaining
     * @throws IllegalArgumentException if the pattern is invalid
     */
    public DatePickerProps pattern(String pattern, Locale locale) {
        this.formatter = DateTimeFormatter.ofPattern(pattern, locale);
        this.locale = locale;
        return this;
    }


    /**
     * Sets the font size of the picker and of its editor text and prompt. Without it
     * the picker uses the theme {@code small} size and the editor the theme {@code body} size.
     *
     * @param fontSize px before scaling
     * @return these props, for chaining
     */
    public DatePickerProps fontSize(int fontSize){
        this.fontSize = fontSize;
        return this;
    }

    private TextTone tone = TextTone.PRIMARY;

    /**
     * Stores a text color role. Currently not read when styling: the editor text always
     * uses the theme {@code textPrimary}.
     *
     * @param tone the color role
     * @return these props, for chaining
     */
    public DatePickerProps tone(TextTone tone) {
        this.tone = tone;
        return this;
    }

    /**
     * Returns the stored text color role.
     *
     * @return the tone; {@link TextTone#PRIMARY} by default
     */
    public TextTone getTone() {
        return tone;
    }

    private int height;
    private int width;

    /**
     * Fixes the height (preferred, minimum and maximum).
     *
     * @param height px before scaling; {@code <= 0} keeps the natural height
     * @return these props, for chaining
     */
    public DatePickerProps height(int height){
        this.height = height;
        return this;
    }
    /**
     * Fixes the width (preferred, minimum and maximum).
     *
     * @param width px before scaling; {@code <= 0} keeps the natural width
     * @return these props, for chaining
     */
    public DatePickerProps width(int width){
        this.width = width;
        return this;
    }

    /**
     * Writes {@code -fx-text-fill} on the DatePicker node. The editor text color is set
     * separately on the inner text field (theme {@code textPrimary}), so this value may
     * not be what the typed date shows.
     *
     * @param color any JavaFX CSS color; {@code null} leaves it unset
     * @return these props, for chaining
     */
    public DatePickerProps color(String color){
        this.color = color;
        return this;
    }

    // No setters exist for textColor and placeholderColor: they stay null, so the editor
    // always uses the theme colors.
    /** Editor text color; no setter exists, so the theme {@code textPrimary} is always used. */
    protected String textColor;
    /** Placeholder color; no setter exists, so the theme {@code textSecondary} is always used. */
    protected String placeholderColor;

    // Common styling properties
    /** Explicit background color, or {@code null} to use the fallback described on the setter. */
    protected String bgColor;
    /** Explicit border color, or {@code null} for the theme {@code border} color. */
    protected String borderColor;
    /** Border width in px before scaling; 0 = not set. */
    protected int borderWidth;
    /** Corner radius in px before scaling; 0 = not set (theme fallback). */
    protected int borderRadius;

    /** Top padding in px before scaling, or {@link Paddable#UNSET} for the theme padding. */
    protected int paddingUnitsTop = UNSET;
    /** Right padding in px before scaling, or {@link Paddable#UNSET} for the theme padding. */
    protected int paddingUnitsRight = UNSET;
    /** Bottom padding in px before scaling, or {@link Paddable#UNSET} for the theme padding. */
    protected int paddingUnitsDown = UNSET;
    /** Left padding in px before scaling, or {@link Paddable#UNSET} for the theme padding. */
    protected int paddingUnitsLeft = UNSET;

    /**
     * Sets the same padding on the four sides. Re-declared to resolve the clash between {@link Paddable}'s default
     * method and the abstract method of {@code DatePickerPropsContract}.
     *
     * @param units px before scaling; {@link Paddable#UNSET} restores the theme padding
     * @return these props, for chaining
     */
    @Override public DatePickerProps paddingAll(int units) { return Paddable.super.paddingAll(units); }
    /**
     * Sets the top padding. Re-declared to resolve the clash between {@link Paddable}'s default
     * method and the abstract method of {@code DatePickerPropsContract}.
     *
     * @param units px before scaling; {@link Paddable#UNSET} restores the theme padding
     * @return these props, for chaining
     */
    @Override public DatePickerProps paddingTop(int units) { return Paddable.super.paddingTop(units); }
    /**
     * Sets the right padding. Re-declared to resolve the clash between {@link Paddable}'s default
     * method and the abstract method of {@code DatePickerPropsContract}.
     *
     * @param units px before scaling; {@link Paddable#UNSET} restores the theme padding
     * @return these props, for chaining
     */
    @Override public DatePickerProps paddingRight(int units) { return Paddable.super.paddingRight(units); }
    /**
     * Sets the bottom padding. Re-declared to resolve the clash between {@link Paddable}'s default
     * method and the abstract method of {@code DatePickerPropsContract}.
     *
     * @param units px before scaling; {@link Paddable#UNSET} restores the theme padding
     * @return these props, for chaining
     */
    @Override public DatePickerProps paddingDown(int units) { return Paddable.super.paddingDown(units); }
    /**
     * Sets the left padding. Re-declared to resolve the clash between {@link Paddable}'s default
     * method and the abstract method of {@code DatePickerPropsContract}.
     *
     * @param units px before scaling; {@link Paddable#UNSET} restores the theme padding
     * @return these props, for chaining
     */
    @Override public DatePickerProps paddingLeft(int units) { return Paddable.super.paddingLeft(units); }

    // Fluent API methods
    /**
     * Sets the background color; the editor and the arrow button are made transparent
     * so this color shows through them.
     *
     * @param bgColor any JavaFX CSS color; {@code null} or blank uses the theme {@code background}
     * @return these props, for chaining
     */
    @SuppressWarnings("unchecked")
    public DatePickerProps  bgColor(String bgColor) {
        this.bgColor = bgColor;
        return this;
    }

    /**
     * Sets the border color shown while the picker is not focused.
     *
     * @param borderColor any JavaFX CSS color; {@code null} or blank uses the theme {@code border}
     * @return these props, for chaining
     */
    @SuppressWarnings("unchecked")
    public DatePickerProps borderColor(String borderColor) {
        this.borderColor = borderColor;
        return this;
    }

    /**
     * Sets the border width.
     *
     * @param borderWidth px before scaling; 0 (the default) uses the theme border width
     * @return these props, for chaining
     */
    @SuppressWarnings("unchecked")
    public DatePickerProps borderWidth(int borderWidth) {
        this.borderWidth = borderWidth;
        return this;
    }

    /**
     * Sets the corner radius of background and border.
     *
     * @param borderRadius px before scaling; 0 (the default) uses the theme {@code radiusMd}
     * @return these props, for chaining
     */
    @SuppressWarnings("unchecked")
    public DatePickerProps borderRadius(int borderRadius) {
        this.borderRadius = borderRadius;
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
     * Configures and styles the {@link DatePicker}; ignores other node types. Installs
     * the converter, prompt, editable flag and value binding, then font size, colors,
     * fixed sizes, background, padding, border, focus feedback, editor text and the
     * popup theming hook.
     * <p>
     * Everything runs again on each theme change, including the value binding, so every
     * theme switch adds one more state subscription and value listener, plus new focus
     * and popup listeners.
     *
     * @param node  the date picker
     * @param props these props
     * @param theme the current theme, source of every fallback
     */
    @Override
    protected void applyTheme(Node node, Props props, ThemeInterface theme) {
        if (!(node instanceof DatePicker datePicker)) return;

        if (formatter != null) {
            datePicker.setConverter(new javafx.util.StringConverter<LocalDate>() {
                /**
                 * Formats the selected date for the editor.
                 *
                 * @param date the date, or {@code null} when none is selected
                 * @return the formatted text, or an empty string for {@code null}
                 */
                @Override
                public String toString(LocalDate date) {
                    return date != null ? formatter.format(date) : "";
                }

                /**
                 * Parses the editor text with the configured formatter.
                 *
                 * @param string the typed text
                 * @return the date, or {@code null} for null/blank text
                 * @throws java.time.format.DateTimeParseException if the text does not match the pattern
                 */
                @Override
                public LocalDate fromString(String string) {
                    return (string != null && !string.isBlank())
                            ? LocalDate.parse(string, formatter)
                            : null;
                }
            });
        }

        if (promptText != null) {
            datePicker.setPromptText(promptText);
        }

        if (editable != null) {
            datePicker.setEditable(editable);
        }

        if (valueState != null) {
            valueState.subscribe(date -> {
                if (date != null) {
                    datePicker.setValue(date);
                }
            });

            datePicker.valueProperty().addListener((obs, oldVal, newVal) -> {
                if (newVal != null && valueState instanceof State) {
                    ((State<LocalDate>) valueState).set(newVal);
                }
            });
        }

        int finalFontSize = fontSize != null ? ScaleProvider.scale(fontSize) : theme.typography().small();
        updateFontSize(datePicker, finalFontSize);

        if (color != null) {
            updateTextColor_Input(datePicker, color);
        }


        if(height > 0){
            double scaled = ScaleProvider.scale(height);
            datePicker.setPrefHeight(scaled);
            datePicker.setMinHeight(scaled);
            datePicker.setMaxHeight(scaled);
        }

        if(width > 0){
            double scaled = ScaleProvider.scale(width);
            datePicker.setPrefWidth(scaled);
            datePicker.setMinWidth(scaled);
            datePicker.setMaxWidth(scaled);
        }

        // Apply background styling
        applyBackgroundStyling(datePicker, theme, bgColor);
        applyInnerTransparency(datePicker);

        datePicker.setPadding(resolvePadding(theme));

        // Apply border styling
        applyBorderStyling(datePicker, theme);

        // Modena renders text-field-like controls (DatePicker included) with several
        // stacked background/border layers, each with its own inset and radius, to get
        // the default bevel + focus-glow look. Overriding just the color leaves those
        // extra layers active with mismatched insets, which shows up as a slightly
        // stepped/uneven edge ("pixelated" border). Forcing a single layer here fixes
        // that, but it also kills modena's own focus glow — so focus feedback is
        // re-added explicitly below, using the theme's color instead of modena's blue.
        applyStyleProperty(datePicker, "0", "-fx-background-insets");
        applyStyleProperty(datePicker, "0", "-fx-border-insets");
        applyFocusFeedback(datePicker, theme);

        // Apply text styling for the date picker
        applyDateInputTextStyling(datePicker, theme);

        applyCalendarPopupTheme(datePicker, theme);
    }

    /**
     * O popup do calendário (mês/ano, dias) roda numa Scene separada da do
     * DatePicker (mesmo problema documentado em Select/SelectProps pro popup do
     * ComboBox) — nada do que a gente aplica no próprio DatePicker chega até lá
     * por herança normal de CSS. Só dá pra alcançar via {@link Window#getWindows()}
     * depois que o popup abre, procurando a janela cuja Scene tem ".date-picker-popup".
     * Os seletores/estrutura (".month-year-pane", ".day-cell", ".selected", ".today",
     * ".previous-month"/".next-month") vêm do modena.css real (conferido no jar do
     * JavaFX), não inventados.
     * <p>
     * The styling runs on the next pulse after the popup opens, when its nodes exist.
     *
     * @param datePicker the picker whose {@code showing} property is observed
     * @param theme      theme captured for the popup colors
     */
    private void applyCalendarPopupTheme(DatePicker datePicker, ThemeInterface theme) {
        datePicker.showingProperty().addListener((obs, wasShowing, isShowing) -> {
            if (isShowing) {
                Platform.runLater(() -> styleCalendarPopup(theme));
            }
        });
    }

    /**
     * O DatePicker não é um node único — por baixo, o editor (.text-field) e o
     * arrow-button carregam seus próprios backgrounds opacos do Modena, cada um
     * pintado independentemente do node externo. Sem isso, mesmo com a cor certa
     * aplicada no datePicker via applyBackgroundStyling, esses filhos internos
     * continuam visíveis por cima, aparecendo como um artefato cinza dentro do
     * campo. Torná-los transparentes deixa a cor do node externo aparecer por trás.
     * <p>
     * The arrow button only exists after the skin is installed, so its lookup runs
     * on the next pulse, or once a skin appears.
     *
     * @param datePicker the picker whose editor and arrow button become transparent
     */
    private void applyInnerTransparency(DatePicker datePicker) {
        applyStyleProperty(datePicker.getEditor(), "transparent", "-fx-background-color");

        Runnable apply = () -> {
            var arrowButton = datePicker.lookup(".arrow-button");
            if (arrowButton != null) {
                applyStyleProperty(arrowButton, "transparent", "-fx-background-color");
            }
        };

        if (datePicker.getSkin() != null) {
            Platform.runLater(apply);
        } else {
            datePicker.skinProperty().addListener((obs, oldSkin, newSkin) -> {
                if (newSkin != null) Platform.runLater(apply);
            });
        }
    }

    /**
     * Themes every open popup window that contains a {@code .date-picker-popup}: surface
     * background, {@code primary} month/year header with white labels and arrows, muted
     * day names and the day cells (see {@link #styleDayCell}). It scans all windows, so
     * any open DatePicker popup is restyled with this theme.
     *
     * @param theme the theme to apply
     */
    private void styleCalendarPopup(ThemeInterface theme) {
        for (Window window : Window.getWindows()) {
            if (!(window instanceof PopupWindow)) continue;

            Scene scene = window.getScene();
            if (scene == null || scene.getRoot() == null) continue;

            Parent root = scene.getRoot();
            Node popupNode = root.getStyleClass().contains("date-picker-popup")
                    ? root : root.lookup(".date-picker-popup");
            if (!(popupNode instanceof Parent popup)) continue;

            updateBackgroundColor(popup, theme.colors().surface());

            for (Node pane : popup.lookupAll(".month-year-pane")) {
                updateBackgroundColor(pane, theme.colors().primary());
            }
            for (Node label : popup.lookupAll(".spinner .label")) {
                updateTextColor_Input(label, "white");
            }
            for (Node arrow : popup.lookupAll(".left-arrow, .right-arrow")) {
                applyStyleProperty(arrow, "white", "-fx-background-color");
            }
            for (Node dayName : popup.lookupAll(".day-name-cell")) {
                updateBackgroundColor(dayName, theme.colors().surface());
                updateTextColor_Input(dayName, theme.colors().textSecondary());
            }
            for (Node cell : popup.lookupAll(".day-cell")) {
                wireDayCell(cell, theme);
            }
        }
    }

    /**
     * A célula do dia sinaliza selecionado/hoje via style class (".selected",
     * ".today"), não pseudo-classe — então reage-se a mudanças na styleClass list,
     * mais o hover normal do Node, pra recolorir a cada troca de estado.
     * <p>
     * A cell is wired only once, marked by the {@code megalodonte-day-cell-wired} node
     * property, because the popup reuses its cells each time it opens; later calls
     * only restyle it. The listeners keep the theme of the first wiring.
     *
     * @param cell  a {@code .day-cell} of the popup
     * @param theme the current theme
     */
    private void wireDayCell(Node cell, ThemeInterface theme) {
        if (Boolean.TRUE.equals(cell.getProperties().get("megalodonte-day-cell-wired"))) {
            styleDayCell(cell, theme);
            return;
        }
        cell.getProperties().put("megalodonte-day-cell-wired", true);

        styleDayCell(cell, theme);
        cell.hoverProperty().addListener((obs, was, isHover) -> styleDayCell(cell, theme));
        cell.getStyleClass().addListener((javafx.collections.ListChangeListener<String>) change -> styleDayCell(cell, theme));
    }

    /**
     * Colors one day cell. Priority: selected ({@code primary} background, white text),
     * hovered ({@code hover} background), otherwise {@code surface} with a
     * {@code primary} border for today and {@code placeholder} text for days of the
     * previous/next month.
     *
     * @param cell  the day cell
     * @param theme the current theme
     */
    private void styleDayCell(Node cell, ThemeInterface theme) {
        boolean selected = cell.getStyleClass().contains("selected");
        boolean today = cell.getStyleClass().contains("today");
        boolean otherMonth = cell.getStyleClass().contains("previous-month") || cell.getStyleClass().contains("next-month");

        String bg;
        String textColor;
        String borderColor;

        if (selected) {
            bg = theme.colors().primary();
            textColor = "white";
            borderColor = theme.colors().primary();
        } else if (cell.isHover()) {
            bg = theme.colors().hover();
            textColor = theme.colors().textPrimary();
            borderColor = theme.colors().border();
        } else {
            bg = theme.colors().surface();
            textColor = otherMonth ? theme.colors().placeholder() : theme.colors().textPrimary();
            borderColor = today ? theme.colors().primary() : theme.colors().border();
        }

        updateBackgroundColor(cell, bg);
        updateTextColor_Input(cell, textColor);
        updateBorderColor(cell, borderColor);
    }

    /**
     * Modena's default focus feedback around DatePicker/ComboBoxBase-like controls
     * is a soft glow/halo (a dropshadow-ish effect driven by -fx-faint-focus-color),
     * not just a border color change — mesmo trocando a cor pelo focusRing do tema,
     * o efeito de "brilho" ao redor continua feio/deslocado do resto da UI. Zera
     * -fx-faint-focus-color (mata o glow) e mantém só a troca de cor da borda em si
     * via listener abaixo, que é o único feedback visual de foco desejado.
     *
     * @param datePicker the picker
     * @param theme      theme supplying {@code focusRing} and the resting border color
     */
    private void applyFocusFeedback(DatePicker datePicker, ThemeInterface theme) {
        String restingBorderColor = getFinalBorderColor(theme, borderColor);
        String focusColor = theme.colors().focusRing();

        applyStyleProperty(datePicker, focusColor, "-fx-focus-color");
        applyStyleProperty(datePicker, "transparent", "-fx-faint-focus-color");

        datePicker.focusedProperty().addListener((obs, wasFocused, isFocused) ->
                updateBorderColor(datePicker, isFocused ? focusColor : restingBorderColor));
    }

    /**
     * Applies text styling specific to DatePicker input field: text color (theme
     * {@code textPrimary}), prompt color (theme {@code textSecondary}) and one font size
     * for text and prompt (explicit size scaled, else theme {@code body}).
     *
     * @param datePicker the picker whose editor is styled
     * @param theme      the current theme
     */
    private void applyDateInputTextStyling(DatePicker datePicker, ThemeInterface theme) {
        String finalTextColor = textColor != null && !textColor.isBlank() ?
                textColor : theme.colors().textPrimary();

        updateTextColor_Input(datePicker.getEditor(), finalTextColor);

        String finalPlaceholderColor = placeholderColor != null && !placeholderColor.isBlank() ?
                placeholderColor : theme.colors().textSecondary();

        updatePlaceholderColor(datePicker.getEditor(), finalPlaceholderColor);

        int resolvedFontSize = fontSize != null ? ScaleProvider.scale(fontSize) : theme.typography().body();
        updateFontSize(datePicker.getEditor(), resolvedFontSize);

        // Set placeholder font size to match
        updatePlaceholderFontSize(datePicker.getEditor(), resolvedFontSize);
    }

    /**
     * Applies common border styling: color, width and radius, each scaled when set
     * and falling back to the theme otherwise. The border is always drawn.
     *
     * @param node  the date picker
     * @param theme the current theme
     */
    protected void applyBorderStyling(Node node, ThemeInterface theme) {
        String finalBorderColor = getFinalBorderColor(theme, borderColor);
        updateBorderColor(node, finalBorderColor);

        int finalBorderWidth = getFinalBorderWidth(theme, ScaleProvider.scale(borderWidth));
        if (finalBorderWidth > 0) {
            updateBorderWidth(node, finalBorderWidth);
        }

        int finalBorderRadius = getFinalBorderRadius(theme, ScaleProvider.scale(borderRadius));
        updateBorderRadius(node, finalBorderRadius);
    }
}
