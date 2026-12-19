package edu.birzeit.encs5150.lostfound;

import android.app.Application;

import androidx.appcompat.app.AppCompatDelegate;

import edu.birzeit.encs5150.lostfound.data.AuthService;
import edu.birzeit.encs5150.lostfound.util.NotificationHelper;
import edu.birzeit.encs5150.lostfound.util.SharedPrefManager;

/**
 * Runs once when the app starts, before any screen:
 * applies the saved appearance (dark mode, saved with SharedPreferences),
 * creates the notification channel (Exp 3) and makes sure the admin account exists.
 */
public class LostFoundApp extends Application {

    @Override
    public void onCreate() {
        super.onCreate();
        boolean dark = SharedPrefManager.getInstance(this).readBoolean(SharedPrefManager.KEY_DARK_MODE, false);
        AppCompatDelegate.setDefaultNightMode(dark ? AppCompatDelegate.MODE_NIGHT_YES : AppCompatDelegate.MODE_NIGHT_NO);
        NotificationHelper.createNotificationChannel(this);
        AuthService.ensureAdminAccount(this);
    }
}
