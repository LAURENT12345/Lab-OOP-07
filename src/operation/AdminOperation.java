package operation;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

import model.Admin;

/**
 * Operations related to the admin. Follows the Singleton pattern.
 */
public class AdminOperation {
    private static final String ADMIN_NAME = "admin";
    private static final String ADMIN_PASSWORD = "admin123";
    private static AdminOperation instance;

    private AdminOperation() {
    }

    /**
     * Returns the single instance of AdminOperation.
     *
     * @return the instance
     */
    public static AdminOperation getInstance() {
        if (instance == null) {
            instance = new AdminOperation();
        }
        return instance;
    }

    /** Creates the default admin account if it does not exist yet. */
    public void registerAdmin() {
        UserOperation users = UserOperation.getInstance();
        if (users.checkUsernameExist(ADMIN_NAME)) {
            return;
        }
        String registerTime = LocalDateTime.now()
                .format(DateTimeFormatter.ofPattern(DataFile.TIME_PATTERN));
        Admin admin = new Admin(users.generateUniqueUserId(), ADMIN_NAME,
                users.encryptPassword(ADMIN_PASSWORD), registerTime, "admin");
        List<String> lines = DataFile.readLines(DataFile.USERS);
        lines.add(admin.toString());
        DataFile.writeLines(DataFile.USERS, lines);
    }
}
