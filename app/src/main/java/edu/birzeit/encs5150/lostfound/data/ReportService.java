package edu.birzeit.encs5150.lostfound.data;

import android.content.Context;

import java.util.UUID;

import edu.birzeit.encs5150.lostfound.data.db.ClaimDao;
import edu.birzeit.encs5150.lostfound.data.db.NotificationDao;
import edu.birzeit.encs5150.lostfound.data.db.ReportDao;
import edu.birzeit.encs5150.lostfound.data.db.SyncQueueDao;
import edu.birzeit.encs5150.lostfound.model.Claim;
import edu.birzeit.encs5150.lostfound.model.Report;
import edu.birzeit.encs5150.lostfound.model.SyncItem;
import edu.birzeit.encs5150.lostfound.model.User;
import edu.birzeit.encs5150.lostfound.util.DateUtils;

/**
 * Everything that changes a report goes through here, so each change also:
 * goes into the SyncQueue (marked Pending Sync), is written to the
 * ActivityLog, and notifies the people involved.
 */
public class ReportService {

    private ReportService() {
    }

    public static OperationResult create(Context context, Report r, User owner) {
        String now = DateUtils.now();
        r.setUserId(owner.getId());
        r.setStatus(Report.STATUS_PENDING);
        r.setCreatedAt(now);
        r.setUpdatedAt(now);
        r.setClientRef(UUID.randomUUID().toString());
        r.setSyncStatus(SyncItem.PENDING);
        long id = new ReportDao(context).insert(r);
        if (id == -1) {
            return OperationResult.error("The report could not be saved.");
        }
        new SyncQueueDao(context).enqueue(SyncItem.TYPE_REPORT, id, SyncItem.OP_CREATE);
        new NotificationDao(context).log(owner.getId(), "REPORT_CREATED", id,
                (r.isLost() ? "Lost" : "Found") + " report: " + r.getTitle());
        Notifier.notifyUser(context, owner.getId(), "Your " + (r.isLost() ? "lost" : "found")
                + " report \"" + r.getTitle() + "\" was submitted and is waiting for approval.", id);
        return OperationResult.success("Report saved.", id);
    }

    public static OperationResult update(Context context, Report r, User user) {
        ReportDao dao = new ReportDao(context);
        Report existing = dao.getById(r.getId());
        if (existing == null) {
            return OperationResult.error("This report does not exist any more.");
        }
        if (existing.getUserId() != user.getId()) {
            return OperationResult.error("You can only edit your own reports.");
        }
        if (!existing.canOwnerChange() || new ClaimDao(context).hasApprovedClaim(r.getId())) {
            return OperationResult.error("This report can no longer be edited.");
        }
        r.setUpdatedAt(DateUtils.now());
        r.setSyncStatus(SyncItem.PENDING);
        if (!dao.updateByOwner(r, user.getId())) {
            return OperationResult.error("The report could not be saved.");
        }
        new SyncQueueDao(context).enqueue(SyncItem.TYPE_REPORT, r.getId(), SyncItem.OP_UPDATE);
        new NotificationDao(context).log(user.getId(), "REPORT_UPDATED", r.getId(), r.getTitle());
        return OperationResult.success("Report updated.", r.getId());
    }

    public static OperationResult withdraw(Context context, Report r, User user) {
        if (r.getUserId() != user.getId()) {
            return OperationResult.error("You can only withdraw your own reports.");
        }
        if (!r.canOwnerChange()) {
            return OperationResult.error("This report can no longer be withdrawn.");
        }
        setStatus(context, r, Report.STATUS_WITHDRAWN);
        closeActiveClaims(context, r, "The report was withdrawn by its owner.");
        new NotificationDao(context).log(user.getId(), "REPORT_WITHDRAWN", r.getId(), r.getTitle());
        return OperationResult.success("Report withdrawn.", r.getId());
    }

    /**
     * Administrator decision on a report: APPROVED, REJECTED, RESOLVED or CLOSED.
     */
    public static OperationResult adminSetStatus(Context context, Report r, String newStatus, User admin) {
        String old = r.getStatus();
        boolean allowed;
        switch (newStatus) {
            case Report.STATUS_APPROVED:
            case Report.STATUS_REJECTED:
                allowed = Report.STATUS_PENDING.equals(old);
                break;
            case Report.STATUS_RESOLVED:
                allowed = Report.STATUS_APPROVED.equals(old);
                break;
            case Report.STATUS_CLOSED:
                allowed = !Report.STATUS_CLOSED.equals(old) && !Report.STATUS_WITHDRAWN.equals(old);
                break;
            default:
                allowed = false;
        }
        if (!allowed) {
            return OperationResult.error("A report that is " + old.toLowerCase() + " cannot become "
                    + newStatus.toLowerCase() + ".");
        }
        setStatus(context, r, newStatus);
        new NotificationDao(context).log(admin.getId(), "ADMIN_REPORT_" + newStatus, r.getId(),
                r.getReference() + " " + r.getTitle() + ": " + old + " -> " + newStatus);

        String message;
        switch (newStatus) {
            case Report.STATUS_APPROVED:
                message = "Your report \"" + r.getTitle() + "\" was approved and is now public.";
                break;
            case Report.STATUS_REJECTED:
                message = "Your report \"" + r.getTitle() + "\" was rejected by the administrator.";
                break;
            case Report.STATUS_RESOLVED:
                message = "Your report \"" + r.getTitle() + "\" was marked as resolved.";
                break;
            default:
                message = "Your report \"" + r.getTitle() + "\" was closed by the administrator.";
        }
        Notifier.notifyUser(context, r.getUserId(), message, r.getId());

        if (!Report.STATUS_APPROVED.equals(newStatus)) {
            closeActiveClaims(context, r, "The report was " + newStatus.toLowerCase() + " by the administrator.");
        }
        return OperationResult.success("Report " + newStatus.toLowerCase() + ".", r.getId());
    }

    private static void setStatus(Context context, Report r, String status) {
        new ReportDao(context).updateStatus(r.getId(), status, DateUtils.now(), SyncItem.PENDING);
        new SyncQueueDao(context).enqueue(SyncItem.TYPE_REPORT, r.getId(), SyncItem.OP_UPDATE);
    }

    /** Pending and under-review claims of a report become CLOSED. */
    private static void closeActiveClaims(Context context, Report r, String note) {
        ClaimDao claimDao = new ClaimDao(context);
        for (Claim c : claimDao.getByReport(r.getId())) {
            if (Claim.STATUS_PENDING.equals(c.getStatus()) || Claim.STATUS_UNDER_REVIEW.equals(c.getStatus())) {
                claimDao.updateStatus(c.getId(), Claim.STATUS_CLOSED, note, DateUtils.now(), SyncItem.PENDING);
                new SyncQueueDao(context).enqueue(SyncItem.TYPE_CLAIM, c.getId(), SyncItem.OP_UPDATE);
                Notifier.notifyUser(context, c.getClaimantId(),
                        "Your claim on \"" + r.getTitle() + "\" was closed. " + note, r.getId());
            }
        }
    }

}
