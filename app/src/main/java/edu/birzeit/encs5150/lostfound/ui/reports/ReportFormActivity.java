package edu.birzeit.encs5150.lostfound.ui.reports;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.widget.LinearLayout;

import androidx.appcompat.app.AppCompatActivity;

import edu.birzeit.encs5150.lostfound.R;
import edu.birzeit.encs5150.lostfound.ui.common.UiUtils;

/**
 * PLACEHOLDER - not part of the original project.
 * It stands in for the real ReportFormActivity (section 4 (Lost and Found Reports))
 * only so that the project can be built and run without it.
 */
public class ReportFormActivity extends AppCompatActivity {

    public static Intent newIntent(Context context, String type) {
        return new Intent(context, ReportFormActivity.class);
    }

    public static Intent editIntent(Context context, long reportId) {
        return new Intent(context, ReportFormActivity.class);
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_list_screen);
        UiUtils.setupTopBar(this, "Report form");
        LinearLayout container = findViewById(R.id.listContainer);
        UiUtils.showEmpty(container, "This screen is not included here. The real one is in section 4 (Lost and Found Reports).");
    }
}
