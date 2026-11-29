package operation;

import java.io.UncheckedIOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

import model.Customer;

/**
 * Operations related to customers. Follows the Singleton pattern.
 */
public class CustomerOperation {
    private static final int PAGE_SIZE = 10;
    private static CustomerOperation instance;

    private CustomerOperation() {
    }

    /**
     * Returns the single instance of CustomerOperation.
     *
     * @return the instance
     */
    public static CustomerOperation getInstance() {
        if (instance == null) {
            instance = new CustomerOperation();
        }
        return instance;
    }

    /**
     * Checks the format username@domain.extension.
     *
     * @param userEmail the email
     * @return true if valid
     */
    public boolean validateEmail(String userEmail) {
        return userEmail != null && userEmail.matches(
                "[A-Za-z0-9._%+-]+@([A-Za-z0-9-]+\\.)+[A-Za-z]{2,}");
    }

    /**
     * Checks for exactly 10 digits starting with 04 or 03.
     *
     * @param userMobile the mobile number
     * @return true if valid
     */
    public boolean validateMobile(String userMobile) {
        return userMobile != null && userMobile.matches("0[34][0-9]{8}");
    }

    /**
     * Validates and saves a new customer.
     *
     * @param userName     username
     * @param userPassword plain password
     * @param userEmail    email address
     * @param userMobile   mobile number
     * @return true if the customer was saved
     */
    public boolean registerCustomer(String userName, String userPassword,
                                    String userEmail, String userMobile) {
        UserOperation users = UserOperation.getInstance();
        if (!users.validateUsername(userName)
                || !users.validatePassword(userPassword)
                || !validateEmail(userEmail)
                || !validateMobile(userMobile)
                || users.checkUsernameExist(userName)) {
            return false;
        }
        String registerTime = LocalDateTime.now()
                .format(DateTimeFormatter.ofPattern(DataFile.TIME_PATTERN));
        Customer customer = new Customer(users.generateUniqueUserId(), userName,
                users.encryptPassword(userPassword), registerTime, "customer",
                userEmail, userMobile);
        try {
            List<String> lines = DataFile.readLines(DataFile.USERS);
            lines.add(customer.toString());
            DataFile.writeLines(DataFile.USERS, lines);
            return true;
        } catch (UncheckedIOException e) {
            return false;
        }
    }

    /**
     * Updates one attribute of a customer after validating the new value.
     *
     * @param attributeName  user_name, user_password, user_email or user_mobile
     * @param value          the new value
     * @param customerObject the customer to update
     * @return true if the update was saved
     */
    public boolean updateProfile(String attributeName, String value,
                                 Customer customerObject) {
        if (attributeName == null || customerObject == null) {
            return false;
        }
        UserOperation users = UserOperation.getInstance();
        try {
            List<String> lines = DataFile.readLines(DataFile.USERS);
            int index = findCustomerIndex(lines, customerObject.getUserId());
            if (index < 0) {
                return false;
            }
            switch (attributeName) {
                case "user_name" -> {
                    if (!users.validateUsername(value)
                            || users.checkUsernameExist(value)) {
                        return false;
                    }
                    customerObject.setUserName(value);
                }
                case "user_password" -> {
                    if (!users.validatePassword(value)) {
                        return false;
                    }
                    customerObject.setUserPassword(users.encryptPassword(value));
                }
                case "user_email" -> {
                    if (!validateEmail(value)) {
                        return false;
                    }
                    customerObject.setUserEmail(value);
                }
                case "user_mobile" -> {
                    if (!validateMobile(value)) {
                        return false;
                    }
                    customerObject.setUserMobile(value);
                }
                default -> {
                    return false;
                }
            }
            lines.set(index, customerObject.toString());
            DataFile.writeLines(DataFile.USERS, lines);
            return true;
        } catch (UncheckedIOException e) {
            return false;
        }
    }

    /**
     * Deletes a customer by ID.
     *
     * @param customerId the customer ID
     * @return true if deleted
     */
    public boolean deleteCustomer(String customerId) {
        try {
            List<String> lines = DataFile.readLines(DataFile.USERS);
            int index = findCustomerIndex(lines, customerId);
            if (index < 0) {
                return false;
            }
            lines.remove(index);
            DataFile.writeLines(DataFile.USERS, lines);
            return true;
        } catch (UncheckedIOException e) {
            return false;
        }
    }

    /**
     * Returns one page of customers. A page number outside the valid range
     * is moved to the nearest valid page.
     *
     * @param pageNumber the requested page, starting at 1
     * @return the page of customers
     */
    public CustomerListResult getCustomerList(int pageNumber) {
        List<Customer> customers = new ArrayList<>();
        for (String line : DataFile.readLines(DataFile.USERS)) {
            if (isCustomer(line)) {
                customers.add((Customer) UserOperation.getInstance().parseUser(line));
            }
        }
        int totalPages = Math.max(1, (customers.size() + PAGE_SIZE - 1) / PAGE_SIZE);
        int page = Math.min(Math.max(pageNumber, 1), totalPages);
        int start = (page - 1) * PAGE_SIZE;
        int end = Math.min(start + PAGE_SIZE, customers.size());
        return new CustomerListResult(
                new ArrayList<>(customers.subList(start, end)), page, totalPages);
    }

    /** Removes every customer but keeps the admin accounts. */
    public void deleteAllCustomers() {
        List<String> lines = DataFile.readLines(DataFile.USERS);
        lines.removeIf(this::isCustomer);
        DataFile.writeLines(DataFile.USERS, lines);
    }

    /** Returns true if the line describes a customer. */
    private boolean isCustomer(String line) {
        return DataFile.getValue(line, "user_role").equals("customer");
    }

    /** Returns the position of the customer in the lines, or -1. */
    private int findCustomerIndex(List<String> lines, String customerId) {
        for (int i = 0; i < lines.size(); i++) {
            if (isCustomer(lines.get(i))
                    && DataFile.getValue(lines.get(i), "user_id").equals(customerId)) {
                return i;
            }
        }
        return -1;
    }
}
