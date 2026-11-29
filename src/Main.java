import java.io.UncheckedIOException;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.function.IntUnaryOperator;

import javafx.application.Platform;
import model.Customer;
import model.Product;
import model.User;
import operation.AdminOperation;
import operation.CustomerListResult;
import operation.CustomerOperation;
import operation.OrderListResult;
import operation.OrderOperation;
import operation.ProductListResult;
import operation.ProductOperation;
import operation.UserOperation;
import ui.IOInterface;

/**
 * Entry point and control logic of the e-commerce system.
 */
public class Main {
    private static final int PAGE_SIZE = 10;
    private static final int INPUT_SIZE = 5;

    private static final IOInterface IO = IOInterface.getInstance();
    private static final UserOperation USERS = UserOperation.getInstance();
    private static final CustomerOperation CUSTOMERS =
            CustomerOperation.getInstance();
    private static final ProductOperation PRODUCTS = ProductOperation.getInstance();
    private static final OrderOperation ORDERS = OrderOperation.getInstance();

    /**
     * Prepares the data and runs the login menu until the user quits.
     *
     * @param args not used
     */
    public static void main(String[] args) {
        try {
            AdminOperation.getInstance().registerAdmin();
            loadProductsIfEmpty();
        } catch (UncheckedIOException e) {
            IO.printErrorMessage("Startup", e.getMessage());
        }
        boolean running = true;
        while (running) {
            IO.mainMenu();
            String[] input = IO.getUserInput("Enter command:", INPUT_SIZE);
            try {
                switch (input[0]) {
                    case "1" -> login(input[1], input[2]);
                    case "2" -> register(input);
                    case "3" -> running = false;
                    default -> IO.printErrorMessage("Main menu",
                            "Please enter 1, 2 or 3.");
                }
            } catch (UncheckedIOException e) {
                IO.printErrorMessage("Main menu", e.getMessage());
            }
        }
        IO.printMessage("Goodbye!");
        // Stops the JavaFX thread that was started to draw figures.
        Platform.exit();
    }

    /** Extracts the products from the source file if there are none. */
    private static void loadProductsIfEmpty() {
        if (PRODUCTS.getProductList(1).getProducts().isEmpty()) {
            PRODUCTS.extractProductsFromFiles();
        }
    }

    /** Logs in and opens the menu that matches the user's role. */
    private static void login(String userName, String password) {
        if (userName.isEmpty() || password.isEmpty()) {
            IO.printErrorMessage("Login", "Use: 1 <username> <password>");
            return;
        }
        User user = USERS.login(userName, password);
        if (user == null) {
            IO.printErrorMessage("Login", "Wrong username or password.");
        } else if (user instanceof Customer customer) {
            IO.printMessage("Welcome, " + customer.getUserName() + "!");
            runCustomerMenu(customer);
        } else {
            IO.printMessage("Welcome, " + user.getUserName() + "!");
            runAdminMenu();
        }
    }

    /** Registers a customer from the arguments after the command number. */
    private static void register(String[] input) {
        String userName = input[1];
        String password = input[2];
        String email = input[3];
        String mobile = input[4];
        String problem = null;
        if (mobile.isEmpty()) {
            problem = "Use: 2 <username> <password> <email> <mobile>";
        } else if (!USERS.validateUsername(userName)) {
            problem = "Username needs at least 5 letters or underscores.";
        } else if (USERS.checkUsernameExist(userName)) {
            problem = "This username is already taken.";
        } else if (!USERS.validatePassword(password)) {
            problem = "Password needs at least 5 characters, "
                    + "with a letter and a number.";
        } else if (!CUSTOMERS.validateEmail(email)) {
            problem = "Email must look like name@domain.com.";
        } else if (!CUSTOMERS.validateMobile(mobile)) {
            problem = "Mobile needs 10 digits starting with 04 or 03.";
        }
        if (problem != null) {
            IO.printErrorMessage("Register", problem);
        } else if (CUSTOMERS.registerCustomer(userName, password, email, mobile)) {
            IO.printMessage("Customer " + userName + " registered.");
        } else {
            IO.printErrorMessage("Register", "The customer could not be saved.");
        }
    }

