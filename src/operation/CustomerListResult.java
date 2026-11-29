package operation;

import java.util.List;

import model.Customer;

/**
 * One page of customers.
 */
public class CustomerListResult {
    private final List<Customer> customers;
    private final int currentPage;
    private final int totalPages;

    /**
     * Constructs a page of customers.
     *
     * @param customers   customers on this page
     * @param currentPage the page number
     * @param totalPages  the number of pages
     */
    public CustomerListResult(List<Customer> customers, int currentPage,
                              int totalPages) {
        this.customers = customers;
        this.currentPage = currentPage;
        this.totalPages = totalPages;
    }

    /** Returns the customers on this page. */
    public List<Customer> getCustomers() {
        return customers;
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
