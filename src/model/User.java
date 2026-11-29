package model;

/**
 * Abstract base class for all users of the system.
 */
public abstract class User {
    private String userId;
    private String userName;
    private String userPassword;
    private String userRegisterTime;
    private String userRole;

    /**
     * Constructs a user object.
     *
     * @param userId           unique ID, format u_10 digits
     * @param userName         the user's name
     * @param userPassword     the user's password
     * @param userRegisterTime format DD-MM-YYYY_HH:MM:SS
     * @param userRole         "customer" or "admin"
     */
    public User(String userId, String userName, String userPassword,
                String userRegisterTime, String userRole) {
        this.userId = userId;
        this.userName = userName;
        this.userPassword = userPassword;
        this.userRegisterTime = userRegisterTime;
        this.userRole = userRole;
     }

    /** Constructs a user with default values. */
    public User() {
        this("u_0000000000", "", "", "01-01-2000_00:00:00", "customer");
    }

    /**
     * Returns the user information in a JSON-like format.
     *
     * @return the formatted string
     */
    @Override
    public String toString() {
        return String.format("{\"user_id\":\"%s\", \"user_name\":\"%s\", "
                + "\"user_password\":\"%s\", \"user_register_time\":\"%s\", "
                + "\"user_role\":\"%s\"}",
                userId, userName, userPassword, userRegisterTime, userRole);
    }

    /** Returns the user ID. */
    public String getUserId() {
        return userId;
    }

    /** Sets the username. */
    public void setUserName(String userName) {
        this.userName = userName;
    }

    /** Sets the encrypted password. */
    public void setUserPassword(String userPassword) {
        this.userPassword = userPassword;
    }

    /** Returns the username. */
    public String getUserName() {
        return userName;
    }

    /** Returns the registration time. */
    public String getUserRegisterTime() {
        return userRegisterTime;
    }
}
