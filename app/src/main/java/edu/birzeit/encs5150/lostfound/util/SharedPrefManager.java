package edu.birzeit.encs5150.lostfound.util;

import android.content.Context;
import android.content.SharedPreferences;

/**
 * Singleton around SharedPreferences, the same class as in Exp 6
 * with a few more read/write methods.
 * Used for: Remember Me (email only, never the password), the logged-in
 * session, dark mode and the time of the last sync.
 */
public class SharedPrefManager {

    private static final String SHARED_PREF_NAME = "LostFoundPrefs";
    private static final int SHARED_PREF_PRIVATE = Context.MODE_PRIVATE;

    // Keys
    public static final String KEY_REMEMBER_EMAIL = "remember_email";
    public static final String KEY_SESSION_USER_ID = "session_user_id";
    public static final String KEY_SESSION_ROLE = "session_role";
    public static final String KEY_DARK_MODE = "dark_mode";
    public static final String KEY_LAST_SYNC = "last_sync";
    public static final String KEY_SERVER_REACHABLE = "server_reachable";
    public static final String KEY_OFFLINE_MODE = "offline_mode";

    private static SharedPrefManager ourInstance = null;
    private static SharedPreferences sharedPreferences = null;
    private SharedPreferences.Editor editor = null;

    public static SharedPrefManager getInstance(Context context) {
        if (ourInstance != null) {
            return ourInstance;
        }
        ourInstance = new SharedPrefManager(context.getApplicationContext());
        return ourInstance;
    }

    private SharedPrefManager(Context context) {
        sharedPreferences = context.getSharedPreferences(SHARED_PREF_NAME, SHARED_PREF_PRIVATE);
        editor = sharedPreferences.edit();
    }

    public boolean writeString(String key, String value) {
        editor.putString(key, value);
        return editor.commit();
    }

    public String readString(String key, String defaultValue) {
        return sharedPreferences.getString(key, defaultValue);
    }

    public boolean writeLong(String key, long value) {
        editor.putLong(key, value);
        return editor.commit();
    }

    public long readLong(String key, long defaultValue) {
        return sharedPreferences.getLong(key, defaultValue);
    }

    public boolean writeBoolean(String key, boolean value) {
        editor.putBoolean(key, value);
        return editor.commit();
    }

    public boolean readBoolean(String key, boolean defaultValue) {
        return sharedPreferences.getBoolean(key, defaultValue);
    }

    public boolean remove(String key) {
        editor.remove(key);
        return editor.commit();
    }
}
