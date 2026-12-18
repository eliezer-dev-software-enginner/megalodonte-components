package megalodonte.components;

import javafx.geometry.Insets;
import javafx.scene.control.Label;
import javafx.scene.image.ImageView;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import megalodonte.base.components.Component;
import megalodonte.components.v2.HorizontalScroll;
import java.util.List;
import java.util.Locale;
import java.util.function.IntConsumer;

/**
 * Scene timeline; data and selection are supplied by the caller.
 * <p>
 * A horizontally scrolling row of cards, one per scene, each showing the time
 * range ({@code "0.0s → 4.0s"}), a thumbnail and {@code "number · label"}. Card
 * width grows with the scene duration at 25 px per second, between 150 and
 * 280 px: 4 s gives 150 px, 8 s gives 200 px, 12 s or more gives 280 px.
 * Clicking a card, or pressing Enter/Space on a focused one, reports its index
 * through {@link #onSelect(IntConsumer)}; the caller then calls
 * {@link #select(int)}, which highlights it. Colors are fixed light-blue
 * tones, not theme colors. Use it on the JavaFX Application Thread.
 * </p>
 */
public final class ImageSequence extends Component implements AutoCloseable {
    /**
     * One scene.
     *
     * @param duration length in seconds; scenes are laid end to end, so start times are cumulative
     * @param source   file-system path of the thumbnail image; missing files show no thumbnail
     * @param label    scene name shown under the thumbnail
     */
    public record Item(double duration, String source, String label) {}
    private final HBox cards;
    private final HorizontalScroll scroll;
    private List<Item> items = List.of();
    /** Highlighted index, reapplied after the items change; -1 for none. */
    private int selected = -1;
    private IntConsumer onSelect = index -> {};

    /**
     * Card row and the scroll wrapping it, built before {@code super(...)} so
     * the scroll's node can be passed to the superclass constructor.
     *
     * @param cards  row that holds one card per scene
     * @param scroll horizontal scroll around {@code cards}
     */
    private record Parts(HBox cards, HorizontalScroll scroll) {}
    /**
     * Builds the card row (8 px apart) and its horizontal scroll.
     *
     * @return the two parts, not yet configured further
     */
    private static Parts create() {
        var cards = new HBox(8);
        return new Parts(cards, new HorizontalScroll(Component.CreateFromJavaFxNode(cards)));
    }
    /** Creates an empty timeline. */
    public ImageSequence() { this(create()); }
    /**
     * Uses the scroll as the root node and pads the card row by 12 px.
     *
     * @param parts card row and scroll created by {@link #create()}
     */
    private ImageSequence(Parts parts) {
        super(parts.scroll().getJavaFxNode());
        cards = parts.cards(); scroll = parts.scroll();
        cards.setPadding(new Insets(12));
    }

    /**
     * Replaces the scenes, keeping the current highlight index.
     * <p>
     * When the count and every source are unchanged (for example after a
     * duration or label edit), the existing cards are updated in place: times,
     * labels and widths change but thumbnails are not reloaded. Otherwise all cards are rebuilt and thumbnails are
     * loaded synchronously, downscaled to 200 x 90 px and shown at up to
     * 120 x 65 px. In both cases the highlighted card is scrolled into
     * view again. The selection callback is not called.
     * </p>
     *
     * @param items scenes in playback order, copied
     * @throws NullPointerException when {@code items} or one of its elements is {@code null}
     */
    public void setItems(List<Item> items) {
        var nextItems = List.copyOf(items);
        if (nextItems.size() == this.items.size() && cards.getChildren().size() == nextItems.size()) {
            boolean sameSources = true;
            for (int i=0;i<nextItems.size();i++) if (!java.util.Objects.equals(this.items.get(i).source(), nextItems.get(i).source())) { sameSources=false;break; }
            if (sameSources) {
                this.items=nextItems;
                double start=0; // running start time in seconds
                for(int i=0;i<nextItems.size();i++) {
                    var item=nextItems.get(i);var card=(VBox)cards.getChildren().get(i);
                    ((Label)card.getChildren().getFirst()).setText(String.format(Locale.ROOT,"%.1fs → %.1fs",start,start+item.duration()));
                    var label=(Label)card.getChildren().getLast();label.setText((i+1)+" · "+item.label());card.setAccessibleText(label.getText());
                    card.setPrefWidth(Math.max(150,Math.min(280,item.duration()*25)));start+=item.duration();
                }
                scroll.refresh();select(selected);return;
            }
        }
        this.items = nextItems;
        cards.getChildren().clear();
        double start = 0;
        for (int i = 0; i < items.size(); i++) {
            Item item = items.get(i); int index = i;
            var thumb = new ImageView(LocalImages.load(item.source(), 200, 90));
            thumb.setFitWidth(120); thumb.setFitHeight(65); thumb.setPreserveRatio(true);
            var label = new Label((i + 1) + " · " + item.label()); label.setWrapText(true); label.setMaxWidth(130);
            var card = new VBox(6, new Label(String.format(Locale.ROOT, "%.1fs → %.1fs", start, start + item.duration())), thumb, label);
            card.setPadding(new Insets(8)); card.setPrefWidth(Math.max(150, Math.min(280, item.duration() * 25))); card.setMinWidth(150);
            card.setFocusTraversable(true); card.setAccessibleText(label.getText());
            card.setOnMouseClicked(event -> onSelect.accept(index));
            card.setOnKeyPressed(event -> { if (event.getCode() == KeyCode.ENTER || event.getCode() == KeyCode.SPACE) { onSelect.accept(index); event.consume(); } });
            cards.getChildren().add(card); start += item.duration();
        }
        scroll.refresh(); select(selected);
    }

    /**
     * Scrolls horizontally to an absolute offset, for example to follow playback.
     *
     * @param pixels offset from the left of the row, in px; clamped to the scrollable range
     */
    public void scrollTo(double pixels) { scroll.scrollTo(pixels); }
    /**
     * Returns the current horizontal scroll offset.
     *
     * @return offset from the left of the row, in px
     */
    public double getScrollX() { return scroll.getScrollX(); }

    /**
     * Returns how many scenes are shown.
     *
     * @return the number of items from the last {@link #setItems(List)}
     */
    public int itemCount() { return items.size(); }

    /**
     * Sets the action run when the user clicks a card or presses Enter/Space on
     * it, replacing the previous one. The card is not highlighted automatically.
     *
     * @param handler receives the card index; must not be {@code null}
     */
    public void onSelect(IntConsumer handler) { onSelect = handler; }
    /**
     * Highlights one card and scrolls it into view, without calling the
     * selection callback. The index is remembered and reapplied after
     * {@link #setItems(List)}.
     *
     * @param index card to highlight; an index outside the list removes the highlight
     */
    public void select(int index) {
        selected = index;
        for (int i = 0; i < cards.getChildren().size(); i++) cards.getChildren().get(i).setStyle(
            "-fx-background-color: " + (index == i ? "#c7ddff" : "#e5eaf2") + "; -fx-border-color: " + (index == i ? "#367bef" : "#bcc6d5") + "; -fx-border-radius: 6; -fx-background-radius: 6;");
        if (index >= 0 && index < cards.getChildren().size()) scroll.reveal(cards.getChildren().get(index));
    }
    /** Removes every card and drops the selection callback; the timeline is not meant to be reused. */
    @Override public void close() { cards.getChildren().clear(); onSelect = index -> {}; }
}
