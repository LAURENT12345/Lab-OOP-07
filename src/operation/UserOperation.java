package operation;

import java.util.Random;

import model.Admin;
import model.Customer;
import model.User;

/**
 * Operations related to all users. Follows the Singleton pattern.
 */
public class UserOperation {
    private static final String CHARACTERS =
            "abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";
    private static UserOperation instance;

    private final Random random = new Random();

    private UserOperation() {
    }

    /**
     * Returns the single instance of UserOperation.
     *
     * @return the instance
     */
    public static UserOperation getInstance() {
        if (instance == null) {
            instance = new UserOperation();
        }
        return instance;
    }

    /**
     * Generates a user ID that is not used yet.
     *
     * @return an ID in the format u_10digits
     */
    public String generateUniqueUserId() {
        String userId;
        do {
            StringBuilder builder = new StringBuilder("u_");
            for (int i = 0; i < 10; i++) {
                builder.append(random.nextInt(10));
            }
            userId = builder.toString();
        } while (findLine("user_id", userId) != null);
        return userId;
    }

    /**
     * Encrypts a password: two random characters before each real character,
     * wrapped in "^^" and "$$".
     *
     * @param userPassword the plain password
     * @return the encrypted password
     */
    public String encryptPassword(String userPassword) {
        StringBuilder randomText = new StringBuilder();
        for (int i = 0; i < userPassword.length() * 2; i++) {
            randomText.append(CHARACTERS.charAt(random.nextInt(CHARACTERS.length())));
        }
        StringBuilder encrypted = new StringBuilder("^^");
        for (int i = 0; i < userPassword.length(); i++) {
            encrypted.append(randomText, i * 2, i * 2 + 2);
            encrypted.append(userPassword.charAt(i));
        }
        return encrypted.append("$$").toString();
    }

    /**
     * Decrypts a password created by encryptPassword.
     *
     * @param encryptedPassword the encrypted password
     * @return the plain password, or an empty string if the format is wrong
     */
    public String decryptPassword(String encryptedPassword) {
        if (encryptedPassword == null || encryptedPassword.length() < 4
                || !encryptedPassword.startsWith("^^")
                || !encryptedPassword.endsWith("$$")) {
            return "";
        }
        String body = encryptedPassword.substring(2, encryptedPassword.length() - 2);
        StringBuilder password = new StringBuilder();
        // Every third character belongs to the original password.
        for (int i = 2; i < body.length(); i += 3) {
            password.append(body.charAt(i));
        }
        return password.toString();
    }

    /**
     * Checks whether a username is already registered.
     *
     * @param userName the username
     * @return true if it exists
     */
    public boolean checkUsernameExist(String userName) {
        return findLine("user_name", userName) != null;
    }

    /**
     * Checks that a username has only letters or underscores and at least
     * 5 characters.
     *
     * @param userName the username
     * @return true if valid
     */
    public boolean validateUsername(String userName) {
        return userName != null && userName.matches("[A-Za-z_]{5,}");
    }

    /**
     * Checks that a password has at least 5 characters, one letter and one number.
     *
     * @param userPassword the password
     * @return true if valid
     */
    public boolean validatePassword(String userPassword) {
        return userPassword != null && userPassword.length() >= 5
                && userPassword.matches(".*[A-Za-z].*")
                && userPassword.matches(".*[0-9].*");
    }

    /**
     * Logs a user in.
     *
     * @param userName     the username
     * @param userPassword the plain password
     * @return a Customer or Admin object, or null if the login fails
     */
    public User login(String userName, String userPassword) {
        String line = findLine("user_name", userName);
        if (line == null || !decryptPassword(
                DataFile.getValue(line, "user_password")).equals(userPassword)) {
            return null;
        }
        return parseUser(line);
    }

    /** Returns the first user line whose key has the given value, or null. */
    private String findLine(String key, String value) {
        for (String line : DataFile.readLines(DataFile.USERS)) {
            if (DataFile.getValue(line, key).equals(value)) {
                return line;
            }
        }
        return null;
    }

    /** Converts one line of the users file into a Customer or Admin. */
    private User parseUser(String line) {
        String userId = DataFile.getValue(line, "user_id");
        String userName = DataFile.getValue(line, "user_name");
        String password = DataFile.getValue(line, "user_password");
        String registerTime = DataFile.getValue(line, "user_register_time");
        String role = DataFile.getValue(line, "user_role");
        if (role.equals("admin")) {
            return new Admin(userId, userName, password, registerTime, role);
        }
        return new Customer(userId, userName, password, registerTime, role,
                DataFile.getValue(line, "user_email"),
                DataFile.getValue(line, "user_mobile"));
    }
}