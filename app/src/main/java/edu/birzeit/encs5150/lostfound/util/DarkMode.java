package edu.birzeit.encs5150.lostfound.util;

import android.widget.CheckBox;

import androidx.appcompat.app.AppCompatDelegate;

/** Dark mode checkbox: the choice is saved in SharedPreferences and applied at once. */
public class DarkMode {

    private DarkMode() {
    }

    public static void setup(CheckBox checkBox) {
        SharedPrefManager prefs = SharedPrefManager.getInstance(checkBox.getContext());
        checkBox.setChecked(prefs.readBoolean(SharedPrefManager.KEY_DARK_MODE, false));
        checkBox.setOnCheckedChangeListener((button, checked) -> {
            prefs.writeBoolean(SharedPrefManager.KEY_DARK_MODE, checked);
            AppCompatDelegate.setDefaultNightMode(checked ? AppCompatDelegate.MODE_NIGHT_YES : AppCompatDelegate.MODE_NIGHT_NO);
        });
    }
}
