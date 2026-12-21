package megalodonte.components;

import javafx.geometry.Insets;
import javafx.scene.control.Label;
import javafx.scene.control.Tooltip;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.Pane;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import megalodonte.base.components.Component;
import megalodonte.components.v2.HorizontalScroll;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.function.IntConsumer;

/**
 * Audio timeline with overlapping clips in separate lanes.
 *
 * <p>Each {@link Item} becomes a focusable card (time range, volume and label)
 * positioned absolutely on a {@link Pane} that scrolls horizontally inside a
 * {@link HorizontalScroll}. The time scale is fixed at 24 px per second; a clip
 * that would overlap an earlier one is moved to the next free row, and the control
 * grows vertically to fit all rows. Cards are re-created on every
 * {@link #setItems(List)}. Labels are in Portuguese and card colors are fixed
 * (not taken from the theme).</p>
 */
public final class SoundSequence extends Component implements AutoCloseable {
    /**
     * One sound clip placed on the timeline.
     *
     * @param start    start time in seconds from the beginning of the video
     * @param duration length in seconds
     * @param volume   gain as a fraction, shown as a percentage (1.0 is 100%)
     * @param label    name shown on the card
     */
    public record Item(double start, double duration, double volume, String label) {}
    /**
     * Nodes created before the {@code super} call, which cannot reference fields.
     *
     * @param lane   pane holding the cards and time ticks
     * @param scroll horizontal scroll wrapping {@code lane}
     */
    private record Parts(Pane lane, HorizontalScroll scroll) {}
    /**
     * Builds the lane (at least 110 px tall) and its horizontal scroll.
     *
     * @return the parts used by the private constructor
     */
    private static Parts create() {
        var lane = new Pane(); lane.setMinHeight(110);
        return new Parts(lane, new HorizontalScroll(Component.CreateFromJavaFxNode(lane)));
    }
    private final Pane lane;
    private final HorizontalScroll scroll;
    private int selected = -1;
    private double minimumHeight = 170;
    private IntConsumer onSelect = index -> {};

    /** Creates an empty timeline; call {@link #setItems(List)} to fill it. */
    public SoundSequence() { this(create()); }
    /**
     * Uses the scroll node as this component's node and keeps the parts.
     *
     * @param parts nodes created by {@link #create()}
     */
    private SoundSequence(Parts parts) {
        super(parts.scroll().getJavaFxNode());
        lane = parts.lane(); scroll = parts.scroll();
    }
    /**
     * Counts the clip cards currently on the lane; time ticks and the empty-state
     * message are not counted (only cards carry their index as user data).
     *
     * @return number of clips rendered by the last {@link #setItems(List)}
     */
    public long itemCount() { return lane.getChildren().stream().filter(item -> item.getUserData() instanceof Integer).count(); }
    /**
     * Returns the minimum height computed by the last {@link #setItems(List)}.
     *
     * @return the scroll's minimum height in px
     */
    public double viewportMinimumHeight() { return ((Region) scroll.getJavaFxNode()).getMinHeight(); }

