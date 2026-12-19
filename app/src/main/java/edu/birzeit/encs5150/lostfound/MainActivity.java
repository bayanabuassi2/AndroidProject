package edu.birzeit.encs5150.lostfound;

import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.view.View;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import java.util.List;

import edu.birzeit.encs5150.lostfound.data.api.ApiConfig;
import edu.birzeit.encs5150.lostfound.data.api.ConnectionAsyncTask;
import edu.birzeit.encs5150.lostfound.data.api.HttpResult;
import edu.birzeit.encs5150.lostfound.data.api.JsonParser;
import edu.birzeit.encs5150.lostfound.data.db.LookupDao;
import edu.birzeit.encs5150.lostfound.data.sync.SyncAsyncTask;
import edu.birzeit.encs5150.lostfound.model.CampusLocation;
import edu.birzeit.encs5150.lostfound.model.Category;
import edu.birzeit.encs5150.lostfound.model.User;
import edu.birzeit.encs5150.lostfound.ui.admin.AdminHomeActivity;
import edu.birzeit.encs5150.lostfound.ui.auth.LoginActivity;
import edu.birzeit.encs5150.lostfound.ui.home.StudentHomeActivity;
import edu.birzeit.encs5150.lostfound.util.NetworkUtil;
import edu.birzeit.encs5150.lostfound.util.Session;
import edu.birzeit.encs5150.lostfound.util.SharedPrefManager;

/**
 * Welcome screen (launcher).
 *  - Tween animations on the logo and the text (Exp 5).
 *  - Connect: a real REST request (GET /api/categories, then GET /api/locations)
 *    on a background thread with ConnectionAsyncTask (Exp 8). The answer is
 *    saved in SQLite. A failure shows a message and never blocks offline use.
 *  - Continue Offline: uses the data already in SQLite.
 */
public class MainActivity extends AppCompatActivity {

    private static final int REQUEST_LOCAL_NETWORK = 1;

    private Button buttonConnect;
    private Button buttonOffline;
    private ProgressBar progressConnect;
    private TextView textResult;
    private boolean connected = false;
    private int categoriesLoaded;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        buttonConnect = findViewById(R.id.buttonConnect);
        buttonOffline = findViewById(R.id.buttonOffline);
        progressConnect = findViewById(R.id.progressConnect);
        textResult = findViewById(R.id.textConnectionResult);

        playWelcomeAnimation();

