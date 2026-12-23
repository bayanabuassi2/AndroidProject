package edu.birzeit.encs5150.lostfound.ui.reports;

import android.graphics.Bitmap;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import java.util.List;

import edu.birzeit.encs5150.lostfound.R;
import edu.birzeit.encs5150.lostfound.data.ClaimService;
import edu.birzeit.encs5150.lostfound.data.OperationResult;
import edu.birzeit.encs5150.lostfound.data.ReportService;
import edu.birzeit.encs5150.lostfound.data.db.ClaimDao;
import edu.birzeit.encs5150.lostfound.data.db.FavoriteDao;
import edu.birzeit.encs5150.lostfound.data.db.NotificationDao;
import edu.birzeit.encs5150.lostfound.data.db.ReportDao;
import edu.birzeit.encs5150.lostfound.data.sync.SyncAsyncTask;
import edu.birzeit.encs5150.lostfound.model.Claim;
import edu.birzeit.encs5150.lostfound.model.MatchResult;
import edu.birzeit.encs5150.lostfound.model.Report;
import edu.birzeit.encs5150.lostfound.model.User;
import edu.birzeit.encs5150.lostfound.ui.claims.ClaimFormActivity;
import edu.birzeit.encs5150.lostfound.ui.claims.ClaimReviewActivity;
import edu.birzeit.encs5150.lostfound.ui.common.ListRows;
import edu.birzeit.encs5150.lostfound.ui.common.ReportNavigator;
import edu.birzeit.encs5150.lostfound.ui.common.UiUtils;
import edu.birzeit.encs5150.lostfound.util.DateUtils;
import edu.birzeit.encs5150.lostfound.util.ImageUtils;
import edu.birzeit.encs5150.lostfound.util.MatchEngine;
import edu.birzeit.encs5150.lostfound.util.Session;

/**
 * The details part of the list / details fragment pair.
 * Shows only permitted information (never the owner's phone or email to
 * other students) and the actions allowed for the current user:
 *  - owner: Edit / Withdraw while the status allows it
 *  - other student: Save, Submit Claim (FOUND reports)
 *  - administrator: Approve / Reject / Mark Resolved / Close, and the claims
 * Lost reports also show "Possible Match" found reports (MatchEngine).
 */
public class ReportDetailsFragment extends Fragment {

    private static final String ARG_ID = "report_id";

    private long reportId;
    private Report report;
    private User user;
    private View root;

    public static ReportDetailsFragment newInstance(long reportId) {
        ReportDetailsFragment f = new ReportDetailsFragment();
        Bundle args = new Bundle();
        args.putLong(ARG_ID, reportId);
        f.setArguments(args);
        return f;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_report_details, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        root = view;
        reportId = getArguments() == null ? 0 : getArguments().getLong(ARG_ID);
        view.findViewById(R.id.buttonDetailsBack).setOnClickListener(v ->
                requireActivity().getOnBackPressedDispatcher().onBackPressed());
    }

    @Override
    public void onResume() {
        super.onResume();
        load();
    }

    private void load() {
        user = Session.getUser(requireContext());
        report = new ReportDao(requireContext()).getById(reportId);
        if (user == null) {
            return;
        }
        boolean own = report != null && report.getUserId() == user.getId();
        boolean isPublic = report != null && (Report.STATUS_APPROVED.equals(report.getStatus())
                || Report.STATUS_RESOLVED.equals(report.getStatus()) || Report.STATUS_CLOSED.equals(report.getStatus()));
        if (report == null || (!user.isAdmin() && !own && !isPublic)) {
            UiUtils.toast(requireContext(), "This report is not available.");
            requireActivity().getOnBackPressedDispatcher().onBackPressed();
            return;
        }

        ((TextView) root.findViewById(R.id.textReference)).setText(report.getReference());
        UiUtils.setBadge(root.findViewById(R.id.textDetailsType), UiUtils.typeLabel(report.getType()));
        UiUtils.setBadge(root.findViewById(R.id.textDetailsStatus), UiUtils.reportStatusLabel(report.getStatus()));
        TextView sync = root.findViewById(R.id.textDetailsSync);
        sync.setText(UiUtils.syncLabel(report.getSyncStatus()));
        ((TextView) root.findViewById(R.id.textDetailsTitle)).setText(report.getTitle());
        ((TextView) root.findViewById(R.id.textDetailsDescription)).setText(report.getDescription());

        // the photo is optional: show it only if there is one
        Bitmap bitmap = ImageUtils.loadThumbnail(report.getImagePath(), 900);
        ((ImageView) root.findViewById(R.id.imagePhoto)).setImageBitmap(bitmap);
        root.findViewById(R.id.photoBox).setVisibility(bitmap == null ? View.GONE : View.VISIBLE);

        showInfo(own);
        setupFavorite();
        setupActions(own);
        showClaims(own);
        showMatches();
    }