    /**
     * Sets the minimum control height (170 px by default). It is applied by the next
     * {@link #setItems(List)}, not immediately.
     *
     * @param value minimum height in px
     */
    public void setMinimumHeight(double value) { minimumHeight = value; }
    /**
     * Registers the callback invoked when the user clicks a card or presses Enter or
     * Space on a focused card. Replaces the previous callback; it is not called by
     * {@link #select(int)}.
     *
     * @param handler receives the zero-based index of the chosen item
     */
    public void onSelect(IntConsumer handler) { onSelect = handler; }
    /**
     * Rebuilds the timeline for {@code items}.
     *
     * <p>Geometry, all in px: a clip starts at {@code x = 12 + start * 24} and is
     * {@code max(100, duration * 24)} wide, so short clips stay readable. Rows are
     * assigned first-fit: {@code ends} keeps, per row, the right edge of its last
     * clip plus a 4 px gap, and a clip goes into the first row whose end is not
     * after its {@code x}. Row {@code r} is drawn at {@code y = 26 + r * 66} with
     * 60 px cards, leaving 26 px for the second ticks above. Example: clips at 0 s
     * (5 s long) and 2 s go to rows 0 and 1, because the first one occupies
     * x = 12 to 132 (row end 136 with the gap) and the second starts at x = 60.</p>
     *
     * <p>The lane is at least 600 px wide, or as wide as the last clip plus 12 px; a
     * tick label is placed every 10 s across that width. The control height is
     * {@code max(minimumHeight, 50 + rows * 66)}; the lane gets 14 px less to leave
     * room for the horizontal scroll track. The current selection index is then
     * re-applied (and revealed) on the new cards.</p>
     *
     * @param items clips in display order; their indexes are passed to the
     *              {@link #onSelect(IntConsumer)} callback
     */
    public void setItems(List<Item> items) {
        lane.getChildren().clear();
        var ends = new ArrayList<Double>(); double width = 600;
        for (int i = 0; i < items.size(); i++) {
            var item = items.get(i); int index = i;
            double x = 12 + item.start() * 24, w = Math.max(100, item.duration() * 24); int row = 0;
            while (row < ends.size() && ends.get(row) > x) row++;
            if (row == ends.size()) ends.add(0.0); ends.set(row, x + w + 4);
            var label = new Label(item.label()); label.setMaxWidth(w - 12);
            var time = new Label(String.format(Locale.ROOT, "%.1fs → %.1fs · %.0f%%", item.start(), item.start() + item.duration(), item.volume() * 100));
            var card = new VBox(4, time, label); card.setPadding(new Insets(6)); card.setManaged(false);
            card.resizeRelocate(x, 26 + row * 66, w, 60); card.setUserData(index);
            card.setFocusTraversable(true); card.setAccessibleText(label.getText() + " " + time.getText());
            Tooltip.install(card, new Tooltip(label.getText() + "\n" + time.getText()));
            card.setOnMouseClicked(event -> onSelect.accept(index));
            card.setOnKeyPressed(event -> { if (event.getCode() == KeyCode.ENTER || event.getCode() == KeyCode.SPACE) { onSelect.accept(index); event.consume(); } });
            lane.getChildren().add(card); width = Math.max(width, x + w + 12);
        }
        for (int second = 0; second * 24 < width; second += 10) {
            var tick = new Label(second + "s"); tick.setManaged(false); tick.resizeRelocate(12 + second * 24, 2, 60, 20); lane.getChildren().add(tick);
        }
        if (items.isEmpty()) { var empty = new Label("Adicione sons para posicioná-los no vídeo"); empty.relocate(12, 32); lane.getChildren().add(empty); }
        double height = Math.max(minimumHeight, 50 + ends.size() * 66);
        lane.setPrefSize(width, height - 14);
        ((Region) scroll.getJavaFxNode()).setMinHeight(height);
        ((Region) scroll.getJavaFxNode()).setPrefHeight(height);
        scroll.refresh(); select(selected);
    }
    /**
     * Highlights the card at {@code index}, resets the others to the normal color and
     * scrolls horizontally until the selected card is visible. Does not call the
     * {@link #onSelect(IntConsumer)} callback.
     *
     * @param index zero-based item index; {@code -1} or an index without card clears
     *              the highlight
     */
    public void select(int index) {
        selected = index;
        for (var item : lane.getChildren()) if (item.getUserData() instanceof Integer current)
            item.setStyle("-fx-background-color: " + (index == current ? "#a6e5dc" : "#d7eee9") + "; -fx-border-color: #368c80; -fx-background-radius: 5; -fx-border-radius: 5;");
        for (var item : lane.getChildren()) if (Integer.valueOf(index).equals(item.getUserData())) scroll.reveal(item);
    }
    /**
     * Removes all cards and drops the selection callback so the closed timeline no
     * longer holds references to the caller. The selected index is kept.
     */
    @Override public void close() { lane.getChildren().clear(); onSelect = index -> {}; }
}
