package edu.birzeit.encs5150.lostfound.data.db;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;

import java.util.ArrayList;
import java.util.List;

import edu.birzeit.encs5150.lostfound.model.ActivityLogEntry;
import edu.birzeit.encs5150.lostfound.model.AppNotification;
import edu.birzeit.encs5150.lostfound.util.DateUtils;

/** SQL for the Notification and ActivityLog tables. */
public class NotificationDao {

    private final DataBaseHelper helper;

    public NotificationDao(Context context) {
        helper = DataBaseHelper.getInstance(context);
    }

    // ---------------- Notification ----------------

    public long add(long userId, String message, long relatedReportId) {
        ContentValues cv = new ContentValues();
        cv.put("UserID", userId);
        cv.put("Message", message);
        cv.put("CreatedAt", DateUtils.now());
        cv.put("IsRead", 0);
        if (relatedReportId > 0) {
            cv.put("RelatedReportID", relatedReportId);
        }
        return helper.getWritableDatabase().insert("Notification", null, cv);
    }

    public List<AppNotification> getForUser(long userId) {
        List<AppNotification> list = new ArrayList<>();
        Cursor c = helper.getReadableDatabase().rawQuery(
                "SELECT * FROM Notification WHERE UserID = ? ORDER BY IsRead ASC, CreatedAt DESC, NotificationID DESC",
                new String[]{String.valueOf(userId)});
        while (c.moveToNext()) {
            AppNotification n = new AppNotification();
            n.setId(c.getLong(c.getColumnIndexOrThrow("NotificationID")));
            n.setUserId(c.getLong(c.getColumnIndexOrThrow("UserID")));
            n.setMessage(c.getString(c.getColumnIndexOrThrow("Message")));
            n.setCreatedAt(c.getString(c.getColumnIndexOrThrow("CreatedAt")));
            n.setRead(c.getInt(c.getColumnIndexOrThrow("IsRead")) == 1);
            n.setRelatedReportId(c.getLong(c.getColumnIndexOrThrow("RelatedReportID")));
            list.add(n);
        }
        c.close();
        return list;
    }

    public int countUnread(long userId) {
        Cursor c = helper.getReadableDatabase().rawQuery(
                "SELECT COUNT(*) FROM Notification WHERE UserID = ? AND IsRead = 0",
                new String[]{String.valueOf(userId)});
        int n = c.moveToFirst() ? c.getInt(0) : 0;
        c.close();
        return n;
    }

    public void markRead(long notificationId, long userId) {
        ContentValues cv = new ContentValues();
        cv.put("IsRead", 1);
        helper.getWritableDatabase().update("Notification", cv, "NotificationID = ? AND UserID = ?",
                new String[]{String.valueOf(notificationId), String.valueOf(userId)});
    }

    public void markAllRead(long userId) {
        ContentValues cv = new ContentValues();
        cv.put("IsRead", 1);
        helper.getWritableDatabase().update("Notification", cv, "UserID = ?",
                new String[]{String.valueOf(userId)});
    }

    // ---------------- ActivityLog ----------------

    public void log(long userId, String actionType, long relatedRecordId, String details) {
        ContentValues cv = new ContentValues();
        cv.put("UserID", userId);
        cv.put("ActionType", actionType);
        if (relatedRecordId > 0) {
            cv.put("RelatedRecordID", relatedRecordId);
        }
        cv.put("ActionDate", DateUtils.now());
        cv.put("Details", details);
        helper.getWritableDatabase().insert("ActivityLog", null, cv);
    }

    public List<ActivityLogEntry> getForUser(long userId, int limit) {
        return queryLog("WHERE a.UserID = ?", new String[]{String.valueOf(userId)}, limit);
    }

    /** Audit table of the administrator: every action whose type starts with ADMIN_. */
    public List<ActivityLogEntry> getAdminActions(int limit) {
        return queryLog("WHERE a.ActionType LIKE 'ADMIN_%'", null, limit);
    }

    private List<ActivityLogEntry> queryLog(String where, String[] args, int limit) {
        List<ActivityLogEntry> list = new ArrayList<>();
        Cursor c = helper.getReadableDatabase().rawQuery(
                "SELECT a.*, u.FirstName || ' ' || u.LastName AS UserName FROM ActivityLog a "
                        + "JOIN User u ON a.UserID = u.UserID " + where
                        + " ORDER BY a.ActionDate DESC, a.ActivityID DESC LIMIT " + limit, args);
        while (c.moveToNext()) {
            ActivityLogEntry e = new ActivityLogEntry();
            e.setId(c.getLong(c.getColumnIndexOrThrow("ActivityID")));
            e.setUserId(c.getLong(c.getColumnIndexOrThrow("UserID")));
            e.setActionType(c.getString(c.getColumnIndexOrThrow("ActionType")));
            e.setRelatedRecordId(c.getLong(c.getColumnIndexOrThrow("RelatedRecordID")));
            e.setActionDate(c.getString(c.getColumnIndexOrThrow("ActionDate")));
            e.setDetails(c.getString(c.getColumnIndexOrThrow("Details")));
            e.setUserName(c.getString(c.getColumnIndexOrThrow("UserName")));
            list.add(e);
        }
        c.close();
        return list;
    }
}
