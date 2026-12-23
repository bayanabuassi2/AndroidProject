package edu.birzeit.encs5150.lostfound.ui.reports;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;

import edu.birzeit.encs5150.lostfound.R;
import edu.birzeit.encs5150.lostfound.model.ReportFilter;
import edu.birzeit.encs5150.lostfound.ui.common.Guard;
import edu.birzeit.encs5150.lostfound.ui.common.ReportNavigator;

/**
 * Hosts ReportDetailsFragment when details are opened from a separate screen
 * (after saving a report, or from the claim review screen).
 */
public class ReportDetailsActivity extends AppCompatActivity implements ReportNavigator {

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
        setContentView(R.layout.activity_fragment_host);
        if (savedInstanceState == null) {
            getSupportFragmentManager().beginTransaction()
                    .add(R.id.fragmentContainer, ReportDetailsFragment.newInstance(getIntent().getLongExtra(EXTRA_ID, 0)))
                    .commit();
        }
    }

    @Override
    public void openReport(long reportId) {
        getSupportFragmentManager().beginTransaction()
                .replace(R.id.fragmentContainer, ReportDetailsFragment.newInstance(reportId))
                .addToBackStack(null)
                .commit();
    }

    @Override
    public void openBrowse(ReportFilter filter) {
        finish();
    }

    @Override
    public void refreshIndicator() {
        // this screen has no indicator
    }
}
