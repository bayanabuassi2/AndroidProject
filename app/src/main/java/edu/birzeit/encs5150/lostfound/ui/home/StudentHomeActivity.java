package edu.birzeit.encs5150.lostfound.ui.home;

import androidx.fragment.app.Fragment;

import edu.birzeit.encs5150.lostfound.R;
import edu.birzeit.encs5150.lostfound.model.ReportFilter;
import edu.birzeit.encs5150.lostfound.ui.notifications.NotificationsFragment;
import edu.birzeit.encs5150.lostfound.ui.profile.ProfileFragment;
import edu.birzeit.encs5150.lostfound.ui.reports.ReportListFragment;

/** Student home: Home, Browse, My Activity, Alerts and Profile tabs. */
public class StudentHomeActivity extends BaseHomeActivity {

    public static final String TAB_ALERTS = "alerts";

    @Override
    protected boolean isAdminScreen() {
        return false;
    }

    @Override
    protected int menuRes() {
        return R.menu.menu_student_nav;
    }

    @Override
    protected int firstTab() {
        return R.id.nav_home;
    }

    @Override
    protected int tabForExtra(String extra) {
        return TAB_ALERTS.equals(extra) ? R.id.nav_alerts : 0;
    }

    @Override
    protected Fragment createFragment(int tabId) {
        if (tabId == R.id.nav_browse) {
            ReportFilter filter = new ReportFilter();
            filter.publicOnly = true;
            return ReportListFragment.newInstance(filter, false);
        } else if (tabId == R.id.nav_activity) {
            return new MyActivityFragment();
        } else if (tabId == R.id.nav_alerts) {
            return new NotificationsFragment();
        } else if (tabId == R.id.nav_profile) {
            return new ProfileFragment();
        }
        return new DashboardFragment();
    }

    @Override
    protected String titleFor(int tabId) {
        if (tabId == R.id.nav_browse) {
            return getString(R.string.title_browse);
        } else if (tabId == R.id.nav_activity) {
            return getString(R.string.my_activity);
        } else if (tabId == R.id.nav_alerts) {
            return getString(R.string.title_notifications);
        } else if (tabId == R.id.nav_profile) {
            return getString(R.string.title_profile);
        }
        return getString(R.string.app_name);
    }

    /** Opens the Browse tab with a given filter (a saved search, a dashboard shortcut, ...). */
    @Override
    public void openBrowse(ReportFilter filter) {
        showTab(R.id.nav_browse, ReportListFragment.newInstance(filter, false));
    }

    public void openMyActivity() {
        selectTab(R.id.nav_activity);
    }
}
