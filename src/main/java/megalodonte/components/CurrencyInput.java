// Solução temporária: wrapper para inputs monetários que aplica formatação ao carregar dados
package megalodonte.components;

import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.control.TextInputControl;
import javafx.scene.layout.StackPane;
import megalodonte.base.state.State;

import java.math.BigDecimal;
import java.text.NumberFormat;
import java.util.Locale;
import megalodonte.base.components.Component;

import static megalodonte.styles.util.StyleUtils.updateBorderRadius;
import static megalodonte.styles.util.StyleUtils.updateFontSize;

/**
 * Temporary text field for Brazilian real amounts that formats the value it
 * is loaded with.
 * <p>
 * Rendered as a JavaFX {@code TextField} inside a {@link StackPane}, with 8 px
 * padding, 14 px font and 4 px corner radius. Only the initial state value is
 * formatted; the field is not bound to the state afterwards, so neither typing
 * nor later state changes are synchronized. Read the text with {@link #getText()}.
 * </p>
 */
public class CurrencyInput extends Component  {

    /** Editable text field; subclasses may style or read it directly. */
    protected final TextInputControl field;
    /** Root node that wraps {@link #field}, returned by {@link #getJavaFxNode()}. */
    protected final StackPane container;

    /**
     * Creates the field and shows the state's current value.
     * <p>
     * A value made only of digits is taken as an amount in centavos and shown
     * in {@code pt-BR} currency format: {@code "12345"} becomes
     * {@code "R$ 123,45"} (the decimal point moves two places left). Any other
     * value, such as text that is already formatted, is shown as is, and
     * {@code null} shows an empty field.
     * </p>
     *
     * <p>
     * Known issue: {@code container} is read through the overridden
     * {@link #getJavaFxNode()} before that field is assigned, so it is
     * {@code null} and adding the field to it throws.
     * </p>
     *
     * @param state source of the initial value; read once, never written
     * @throws NullPointerException always, because of the issue above
     */
    public CurrencyInput(State<String> state) {
        super(new StackPane());
        this.field = new javafx.scene.control.TextField();
        this.container = (StackPane) getJavaFxNode();

        container.getChildren().add(field);

        // Configuração básica
        field.setPadding(new Insets(8));
        updateFontSize(field, 14);
        updateBorderRadius(field, 4);

        // Aplica formatação inicial se for valor monetário
        String initialValue = state.get();
        if (initialValue != null && !initialValue.isEmpty() && initialValue.matches("\\d+")) {
            try {
                // Digits are centavos: movePointLeft(2) turns 12345 into 123.45 reais.
                BigDecimal realValue = new BigDecimal(initialValue).movePointLeft(2);
                String formattedValue = NumberFormat.getCurrencyInstance(new Locale("pt", "BR")).format(realValue);
                if (!formattedValue.equals(initialValue)) {
                    field.setText(formattedValue);
                }
            } catch (NumberFormatException e) {
                // Mantém valor original se falhar conversão
            }
        } else {
            field.setText(initialValue != null ? initialValue : "");
        }
    }

    /**
     * Returns the wrapper pane rather than the text field, so callers place
     * and style the whole input.
     *
     * @return the {@link StackPane} that holds the field
     */
    @Override
    public Node getJavaFxNode() {
        return container;
    }

    /**
     * Replaces the field text as is, without currency formatting.
     *
     * @param value text to show
     */
    public void setText(String value) {
        field.setText(value);
    }

    /**
     * Returns what the field currently shows, including the currency symbol
     * and separators when it was formatted.
     *
     * @return the raw field text
     */
    public String getText() {
        return field.getText();
    }
}
