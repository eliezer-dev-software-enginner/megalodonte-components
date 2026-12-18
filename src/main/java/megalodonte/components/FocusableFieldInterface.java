package megalodonte.components;

import java.util.function.Consumer;

/**
 * Contrato comum de foco para campos de texto com implementações distintas,
 * como {@link megalodonte.components.inputs.TextAreaInput} e
 * {@link megalodonte.components.inputs.Input}.
 * <p>
 * Só cobre o subconjunto de métodos que faz sentido pros dois: focar
 * programaticamente e reagir a mudança de foco. Métodos de formatação de valor
 * (onChange/onInitialize) e slots de ícone (left/right) ficam de fora — o
 * primeiro par é sobre máscara de valor (não faz sentido pra um campo de texto
 * livre como um TextArea), o segundo exigiria reestruturar o node raiz do
 * TextAreaInput (hoje é o próprio TextArea, sem StackPane em volta).
 *
 * @param <T> the implementing type, returned by fluent methods so chaining keeps the concrete type
 */
public interface FocusableFieldInterface<T extends FocusableFieldInterface<T>> {

    /**
     * Moves keyboard focus to the field's editable JavaFX control, for example
     * to put the cursor in the first field of a form. Has no effect while the
     * field is not in a showing window.
     */
    void requestFocus();

    /**
     * Sets the action run whenever the field gains or loses focus.
     *
     * @param handler receives {@code true} when the field gains focus and
     *                {@code false} when it loses it, on the JavaFX Application Thread
     * @return this field, for chaining
     */
    T onChangeFocus(Consumer<Boolean> handler);
}
