package megalodonte.components.inputs;

/**
 * Result of an input formatting hook ({@code onChange}/{@code onInitialize}): the text
 * to show in the field and the value to store in the bound state, which may differ.
 * Example for a currency mask: {@code OnChangeResult.of("1.234,50", "1234.50")}.
 * A {@code null} state value always means "leave the state unchanged"; a {@code null}
 * display value leaves the field unchanged in {@code onChange}, but in
 * {@code onInitialize} it is passed to {@code setText} as is.
 */
public class OnChangeResult {
    private final String displayValue;
    private final String stateValue;

    /**
     * Creates a result.
     *
     * @param displayValue text for the field; see the class notes about {@code null}
     * @param stateValue   value for the state; {@code null} keeps the current value
     */
    public OnChangeResult(String displayValue, String stateValue) {
        this.displayValue = displayValue;
        this.stateValue = stateValue;
    }

    /**
     * Returns the text to show in the field.
     *
     * @return the display text, possibly {@code null}
     */
    public String getDisplayValue() {
        return displayValue;
    }

    /**
     * Returns the value to store in the bound state.
     *
     * @return the state value, or {@code null} to keep the current value
     */
    public String getStateValue() {
        return stateValue;
    }

    /**
     * Shortcut for the constructor.
     *
     * @param displayValue text for the field
     * @param stateValue   value for the state
     * @return a new result
     */
    public static OnChangeResult of(String displayValue, String stateValue) {
        return new OnChangeResult(displayValue, stateValue);
    }

    /**
     * Result that shows and stores the same text.
     *
     * @param value text for both the field and the state
     * @return a new result
     */
    public static OnChangeResult same(String value) {
        return new OnChangeResult(value, value);
    }
}