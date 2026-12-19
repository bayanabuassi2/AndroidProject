package edu.birzeit.encs5150.lostfound.data.db;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import java.util.ArrayList;
import java.util.List;

import edu.birzeit.encs5150.lostfound.model.CampusLocation;
import edu.birzeit.encs5150.lostfound.model.Category;
import edu.birzeit.encs5150.lostfound.model.SyncItem;

/** SQL for the two lookup tables: Category and CampusLocation. */
public class LookupDao {

    private final DataBaseHelper helper;

    public LookupDao(Context context) {
        helper = DataBaseHelper.getInstance(context);
    }

    // ---------------- Category ----------------

    public List<Category> getCategories(boolean activeOnly) {
        String sql = "SELECT * FROM Category" + (activeOnly ? " WHERE IsActive = 1" : "")
                + " ORDER BY CategoryName";
        List<Category> list = new ArrayList<>();
        Cursor c = helper.getReadableDatabase().rawQuery(sql, null);
        while (c.moveToNext()) {
            Category cat = new Category(c.getLong(c.getColumnIndexOrThrow("CategoryID")),
                    c.getString(c.getColumnIndexOrThrow("CategoryName")),
                    c.getInt(c.getColumnIndexOrThrow("IsActive")) == 1);
            cat.setServerId(c.getLong(c.getColumnIndexOrThrow("ServerID")));
            cat.setSyncStatus(c.getString(c.getColumnIndexOrThrow("SyncStatus")));
            list.add(cat);
        }
        c.close();
        return list;
    }

    public Category getCategory(long id) {
        for (Category c : getCategories(false)) {
            if (c.getId() == id) {
                return c;
            }
        }
        return null;
    }

    /** Returns the new id, or -1 if the name already exists. */
    public long insertCategory(String name) {
        ContentValues cv = new ContentValues();
        cv.put("CategoryName", name.trim());
        cv.put("IsActive", 1);
        cv.put("SyncStatus", SyncItem.PENDING);
        return helper.getWritableDatabase().insert("Category", null, cv);
    }

    public boolean updateCategory(long id, String name, boolean active) {
        ContentValues cv = new ContentValues();
        cv.put("CategoryName", name.trim());
        cv.put("IsActive", active ? 1 : 0);
        cv.put("SyncStatus", SyncItem.PENDING);
        try {
            return helper.getWritableDatabase().update("Category", cv, "CategoryID = ?",
                    new String[]{String.valueOf(id)}) == 1;
        } catch (android.database.sqlite.SQLiteConstraintException e) {
            return false;   // the new name is already used
        }
    }

    public void setCategorySync(long id, long serverId, String syncStatus) {
        ContentValues cv = new ContentValues();
        if (serverId > 0) {
            cv.put("ServerID", serverId);
        }
        cv.put("SyncStatus", syncStatus);
        helper.getWritableDatabase().update("Category", cv, "CategoryID = ?", new String[]{String.valueOf(id)});
    }

    /** Saves a category that came from the server (GET /api/categories). */
    public void upsertCategoryFromServer(long serverId, String name, boolean active) {
        SQLiteDatabase db = helper.getWritableDatabase();
        long localId = findId(db, "SELECT CategoryID FROM Category WHERE ServerID = ?", String.valueOf(serverId));
        if (localId < 0) {
            localId = findId(db, "SELECT CategoryID FROM Category WHERE CategoryName = ?", name);
        }
        ContentValues cv = new ContentValues();
        cv.put("CategoryName", name);
        cv.put("IsActive", active ? 1 : 0);
        cv.put("ServerID", serverId);
        cv.put("SyncStatus", SyncItem.SYNCED);
        if (localId < 0) {
            db.insert("Category", null, cv);
        } else if (!isPending(db, "Category", "CategoryID", localId)) {
            // a local change that is not uploaded yet wins over the server copy
            db.update("Category", cv, "CategoryID = ?", new String[]{String.valueOf(localId)});
        }
    }

    // ---------------- CampusLocation ----------------

