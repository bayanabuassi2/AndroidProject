package edu.birzeit.encs5150.lostfound.ui.home;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import java.util.List;

import edu.birzeit.encs5150.lostfound.R;
import edu.birzeit.encs5150.lostfound.data.db.ClaimDao;
import edu.birzeit.encs5150.lostfound.data.db.ReportDao;
import edu.birzeit.encs5150.lostfound.model.Report;
import edu.birzeit.encs5150.lostfound.model.ReportFilter;
import edu.birzeit.encs5150.lostfound.model.User;
import edu.birzeit.encs5150.lostfound.ui.common.ListRows;
import edu.birzeit.encs5150.lostfound.ui.common.Refreshable;
import edu.birzeit.encs5150.lostfound.ui.common.ReportNavigator;
import edu.birzeit.encs5150.lostfound.ui.common.UiUtils;
import edu.birzeit.encs5150.lostfound.ui.reports.ReportFormActivity;
import edu.birzeit.encs5150.lostfound.util.Session;

/**
 * Student dashboard: summary cards, shortcuts and recently updated reports.
 * It reloads in onResume, so it is fresh after any action (new report, claim, ...).
 */
public class DashboardFragment extends Fragment implements Refreshable {

    private View root;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_dashboard, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        root = view;
        view.findViewById(R.id.buttonReportLost).setOnClickListener(v ->
                startActivity(ReportFormActivity.newIntent(requireContext(), Report.TYPE_LOST)));
        view.findViewById(R.id.buttonReportFound).setOnClickListener(v ->
                startActivity(ReportFormActivity.newIntent(requireContext(), Report.TYPE_FOUND)));
        view.findViewById(R.id.buttonBrowse).setOnClickListener(v -> {
            ReportFilter filter = new ReportFilter();
            filter.publicOnly = true;
            navigator().openBrowse(filter);
        });
        view.findViewById(R.id.buttonMyActivity).setOnClickListener(v -> openMyActivity());
    }

    @Override
    public void onResume() {
        super.onResume();
        refresh();
    }

    @Override
    public void refresh() {
        User user = Session.getUser(requireContext());
        if (user == null || root == null) {
            return;
        }
        ((TextView) root.findViewById(R.id.textGreeting)).setText("Hello, " + user.getFirstName());

        ReportDao reportDao = new ReportDao(requireContext());
        String[] me = {String.valueOf(user.getId())};
        int activeLost = reportDao.countWhere(
                "r.UserID = ? AND r.Type = 'LOST' AND r.Status IN ('PENDING','APPROVED')", me);
        int found = reportDao.countWhere(
                "r.UserID = ? AND r.Type = 'FOUND' AND r.Status IN ('PENDING','APPROVED')", me);
        int pendingClaims = new ClaimDao(requireContext()).countPendingForUser(user.getId());
        ((TextView) root.findViewById(R.id.textActiveLost)).setText(String.valueOf(activeLost));
        ((TextView) root.findViewById(R.id.textFoundReports)).setText(String.valueOf(found));
        ((TextView) root.findViewById(R.id.textPendingClaims)).setText(String.valueOf(pendingClaims));

        LinearLayout recent = root.findViewById(R.id.recentContainer);
        recent.removeAllViews();
        List<Report> reports = reportDao.getRecentPublic(6);
        if (reports.isEmpty()) {
            UiUtils.showEmpty(recent, "No reports yet.");
        }
        for (Report r : reports) {
            ListRows.addReportCard(recent, r, v -> navigator().openReport(r.getId()));
        }
    }

    private void openMyActivity() {
        if (getActivity() instanceof StudentHomeActivity) {
            ((StudentHomeActivity) getActivity()).openMyActivity();
        }
    }

    private ReportNavigator navigator() {
        return (ReportNavigator) requireActivity();
    }
}
