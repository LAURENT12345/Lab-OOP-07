package operation;

import java.util.List;

import model.Order;

/**
 * One page of orders.
 */
public class OrderListResult {
    private final List<Order> orders;
    private final int currentPage;
    private final int totalPages;

    /**
     * Constructs a page of orders.
     *
     * @param orders      orders on this page
     * @param currentPage the page number
     * @param totalPages  the number of pages
     */
    public OrderListResult(List<Order> orders, int currentPage, int totalPages) {
        this.orders = orders;
        this.currentPage = currentPage;
        this.totalPages = totalPages;
    }

    /** Returns the orders on this page. */
    public List<Order> getOrders() {
        return orders;
    }

    /** Returns the page number. */
    public int getCurrentPage() {
        return currentPage;
    }

    /** Returns the number of pages. */
    public int getTotalPages() {
        return totalPages;
    }
}
