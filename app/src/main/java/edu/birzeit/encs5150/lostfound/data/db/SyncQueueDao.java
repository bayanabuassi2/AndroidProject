package edu.birzeit.encs5150.lostfound.data.db;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;

import java.util.ArrayList;
import java.util.List;

import edu.birzeit.encs5150.lostfound.model.SyncItem;
import edu.birzeit.encs5150.lostfound.util.DateUtils;

/** SQL for the SyncQueue table: local changes waiting for the server. */
public class SyncQueueDao {

    private final DataBaseHelper helper;

    public SyncQueueDao(Context context) {
        helper = DataBaseHelper.getInstance(context);
    }

    /**
     * Adds a change to the queue. If the same record already waits in the queue
     * nothing is added: the upload always reads the latest values from SQLite,
     * so one queued item is enough.
     */
    public void enqueue(String recordType, long recordId, String operation) {
        Cursor c = helper.getReadableDatabase().rawQuery(
                "SELECT COUNT(*) FROM SyncQueue WHERE RecordType = ? AND RecordID = ? "
                        + "AND SyncStatus <> ?",
                new String[]{recordType, String.valueOf(recordId), SyncItem.SYNCED});
        boolean waiting = c.moveToFirst() && c.getInt(0) > 0;
        c.close();
        if (waiting) {
            return;
        }
        ContentValues cv = new ContentValues();
        cv.put("RecordType", recordType);
        cv.put("RecordID", recordId);
        cv.put("Operation", operation);
        cv.put("CreatedAt", DateUtils.now());
        cv.put("SyncStatus", SyncItem.PENDING);
        helper.getWritableDatabase().insert("SyncQueue", null, cv);
    }

    /** Items not uploaded yet (pending or failed before), oldest first. */
    public List<SyncItem> getPending() {
        return query("SELECT * FROM SyncQueue WHERE SyncStatus <> ? ORDER BY QueueID ASC",
                new String[]{SyncItem.SYNCED});
    }

    public int countPending() {
        Cursor c = helper.getReadableDatabase().rawQuery(
                "SELECT COUNT(*) FROM SyncQueue WHERE SyncStatus <> ?", new String[]{SyncItem.SYNCED});
        int n = c.moveToFirst() ? c.getInt(0) : 0;
        c.close();
        return n;
    }

    public void markSynced(long queueId) {
        ContentValues cv = new ContentValues();
        cv.put("SyncStatus", SyncItem.SYNCED);
        cv.putNull("LastError");
        helper.getWritableDatabase().update("SyncQueue", cv, "QueueID = ?", new String[]{String.valueOf(queueId)});
    }

    public void markFailed(long queueId, String error) {
        helper.getWritableDatabase().execSQL(
                "UPDATE SyncQueue SET SyncStatus = ?, LastError = ?, Attempts = Attempts + 1 WHERE QueueID = ?",
                new Object[]{SyncItem.FAILED, error, queueId});
    }

    /** Turns an UPDATE that ran first into a CREATE (the server did not have the record yet). */
    public void changeToCreate(long queueId) {
        ContentValues cv = new ContentValues();
        cv.put("Operation", SyncItem.OP_CREATE);
        helper.getWritableDatabase().update("SyncQueue", cv, "QueueID = ?", new String[]{String.valueOf(queueId)});
    }

    private List<SyncItem> query(String sql, String[] args) {
        List<SyncItem> list = new ArrayList<>();
        Cursor c = helper.getReadableDatabase().rawQuery(sql, args);
        while (c.moveToNext()) {
            SyncItem item = new SyncItem();
            item.setId(c.getLong(c.getColumnIndexOrThrow("QueueID")));
            item.setRecordType(c.getString(c.getColumnIndexOrThrow("RecordType")));
            item.setRecordId(c.getLong(c.getColumnIndexOrThrow("RecordID")));
            item.setOperation(c.getString(c.getColumnIndexOrThrow("Operation")));
            item.setCreatedAt(c.getString(c.getColumnIndexOrThrow("CreatedAt")));
            item.setSyncStatus(c.getString(c.getColumnIndexOrThrow("SyncStatus")));
            item.setLastError(c.getString(c.getColumnIndexOrThrow("LastError")));
            list.add(item);
        }
        c.close();
        return list;
    }
}
