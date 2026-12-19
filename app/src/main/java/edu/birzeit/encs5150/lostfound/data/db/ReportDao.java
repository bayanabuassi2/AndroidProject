package edu.birzeit.encs5150.lostfound.data.db;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import edu.birzeit.encs5150.lostfound.model.Report;
import edu.birzeit.encs5150.lostfound.model.ReportFilter;

/** SQL for the Report table. */
public class ReportDao {

    /** Report joined with its category, location and owner names. */
    private static final String SELECT_JOINED =
            "SELECT r.*, c.CategoryName, l.LocationName, u.FirstName, u.LastName, u.Email "
                    + "FROM Report r "
                    + "JOIN Category c ON r.CategoryID = c.CategoryID "
                    + "JOIN CampusLocation l ON r.LocationID = l.LocationID "
                    + "JOIN User u ON r.UserID = u.UserID ";

    private final DataBaseHelper helper;

    public ReportDao(Context context) {
        helper = DataBaseHelper.getInstance(context);
    }

    public long insert(Report r) {
        return helper.getWritableDatabase().insert("Report", null, toValues(r));
    }

    /**
     * Updates the editable fields. "AND UserID = ?" makes sure a user can
     * only change his or her own report, even if a screen had a bug.
     */
    public boolean updateByOwner(Report r, long ownerId) {
        ContentValues cv = new ContentValues();
        cv.put("Title", r.getTitle());
        cv.put("CategoryID", r.getCategoryId());
        cv.put("Description", r.getDescription());
        cv.put("ItemDate", r.getItemDate());
        cv.put("ItemTime", r.getItemTime());
        cv.put("LocationID", r.getLocationId());
        cv.put("ImagePath", r.getImagePath());
        cv.put("ContactPreference", r.getContactPreference());
        cv.put("UpdatedAt", r.getUpdatedAt());
        cv.put("SyncStatus", r.getSyncStatus());
        return helper.getWritableDatabase().update("Report", cv, "ReportID = ? AND UserID = ?",
                new String[]{String.valueOf(r.getId()), String.valueOf(ownerId)}) == 1;
    }

    public boolean updateStatus(long reportId, String status, String updatedAt, String syncStatus) {
        ContentValues cv = new ContentValues();
        cv.put("Status", status);
        cv.put("UpdatedAt", updatedAt);
        cv.put("SyncStatus", syncStatus);
        return helper.getWritableDatabase().update("Report", cv, "ReportID = ?",
                new String[]{String.valueOf(reportId)}) == 1;
    }

    public void setSync(long reportId, long serverId, String syncStatus) {
        ContentValues cv = new ContentValues();
        if (serverId > 0) {
            cv.put("ServerID", serverId);
        }
        cv.put("SyncStatus", syncStatus);
        helper.getWritableDatabase().update("Report", cv, "ReportID = ?",
                new String[]{String.valueOf(reportId)});
    }

    public Report getById(long id) {
        List<Report> list = query(SELECT_JOINED + "WHERE r.ReportID = ?", new String[]{String.valueOf(id)});
        return list.isEmpty() ? null : list.get(0);
    }

    /**
     * Builds one SELECT from the filter. Example for keyword "wallet", type
     * LOST and a category:
     *   ... WHERE (r.Title LIKE '%wallet%' OR r.Description LIKE '%wallet%')
     *       AND r.Type = 'LOST' AND r.CategoryID = 3 ORDER BY r.CreatedAt DESC
     * Values are passed as "?" arguments, never glued into the SQL text.
     */
    public List<Report> search(ReportFilter f) {
        StringBuilder where = new StringBuilder(" WHERE 1 = 1");
        List<String> args = new ArrayList<>();
        if (f.keyword != null && !f.keyword.trim().isEmpty()) {
            where.append(" AND (r.Title LIKE ? OR r.Description LIKE ?)");
            String like = "%" + f.keyword.trim() + "%";
            args.add(like);
            args.add(like);
        }
        if (f.type != null) {
            where.append(" AND r.Type = ?");
            args.add(f.type);
        }
        if (f.categoryId > 0) {
            where.append(" AND r.CategoryID = ?");
            args.add(String.valueOf(f.categoryId));
        }
        if (f.locationId > 0) {
            where.append(" AND r.LocationID = ?");
            args.add(String.valueOf(f.locationId));
        }
        if (f.ownerId > 0) {
            where.append(" AND r.UserID = ?");
            args.add(String.valueOf(f.ownerId));
        }
        if (f.status != null) {
            where.append(" AND r.Status = ?");
            args.add(f.status);
        } else if (f.publicOnly) {
            where.append(" AND r.Status IN ('APPROVED','RESOLVED','CLOSED')");
        }
        String order = f.newestFirst ? " ORDER BY r.CreatedAt DESC, r.ReportID DESC"
                : " ORDER BY r.CreatedAt ASC, r.ReportID ASC";
        return query(SELECT_JOINED + where + order, args.toArray(new String[0]));
    }