    /** Runs the admin menu until logout. */
    private static void runAdminMenu() {
        boolean loggedIn = true;
        while (loggedIn) {
            IO.adminMenu();
            String[] input = IO.getUserInput("Enter command:", INPUT_SIZE);
            try {
                switch (input[0]) {
                    case "1" -> browse(Main::showProducts);
                    case "2" -> register(input);
                    case "3" -> browse(Main::showCustomers);
                    case "4" -> browse(page -> showOrders("admin", null, page));
                    case "5" -> generateTestData();
                    case "6" -> generateAllFigures();
                    case "7" -> deleteAllData();
                    case "8" -> loggedIn = false;
                    case "9" -> deleteRecord(input[1]);
                    default -> IO.printErrorMessage("Admin menu",
                            "Please enter a number from 1 to 9.");
                }
            } catch (UncheckedIOException e) {
                IO.printErrorMessage("Admin menu", e.getMessage());
            }
        }
        IO.printMessage("Logged out.");
    }

    /** Runs the customer menu until logout. */
    private static void runCustomerMenu(Customer customer) {
        boolean loggedIn = true;
        while (loggedIn) {
            IO.customerMenu();
            String[] input = IO.getUserInput("Enter command:", INPUT_SIZE);
            try {
                switch (input[0]) {
                    case "1" -> IO.printObject(customer);
                    case "2" -> updateProfile(customer, input[1], input[2]);
                    case "3" -> showProductMenu(String.join(" ",
                            Arrays.copyOfRange(input, 1, input.length)).trim());
                    case "4" -> browse(page -> showOrders("customer",
                            customer.getUserId(), page));
                    case "5" -> generateConsumptionFigure(customer);
                    case "6" -> loggedIn = false;
                    case "7" -> buyProduct(customer, input[1]);
                    default -> IO.printErrorMessage("Customer menu",
                            "Please enter a number from 1 to 7.");
                }
            } catch (UncheckedIOException e) {
                IO.printErrorMessage("Customer menu", e.getMessage());
            }
        }
        IO.printMessage("Logged out.");
    }

    /**
     * Lets the user move between pages. The function shows the requested page
     * and returns the page that was actually shown.
     */
    private static void browse(IntUnaryOperator showPage) {
        int page = 1;
        while (true) {
            page = showPage.applyAsInt(page);
            String choice = IO.getUserInput(
                    "n = next, p = previous, page number, b = back:", 1)[0]
                    .toLowerCase(Locale.ROOT);
            if (choice.equals("b")) {
                return;
            } else if (choice.equals("n")) {
                page++;
            } else if (choice.equals("p")) {
                page--;
            } else if (choice.matches("[0-9]{1,6}")) {
                page = Integer.parseInt(choice);
            } else {
                IO.printErrorMessage("Page", "Unknown choice.");
            }
        }
    }

    /** Shows one page of products and returns its number. */
    private static int showProducts(int page) {
        ProductListResult result = PRODUCTS.getProductList(page);
        IO.showList("", "Product", result.getProducts(),
                result.getCurrentPage(), result.getTotalPages());
        return result.getCurrentPage();
    }

    /** Shows one page of customers and returns its number. */
    private static int showCustomers(int page) {
        CustomerListResult result = CUSTOMERS.getCustomerList(page);
        IO.showList("admin", "Customer", result.getCustomers(),
                result.getCurrentPage(), result.getTotalPages());
        return result.getCurrentPage();
    }

    /** Shows one page of orders and returns its number. */
    private static int showOrders(String role, String customerId, int page) {
        OrderListResult result = ORDERS.getOrderList(customerId, page);
        IO.showList(role, "Order", result.getOrders(),
                result.getCurrentPage(), result.getTotalPages());
        return result.getCurrentPage();
    }

    /** Shows all products, or only those matching a keyword. */
    private static void showProductMenu(String keyword) {
        if (keyword.isEmpty()) {
            browse(Main::showProducts);
            return;
        }
        List<Product> matches = PRODUCTS.getProductListByKeyword(keyword);
        if (matches.isEmpty()) {
            IO.printMessage("No product name contains \"" + keyword + "\".");
            return;
        }
        int totalPages = (matches.size() + PAGE_SIZE - 1) / PAGE_SIZE;
        browse(page -> {
            int current = Math.min(Math.max(page, 1), totalPages);
            int start = (current - 1) * PAGE_SIZE;
            int end = Math.min(start + PAGE_SIZE, matches.size());
            IO.showList("customer", "Product", matches.subList(start, end),
                    current, totalPages);
            return current;
        });
    }

