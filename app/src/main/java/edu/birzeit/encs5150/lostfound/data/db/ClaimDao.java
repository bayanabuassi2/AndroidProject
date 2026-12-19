package edu.birzeit.encs5150.lostfound.data.db;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;

import java.util.ArrayList;
import java.util.List;

import edu.birzeit.encs5150.lostfound.model.Claim;

/** SQL for the Claim table. */
public class ClaimDao {

    private static final String SELECT_JOINED =
            "SELECT cl.*, r.Title AS ReportTitle, r.Status AS ReportStatus, "
                    + "u.FirstName || ' ' || u.LastName AS ClaimantName, "
                    + "u.Email AS ClaimantEmail, u.StudentNumber AS ClaimantNumber "
                    + "FROM Claim cl "
                    + "JOIN Report r ON cl.ReportID = r.ReportID "
                    + "JOIN User u ON cl.ClaimantID = u.UserID ";

    private final DataBaseHelper helper;

    public ClaimDao(Context context) {
        helper = DataBaseHelper.getInstance(context);
    }

    /** Returns the new ClaimID, or -1 if the partial UNIQUE index refused a second active claim. */
    public long insert(Claim claim) {
        ContentValues cv = new ContentValues();
        cv.put("ReportID", claim.getReportId());
        cv.put("ClaimantID", claim.getClaimantId());
        cv.put("Explanation", claim.getExplanation());
        cv.put("PrivateDetail", claim.getPrivateDetail());
        cv.put("Status", claim.getStatus());
        cv.put("SubmittedAt", claim.getSubmittedAt());
        cv.put("UpdatedAt", claim.getSubmittedAt());
        cv.put("ClientRef", claim.getClientRef());
        cv.put("SyncStatus", claim.getSyncStatus());
        return helper.getWritableDatabase().insert("Claim", null, cv);
    }

    public boolean hasActiveClaim(long reportId, long claimantId) {
        Cursor c = helper.getReadableDatabase().rawQuery(
                "SELECT COUNT(*) FROM Claim WHERE ReportID = ? AND ClaimantID = ? "
                        + "AND Status IN ('PENDING','UNDER_REVIEW','APPROVED')",
                new String[]{String.valueOf(reportId), String.valueOf(claimantId)});
        boolean exists = c.moveToFirst() && c.getInt(0) > 0;
        c.close();
        return exists;
    }

    public boolean hasApprovedClaim(long reportId) {
        Cursor c = helper.getReadableDatabase().rawQuery(
                "SELECT COUNT(*) FROM Claim WHERE ReportID = ? AND Status = 'APPROVED'",
                new String[]{String.valueOf(reportId)});
        boolean exists = c.moveToFirst() && c.getInt(0) > 0;
        c.close();
        return exists;
    }

    public boolean updateStatus(long claimId, String status, String note, String updatedAt, String syncStatus) {
        ContentValues cv = new ContentValues();
        cv.put("Status", status);
        cv.put("DecisionNote", note);
        cv.put("UpdatedAt", updatedAt);
        cv.put("SyncStatus", syncStatus);
        return helper.getWritableDatabase().update("Claim", cv, "ClaimID = ?",
                new String[]{String.valueOf(claimId)}) == 1;
    }

    public void setSync(long claimId, long serverId, String syncStatus) {
        ContentValues cv = new ContentValues();
        if (serverId > 0) {
            cv.put("ServerID", serverId);
        }
        cv.put("SyncStatus", syncStatus);
        helper.getWritableDatabase().update("Claim", cv, "ClaimID = ?",
                new String[]{String.valueOf(claimId)});
    }

    public Claim getById(long id) {
        List<Claim> list = query(SELECT_JOINED + "WHERE cl.ClaimID = ?", new String[]{String.valueOf(id)});
        return list.isEmpty() ? null : list.get(0);
    }

    public List<Claim> getByClaimant(long userId) {
        return query(SELECT_JOINED + "WHERE cl.ClaimantID = ? ORDER BY cl.SubmittedAt DESC",
                new String[]{String.valueOf(userId)});
    }

    public List<Claim> getByReport(long reportId) {
        return query(SELECT_JOINED + "WHERE cl.ReportID = ? ORDER BY cl.SubmittedAt DESC",
                new String[]{String.valueOf(reportId)});
    }

    /** All claims for the administrator; status null = all. */
    public List<Claim> getAll(String status) {
        if (status == null) {
            return query(SELECT_JOINED + "ORDER BY cl.SubmittedAt DESC", null);
        }
        return query(SELECT_JOINED + "WHERE cl.Status = ? ORDER BY cl.SubmittedAt DESC", new String[]{status});
    }

    public int countOpen() {
        Cursor c = helper.getReadableDatabase().rawQuery(
                "SELECT COUNT(*) FROM Claim WHERE Status IN ('PENDING','UNDER_REVIEW')", null);
        int n = c.moveToFirst() ? c.getInt(0) : 0;
        c.close();
        return n;
    }

    public int countPendingForUser(long userId) {
        Cursor c = helper.getReadableDatabase().rawQuery(
                "SELECT COUNT(*) FROM Claim WHERE ClaimantID = ? AND Status IN ('PENDING','UNDER_REVIEW')",
                new String[]{String.valueOf(userId)});
        int n = c.moveToFirst() ? c.getInt(0) : 0;
        c.close();
        return n;
    }

    private List<Claim> query(String sql, String[] args) {
        List<Claim> claims = new ArrayList<>();
        Cursor c = helper.getReadableDatabase().rawQuery(sql, args);
        while (c.moveToNext()) {
            Claim cl = new Claim();
            cl.setId(c.getLong(c.getColumnIndexOrThrow("ClaimID")));
            cl.setReportId(c.getLong(c.getColumnIndexOrThrow("ReportID")));
            cl.setClaimantId(c.getLong(c.getColumnIndexOrThrow("ClaimantID")));
            cl.setExplanation(c.getString(c.getColumnIndexOrThrow("Explanation")));
            cl.setPrivateDetail(c.getString(c.getColumnIndexOrThrow("PrivateDetail")));
            cl.setStatus(c.getString(c.getColumnIndexOrThrow("Status")));
            cl.setSubmittedAt(c.getString(c.getColumnIndexOrThrow("SubmittedAt")));
            cl.setDecisionNote(c.getString(c.getColumnIndexOrThrow("DecisionNote")));
            cl.setUpdatedAt(c.getString(c.getColumnIndexOrThrow("UpdatedAt")));
            cl.setClientRef(c.getString(c.getColumnIndexOrThrow("ClientRef")));
            cl.setServerId(c.getLong(c.getColumnIndexOrThrow("ServerID")));
            cl.setSyncStatus(c.getString(c.getColumnIndexOrThrow("SyncStatus")));
            cl.setReportTitle(c.getString(c.getColumnIndexOrThrow("ReportTitle")));
            cl.setReportStatus(c.getString(c.getColumnIndexOrThrow("ReportStatus")));
            cl.setClaimantName(c.getString(c.getColumnIndexOrThrow("ClaimantName")));
            cl.setClaimantEmail(c.getString(c.getColumnIndexOrThrow("ClaimantEmail")));
            cl.setClaimantStudentNumber(c.getString(c.getColumnIndexOrThrow("ClaimantNumber")));
            claims.add(cl);
        }
        c.close();
        return claims;
    }
}