    private void showInfo(boolean own) {
        LinearLayout info = root.findViewById(R.id.infoContainer);
        info.removeAllViews();
        addInfo(info, "Category", report.getCategoryName());
        addInfo(info, "Campus location", report.getLocationName());
        String when = DateUtils.prettyDay(report.getItemDate())
                + (report.getItemTime() == null ? "" : ", around " + report.getItemTime());
        addInfo(info, report.isLost() ? "Lost on" : "Found on", when);
        // only the first name and the initial of the last name; no phone, no email
        String by = report.getOwnerFirstName() + " " + report.getOwnerLastName().charAt(0) + ".";
        addInfo(info, "Reported by", own ? "You" : by);
        addInfo(info, "Contact", UiUtils.contactLabel(report.getContactPreference()));
        addInfo(info, "Reported", DateUtils.prettyDateTime(report.getCreatedAt()));
    }

    private void addInfo(LinearLayout parent, String label, String value) {
        View row = LayoutInflater.from(requireContext()).inflate(R.layout.item_info_row, parent, false);
        ((TextView) row.findViewById(R.id.textInfoLabel)).setText(label);
        ((TextView) row.findViewById(R.id.textInfoValue)).setText(value);
        parent.addView(row);
    }

    /** Save / unsave the report in the user's favorites. */
    private void setupFavorite() {
        ImageButton heart = root.findViewById(R.id.buttonFavorite);
        if (user.isAdmin()) {
            heart.setVisibility(View.GONE);
            return;
        }
        FavoriteDao dao = new FavoriteDao(requireContext());
        heart.setImageResource(dao.isFavorite(user.getId(), report.getId()) ? R.drawable.ic_favorite : R.drawable.ic_favorite_border);
        heart.setOnClickListener(v -> {
            boolean saved;
            if (dao.isFavorite(user.getId(), report.getId())) {
                dao.removeFavorite(user.getId(), report.getId());
                saved = false;
            } else {
                saved = dao.addFavorite(user.getId(), report.getId());
                new NotificationDao(requireContext()).log(user.getId(), "FAVORITE_ADDED", report.getId(), report.getTitle());
            }
            heart.setImageResource(saved ? R.drawable.ic_favorite : R.drawable.ic_favorite_border);
            UiUtils.toast(requireContext(), saved ? "Saved to your favorites" : "Removed from favorites");
        });
    }

    private void setupActions(boolean own) {
        Button claim = root.findViewById(R.id.buttonClaim);
        TextView claimInfo = root.findViewById(R.id.textClaimInfo);
        View ownerActions = root.findViewById(R.id.ownerActions);
        View adminActions = root.findViewById(R.id.adminActions);
        claim.setVisibility(View.GONE);
        claimInfo.setVisibility(View.GONE);
        ownerActions.setVisibility(View.GONE);
        adminActions.setVisibility(View.GONE);

        if (user.isAdmin()) {
            adminActions.setVisibility(View.VISIBLE);
            String s = report.getStatus();
            setAdminButton(R.id.buttonApprove, Report.STATUS_PENDING.equals(s), Report.STATUS_APPROVED,
                    "Approve this report? It becomes public.");
            setAdminButton(R.id.buttonReject, Report.STATUS_PENDING.equals(s), Report.STATUS_REJECTED,
                    "Reject this report? It will not be shown to students.");
            setAdminButton(R.id.buttonResolve, Report.STATUS_APPROVED.equals(s), Report.STATUS_RESOLVED,
                    "Mark this report as resolved? Open claims on it will be closed.");
            setAdminButton(R.id.buttonCloseReport, !Report.STATUS_CLOSED.equals(s) && !Report.STATUS_WITHDRAWN.equals(s),
                    Report.STATUS_CLOSED, "Close this report? It stays in the history.");
            return;
        }

        if (own) {
            boolean canChange = report.canOwnerChange() && !new ClaimDao(requireContext()).hasApprovedClaim(report.getId());
            if (canChange) {
                ownerActions.setVisibility(View.VISIBLE);
                root.findViewById(R.id.buttonEdit).setOnClickListener(v ->
                        startActivity(ReportFormActivity.editIntent(requireContext(), report.getId())));
                root.findViewById(R.id.buttonWithdraw).setOnClickListener(v ->
                        UiUtils.confirm(requireContext(), "Withdraw report",
                                "Withdraw \"" + report.getTitle() + "\"? It will no longer be public.",
                                getString(R.string.withdraw), () -> {
                                    OperationResult r = ReportService.withdraw(requireContext(), report, user);
                                    afterChange(r);
                                }));
            } else {
                showNote(claimInfo, "This report is " + UiUtils.reportStatusLabel(report.getStatus()).toLowerCase()
                        + ", so it can no longer be edited.");
            }
            if (Report.STATUS_PENDING.equals(report.getStatus())) {
                showNote(claimInfo, "Your report is waiting for the administrator's approval. "
                        + "Other students will see it after it is approved.");
            }
            return;
        }

        if (report.isFound()) {
            String reason = ClaimService.whyCannotClaim(requireContext(), report, user);
            if (reason == null) {
                claim.setVisibility(View.VISIBLE);
                claim.setOnClickListener(v -> startActivity(ClaimFormActivity.newIntent(requireContext(), report.getId())));
            } else if (Report.STATUS_RESOLVED.equals(report.getStatus())) {
                showNote(claimInfo, "This item was returned to its owner.");
            } else {
                showNote(claimInfo, reason + " Follow it in My Activity > My claims.");
            }
        }
    }

