package operation;

import java.io.UncheckedIOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javafx.scene.chart.BarChart;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.PieChart;
import javafx.scene.chart.ScatterChart;
import javafx.scene.chart.XYChart;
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

    /** Saves a bar chart of the number of products per category, descending. */
    public void generateCategoryFigure() {
        Map<String, Integer> counts = new HashMap<>();
        for (Product product : readAllProducts()) {
            counts.merge(product.getProCategory(), 1, Integer::sum);
        }
        List<Map.Entry<String, Integer>> entries = new ArrayList<>(counts.entrySet());
        entries.sort(Map.Entry.<String, Integer>comparingByValue().reversed());
        // Counts are whole numbers, so the axis steps by one.
        int highest = entries.isEmpty() ? 0 : entries.get(0).getValue();
        FigureSaver.save(() -> {
            BarChart<String, Number> chart = FigureSaver.barChart(
                    "Products per category", "Category", "Number of products",
                    toSeries(entries));
            NumberAxis yAxis = (NumberAxis) chart.getYAxis();
            yAxis.setAutoRanging(false);
            yAxis.setUpperBound(highest + 1);
            yAxis.setTickUnit(Math.max(1, Math.ceil(highest / 10.0)));
            yAxis.setMinorTickVisible(false);
            return chart;
        }, "category.png");
    }

    /**
     * Saves a pie chart of discounts below 30, from 30 to 60 and above 60.
     */
    public void generateDiscountFigure() {
        int low = 0;
        int middle = 0;
        int high = 0;
        for (Product product : readAllProducts()) {
            if (product.getProDiscount() < 30) {
                low++;
            } else if (product.getProDiscount() <= 60) {
                middle++;
            } else {
                high++;
            }
        }
        String title = String.format("Discounts (below 30: %d, 30 to 60: %d, "
                + "above 60: %d)", low, middle, high);
        List<PieChart.Data> slices = new ArrayList<>();
        addSlice(slices, "Below 30", low);
        addSlice(slices, "30 to 60", middle);
        addSlice(slices, "Above 60", high);
        FigureSaver.save(() -> {
            PieChart chart = new PieChart();
            chart.setTitle(title);
            chart.getData().addAll(slices);
            return chart;
        }, "discount.png");
    }

    /** Saves a bar chart of the total likes per category, ascending. */
    public void generateLikesCountFigure() {
        Map<String, Integer> likes = new HashMap<>();
        for (Product product : readAllProducts()) {
            likes.merge(product.getProCategory(), product.getProLikesCount(),
                    Integer::sum);
        }
        List<Map.Entry<String, Integer>> entries = new ArrayList<>(likes.entrySet());
        entries.sort(Map.Entry.comparingByValue());
        FigureSaver.save(() -> FigureSaver.barChart("Likes per category",
                "Category", "Total likes", toSeries(entries)),
                "likes_count.png");
    }

    /** Saves a scatter chart of likes against discount for all products. */
    public void generateDiscountLikesCountFigure() {
        List<Product> products = readAllProducts();
        FigureSaver.save(() -> {
            NumberAxis xAxis = new NumberAxis();
            xAxis.setLabel("Discount (%)");
            NumberAxis yAxis = new NumberAxis();
            yAxis.setLabel("Likes");
            XYChart.Series<Number, Number> series = new XYChart.Series<>();
            for (Product product : products) {
                series.getData().add(new XYChart.Data<>(product.getProDiscount(),
                        product.getProLikesCount()));
            }
            ScatterChart<Number, Number> chart = new ScatterChart<>(xAxis, yAxis);
            chart.setTitle("Discount and likes");
            chart.setLegendVisible(false);
            chart.getData().add(series);
            return chart;
        }, "discount_likes_count.png");
    }

    /** Removes all products from the products file. */
    public void deleteAllProducts() {
        DataFile.writeLines(PRODUCTS, new ArrayList<>());
    }

    /** Reads every product from the products file. */
    List<Product> readAllProducts() {
        List<Product> products = new ArrayList<>();
        for (String line : DataFile.readLines(PRODUCTS)) {
            products.add(parseProduct(line));
        }
        return products;
    }

    /** Turns category totals into a chart series, keeping their order. */
    private XYChart.Series<String, Number> toSeries(
            List<Map.Entry<String, Integer>> entries) {
        XYChart.Series<String, Number> series = new XYChart.Series<>();
        for (Map.Entry<String, Integer> entry : entries) {
            series.getData().add(
                    new XYChart.Data<>(entry.getKey(), entry.getValue()));
        }
        return series;
    }

    /** Adds a pie slice unless it is empty. */
    private void addSlice(List<PieChart.Data> slices, String name, int count) {
        if (count > 0) {
            slices.add(new PieChart.Data(name, count));
        }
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
