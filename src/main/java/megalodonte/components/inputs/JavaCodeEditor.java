package megalodonte.components.inputs;

import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.StackPane;
import megalodonte.base.components.Component;
import megalodonte.base.state.State;
import megalodonte.base.state.ReadableState;
import megalodonte.base.theme.ThemeManager;
import org.fxmisc.flowless.VirtualizedScrollPane;
import org.fxmisc.richtext.CodeArea;
import org.fxmisc.richtext.LineNumberFactory;
import org.fxmisc.richtext.model.StyleSpans;
import org.fxmisc.richtext.model.StyleSpansBuilder;

import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * A theme-aware Java source editor with line numbers and syntax highlighting.
 * <p>
 * Built on RichTextFX's {@link CodeArea} inside a virtualized scroll pane, styled by
 * {@code java-code-editor.css}. Colors come from the theme through looked-up colors
 * set on the root: {@code -code-text} ({@code textPrimary}), {@code -code-muted}
 * ({@code textSecondary}, comments), {@code -code-keyword} ({@code primary}),
 * {@code -code-string} ({@code success}) and {@code -code-number} ({@code secondary}),
 * updated on every theme change. Tab inserts four spaces and Enter keeps the indentation
 * of the current line, adding four spaces after a line ending in an opening brace.
 */
public final class JavaCodeEditor extends Component {
    /**
     * First part of the token regex: comments, string/char literals and the opening of the
     * KEYWORD group with the Java keywords. {@link #tokenPattern} appends the custom
     * identifiers and closes the group, then adds NUMBER and MEMBER.
     */
    private static final String TOKEN_PREFIX =
            "(?<COMMENT>//[^\\n]*|(?s:/\\*.*?\\*/))"
                    + "|(?<STRING>\"(?:\\\\.|[^\"\\\\])*\"|'(?:\\\\.|[^'\\\\])*')"
                    + "|(?<KEYWORD>\\b(?:abstract|assert|boolean|break|byte|case|catch|char|class|const|continue|default|do|double|else|enum|extends|final|finally|float|for|if|implements|import|instanceof|int|interface|long|native|new|package|private|protected|public|record|return|short|static|strictfp|super|switch|synchronized|this|throw|throws|transient|try|var|void|volatile|while|yield|null|true|false";

    private final CodeArea area;
    // Replaced whenever the keyword state changes.
    private Pattern tokens;

    /**
     * Creates an editor with only the Java keywords highlighted.
     *
     * @param state  the source text, bound both ways; may be {@code null}
     * @param height fixed height in px, not scaled
     */
    public JavaCodeEditor(State<String> state, double height) {
        this(state, height, List.of());
    }

    /**
     * Highlights application-specific identifiers using the keyword color.
     *
     * @param state    the source text, bound both ways; may be {@code null}
     * @param height   fixed height in px, not scaled
     * @param keywords extra whole-word identifiers to highlight; may be {@code null}
     */
    public JavaCodeEditor(State<String> state, double height, Collection<String> keywords) {
        this(state, height, keywords, List.of());
    }

    /**
     * Also highlights members directly accessed on the specified identifiers.
     * For example, with root {@code api}, the {@code save} in {@code api.save()} gets
     * the keyword color.
     *
     * @param state       the source text, bound both ways; may be {@code null}
     * @param height      fixed height in px, not scaled
     * @param keywords    extra identifiers to highlight; copied once, not observed
     * @param memberRoots identifiers whose members are highlighted; may be {@code null}
     */
    public JavaCodeEditor(State<String> state, double height, Collection<String> keywords,
                          Collection<String> memberRoots) {
        this(state, height, State.of(keywords == null ? List.of() : new java.util.ArrayList<>(keywords)), memberRoots);
    }

