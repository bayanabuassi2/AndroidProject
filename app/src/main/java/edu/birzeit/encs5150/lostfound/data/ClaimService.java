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

/** Submitting claims and the administrator's decisions on them. */
public class ClaimService {

    private ClaimService() {
    }

    /** Returns null if the user may claim this report, otherwise the reason. */
    public static String whyCannotClaim(Context context, Report report, User user) {
        if (!report.isFound()) {
            return "Only FOUND reports can be claimed.";
        }
        if (report.getUserId() == user.getId()) {
            return "You cannot claim your own report.";
        }
        if (!Report.STATUS_APPROVED.equals(report.getStatus())) {
            return "This report is not open for claims.";
        }
        if (new ClaimDao(context).hasActiveClaim(report.getId(), user.getId())) {
            return "You already have an active claim on this report.";
        }
        return null;
    }

    public static OperationResult submit(Context context, Report report, User user,
                                         String explanation, String privateDetail) {
        String problem = whyCannotClaim(context, report, user);
        if (problem != null) {
            return OperationResult.error(problem);
        }
        Claim claim = new Claim();
        claim.setReportId(report.getId());
        claim.setClaimantId(user.getId());
        claim.setExplanation(explanation.trim());
        claim.setPrivateDetail(privateDetail.trim());
        claim.setStatus(Claim.STATUS_PENDING);
        claim.setSubmittedAt(DateUtils.now());
        claim.setClientRef(UUID.randomUUID().toString());
        claim.setSyncStatus(SyncItem.PENDING);
        long id = new ClaimDao(context).insert(claim);
        if (id == -1) {
            // the partial UNIQUE index refused it
            return OperationResult.error("You already have an active claim on this report.");
        }
        new SyncQueueDao(context).enqueue(SyncItem.TYPE_CLAIM, id, SyncItem.OP_CREATE);
        new NotificationDao(context).log(user.getId(), "CLAIM_SUBMITTED", id, "Claim on " + report.getTitle());
        Notifier.notifyUser(context, user.getId(), "Your claim on \"" + report.getTitle()
                + "\" was submitted. Status: Pending.", report.getId());
        Notifier.notifyUser(context, report.getUserId(), "A student submitted a claim on your found report \""
                + report.getTitle() + "\". The administrator will review it.", report.getId());
        return OperationResult.success("Claim submitted.", id);
    }

    /**
     * Administrator decision. When a claim is APPROVED the found report becomes
     * RESOLVED, the other active claims on it are rejected, and new claims are
     * no longer possible (the report is not open any more).
     */
    public static OperationResult adminDecide(Context context, Claim claim, String newStatus,
                                              String note, User admin) {
        String old = claim.getStatus();
        boolean allowed;
        if (Claim.STATUS_PENDING.equals(old)) {
            allowed = !Claim.STATUS_PENDING.equals(newStatus);
        } else if (Claim.STATUS_UNDER_REVIEW.equals(old)) {
            allowed = !Claim.STATUS_PENDING.equals(newStatus) && !Claim.STATUS_UNDER_REVIEW.equals(newStatus);
        } else if (Claim.STATUS_APPROVED.equals(old)) {
            allowed = Claim.STATUS_CLOSED.equals(newStatus);
        } else {
            allowed = false;   // REJECTED and CLOSED are final
        }
        if (!allowed) {
            return OperationResult.error("A claim that is " + old.toLowerCase().replace('_', ' ')
                    + " cannot become " + newStatus.toLowerCase().replace('_', ' ') + ".");
        }
        ReportDao reportDao = new ReportDao(context);
        Report report = reportDao.getById(claim.getReportId());
        if (report == null) {
            return OperationResult.error("The report of this claim does not exist.");
        }
        if (Claim.STATUS_APPROVED.equals(newStatus) && !Report.STATUS_APPROVED.equals(report.getStatus())) {
            return OperationResult.error("The report is not open any more, so this claim cannot be approved.");
        }

        String now = DateUtils.now();
        ClaimDao claimDao = new ClaimDao(context);
        SyncQueueDao queue = new SyncQueueDao(context);
        NotificationDao log = new NotificationDao(context);

        claimDao.updateStatus(claim.getId(), newStatus, note, now, SyncItem.PENDING);
        queue.enqueue(SyncItem.TYPE_CLAIM, claim.getId(), SyncItem.OP_UPDATE);
        log.log(admin.getId(), "ADMIN_CLAIM_" + newStatus, claim.getId(),
                "Claim #" + claim.getId() + " on " + report.getTitle() + ": " + old + " -> " + newStatus);

        String readable = newStatus.toLowerCase().replace('_', ' ');
        Notifier.notifyUser(context, claim.getClaimantId(), "Your claim on \"" + report.getTitle()
                + "\" is now " + readable + "." + (note == null || note.isEmpty() ? "" : " Note: " + note),
                report.getId());

        if (Claim.STATUS_APPROVED.equals(newStatus)) {
            reportDao.updateStatus(report.getId(), Report.STATUS_RESOLVED, now, SyncItem.PENDING);
            queue.enqueue(SyncItem.TYPE_REPORT, report.getId(), SyncItem.OP_UPDATE);
            log.log(admin.getId(), "ADMIN_REPORT_RESOLVED", report.getId(),
                    report.getReference() + " resolved by approved claim #" + claim.getId());
            Notifier.notifyUser(context, report.getUserId(), "Your found report \"" + report.getTitle()
                    + "\" is resolved: the owner was confirmed. Thank you!", report.getId());
            for (Claim other : claimDao.getByReport(report.getId())) {
                if (other.getId() != claim.getId() && other.isActive()) {
                    claimDao.updateStatus(other.getId(), Claim.STATUS_REJECTED,
                            "The item was returned to another claimant.", now, SyncItem.PENDING);
                    queue.enqueue(SyncItem.TYPE_CLAIM, other.getId(), SyncItem.OP_UPDATE);
                    Notifier.notifyUser(context, other.getClaimantId(), "Your claim on \""
                            + report.getTitle() + "\" was rejected: the item was returned to another claimant.",
                            report.getId());
                }
            }
            return OperationResult.success("Claim approved. Report " + report.getReference()
                    + " is now resolved and the item can be returned.", claim.getId());
        }
        return OperationResult.success("Claim is now " + readable + ".", claim.getId());
    }
}
