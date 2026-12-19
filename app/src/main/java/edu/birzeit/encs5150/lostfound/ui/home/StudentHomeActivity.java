package edu.birzeit.encs5150.lostfound.ui.home;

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
 * It stands in for the real StudentHomeActivity (section 3 (Student Dashboard))
 * only so that the project can be built and run without it.
 */
public class StudentHomeActivity extends AppCompatActivity {

    public static final String EXTRA_OPEN_TAB = "open_tab";
    public static final String TAB_ALERTS = "alerts";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        User user = Guard.requireUser(this, false);
        if (user == null) {
            return;
        }
        setContentView(R.layout.activity_list_screen);
        UiUtils.setupTopBar(this, "Student home");
        LinearLayout container = findViewById(R.id.listContainer);
        ListRows.addRow(container, user.getFirstName() + " " + user.getLastName(), user.getEmail(),
                "Logged in as a student", null, null);
        UiUtils.showEmpty(container, "The real home screen is in section 3 (Student Dashboard).");
        Button logout = findViewById(R.id.buttonListAdd);
        logout.setText(R.string.logout);
        logout.setVisibility(View.VISIBLE);
        logout.setOnClickListener(v -> Guard.logoutAndGoToLogin(this));
    }

    @Override
    protected void onResume() {
        super.onResume();
        Guard.requireUser(this, false);
    }
}
