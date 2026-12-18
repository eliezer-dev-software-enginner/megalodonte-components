package megalodonte.components;

import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import megalodonte.base.components.Component;
import megalodonte.base.state.State;

import java.util.List;
import java.util.Objects;

/**
 * Accessible tab navigation with framework component pages.
 *
 * <p>Backed by a JavaFX {@link TabPane} with one non-closable {@link Tab} per page,
 * in list order. Every page's content is built up front and kept; switching tabs
 * only changes which node is displayed. The first tab is selected by default.</p>
 */
public final class Tabs extends Component {
    /**
     * One tab: its header text and its content.
     *
     * @param title   text of the tab header; not blank
     * @param content component shown when the tab is selected
     */
    public record Page(String title, Component content) {
        /**
         * Validates the page.
         *
         * @throws IllegalArgumentException if the title is blank
         * @throws NullPointerException     if the content is {@code null}
         */
        public Page {
            if (title == null || title.isBlank()) throw new IllegalArgumentException("Tab title must not be blank");
            Objects.requireNonNull(content, "content");
        }
    }

    private final TabPane control;

    /**
     * Creates the tabs and optionally binds the selected index both ways.
     *
     * <p>When {@code selected} is given, clicking a tab writes its zero-based index
     * to the state, and setting the state selects that tab. Values that are
     * {@code null} or outside {@code [0, pages.size())} are ignored: the current tab
     * stays selected and the state keeps the invalid value.</p>
     *
     * @param pages    tabs in display order; at least one
     * @param selected zero-based index of the selected tab, or {@code null} to leave
     *                 the selection unbound; changes must happen on the JavaFX
     *                 Application Thread
     * @throws NullPointerException     if {@code pages} is {@code null}
     * @throws IllegalArgumentException if {@code pages} is empty
     */
    public Tabs(List<Page> pages, State<Integer> selected) {
        super(new TabPane());
        Objects.requireNonNull(pages, "pages");
        if (pages.isEmpty()) throw new IllegalArgumentException("Tabs requires at least one page");
        control = (TabPane) node;
        for (Page page : pages) {
            var tab = new Tab(page.title(), page.content().getJavaFxNode());
            tab.setClosable(false);
            control.getTabs().add(tab);
        }
        if (selected != null) {
            control.getSelectionModel().selectedIndexProperty().addListener(
                    (ignored, oldValue, value) -> selected.set(value.intValue()));
            selected.subscribe(index -> {
                if (index != null && index >= 0 && index < pages.size()
                        && control.getSelectionModel().getSelectedIndex() != index) {
                    control.getSelectionModel().select(index);
                }
            });
        }
    }
}
