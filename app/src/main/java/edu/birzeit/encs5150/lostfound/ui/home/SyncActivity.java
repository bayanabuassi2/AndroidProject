package edu.birzeit.encs5150.lostfound.ui.home;

import android.os.Bundle;
import android.widget.LinearLayout;

import androidx.appcompat.app.AppCompatActivity;

import edu.birzeit.encs5150.lostfound.R;
import edu.birzeit.encs5150.lostfound.ui.common.UiUtils;

/**
 * PLACEHOLDER - not part of the original project.
 * It stands in for the real SyncActivity (the other team member's part)
 * only so that the project can be built and run without it.
 */
public class SyncActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_list_screen);
        UiUtils.setupTopBar(this, "Sync");
        LinearLayout container = findViewById(R.id.listContainer);
        UiUtils.showEmpty(container, "This screen is not part of the first person's sections.");
    }
}
