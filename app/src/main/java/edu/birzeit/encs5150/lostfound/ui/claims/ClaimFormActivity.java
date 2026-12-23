package edu.birzeit.encs5150.lostfound.ui.claims;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.widget.LinearLayout;

import androidx.appcompat.app.AppCompatActivity;

import edu.birzeit.encs5150.lostfound.R;
import edu.birzeit.encs5150.lostfound.ui.common.UiUtils;

/**
 * PLACEHOLDER - not part of the original project.
 * It stands in for the real ClaimFormActivity (the other team member's part)
 * only so that the project can be built and run without it.
 */
public class ClaimFormActivity extends AppCompatActivity {

    public static Intent newIntent(Context context, long reportId) {
        return new Intent(context, ClaimFormActivity.class);
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_list_screen);
        UiUtils.setupTopBar(this, "Submit Claim");
        LinearLayout container = findViewById(R.id.listContainer);
        UiUtils.showEmpty(container, "This screen is not part of the first person's sections.");
    }
}