    private void setAdminButton(int id, boolean enabled, String newStatus, String question) {
        Button b = root.findViewById(id);
        b.setEnabled(enabled);
        b.setOnClickListener(v -> UiUtils.confirm(requireContext(), b.getText().toString(), question,
                b.getText().toString(), () -> {
                    OperationResult r = ReportService.adminSetStatus(requireContext(), report, newStatus, user);
                    afterChange(r);
                }));
    }

    private void afterChange(OperationResult r) {
        if (!r.ok) {
            UiUtils.info(requireContext(), "Not possible", r.message);
            return;
        }
        UiUtils.toast(requireContext(), r.message);
        SyncAsyncTask.startIfPossible(requireContext(), null);
        ((ReportNavigator) requireActivity()).refreshIndicator();
        load();
    }

    private void showNote(TextView note, String text) {
        note.setText(text);
        note.setVisibility(View.VISIBLE);
    }

    /** The administrator sees every claim; the finder only sees how many claims there are. */
    private void showClaims(boolean own) {
        TextView header = root.findViewById(R.id.headerClaims);
        LinearLayout container = root.findViewById(R.id.claimsContainer);
        container.removeAllViews();
        header.setVisibility(View.GONE);
        if (!report.isFound() || (!user.isAdmin() && !own)) {
            return;
        }
        List<Claim> claims = new ClaimDao(requireContext()).getByReport(report.getId());
        header.setVisibility(View.VISIBLE);
        if (claims.isEmpty()) {
            ListRows.addRow(container, "No claims yet", null, null, null, null);
            return;
        }
        if (!user.isAdmin()) {
            ListRows.addRow(container, claims.size() + (claims.size() == 1 ? " claim" : " claims") + " submitted",
                    "The administrator reviews claims and confirms the owner.", null, null, null);
            return;
        }
        for (Claim c : claims) {
            ListRows.addRow(container, c.getClaimantName(), "Claim #" + c.getId(),
                    "Submitted " + DateUtils.prettyDateTime(c.getSubmittedAt()),
                    UiUtils.claimStatusLabel(c.getStatus()), v -> startActivity(ClaimReviewActivity.newIntent(requireContext(), c.getId())));
        }
    }

    /**
     * When a LOST report is opened, possible matching FOUND reports are shown.
     */
    private void showMatches() {
        TextView header = root.findViewById(R.id.headerMatches);
        TextView note = root.findViewById(R.id.textMatchNote);
        LinearLayout container = root.findViewById(R.id.matchesContainer);
        container.removeAllViews();
        boolean open = Report.STATUS_APPROVED.equals(report.getStatus()) || Report.STATUS_PENDING.equals(report.getStatus());
        boolean show = open && report.isLost();
        header.setVisibility(show ? View.VISIBLE : View.GONE);
        note.setVisibility(show ? View.VISIBLE : View.GONE);
        if (!show) {
            return;
        }
        List<MatchResult> matches = MatchEngine.findMatches(requireContext(), report);
        if (matches.isEmpty()) {
            ListRows.addRow(container, "No possible matches yet",
                    "We compare category, location, keywords and dates. Check again later.", null, null, null);
        }
        for (MatchResult m : matches) {
            ListRows.addMatchCard(container, m, v -> ((ReportNavigator) requireActivity()).openReport(m.getReport().getId()));
        }
    }
}
