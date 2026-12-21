package megalodonte.components;

import javafx.scene.Node;
import javafx.scene.control.Pagination;

import java.util.ArrayList;
import java.util.List;

/**
 * Splits the items of a {@link SimpleTable} into pages shown by a JavaFX
 * {@link Pagination} control.
 *
 * <p>The full list is kept here; the table only ever holds the items of the
 * current page. The same {@code TableView} node is returned for every page and
 * refilled when the user changes page. Not a {@code Component}: place
 * {@link #getJavaFxNode()} directly in a JavaFX layout.</p>
 *
 * @param <T> type of the table rows
 */
public class PaginatedTable<T> {
    private final SimpleTable<T> table;
    private final Pagination pagination;
    private final List<T> allItems = new ArrayList<>();
    private final int pageSize;

    /**
     * Wraps a table in a pagination control.
     *
     * <p>Until {@link #setItems(List)} is called the control keeps JavaFX's default
     * indeterminate page count and shows an empty table.</p>
     *
     * @param table    table that displays the current page; its items are replaced
     *                 on every page change
     * @param pageSize maximum rows per page; must be positive (not validated)
     */
    public PaginatedTable(SimpleTable<T> table, int pageSize) {
        this.table = table;
        this.pageSize = pageSize;
        this.pagination = new Pagination();
        pagination.setPageFactory(this::createPage);
    }

    /**
     * Replaces the full item list and goes back to the first page.
     *
     * <p>Page count is {@code ceil(size / pageSize)}, but at least 1 so an empty
     * list still shows one (empty) page: 45 items with 20 per page give 3 pages
     * (20 + 20 + 5).</p>
     *
     * @param items all rows, copied into this component
     */
    public void setItems(List<T> items) {
        allItems.clear();
        allItems.addAll(items);
        int pageCount = Math.max(1, (int) Math.ceil(allItems.size() / (double) pageSize));
        pagination.setPageCount(pageCount);
        pagination.setCurrentPageIndex(0);
    }

    /**
     * Page factory of the {@link Pagination}: refills the table with the items of
     * {@code pageIndex} and returns the shared table node.
     *
     * <p>The slice is {@code [pageIndex * pageSize, min(start + pageSize, size))}; for
     * page 2 (zero-based) with 20 per page and 45 items that is rows 40 to 44.</p>
     *
     * @param pageIndex zero-based page requested by the control
     * @return the table view showing that page
     */
    private Node createPage(int pageIndex) {
        int from = pageIndex * pageSize;
        int to = Math.min(from + pageSize, allItems.size());
        table.clear();
        allItems.subList(from, to).forEach(table::addItem);
        return table.getTableView();
    }

    /**
     * Returns the node to place in the scene graph.
     *
     * @return the {@link Pagination} control, which contains the table
     */
    public Node getJavaFxNode() {
        return pagination;
    }
}