    /** Updates one profile attribute and reports the result. */
    private static void updateProfile(Customer customer, String attribute,
                                      String value) {
        if (CUSTOMERS.updateProfile(attribute, value, customer)) {
            IO.printMessage("Profile updated.");
        } else {
            IO.printErrorMessage("Update profile", "Check the attribute name and "
                    + "value. Username: 5+ letters or _, not taken. Password: 5+ "
                    + "characters with a letter and a number. Email: "
                    + "name@domain.com. Mobile: 10 digits starting 04 or 03.");
        }
    }

    /** Orders one product for the customer. */
    private static void buyProduct(Customer customer, String productId) {
        if (ORDERS.createAnOrder(customer.getUserId(), productId, null)) {
            IO.printMessage("You bought "
                    + PRODUCTS.getProductById(productId).getProName() + ".");
        } else {
            IO.printErrorMessage("Buy product",
                    "Use: 7 <product ID> with an existing ID, such as p001.");
        }
    }

    /** Creates test customers and orders. */
    private static void generateTestData() {
        loadProductsIfEmpty();
        if (PRODUCTS.getProductList(1).getProducts().isEmpty()) {
            IO.printErrorMessage("Test data",
                    "No products. Check data/source/product.txt.");
            return;
        }
        ORDERS.generateTestOrderData();
        IO.printMessage("Created 10 customers (password: test123) with orders.");
    }

    /** Deletes customers, products and orders after confirmation. */
    private static void deleteAllData() {
        String answer = IO.getUserInput(
                "Delete all customers, products and orders? (yes/no):", 1)[0];
        if (!answer.equalsIgnoreCase("yes")) {
            IO.printMessage("Nothing was deleted.");
            return;
        }
        CUSTOMERS.deleteAllCustomers();
        PRODUCTS.deleteAllProducts();
        ORDERS.deleteAllOrders();
        IO.printMessage("All data deleted.");
    }

    /** Creates every statistical figure for the admin. */
    private static void generateAllFigures() {
        if (PRODUCTS.getProductList(1).getProducts().isEmpty()) {
            IO.printErrorMessage("Figures",
                    "There are no products. Choose 5 to generate test data.");
            return;
        }
        IO.printMessage("Creating figures, please wait...");
        PRODUCTS.generateCategoryFigure();
        PRODUCTS.generateDiscountFigure();
        PRODUCTS.generateLikesCountFigure();
        PRODUCTS.generateDiscountLikesCountFigure();
        if (ORDERS.getOrderList(null, 1).getOrders().isEmpty()) {
            IO.printMessage("Saved 4 product figures in data/figure. There are "
                    + "no orders for the order figures.");
            return;
        }
        ORDERS.generateAllCustomersConsumptionFigure();
        ORDERS.generateAllTop10BestSellersFigure();
        IO.printMessage("Saved 6 figures in data/figure.");
    }

    /** Creates the consumption figure of one customer. */
    private static void generateConsumptionFigure(Customer customer) {
        if (ORDERS.getOrderList(customer.getUserId(), 1).getOrders().isEmpty()) {
            IO.printMessage("You have no orders yet.");
            return;
        }
        IO.printMessage("Creating the figure, please wait...");
        ORDERS.generateSingleCustomerConsumptionFigure(customer.getUserId());
        IO.printMessage("Saved data/figure/consumption_"
                + customer.getUserId() + ".png");
    }

    /** Deletes a customer, order or product depending on the ID prefix. */
    private static void deleteRecord(String id) {
        boolean deleted;
        if (id.startsWith("u_")) {
            deleted = CUSTOMERS.deleteCustomer(id);
        } else if (id.startsWith("o_")) {
            deleted = ORDERS.deleteOrder(id);
        } else {
            deleted = PRODUCTS.deleteProduct(id);
        }
        if (deleted) {
            IO.printMessage(id + " deleted.");
        } else {
            IO.printErrorMessage("Delete",
                    "Use: 9 <ID> with an existing customer, product or order ID.");
        }
    }
}
