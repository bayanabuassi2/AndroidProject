package edu.birzeit.encs5150.lostfound.ui.common;

import android.app.Activity;
import android.content.Context;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.core.content.ContextCompat;

import edu.birzeit.encs5150.lostfound.R;
import edu.birzeit.encs5150.lostfound.model.Claim;
import edu.birzeit.encs5150.lostfound.model.Report;
import edu.birzeit.encs5150.lostfound.model.SyncItem;

/** Small helpers shared by all screens (toasts, dialogs, badges, empty states, labels). */
public class UiUtils {

    private UiUtils() {
    }

    public static void toast(Context context, String message) {
        Toast.makeText(context, message, Toast.LENGTH_SHORT).show();
    }

    /** "Are you sure?" dialog; onYes runs only when the user confirms. */
    public static void confirm(Context context, String title, String message, String yesText, Runnable onYes) {
        new AlertDialog.Builder(context)
                .setTitle(title)
                .setMessage(message)
                .setPositiveButton(yesText, (dialog, which) -> onYes.run())
                .setNegativeButton(R.string.cancel, null)
                .show();
    }

    public static void info(Context context, String title, String message) {
        new AlertDialog.Builder(context)
                .setTitle(title)
                .setMessage(message)
                .setPositiveButton(R.string.ok, null)
                .show();
    }

    public static int dp(Context context, int value) {
        return Math.round(value * context.getResources().getDisplayMetrics().density);
    }

    /** Sets up the included view_top_bar: title and a back arrow that closes the screen. */
    public static void setupTopBar(Activity activity, String title) {
        TextView titleView = activity.findViewById(R.id.topBarTitle);
        titleView.setText(title);
        activity.findViewById(R.id.topBarBack).setOnClickListener(v -> activity.finish());
    }

    /** Short status text, for example LOST, FOUND, Pending, Approved (style LF.Badge). */
    public static void setBadge(TextView badge, String text) {
        badge.setText(text);
        badge.setVisibility(View.VISIBLE);
    }

    /** Colours a round dot (bg_dot) such as the connection indicator. */
    public static void setDotColor(View dot, int color) {
        Drawable d = dot.getBackground();
        if (d instanceof GradientDrawable) {
            ((GradientDrawable) d.mutate()).setColor(color);
        }
    }

    public static int color(Context context, int colorRes) {
        return ContextCompat.getColor(context, colorRes);
    }

    // ---------------- labels ----------------

    public static String typeLabel(String type) {
        return Report.TYPE_LOST.equals(type) ? "LOST" : "FOUND";
    }

    public static String reportStatusLabel(String status) {
        if (status == null) {
            return "";
        }
        switch (status) {
            case Report.STATUS_PENDING:
                return "Pending Approval";
            case Report.STATUS_APPROVED:
                return "Open";
            case Report.STATUS_REJECTED:
                return "Rejected";
            case Report.STATUS_RESOLVED:
                return "Resolved";
            case Report.STATUS_CLOSED:
                return "Closed";
            case Report.STATUS_WITHDRAWN:
                return "Withdrawn";
            default:
                return status;
        }
    }

    public static String claimStatusLabel(String status) {
        if (status == null) {
            return "";
        }
        switch (status) {
            case Claim.STATUS_PENDING:
                return "Pending";
            case Claim.STATUS_UNDER_REVIEW:
                return "Under Review";
            case Claim.STATUS_APPROVED:
                return "Approved";
            case Claim.STATUS_REJECTED:
                return "Rejected";
            case Claim.STATUS_CLOSED:
                return "Closed";
            default:
                return status;
        }
    }

    public static String syncLabel(String syncStatus) {
        if (SyncItem.PENDING.equals(syncStatus)) {
            return "Pending Sync";
        }
        if (SyncItem.FAILED.equals(syncStatus)) {
            return "Sync failed";
        }
        return "Synced";
    }

    public static String contactLabel(String preference) {
        if (Report.CONTACT_PHONE.equals(preference)) {
            return "Phone (after an approved claim)";
        }
        if (Report.CONTACT_EMAIL.equals(preference)) {
            return "Email (after an approved claim)";
        }
        return "In the app";
    }

    /** "REPORT_CREATED" -> "Report created" */
    public static String actionLabel(String actionType) {
        if (actionType == null) {
            return "";
        }
        String s = actionType.replace("ADMIN_", "").replace('_', ' ').toLowerCase();
        return s.isEmpty() ? s : Character.toUpperCase(s.charAt(0)) + s.substring(1);
    }

    // ---------------- empty state ----------------

    public static void showEmpty(ViewGroup container, String message) {
        TextView v = (TextView) LayoutInflater.from(container.getContext())
                .inflate(R.layout.view_empty_state, container, false);
        v.setText(message);
        container.addView(v);
    }
}
