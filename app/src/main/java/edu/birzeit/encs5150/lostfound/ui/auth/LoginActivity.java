package edu.birzeit.encs5150.lostfound.ui.auth;

import android.os.Bundle;
import android.widget.LinearLayout;

import androidx.appcompat.app.AppCompatActivity;

import edu.birzeit.encs5150.lostfound.R;
import edu.birzeit.encs5150.lostfound.ui.common.UiUtils;

/**
 * PLACEHOLDER - not part of the original project.
 * It stands in for the real LoginActivity (section 2 (Registration, Login and Security))
 * only so that the project can be built and run without it.
 */
public class LoginActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_list_screen);
        UiUtils.setupTopBar(this, "Log in");
        LinearLayout container = findViewById(R.id.listContainer);
        UiUtils.showEmpty(container, "The login screen is in section 2 (Registration, Login and Security).");
    }
}
