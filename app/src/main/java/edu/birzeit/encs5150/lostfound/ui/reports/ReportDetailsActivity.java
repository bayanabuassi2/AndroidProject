package edu.birzeit.encs5150.lostfound.ui.reports;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.widget.LinearLayout;

import androidx.appcompat.app.AppCompatActivity;

import edu.birzeit.encs5150.lostfound.R;
import edu.birzeit.encs5150.lostfound.data.db.ReportDao;
import edu.birzeit.encs5150.lostfound.model.Report;
import edu.birzeit.encs5150.lostfound.ui.common.Guard;
import edu.birzeit.encs5150.lostfound.ui.common.ListRows;
import edu.birzeit.encs5150.lostfound.ui.common.UiUtils;

/**
 * PLACEHOLDER - not part of the original project.
 * It stands in for the real ReportDetailsActivity (section 5 (Browse, Search, Filters and Details))
 * only so that the project can be built and run without it.
 */
public class ReportDetailsActivity extends AppCompatActivity {

    private static final String EXTRA_ID = "report_id";

    public static Intent newIntent(Context context, long reportId) {
        Intent intent = new Intent(context, ReportDetailsActivity.class);
        intent.putExtra(EXTRA_ID, reportId);
        return intent;
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (Guard.requireUser(this, false) == null) {
            return;
        }
        setContentView(R.layout.activity_list_screen);
        UiUtils.setupTopBar(this, "Report saved");
        LinearLayout container = findViewById(R.id.listContainer);
        Report report = new ReportDao(this).getById(getIntent().getLongExtra(EXTRA_ID, 0));
        if (report != null) {
            ListRows.addReportCard(container, report, null);
            ListRows.addRow(container, "Edit this report", "Opens the report form again", null, null, v -> {
                startActivity(ReportFormActivity.editIntent(this, report.getId()));
                finish();
            });
        }
        UiUtils.showEmpty(container, "The full details screen is in section 5 (Browse, Search, Filters and Details).");
    }
}
