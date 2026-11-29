package operation;

import java.util.List;

import model.Product;

/**
 * One page of products.
 */
public class ProductListResult {
    private final List<Product> products;
    private final int currentPage;
    private final int totalPages;

    /**
     * Constructs a page of products.
     *
     * @param products    products on this page
     * @param currentPage the page number
     * @param totalPages  the number of pages
     */
    public ProductListResult(List<Product> products, int currentPage,
                             int totalPages) {
        this.products = products;
        this.currentPage = currentPage;
        this.totalPages = totalPages;
    }

    /** Returns the products on this page. */
    public List<Product> getProducts() {
        return products;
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
