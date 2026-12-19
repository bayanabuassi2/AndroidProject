package edu.birzeit.encs5150.lostfound.data;

import android.content.Context;

import edu.birzeit.encs5150.lostfound.data.db.NotificationDao;
import edu.birzeit.encs5150.lostfound.data.db.UserDao;
import edu.birzeit.encs5150.lostfound.model.User;
import edu.birzeit.encs5150.lostfound.util.AdminSeed;
import edu.birzeit.encs5150.lostfound.util.DateUtils;
import edu.birzeit.encs5150.lostfound.util.PasswordUtils;
import edu.birzeit.encs5150.lostfound.util.Session;

/** Registration, login, the admin account and account status. */
public class AuthService {

    private AuthService() {
    }

    public static OperationResult register(Context context, User user, String password) {
        UserDao dao = new UserDao(context);
        if (dao.emailExists(user.getEmail())) {
            return OperationResult.error("This email is already registered. Try logging in.");
        }
        if (dao.studentNumberExists(user.getStudentNumber())) {
            return OperationResult.error("This student number is already registered.");
        }
        user.setPasswordHash(PasswordUtils.hash(password));
        user.setRole(User.ROLE_STUDENT);
        user.setAccountStatus(User.STATUS_ACTIVE);
        user.setCreatedAt(DateUtils.now());
        long id = dao.insert(user);
        if (id == -1) {
            return OperationResult.error("The email or student number is already used.");
        }
        new NotificationDao(context).log(id, "REGISTER", id, "Account created");
        return OperationResult.success("Account created. You can log in now.", id);
    }

    /** Checks the password hash. On success the user is saved in the session. */
    public static OperationResult login(Context context, String email, String password) {
        UserDao dao = new UserDao(context);
        User user = dao.getByEmail(email);
        if (user == null || !PasswordUtils.verify(password, user.getPasswordHash())) {
            return OperationResult.error("Wrong email or password.");
        }
        if (!user.isActive()) {
            return OperationResult.error("This account was deactivated by the administrator.");
        }
        Session.login(context, user);
        new NotificationDao(context).log(user.getId(), "LOGIN", user.getId(), "Logged in");
        return OperationResult.success("Welcome, " + user.getFirstName() + "!", user.getId());
    }

    public static void logout(Context context) {
        long id = Session.getUserId(context);
        if (id > 0) {
            new NotificationDao(context).log(id, "LOGOUT", id, "Logged out");
        }
        Session.logout(context);
    }

    /**
     * Makes sure the administrator account from AdminSeed exists.
     * Only the hash is in the code; the real password is never written anywhere.
     */
    public static void ensureAdminAccount(Context context) {
        UserDao dao = new UserDao(context);
        User admin = dao.getByEmail(AdminSeed.ADMIN_EMAIL);
        if (admin == null) {
            User u = new User();
            u.setEmail(AdminSeed.ADMIN_EMAIL);
            u.setFirstName(AdminSeed.ADMIN_FIRST_NAME);
            u.setLastName(AdminSeed.ADMIN_LAST_NAME);
            u.setStudentNumber(null);
            u.setDepartment("Lost & Found Office");
            u.setPhone(null);
            u.setPasswordHash(AdminSeed.ADMIN_PASSWORD_HASH);
            u.setRole(User.ROLE_ADMIN);
            u.setAccountStatus(User.STATUS_ACTIVE);
            u.setCreatedAt(DateUtils.now());
            dao.insert(u);
        } else if (admin.isAdmin() && !AdminSeed.ADMIN_PASSWORD_HASH.equals(admin.getPasswordHash())) {
            dao.updatePasswordHash(admin.getId(), AdminSeed.ADMIN_PASSWORD_HASH);
        }
    }

    public static OperationResult updateProfile(Context context, User user, String first, String last,
                                                String phone, String department) {
        boolean ok = new UserDao(context).updateProfile(user.getId(), first, last, phone, department);
        if (!ok) {
            return OperationResult.error("Could not save the profile.");
        }
        new NotificationDao(context).log(user.getId(), "PROFILE_UPDATED", user.getId(), "Profile updated");
        return OperationResult.success("Profile saved.", user.getId());
    }

    /** Admin: deactivate a student. The student's reports and claims stay in the history. */
    public static OperationResult deactivateUser(Context context, User admin, User target) {
        if (target.isAdmin()) {
            return OperationResult.error("Administrator accounts cannot be deactivated.");
        }
        new UserDao(context).setAccountStatus(target.getId(), User.STATUS_DEACTIVATED);
        new NotificationDao(context).log(admin.getId(), "ADMIN_USER_DEACTIVATED", target.getId(),
                target.getFullName() + " (" + target.getEmail() + ")");
        return OperationResult.success(target.getFullName() + " was deactivated.", target.getId());
    }
}