        buttonConnect.setOnClickListener(v -> connect());
        buttonOffline.setOnClickListener(v -> {
            SharedPrefManager.getInstance(this).writeBoolean(SharedPrefManager.KEY_OFFLINE_MODE, true);
            goNext();
        });
    }

    private void playWelcomeAnimation() {
        ImageView logo = findViewById(R.id.imageLogo);
        logo.startAnimation(AnimationUtils.loadAnimation(this, R.anim.logo_intro));
        int[] ids = {R.id.textAppName, R.id.textIntro, R.id.buttonsBox};
        for (int i = 0; i < ids.length; i++) {
            Animation a = AnimationUtils.loadAnimation(this, R.anim.fade_slide_up);
            a.setStartOffset(350 + i * 150L);
            findViewById(ids[i]).startAnimation(a);
        }
    }

    private void connect() {
        if (connected) {
            goNext();
            return;
        }
        if (!NetworkUtil.isOnline(this)) {
            showResult(false, "No network connection. Turn on Wi-Fi or mobile data, or continue offline.");
            return;
        }
        // Android 17 asks for "Nearby devices" before the app can reach the laptop
        if (NetworkUtil.needsLocalNetworkPermission(this)) {
            requestPermissions(new String[]{NetworkUtil.LOCAL_NETWORK}, REQUEST_LOCAL_NETWORK);
            return;
        }
        new ConnectionAsyncTask(new ConnectionAsyncTask.Listener() {
            @Override
            public void onStarted() {
                setLoading(true, "Connecting to the server...");
            }

            @Override
            public void onFinished(HttpResult result) {
                onCategoriesLoaded(result);
            }
        }).execute("GET", ApiConfig.CATEGORIES);
    }

    private void onCategoriesLoaded(HttpResult result) {
        if (isFinishing()) {
            return;
        }
        if (!result.isSuccess()) {
            failed(result.describe());
            return;
        }
        List<Category> categories = JsonParser.getCategoriesFromJson(result.body);
        if (categories == null) {
            failed("the server sent data that is not valid JSON");
            return;
        }
        LookupDao dao = new LookupDao(this);
        for (Category c : categories) {
            dao.upsertCategoryFromServer(c.getServerId(), c.getName(), c.isActive());
        }
        categoriesLoaded = categories.size();

        new ConnectionAsyncTask(new ConnectionAsyncTask.Listener() {
            @Override
            public void onStarted() {
                setLoading(true, "Loading campus locations...");
            }

            @Override
            public void onFinished(HttpResult res) {
                onLocationsLoaded(res);
            }
        }).execute("GET", ApiConfig.LOCATIONS);
    }

    private void onLocationsLoaded(HttpResult result) {
        if (isFinishing()) {
            return;
        }
        List<CampusLocation> locations = result.isSuccess() ? JsonParser.getLocationsFromJson(result.body) : null;
        if (locations == null) {
            failed(result.isSuccess() ? "the server sent data that is not valid JSON" : result.describe());
            return;
        }
        LookupDao dao = new LookupDao(this);
        for (CampusLocation l : locations) {
            dao.upsertLocationFromServer(l.getServerId(), l.getName(), l.getAreaDescription(), l.isActive());
        }
        connected = true;
        SharedPrefManager prefs = SharedPrefManager.getInstance(this);
        prefs.writeBoolean(SharedPrefManager.KEY_SERVER_REACHABLE, true);
        prefs.writeBoolean(SharedPrefManager.KEY_OFFLINE_MODE, false);
        setLoading(false, null);
        showResult(true, "Connected to the server.\nLoaded " + categoriesLoaded + " categories and "
                + locations.size() + " campus locations.");
        buttonConnect.setText(R.string.continue_text);
        // upload anything that is still pending (for example the sample reports)
        SyncAsyncTask.startIfPossible(this, null);
    }

    private void failed(String reason) {
        SharedPrefManager.getInstance(this).writeBoolean(SharedPrefManager.KEY_SERVER_REACHABLE, false);
        setLoading(false, null);
        showResult(false, "Could not connect: " + reason + ".\nYou can still continue offline.");
    }

    private void setLoading(boolean loading, String message) {
        progressConnect.setVisibility(loading ? View.VISIBLE : View.GONE);
        buttonConnect.setEnabled(!loading);
        buttonOffline.setEnabled(!loading);
        if (message != null) {
            textResult.setVisibility(View.VISIBLE);
            textResult.setTextColor(getColor(R.color.text_secondary));
            textResult.setText(message);
        }
    }

    private void showResult(boolean success, String message) {
        textResult.setVisibility(View.VISIBLE);
        textResult.setTextColor(getColor(success ? R.color.primary : R.color.error));
        textResult.setText(message);
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] results) {
        super.onRequestPermissionsResult(requestCode, permissions, results);
        if (requestCode != REQUEST_LOCAL_NETWORK) {
            return;
        }
        if (results.length > 0 && results[0] == PackageManager.PERMISSION_GRANTED) {
            connect();
        } else {
            showResult(false, "Allow \"Nearby devices\" so the app can reach the server, or continue offline.");
        }
    }

    /** Logged in already -> the right home screen; otherwise -> Login. */
    private void goNext() {
        User user = Session.getUser(this);
        Intent intent;
        if (user == null) {
            intent = new Intent(this, LoginActivity.class);
        } else if (user.isAdmin()) {
            intent = new Intent(this, AdminHomeActivity.class);
        } else {
            intent = new Intent(this, StudentHomeActivity.class);
        }
        startActivity(intent);
        finish();
    }
}
