package edu.birzeit.encs5150.lostfound.ui.common;

import android.app.Activity;
import android.content.Intent;

import edu.birzeit.encs5150.lostfound.model.User;
import edu.birzeit.encs5150.lostfound.ui.auth.LoginActivity;
import edu.birzeit.encs5150.lostfound.util.Session;

/**
 * Role-based navigation. Every protected screen calls requireUser in
 * onCreate and onResume:
 *  - nobody logged in (for example after logout) -> back to Login
 *  - a student opening an administrator screen   -> refused, back to Login
 */
public class Guard {

    private Guard() {
    }

    public static User requireUser(Activity activity, boolean adminOnly) {
        if (activity.isFinishing()) {
            return null;   // already leaving (for example sent to Login in onCreate)
        }
        User user = Session.getUser(activity);
        if (user != null && (!adminOnly || user.isAdmin())) {
            return user;
        }
        if (user != null) {
            UiUtils.toast(activity, "This screen is for administrators only.");
            Session.logout(activity);
        }
        Intent intent = new Intent(activity, LoginActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        activity.startActivity(intent);
        activity.finish();
        return null;
    }

    /** Logout: clear the session and the whole back stack, so Back cannot reopen a protected screen. */
    public static void logoutAndGoToLogin(Activity activity) {
        edu.birzeit.encs5150.lostfound.data.AuthService.logout(activity);
        Intent intent = new Intent(activity, LoginActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        activity.startActivity(intent);
        activity.finish();
    }
}
