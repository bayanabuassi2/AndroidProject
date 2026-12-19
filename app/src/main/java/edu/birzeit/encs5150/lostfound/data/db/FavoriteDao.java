package edu.birzeit.encs5150.lostfound.data.db;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;

import java.util.ArrayList;
import java.util.List;

import edu.birzeit.encs5150.lostfound.model.Report;
import edu.birzeit.encs5150.lostfound.model.ReportFilter;
import edu.birzeit.encs5150.lostfound.model.SavedSearch;

/** SQL for the Favorite and SavedSearch tables (both belong to one user). */
public class FavoriteDao {

    private final Context context;
    private final DataBaseHelper helper;

    public FavoriteDao(Context context) {
        this.context = context;
        helper = DataBaseHelper.getInstance(context);
    }

    // ---------------- Favorite ----------------

    /** Returns false if the report is already a favorite (UNIQUE(UserID, ReportID)). */
    public boolean addFavorite(long userId, long reportId) {
        if (isFavorite(userId, reportId)) {
            return false;
        }
        ContentValues cv = new ContentValues();
        cv.put("UserID", userId);
        cv.put("ReportID", reportId);
        cv.put("CreatedAt", edu.birzeit.encs5150.lostfound.util.DateUtils.now());
        return helper.getWritableDatabase().insert("Favorite", null, cv) != -1;
    }

    public void removeFavorite(long userId, long reportId) {
        helper.getWritableDatabase().delete("Favorite", "UserID = ? AND ReportID = ?",
                new String[]{String.valueOf(userId), String.valueOf(reportId)});
    }

    public boolean isFavorite(long userId, long reportId) {
        Cursor c = helper.getReadableDatabase().rawQuery(
                "SELECT COUNT(*) FROM Favorite WHERE UserID = ? AND ReportID = ?",
                new String[]{String.valueOf(userId), String.valueOf(reportId)});
        boolean yes = c.moveToFirst() && c.getInt(0) > 0;
        c.close();
        return yes;
    }

    public List<Report> getFavoriteReports(long userId) {
        List<Long> ids = new ArrayList<>();
        Cursor c = helper.getReadableDatabase().rawQuery(
                "SELECT ReportID FROM Favorite WHERE UserID = ? ORDER BY CreatedAt DESC",
                new String[]{String.valueOf(userId)});
        while (c.moveToNext()) {
            ids.add(c.getLong(0));
        }
        c.close();
        ReportDao reportDao = new ReportDao(context);
        List<Report> reports = new ArrayList<>();
        for (long id : ids) {
            Report r = reportDao.getById(id);
            if (r != null) {
                reports.add(r);
            }
        }
        return reports;
    }

    // ---------------- SavedSearch ----------------

    public long saveSearch(long userId, String name, ReportFilter f) {
        ContentValues cv = new ContentValues();
        cv.put("UserID", userId);
        cv.put("Name", name);
        cv.put("ReportType", f.type);
        if (f.categoryId > 0) {
            cv.put("CategoryID", f.categoryId);
        } else {
            cv.putNull("CategoryID");
        }
        if (f.locationId > 0) {
            cv.put("LocationID", f.locationId);
        } else {
            cv.putNull("LocationID");
        }
        cv.put("Keyword", f.keyword);
        cv.put("CreatedAt", edu.birzeit.encs5150.lostfound.util.DateUtils.now());
        return helper.getWritableDatabase().insert("SavedSearch", null, cv);
    }

    public List<SavedSearch> getSavedSearches(long userId) {
        List<SavedSearch> list = new ArrayList<>();
        Cursor c = helper.getReadableDatabase().rawQuery(
                "SELECT * FROM SavedSearch WHERE UserID = ? ORDER BY CreatedAt DESC",
                new String[]{String.valueOf(userId)});
        while (c.moveToNext()) {
            SavedSearch s = new SavedSearch();
            s.setId(c.getLong(c.getColumnIndexOrThrow("SearchID")));
            s.setUserId(c.getLong(c.getColumnIndexOrThrow("UserID")));
            s.setName(c.getString(c.getColumnIndexOrThrow("Name")));
            s.setReportType(c.getString(c.getColumnIndexOrThrow("ReportType")));
            s.setCategoryId(c.getLong(c.getColumnIndexOrThrow("CategoryID")));   // NULL -> 0
            s.setLocationId(c.getLong(c.getColumnIndexOrThrow("LocationID")));
            s.setKeyword(c.getString(c.getColumnIndexOrThrow("Keyword")));
            s.setCreatedAt(c.getString(c.getColumnIndexOrThrow("CreatedAt")));
            list.add(s);
        }
        c.close();
        return list;
    }
}
