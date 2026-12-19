package edu.birzeit.encs5150.lostfound.util;

import android.content.Context;

import edu.birzeit.encs5150.lostfound.data.db.UserDao;
import edu.birzeit.encs5150.lostfound.model.User;

/**
 * Who is logged in right now. Only the user id and role are kept
 * in SharedPreferences; the password is never stored.
 */
public class Session {

    private Session() {
    }

    public static void login(Context context, User user) {
        SharedPrefManager prefs = SharedPrefManager.getInstance(context);
        prefs.writeLong(SharedPrefManager.KEY_SESSION_USER_ID, user.getId());
        prefs.writeString(SharedPrefManager.KEY_SESSION_ROLE, user.getRole());
    }

    public static void logout(Context context) {
        SharedPrefManager prefs = SharedPrefManager.getInstance(context);
        prefs.remove(SharedPrefManager.KEY_SESSION_USER_ID);
        prefs.remove(SharedPrefManager.KEY_SESSION_ROLE);
    }

    public static long getUserId(Context context) {
        return SharedPrefManager.getInstance(context).readLong(SharedPrefManager.KEY_SESSION_USER_ID, 0);
    }

    public static boolean isLoggedIn(Context context) {
        return getUserId(context) > 0;
    }

    public static boolean isAdmin(Context context) {
        return User.ROLE_ADMIN.equals(SharedPrefManager.getInstance(context)
                .readString(SharedPrefManager.KEY_SESSION_ROLE, ""));
    }

    /** The logged-in user read again from SQLite, or null if the session is not valid any more. */
    public static User getUser(Context context) {
        long id = getUserId(context);
        if (id <= 0) {
            return null;
        }
        User user = new UserDao(context).getById(id);
        if (user == null || !user.isActive()) {
            return null;
        }
        return user;
    }
}