    /** Newest public reports for the dashboard. */
    public List<Report> getRecentPublic(int limit) {
        return query(SELECT_JOINED + "WHERE r.Status IN ('APPROVED','RESOLVED') "
                + "ORDER BY r.UpdatedAt DESC LIMIT " + limit, null);
    }

    /** Open reports of the other type, used by the smart matching. */
    public List<Report> getOpenOfType(String type, long excludeId) {
        return query(SELECT_JOINED + "WHERE r.Type = ? AND r.Status = 'APPROVED' AND r.ReportID <> ?",
                new String[]{type, String.valueOf(excludeId)});
    }

    public int countWhere(String condition, String[] args) {
        Cursor c = helper.getReadableDatabase().rawQuery("SELECT COUNT(*) FROM Report r WHERE " + condition, args);
        int n = c.moveToFirst() ? c.getInt(0) : 0;
        c.close();
        return n;
    }

    /** Number of reports in each category (admin chart). */
    public Map<String, Integer> countByCategory() {
        Map<String, Integer> map = new LinkedHashMap<>();
        Cursor c = helper.getReadableDatabase().rawQuery(
                "SELECT c.CategoryName, COUNT(r.ReportID) AS Total FROM Category c "
                        + "LEFT JOIN Report r ON r.CategoryID = c.CategoryID "
                        + "GROUP BY c.CategoryID ORDER BY Total DESC, c.CategoryName", null);
        while (c.moveToNext()) {
            map.put(c.getString(0), c.getInt(1));
        }
        c.close();
        return map;
    }

    private List<Report> query(String sql, String[] args) {
        List<Report> reports = new ArrayList<>();
        Cursor cursor = helper.getReadableDatabase().rawQuery(sql, args);
        while (cursor.moveToNext()) {
            reports.add(read(cursor));
        }
        cursor.close();
        return reports;
    }

    private ContentValues toValues(Report r) {
        ContentValues cv = new ContentValues();
        cv.put("UserID", r.getUserId());
        cv.put("Type", r.getType());
        cv.put("Title", r.getTitle());
        cv.put("CategoryID", r.getCategoryId());
        cv.put("Description", r.getDescription());
        cv.put("ItemDate", r.getItemDate());
        cv.put("ItemTime", r.getItemTime());
        cv.put("LocationID", r.getLocationId());
        cv.put("ImagePath", r.getImagePath());
        cv.put("ContactPreference", r.getContactPreference());
        cv.put("Status", r.getStatus());
        cv.put("CreatedAt", r.getCreatedAt());
        cv.put("UpdatedAt", r.getUpdatedAt());
        cv.put("ClientRef", r.getClientRef());
        cv.put("SyncStatus", r.getSyncStatus());
        return cv;
    }

    private Report read(Cursor c) {
        Report r = new Report();
        r.setId(c.getLong(c.getColumnIndexOrThrow("ReportID")));
        r.setUserId(c.getLong(c.getColumnIndexOrThrow("UserID")));
        r.setType(c.getString(c.getColumnIndexOrThrow("Type")));
        r.setTitle(c.getString(c.getColumnIndexOrThrow("Title")));
        r.setCategoryId(c.getLong(c.getColumnIndexOrThrow("CategoryID")));
        r.setDescription(c.getString(c.getColumnIndexOrThrow("Description")));
        r.setItemDate(c.getString(c.getColumnIndexOrThrow("ItemDate")));
        r.setItemTime(c.getString(c.getColumnIndexOrThrow("ItemTime")));
        r.setLocationId(c.getLong(c.getColumnIndexOrThrow("LocationID")));
        r.setImagePath(c.getString(c.getColumnIndexOrThrow("ImagePath")));
        r.setContactPreference(c.getString(c.getColumnIndexOrThrow("ContactPreference")));
        r.setStatus(c.getString(c.getColumnIndexOrThrow("Status")));
        r.setCreatedAt(c.getString(c.getColumnIndexOrThrow("CreatedAt")));
        r.setUpdatedAt(c.getString(c.getColumnIndexOrThrow("UpdatedAt")));
        r.setClientRef(c.getString(c.getColumnIndexOrThrow("ClientRef")));
        r.setServerId(c.getLong(c.getColumnIndexOrThrow("ServerID")));
        r.setSyncStatus(c.getString(c.getColumnIndexOrThrow("SyncStatus")));
        r.setCategoryName(c.getString(c.getColumnIndexOrThrow("CategoryName")));
        r.setLocationName(c.getString(c.getColumnIndexOrThrow("LocationName")));
        r.setOwnerFirstName(c.getString(c.getColumnIndexOrThrow("FirstName")));
        r.setOwnerLastName(c.getString(c.getColumnIndexOrThrow("LastName")));
        r.setOwnerEmail(c.getString(c.getColumnIndexOrThrow("Email")));
        return r;
    }
}
