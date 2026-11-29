package ui;

import java.util.List;
import java.util.Locale;
import java.util.Scanner;

import model.Customer;
import model.Order;
import model.Product;

/**
 * Handles all input and output of the application. Follows the Singleton
 * pattern.
 */
public class IOInterface {
    private static final int PAGE_SIZE = 10;
    private static final int NAME_WIDTH = 40;
    private static final String LINE = "=".repeat(60);
    private static IOInterface instance;

    private final Scanner scanner = new Scanner(System.in);

    private IOInterface() {
    }

    /**
     * Returns the single instance of IOInterface.
     *
     * @return the instance
     */
    public static IOInterface getInstance() {
        if (instance == null) {
            instance = new IOInterface();
        }
        return instance;
    }

    /**
     * Reads one line and splits it into arguments at whitespace. Extra
     * arguments are ignored and missing ones are empty strings. The program
     * ends if there is no more input.
     *
     * @param message   the prompt
     * @param numOfArgs the number of arguments expected
     * @return an array with exactly numOfArgs strings
     */
    public String[] getUserInput(String message, int numOfArgs) {
        System.out.print(message + " ");
        if (!scanner.hasNextLine()) {
            printMessage("\nNo more input. Goodbye!");
            System.exit(0);
        }
        String[] words = scanner.nextLine().trim().split("\\s+");
        String[] arguments = new String[numOfArgs];
        for (int i = 0; i < numOfArgs; i++) {
            arguments[i] = i < words.length ? words[i] : "";
        }
        return arguments;
    }

    /** Displays the login menu. */
    public void mainMenu() {
        printTitle("E-COMMERCE SYSTEM");
        System.out.println("(1) Login      1 <username> <password>");
        System.out.println("(2) Register   2 <username> <password> <email> <mobile>");
        System.out.println("(3) Quit       3");
    }

    /** Displays the admin menu. */
    public void adminMenu() {
        printTitle("ADMIN MENU");
        System.out.println("(1) Show products            1");
        System.out.println("(2) Add customers            "
                + "2 <username> <password> <email> <mobile>");
        System.out.println("(3) Show customers           3");
        System.out.println("(4) Show orders              4");
        System.out.println("(5) Generate test data       5");
        System.out.println("(6) Generate all figures     6");
        System.out.println("(7) Delete all data          7");
        System.out.println("(8) Logout                   8");
        System.out.println("(9) Delete one record        "
                + "9 <customer, product or order ID>");
    }

    /** Displays the customer menu. */
    public void customerMenu() {
        printTitle("CUSTOMER MENU");
        System.out.println("(1) Show profile             1");
        System.out.println("(2) Update profile           2 <attribute> <value>");
        System.out.println("    attributes: user_name, user_password, "
                + "user_email, user_mobile");
        System.out.println("(3) Show products            3  or  3 <keyword>");
        System.out.println("(4) Show history orders      4");
        System.out.println("(5) Generate consumption figures   5");
        System.out.println("(6) Logout                   6");
        System.out.println("(7) Buy a product            7 <product ID>");
    }

    /**
     * Prints one page of customers, products or orders as a table.
     *
     * @param userRole   role of the current user
     * @param listType   "Customer", "Product" or "Order"
     * @param objectList the objects on this page
     * @param pageNumber the current page
     * @param totalPages the number of pages
     */
    public void showList(String userRole, String listType, List<?> objectList,
                         int pageNumber, int totalPages) {
        printTitle(listType.toUpperCase(Locale.ROOT) + " LIST");
        if (objectList.isEmpty()) {
            System.out.println("Nothing to show.");
        }
        int row = (pageNumber - 1) * PAGE_SIZE;
        for (Object item : objectList) {
            row++;
            if (item instanceof Customer customer) {
                printCustomerRow(row, customer);
            } else if (item instanceof Product product) {
                printProductRow(row, product);
            } else if (item instanceof Order order) {
                printOrderRow(row, order, userRole);
            }
        }
        System.out.println("Page " + pageNumber + " of " + totalPages);
    }

    /**
     * Prints an error message with its source.
     *
     * @param errorSource  where the error happened
     * @param errorMessage what went wrong
     */
    public void printErrorMessage(String errorSource, String errorMessage) {
        System.out.println("[ERROR] " + errorSource + ": " + errorMessage);
    }

    /**
     * Prints a message.
     *
     * @param message the message
     */
    public void printMessage(String message) {
        System.out.println(message);
    }

    /**
     * Prints an object using its toString method.
     *
     * @param targetObject the object
     */
    public void printObject(Object targetObject) {
        System.out.println(String.valueOf(targetObject));
    }

    /** Prints a title between two separator lines. */
    private void printTitle(String title) {
        System.out.println();
        System.out.println(LINE);
        System.out.println(" " + title);
        System.out.println(LINE);
    }

    /** Prints one customer without the password. */
    private void printCustomerRow(int row, Customer customer) {
        System.out.printf("%3d. %-12s  %-20s  %-36s  %-10s  %s%n", row,
                customer.getUserId(), customer.getUserName(),
                customer.getUserEmail(), customer.getUserMobile(),
                customer.getUserRegisterTime());
    }

    /** Prints one product, shortening long names. */
    private void printProductRow(int row, Product product) {
        String name = product.getProName();
        if (name.length() > NAME_WIDTH) {
            name = name.substring(0, NAME_WIDTH - 3) + "...";
        }
        System.out.printf(Locale.US,
                "%3d. %-6s  %-12s  %-40s  $%9.2f  %5.1f%% off  %5d likes%n",
                row, product.getProId(), product.getProCategory(), name,
                product.getProCurrentPrice(), product.getProDiscount(),
                product.getProLikesCount());
    }

    /** Prints one order. Only the admin sees who placed it. */
    private void printOrderRow(int row, Order order, String userRole) {
        String owner = userRole.equals("admin") ? order.getUserId() + "  " : "";
        System.out.printf("%3d. %-8s  %s%-6s  %s%n", row, order.getOrderId(),
                owner, order.getProId(), order.getOrderTime());
    }
}
