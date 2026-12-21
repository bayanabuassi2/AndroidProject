package edu.birzeit.encs5150.lostfound.ui.home;

import android.Manifest;
import android.content.Context;
import android.content.Intent;
import android.net.ConnectivityManager;
import android.net.Network;
import android.os.Build;
import android.os.Bundle;
import android.view.MenuItem;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;

import com.google.android.material.bottomnavigation.BottomNavigationView;

import edu.birzeit.encs5150.lostfound.R;
import edu.birzeit.encs5150.lostfound.data.db.SyncQueueDao;
import edu.birzeit.encs5150.lostfound.data.sync.SyncAsyncTask;
import edu.birzeit.encs5150.lostfound.data.sync.SyncManager;
import edu.birzeit.encs5150.lostfound.model.User;
import edu.birzeit.encs5150.lostfound.ui.common.Guard;
import edu.birzeit.encs5150.lostfound.ui.common.Refreshable;
import edu.birzeit.encs5150.lostfound.ui.common.ReportNavigator;
import edu.birzeit.encs5150.lostfound.ui.common.UiUtils;
import edu.birzeit.encs5150.lostfound.ui.reports.ReportDetailsFragment;
import edu.birzeit.encs5150.lostfound.util.NetworkUtil;
import edu.birzeit.encs5150.lostfound.util.SharedPrefManager;

/**
 * Shared code of the student and administrator home screens:
 *  - bottom navigation that swaps fragments (Exp 7 fragment transactions)
 *  - list -> details: the details fragment replaces the list and is added to the back stack
 *  - the small connection / sync indicator in the header
 *  - automatic sync when the network comes back
 */
public abstract class BaseHomeActivity extends AppCompatActivity implements ReportNavigator {

    public static final String EXTRA_OPEN_TAB = "open_tab";
    private static final String STATE_TAB = "current_tab";

    protected User user;
    protected BottomNavigationView bottomNav;
    private TextView textTitle;
    private TextView indicatorText;
    private android.view.View indicatorDot;
    private int currentTab;
    private ConnectivityManager.NetworkCallback networkCallback;

    protected abstract boolean isAdminScreen();

    protected abstract int menuRes();

    protected abstract int firstTab();

    /** Menu id for an "open this tab" extra (notifications use it), or 0. */
    protected abstract int tabForExtra(String extra);

    protected abstract Fragment createFragment(int tabId);

    protected abstract String titleFor(int tabId);

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        user = Guard.requireUser(this, isAdminScreen());
        if (user == null) {
            return;
        }
        setContentView(R.layout.activity_home);
        textTitle = findViewById(R.id.textHomeTitle);
        indicatorText = findViewById(R.id.indicatorText);
        indicatorDot = findViewById(R.id.indicatorDot);
        findViewById(R.id.indicatorContainer).setOnClickListener(v ->
                startActivity(new Intent(this, SyncActivity.class)));

        bottomNav = findViewById(R.id.bottomNav);
        bottomNav.inflateMenu(menuRes());
        bottomNav.setOnItemSelectedListener(item -> {
            showTab(item.getItemId(), createFragment(item.getItemId()));
            return true;
        });
        // Tapping the current tab again closes an open details screen
        bottomNav.setOnItemReselectedListener(item ->
                getSupportFragmentManager().popBackStack(null, FragmentManager.POP_BACK_STACK_INCLUSIVE));