    /**
     * Updates the highlighting when the project's identifiers change.
     * The height is applied as min, preferred and max height. Text edits update the state
     * and re-highlight the whole document; state changes replace the text only when it
     * differs, so the caret is not reset by the editor's own updates.
     *
     * @param state       the source text, bound both ways; may be {@code null}
     * @param height      fixed height in px, not scaled
     * @param keywords    extra identifiers, observed; must not be {@code null}
     * @param memberRoots identifiers whose members are highlighted; blank names are ignored
     */
    public JavaCodeEditor(State<String> state, double height, ReadableState<List<String>> keywords,
                          Collection<String> memberRoots) {
        super(new StackPane(), null);
        tokens = tokenPattern(keywords.get());
        var roots = memberRoots == null ? java.util.Set.<String>of()
                : memberRoots.stream().filter(rootName -> rootName != null && !rootName.isBlank())
                .collect(java.util.stream.Collectors.toUnmodifiableSet());
        StackPane root = (StackPane) getJavaFxNode();
        area = new CodeArea();
        area.getStyleClass().add("megalodonte-java-editor");
        area.getStylesheets().add(getClass().getResource("/java-code-editor.css").toExternalForm());
        area.setParagraphGraphicFactory(LineNumberFactory.get(area));
        area.setWrapText(false);
        root.getChildren().add(new VirtualizedScrollPane<>(area));
        root.setPrefHeight(height);
        root.setMinHeight(height);
        root.setMaxHeight(height);

        ThemeManager.state().subscribe(theme -> {
            if (theme == null) return;
            root.setStyle("-fx-background-color: " + theme.colors().surface() + ";"
                    + " -fx-border-color: " + theme.colors().border() + ";"
                    + " -fx-border-radius: 6; -fx-background-radius: 6; -fx-border-width: 1;"
                    + " -code-text: " + theme.colors().textPrimary() + ";"
                    + " -code-muted: " + theme.colors().textSecondary() + ";"
                    + " -code-keyword: " + theme.colors().primary() + ";"
                    + " -code-string: " + theme.colors().success() + ";"
                    + " -code-number: " + theme.colors().secondary() + ";");
        });

        area.addEventFilter(KeyEvent.KEY_PRESSED, event -> {
            if (event.getCode() == KeyCode.TAB) {
                area.replaceSelection("    ");
                event.consume();
            } else if (event.getCode() == KeyCode.ENTER) {
                String before = area.getText().substring(0, area.getCaretPosition());
                String line = before.substring(before.lastIndexOf('\n') + 1);
                String indent = line.substring(0, line.length() - line.stripLeading().length());
                if (line.stripTrailing().endsWith("{")) indent += "    ";
                area.replaceSelection("\n" + indent);
                event.consume();
            }
        });
        area.textProperty().addListener((ignored, oldText, value) -> {
            if (!value.isEmpty()) area.setStyleSpans(0, highlight(value, tokens, roots));
            if (state != null && !value.equals(state.get())) state.set(value);
        });
        if (state != null) {
            state.subscribe(value -> {
                String text = value == null ? "" : value;
                if (!area.getText().equals(text)) area.replaceText(text);
            });
        }
        keywords.subscribe(value -> {
            tokens = tokenPattern(value);
            String text = area.getText();
            if (!text.isEmpty()) area.setStyleSpans(0, highlight(text, tokens, roots));
        });
    }

    /**
     * Builds the token regex with the extra identifiers quoted and added to the keyword
     * alternatives (duplicates and blanks dropped). Groups: COMMENT, STRING, KEYWORD,
     * NUMBER (integers and decimals) and MEMBER (an identifier right after a dot, optional
     * whitespace allowed).
     *
     * @param keywords extra identifiers; may be {@code null}
     * @return the compiled pattern
     */
    static Pattern tokenPattern(Collection<String> keywords) {
        String custom = keywords == null ? "" : keywords.stream()
                .filter(word -> word != null && !word.isBlank())
                .distinct().map(word -> "|" + Pattern.quote(word))
                .collect(java.util.stream.Collectors.joining());
        return Pattern.compile(TOKEN_PREFIX + custom + ")\\b)|(?<NUMBER>\\b\\d+(?:\\.\\d+)?\\b)"
                + "|(?<MEMBER>(?<=\\.)\\s*\\p{javaJavaIdentifierStart}\\p{javaJavaIdentifierPart}*)");
    }

    /**
     * Converts the regex matches into RichTextFX style spans: {@code comment},
     * {@code string}, {@code keyword} or {@code number}; a MEMBER match is styled as
     * {@code keyword} only when its receiver is one of the roots, otherwise left plain.
     * Gaps between matches get no style class.
     *
     * @param text   the whole document
     * @param tokens the pattern from {@link #tokenPattern}
     * @param roots  identifiers whose members are highlighted
     * @return spans covering the whole text
     */
    static StyleSpans<Collection<String>> highlight(String text, Pattern tokens, java.util.Set<String> roots) {
        Matcher matcher = tokens.matcher(text);
        int end = 0;
        StyleSpansBuilder<Collection<String>> styles = new StyleSpansBuilder<>();
        while (matcher.find()) {
            styles.add(Collections.emptyList(), matcher.start() - end);
            String kind = matcher.group("COMMENT") != null ? "comment"
                    : matcher.group("STRING") != null ? "string"
                    : matcher.group("KEYWORD") != null ? "keyword"
                    : matcher.group("NUMBER") != null ? "number"
                    : isRootMember(text, matcher.start(), roots) ? "keyword" : null;
            styles.add(kind == null ? Collections.emptyList() : List.of(kind), matcher.end() - matcher.start());
            end = matcher.end();
        }
        styles.add(Collections.emptyList(), text.length() - end);
        return styles.create();
    }

    /**
     * Checks whether the member starting at {@code start} is accessed on one of the roots:
     * walks back over the dot and any whitespace, reads the identifier before it and looks
     * it up. Example: in {@code "api . save"} the member at {@code save} has receiver
     * {@code api}.
     *
     * @param text  the document
     * @param start index of the MEMBER match (may start with whitespace after the dot)
     * @param roots identifiers whose members are highlighted
     * @return {@code true} when the receiver is a root
     */
    private static boolean isRootMember(String text, int start, java.util.Set<String> roots) {
        int dot = start - 1;
        if (dot < 0 || text.charAt(dot) != '.') return false;
        int end = dot;
        while (end > 0 && Character.isWhitespace(text.charAt(end - 1))) end--;
        int begin = end;
        while (begin > 0 && Character.isJavaIdentifierPart(text.charAt(begin - 1))) begin--;
        return roots.contains(text.substring(begin, end));
    }
}