    public List<CampusLocation> getLocations(boolean activeOnly) {
        String sql = "SELECT * FROM CampusLocation" + (activeOnly ? " WHERE IsActive = 1" : "")
                + " ORDER BY LocationName";
        List<CampusLocation> list = new ArrayList<>();
        Cursor c = helper.getReadableDatabase().rawQuery(sql, null);
        while (c.moveToNext()) {
            CampusLocation loc = new CampusLocation(c.getLong(c.getColumnIndexOrThrow("LocationID")),
                    c.getString(c.getColumnIndexOrThrow("LocationName")),
                    c.getString(c.getColumnIndexOrThrow("AreaDescription")),
                    c.getInt(c.getColumnIndexOrThrow("IsActive")) == 1);
            loc.setServerId(c.getLong(c.getColumnIndexOrThrow("ServerID")));
            loc.setSyncStatus(c.getString(c.getColumnIndexOrThrow("SyncStatus")));
            list.add(loc);
        }
        c.close();
        return list;
    }

    public CampusLocation getLocation(long id) {
        for (CampusLocation l : getLocations(false)) {
            if (l.getId() == id) {
                return l;
            }
        }
        return null;
    }

    public long insertLocation(String name, String description) {
        ContentValues cv = new ContentValues();
        cv.put("LocationName", name.trim());
        cv.put("AreaDescription", description);
        cv.put("IsActive", 1);
        cv.put("SyncStatus", SyncItem.PENDING);
        return helper.getWritableDatabase().insert("CampusLocation", null, cv);
    }

    public boolean updateLocation(long id, String name, String description, boolean active) {
        ContentValues cv = new ContentValues();
        cv.put("LocationName", name.trim());
        cv.put("AreaDescription", description);
        cv.put("IsActive", active ? 1 : 0);
        cv.put("SyncStatus", SyncItem.PENDING);
        try {
            return helper.getWritableDatabase().update("CampusLocation", cv, "LocationID = ?",
                    new String[]{String.valueOf(id)}) == 1;
        } catch (android.database.sqlite.SQLiteConstraintException e) {
            return false;
        }
    }

    public void setLocationSync(long id, long serverId, String syncStatus) {
        ContentValues cv = new ContentValues();
        if (serverId > 0) {
            cv.put("ServerID", serverId);
        }
        cv.put("SyncStatus", syncStatus);
        helper.getWritableDatabase().update("CampusLocation", cv, "LocationID = ?", new String[]{String.valueOf(id)});
    }

    public void upsertLocationFromServer(long serverId, String name, String description, boolean active) {
        SQLiteDatabase db = helper.getWritableDatabase();
        long localId = findId(db, "SELECT LocationID FROM CampusLocation WHERE ServerID = ?", String.valueOf(serverId));
        if (localId < 0) {
            localId = findId(db, "SELECT LocationID FROM CampusLocation WHERE LocationName = ?", name);
        }
        ContentValues cv = new ContentValues();
        cv.put("LocationName", name);
        cv.put("AreaDescription", description);
        cv.put("IsActive", active ? 1 : 0);
        cv.put("ServerID", serverId);
        cv.put("SyncStatus", SyncItem.SYNCED);
        if (localId < 0) {
            db.insert("CampusLocation", null, cv);
        } else if (!isPending(db, "CampusLocation", "LocationID", localId)) {
            db.update("CampusLocation", cv, "LocationID = ?", new String[]{String.valueOf(localId)});
        }
    }

    // ---------------- helpers ----------------

    private long findId(SQLiteDatabase db, String sql, String arg) {
        Cursor c = db.rawQuery(sql, new String[]{arg});
        long id = c.moveToFirst() ? c.getLong(0) : -1;
        c.close();
        return id;
    }

    private boolean isPending(SQLiteDatabase db, String table, String idColumn, long id) {
        Cursor c = db.rawQuery("SELECT SyncStatus FROM " + table + " WHERE " + idColumn + " = ?",
                new String[]{String.valueOf(id)});
        boolean pending = c.moveToFirst() && !SyncItem.SYNCED.equals(c.getString(0));
        c.close();
        return pending;
    }
}