        if (savedInstanceState == null) {
            int tab = tabForExtra(getIntent().getStringExtra(EXTRA_OPEN_TAB));
            selectTab(tab != 0 ? tab : firstTab());
        } else {
            // after a rotation or the dark mode switch the fragments come back by themselves
            currentTab = savedInstanceState.getInt(STATE_TAB, firstTab());
            textTitle.setText(titleFor(currentTab));
        }
        askForNotificationPermission();
    }

    @Override
    protected void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putInt(STATE_TAB, currentTab);
    }

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        int tab = tabForExtra(intent.getStringExtra(EXTRA_OPEN_TAB));
        if (tab != 0) {
            selectTab(tab);
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        user = Guard.requireUser(this, isAdminScreen());
        if (user != null) {
            refreshIndicator();
        }
    }

    @Override
    protected void onStart() {
        super.onStart();
        registerNetworkCallback();
        quietSync();
    }

    @Override
    protected void onStop() {
        super.onStop();
        unregisterNetworkCallback();
    }

    // ---------------- tabs and fragments ----------------

    public void selectTab(int tabId) {
        MenuItem item = bottomNav.getMenu().findItem(tabId);
        if (item != null) {
            item.setChecked(true);
        }
        showTab(tabId, createFragment(tabId));
    }

    /** Puts the fragment of a tab in the container (the back stack of the old tab is cleared). */
    protected void showTab(int tabId, Fragment fragment) {
        MenuItem item = bottomNav.getMenu().findItem(tabId);
        if (item != null && !item.isChecked()) {
            item.setChecked(true);
        }
        FragmentManager fm = getSupportFragmentManager();
        fm.popBackStack(null, FragmentManager.POP_BACK_STACK_INCLUSIVE);
        fm.beginTransaction()
                .replace(R.id.fragmentContainer, fragment)
                .commit();
        currentTab = tabId;
        textTitle.setText(titleFor(tabId));
    }

    /** Shows a fragment in the current tab, on top of the back stack. */
    protected void pushFragment(Fragment fragment) {
        getSupportFragmentManager().beginTransaction()
                .replace(R.id.fragmentContainer, fragment)
                .addToBackStack(null)
                .commit();
    }

    @Override
    public void openReport(long reportId) {
        pushFragment(ReportDetailsFragment.newInstance(reportId));
    }

    // ---------------- connection and sync indicator ----------------

    @Override
    public void refreshIndicator() {
        if (indicatorText == null) {
            return;
        }
        boolean online = NetworkUtil.isOnline(this);
        int pending = new SyncQueueDao(this).countPending();
        boolean reachable = SharedPrefManager.getInstance(this)
                .readBoolean(SharedPrefManager.KEY_SERVER_REACHABLE, false);
        int color;
        String text;
        if (SyncAsyncTask.isRunning()) {
            color = R.color.pending;
            text = getString(R.string.syncing);
        } else if (!online) {
            color = R.color.offline;
            text = pending > 0 ? "Offline · " + pending : getString(R.string.offline);
        } else if (pending > 0) {
            color = R.color.pending;
            text = pending + " pending";
        } else if (!reachable) {
            color = R.color.pending;
            text = getString(R.string.server_unknown);
        } else {
            color = R.color.online;
            text = getString(R.string.synced);
        }
        UiUtils.setDotColor(indicatorDot, UiUtils.color(this, color));
        indicatorText.setText(text);
    }

    /** Uploads pending changes in the background when it is possible. */
    protected void quietSync() {
        if (new SyncQueueDao(this).countPending() == 0) {
            return;
        }
        SyncAsyncTask.startIfPossible(this, new SyncAsyncTask.Listener() {
            @Override
            public void onSyncProgress(String message) {
                refreshIndicator();
            }

            @Override
            public void onSyncFinished(SyncManager.SyncResult result) {
                if (isFinishing() || isDestroyed()) {
                    return;
                }
                refreshIndicator();
                Fragment f = getSupportFragmentManager().findFragmentById(R.id.fragmentContainer);
                if (f instanceof Refreshable && f.isAdded()) {
                    ((Refreshable) f).refresh();
                }
            }
        });
        refreshIndicator();
    }

    /** When the connection returns, pending records are synchronized automatically. */
    private void registerNetworkCallback() {
        ConnectivityManager cm = (ConnectivityManager) getSystemService(Context.CONNECTIVITY_SERVICE);
        if (cm == null || networkCallback != null) {
            return;
        }
        networkCallback = new ConnectivityManager.NetworkCallback() {
            @Override
            public void onAvailable(@NonNull Network network) {
                runOnUiThread(() -> {
                    refreshIndicator();
                    quietSync();
                });
            }

            @Override
            public void onLost(@NonNull Network network) {
                runOnUiThread(() -> refreshIndicator());
            }
        };
        try {
            cm.registerDefaultNetworkCallback(networkCallback);
        } catch (Exception e) {
            networkCallback = null;
        }
    }

    private void unregisterNetworkCallback() {
        ConnectivityManager cm = (ConnectivityManager) getSystemService(Context.CONNECTIVITY_SERVICE);
        if (cm != null && networkCallback != null) {
            try {
                cm.unregisterNetworkCallback(networkCallback);
            } catch (Exception ignored) {
                // already unregistered
            }
        }
        networkCallback = null;
    }

    /** Android 13+ asks the user before showing notifications (Exp 3: check at runtime). */
    private void askForNotificationPermission() {
        if (Build.VERSION.SDK_INT >= 33
                && checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS)
                != android.content.pm.PackageManager.PERMISSION_GRANTED) {
            requestPermissions(new String[]{Manifest.permission.POST_NOTIFICATIONS}, 7);
        }
    }
}
