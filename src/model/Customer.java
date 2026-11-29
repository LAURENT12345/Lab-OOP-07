package model;

/**
 * A customer who can browse and buy products.
 */
public class Customer extends User {
    private String userEmail;
    private String userMobile;

    /**
     * Constructs a customer object.
     *
     * @param userId           unique ID, format u_10 digits
     * @param userName         the user's name
     * @param userPassword     the user's password
     * @param userRegisterTime format DD-MM-YYYY_HH:MM:SS
     * @param userRole         the role, normally "customer"
     * @param userEmail        the customer's email address
     * @param userMobile       the customer's mobile number
     */
    public Customer(String userId, String userName, String userPassword,
                    String userRegisterTime, String userRole,
                    String userEmail, String userMobile) {
        super(userId, userName, userPassword, userRegisterTime, userRole);
        this.userEmail = userEmail;
        this.userMobile = userMobile;
    }

    /** Constructs a customer with default values. */
    public Customer() {
        super();
        this.userEmail = "";
        this.userMobile = "";
    }

    /**
     * Returns the customer information in a JSON-like format.
     *
     * @return the formatted string
     */
    @Override
    public String toString() {
        String base = super.toString();
        // Remove the closing brace so the extra fields can be appended.
        return String.format("%s, \"user_email\":\"%s\", \"user_mobile\":\"%s\"}",
                base.substring(0, base.length() - 1), userEmail, userMobile);
    }

    /** Sets the email address. */
    public void setUserEmail(String userEmail) {
        this.userEmail = userEmail;
    }

    /** Sets the mobile number. */
    public void setUserMobile(String userMobile) {
        this.userMobile = userMobile;
    }

    /** Returns the email address. */
    public String getUserEmail() {
        return userEmail;
    }

    /** Returns the mobile number. */
    public String getUserMobile() {
        return userMobile;
    }
}
