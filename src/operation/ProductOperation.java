package operation;

import java.io.UncheckedIOException;
import java.util.ArrayList;
import java.util.List;

import model.Product;

/**
 * Operations related to products. Follows the Singleton pattern.
 */
public class ProductOperation {
    private static final String PRODUCTS = "data/products.txt";
    private static final String SOURCE = "data/source/product.txt";
    private static final int PAGE_SIZE = 10;
    private static ProductOperation instance;

    private ProductOperation() {
    }

    /**
     * Returns the single instance of ProductOperation.
     *
     * @return the instance
     */
    public static ProductOperation getInstance() {
        if (instance == null) {
            instance = new ProductOperation();
        }
        return instance;
    }

    /**
     * Reads the product source file and saves its products to
     * data/products.txt. Nothing changes if the source has no products.
     *
     * @throws UncheckedIOException if a file cannot be read or written
     */
    public void extractProductsFromFiles() {
        List<String> products = new ArrayList<>();
        for (String line : DataFile.readLines(SOURCE)) {
            if (!DataFile.getValue(line, "pro_id").isEmpty()) {
                products.add(parseProduct(line).toString());
            }
        }
        if (!products.isEmpty()) {
            DataFile.writeLines(PRODUCTS, products);
        }
    }

    /**
     * Returns one page of products. A page number outside the valid range
     * is moved to the nearest valid page.
     *
     * @param pageNumber the requested page, starting at 1
     * @return the page of products
     */
    public ProductListResult getProductList(int pageNumber) {
        List<String> lines = DataFile.readLines(PRODUCTS);
        int totalPages = Math.max(1, (lines.size() + PAGE_SIZE - 1) / PAGE_SIZE);
        int page = Math.min(Math.max(pageNumber, 1), totalPages);
        int start = (page - 1) * PAGE_SIZE;
        int end = Math.min(start + PAGE_SIZE, lines.size());
        List<Product> products = new ArrayList<>();
        for (String line : lines.subList(start, end)) {
            products.add(parseProduct(line));
        }
        return new ProductListResult(products, page, totalPages);
    }

    /**
     * Deletes a product by ID.
     *
     * @param productId the product ID
     * @return true if deleted
     */
    public boolean deleteProduct(String productId) {
        try {
            List<String> lines = DataFile.readLines(PRODUCTS);
            boolean removed = lines.removeIf(line ->
                    DataFile.getValue(line, "pro_id").equals(productId));
            if (removed) {
                DataFile.writeLines(PRODUCTS, lines);
            }
            return removed;
        } catch (UncheckedIOException e) {
            return false;
        }
    }

    /**
     * Finds products whose name contains the keyword, ignoring case.
     *
     * @param keyword the search keyword
     * @return the matching products, empty if none or the keyword is blank
     */
    public List<Product> getProductListByKeyword(String keyword) {
        List<Product> matches = new ArrayList<>();
        if (keyword == null || keyword.isBlank()) {
            return matches;
        }
        String target = keyword.toLowerCase();
        for (String line : DataFile.readLines(PRODUCTS)) {
            if (DataFile.getValue(line, "pro_name").toLowerCase().contains(target)) {
                matches.add(parseProduct(line));
            }
        }
        return matches;
    }

    /**
     * Finds one product by ID.
     *
     * @param productId the product ID
     * @return the product, or null if not found
     */
    public Product getProductById(String productId) {
        for (String line : DataFile.readLines(PRODUCTS)) {
            if (DataFile.getValue(line, "pro_id").equals(productId)) {
                return parseProduct(line);
            }
        }
        return null;
    }

    /** Removes all products from the products file. */
    public void deleteAllProducts() {
        DataFile.writeLines(PRODUCTS, new ArrayList<>());
    }

    /** Converts one line of the products file into a Product. */
    private Product parseProduct(String line) {
        return new Product(DataFile.getValue(line, "pro_id"),
                DataFile.getValue(line, "pro_model"),
                DataFile.getValue(line, "pro_category"),
                DataFile.getValue(line, "pro_name"),
                parseNumber(DataFile.getValue(line, "pro_current_price")),
                parseNumber(DataFile.getValue(line, "pro_raw_price")),
                parseNumber(DataFile.getValue(line, "pro_discount")),
                (int) parseNumber(DataFile.getValue(line, "pro_likes_count")));
    }

    /** Converts text to a number, using 0 if the text is not a number. */
    private double parseNumber(String text) {
        try {
            return Double.parseDouble(text);
        } catch (NumberFormatException e) {
            return 0;
        }
    }
}
