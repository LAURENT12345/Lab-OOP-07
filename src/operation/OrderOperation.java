package operation;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;

import model.Order;
import model.Product;

/**
 * Operations related to orders. Follows the Singleton pattern.
 */
public class OrderOperation {
    private static final String ORDERS = "data/orders.txt";
    private static final int PAGE_SIZE = 10;
    private static final int TEST_CUSTOMERS = 10;
    private static final int MIN_TEST_ORDERS = 50;
    private static final int MAX_TEST_ORDERS = 200;
    private static final String TEST_PASSWORD = "test123";
    private static OrderOperation instance;

    private final Random random = new Random();

    private OrderOperation() {
    }

    /**
     * Returns the single instance of OrderOperation.
     *
     * @return the instance
     */
    public static OrderOperation getInstance() {
        if (instance == null) {
            instance = new OrderOperation();
        }
        return instance;
    }

    /**
     * Generates an order ID that is not used yet.
     *
     * @return an ID in the format o_5digits
     */
    public String generateUniqueOrderId() {
        return newOrderId(readOrderIds(DataFile.readLines(ORDERS)));
    }

    /**
     * Creates an order and saves it.
     *
     * @param customerId an existing customer
     * @param productId  an existing product
     * @param createTime DD-MM-YYYY_HH:MM:SS, or null for the current time
     * @return true if the order was saved
     */
    public boolean createAnOrder(String customerId, String productId,
                                 String createTime) {
        try {
            if (!isCustomerId(customerId)
                    || ProductOperation.getInstance().getProductById(productId) == null) {
                return false;
            }
            DateTimeFormatter format =
                    DateTimeFormatter.ofPattern(DataFile.TIME_PATTERN);
            String orderTime = createTime == null
                    ? LocalDateTime.now().format(format)
                    : LocalDateTime.parse(createTime, format).format(format);
            Order order = new Order(generateUniqueOrderId(), customerId,
                    productId, orderTime);
            List<String> lines = DataFile.readLines(ORDERS);
            lines.add(order.toString());
            DataFile.writeLines(ORDERS, lines);
            return true;
        } catch (DateTimeParseException | UncheckedIOException e) {
            return false;
        }
    }

    /**
     * Deletes an order by ID.
     *
     * @param orderId the order ID
     * @return true if deleted
     */
    public boolean deleteOrder(String orderId) {
        try {
            List<String> lines = DataFile.readLines(ORDERS);
            boolean removed = lines.removeIf(line ->
                    DataFile.getValue(line, "order_id").equals(orderId));
            if (removed) {
                DataFile.writeLines(ORDERS, lines);
            }
            return removed;
        } catch (UncheckedIOException e) {
            return false;
        }
    }

    /**
     * Returns one page of orders. A page number outside the valid range is
     * moved to the nearest valid page.
     *
     * @param customerId the customer ID, or null for the orders of everyone
     * @param pageNumber the requested page, starting at 1
     * @return the page of orders
     */
    public OrderListResult getOrderList(String customerId, int pageNumber) {
        List<Order> orders = new ArrayList<>();
        for (String line : DataFile.readLines(ORDERS)) {
            if (customerId == null
                    || DataFile.getValue(line, "user_id").equals(customerId)) {
                orders.add(new Order(DataFile.getValue(line, "order_id"),
                        DataFile.getValue(line, "user_id"),
                        DataFile.getValue(line, "pro_id"),
                        DataFile.getValue(line, "order_time")));
            }
        }
        int totalPages = Math.max(1, (orders.size() + PAGE_SIZE - 1) / PAGE_SIZE);
        int page = Math.min(Math.max(pageNumber, 1), totalPages);
        int start = (page - 1) * PAGE_SIZE;
        int end = Math.min(start + PAGE_SIZE, orders.size());
        return new OrderListResult(
                new ArrayList<>(orders.subList(start, end)), page, totalPages);
    }

    /**
     * Creates 10 customers with 50 to 200 random orders each, spread over the
     * months of last year. Nothing is created if there are no products.
     *
     * @throws UncheckedIOException if a file cannot be read or written
     */
    public void generateTestOrderData() {
        List<Product> products = readAllProducts();
        if (products.isEmpty()) {
            return;
        }
        List<String> lines = DataFile.readLines(ORDERS);
        Set<String> usedIds = readOrderIds(lines);
        for (int i = 0; i < TEST_CUSTOMERS; i++) {
            String customerId = createTestCustomer();
            int count = MIN_TEST_ORDERS
                    + random.nextInt(MAX_TEST_ORDERS - MIN_TEST_ORDERS + 1);
            for (int j = 0; j < count; j++) {
                String orderId = newOrderId(usedIds);
                usedIds.add(orderId);
                Product product = products.get(random.nextInt(products.size()));
                lines.add(new Order(orderId, customerId, product.getProId(),
                        randomTime()).toString());
            }
        }
        // Write once at the end instead of once for every order.
        DataFile.writeLines(ORDERS, lines);
    }

    /** Removes all orders from the orders file. */
    public void deleteAllOrders() {
        DataFile.writeLines(ORDERS, new ArrayList<>());
    }

    /** Collects the order IDs found in the lines. */
    private Set<String> readOrderIds(List<String> lines) {
        Set<String> ids = new HashSet<>();
        for (String line : lines) {
            ids.add(DataFile.getValue(line, "order_id"));
        }
        return ids;
    }

    /** Returns a random order ID that is not in the used set. */
    private String newOrderId(Set<String> usedIds) {
        String orderId;
        do {
            orderId = String.format("o_%05d", random.nextInt(100000));
        } while (usedIds.contains(orderId));
        return orderId;
    }

    /** Returns true if the ID belongs to a customer. */
    private boolean isCustomerId(String customerId) {
        for (String line : DataFile.readLines(DataFile.USERS)) {
            if (DataFile.getValue(line, "user_id").equals(customerId)
                    && DataFile.getValue(line, "user_role").equals("customer")) {
                return true;
            }
        }
        return false;
    }

    /** Reads every product, page by page. */
    private List<Product> readAllProducts() {
        ProductOperation operation = ProductOperation.getInstance();
        List<Product> products = new ArrayList<>();
        int totalPages = operation.getProductList(1).getTotalPages();
        for (int page = 1; page <= totalPages; page++) {
            products.addAll(operation.getProductList(page).getProducts());
        }
        return products;
    }

    /** Registers a customer with a random unused name and returns its ID. */
    private String createTestCustomer() {
        UserOperation users = UserOperation.getInstance();
        String userName;
        do {
            StringBuilder builder = new StringBuilder("test_");
            for (int i = 0; i < 5; i++) {
                builder.append((char) ('a' + random.nextInt(26)));
            }
            userName = builder.toString();
        } while (users.checkUsernameExist(userName));
        String mobile = String.format("04%08d", random.nextInt(100000000));
        if (!CustomerOperation.getInstance().registerCustomer(userName,
                TEST_PASSWORD, userName + "@example.com", mobile)) {
            throw new UncheckedIOException(
                    new IOException("Cannot save a test customer"));
        }
        return users.login(userName, TEST_PASSWORD).getUserId();
    }

    /** Returns a random time in last year, in the file format. */
    private String randomTime() {
        // Days stop at 28 so that every month is valid.
        LocalDateTime time = LocalDateTime.of(LocalDateTime.now().getYear() - 1,
                1 + random.nextInt(12), 1 + random.nextInt(28),
                random.nextInt(24), random.nextInt(60), random.nextInt(60));
        return time.format(DateTimeFormatter.ofPattern(DataFile.TIME_PATTERN));
    }
}
