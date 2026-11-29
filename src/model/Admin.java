package model;

/**
 * An administrator who manages the whole system.
 */
public class Admin extends User {

    /**
     * Constructs an admin object.
     *
     * @param userId           unique ID, format u_10 digits
     * @param userName         the admin's name
     * @param userPassword     the admin's password
     * @param userRegisterTime format DD-MM-YYYY_HH:MM:SS
     * @param userRole         the role, normally "admin"
     */
    public Admin(String userId, String userName, String userPassword,
                 String userRegisterTime, String userRole) {
        super(userId, userName, userPassword, userRegisterTime, userRole);
    }

    /** Constructs an admin with default values. */
    public Admin() {
        super("u_0000000000", "", "", "01-01-2000_00:00:00", "admin");
    }

    /**
     * Returns the admin information in a JSON-like format.
     *
     * @return the formatted string
     */
    @Override
    public String toString() {
        return super.toString();
    }
}