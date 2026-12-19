package edu.birzeit.encs5150.lostfound.ui.admin;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;

import androidx.appcompat.app.AppCompatActivity;

import edu.birzeit.encs5150.lostfound.R;
import edu.birzeit.encs5150.lostfound.model.User;
import edu.birzeit.encs5150.lostfound.ui.common.Guard;
import edu.birzeit.encs5150.lostfound.ui.common.ListRows;
import edu.birzeit.encs5150.lostfound.ui.common.UiUtils;

/**
 * PLACEHOLDER - not part of the original project.
 * It stands in for the real AdminHomeActivity (the other team member's part)
 * only so that the project can be built and run without it.
 */
public class AdminHomeActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        User user = Guard.requireUser(this, true);
        if (user == null) {
            return;
        }
        setContentView(R.layout.activity_list_screen);
        UiUtils.setupTopBar(this, "Administrator home");
        LinearLayout container = findViewById(R.id.listContainer);
        ListRows.addRow(container, user.getFirstName() + " " + user.getLastName(), user.getEmail(),
                "Logged in as the administrator", null, null);
        UiUtils.showEmpty(container, "This screen is not part of the first person's sections.");
        Button logout = findViewById(R.id.buttonListAdd);
        logout.setText(R.string.logout);
        logout.setVisibility(View.VISIBLE);
        logout.setOnClickListener(v -> Guard.logoutAndGoToLogin(this));
    }

    @Override
    protected void onResume() {
        super.onResume();
        Guard.requireUser(this, true);
    }
}
