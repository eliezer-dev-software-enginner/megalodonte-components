/**
 * JavaFX implementation of the Megalodonte declarative components for desktop.
 * <p>
 * Exports the components ({@code megalodonte.components} and its {@code inputs},
 * {@code layout_components} and {@code v2} packages) and their styling options
 * ({@code megalodonte.props}). Props resolve unset values against the current theme
 * and re-apply themselves on every theme change; lengths are px multiplied by the
 * {@code ScaleProvider} factor. The inline-style helpers in
 * {@code megalodonte.styles.util} are internal and not exported.
 */
module megalodonte.components.desktop {
    requires transitive megalodonte.base.desktop;

    requires transitive javafx.base;
    requires transitive javafx.graphics;
    requires transitive javafx.controls;
    requires org.fxmisc.richtext;
    requires org.fxmisc.flowless;

    exports megalodonte.components;
    exports megalodonte.components.inputs;
    exports megalodonte.components.layout_components;
    exports megalodonte.components.v2;
    exports megalodonte.props;

    // NOT exported: megalodonte.styles.util
    //   Only class: megalodonte.styles.util.StyleUtils
    //   Used exclusively by classes inside megalodonte.components.desktop / megalodonte.props.
}
