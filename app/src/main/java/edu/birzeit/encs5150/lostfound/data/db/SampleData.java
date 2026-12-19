package edu.birzeit.encs5150.lostfound.data.db;

import android.content.ContentValues;
import android.database.sqlite.SQLiteDatabase;

import java.util.UUID;

import edu.birzeit.encs5150.lostfound.model.Report;
import edu.birzeit.encs5150.lostfound.model.SyncItem;
import edu.birzeit.encs5150.lostfound.util.DateUtils;
import edu.birzeit.encs5150.lostfound.util.PasswordUtils;

/**
 * First-run data, written inside DataBaseHelper.onCreate.
 * The sample students are invented (no real student data) and cannot log in:
 * their password hash is made from a random value nobody knows.
 * The administrator account is created by AuthService.ensureAdminAccount.
 */
class SampleData {

    static final String[] CATEGORIES = {"Electronics", "ID Cards", "Wallets", "Keys", "Bags",
            "Books & Notes", "Clothing", "Accessories", "Bottles & Cups", "Other"};

    static final String[][] LOCATIONS = {
            {"Main Library", "Reading halls, study rooms and the library entrance"},
            {"Engineering Building", "Labs, classrooms and the engineering corridors"},
            {"IT Building", "Computer labs and lecture rooms"},
            {"Science Building", "Science labs and lecture halls"},
            {"Arts Building", "Classrooms and offices of the Faculty of Arts"},
            {"Business & Economics Building", "Lecture halls and study areas"},
            {"Student Cafeteria", "Main cafeteria and the seating area around it"},
            {"Sports Complex", "Gym, courts and changing rooms"},
            {"Main Gate & Bus Stop", "Main entrance, security gate and bus stop"},
            {"Parking Area", "Student and staff parking"}};

    private SampleData() {
    }

    static void seed(SQLiteDatabase db) {
        for (String name : CATEGORIES) {
            ContentValues cv = new ContentValues();
            cv.put("CategoryName", name);
            cv.put("IsActive", 1);
            db.insert("Category", null, cv);
        }
        for (String[] location : LOCATIONS) {
            ContentValues cv = new ContentValues();
            cv.put("LocationName", location[0]);
            cv.put("AreaDescription", location[1]);
            cv.put("IsActive", 1);
            db.insert("CampusLocation", null, cv);
        }

        long omar = sampleStudent(db, "Omar", "Khalil", "1209001", "Faculty of Engineering & Technology");
        long rana = sampleStudent(db, "Rana", "Yousef", "1209002", "Faculty of Science");
        long yazan = sampleStudent(db, "Yazan", "Odeh", "1209003", "Faculty of Business & Economics");

        sampleReport(db, omar, Report.TYPE_FOUND, "Black leather wallet", "Wallets", "Student Cafeteria", 3,
                "Found on a table near the window. Black leather wallet with a few cards inside.",
                Report.STATUS_APPROVED);
        sampleReport(db, rana, Report.TYPE_LOST, "Blue water bottle", "Bottles & Cups", "Sports Complex", 5,
                "Metal blue bottle with a white sticker of a mountain on it.",
                Report.STATUS_APPROVED);
        sampleReport(db, yazan, Report.TYPE_FOUND, "Casio scientific calculator", "Electronics",
                "Engineering Building", 2,
                "Grey Casio calculator left in room 201 after the morning lab.",
                Report.STATUS_APPROVED);
        sampleReport(db, omar, Report.TYPE_LOST, "Car keys with red keychain", "Keys", "Parking Area", 1,
                "Two keys on a ring with a red rubber keychain.",
                Report.STATUS_APPROVED);
        sampleReport(db, rana, Report.TYPE_FOUND, "Grey hoodie", "Clothing", "Main Library", 4,
                "Grey hoodie, size M, left on a chair on the second floor.",
                Report.STATUS_APPROVED);
        sampleReport(db, yazan, Report.TYPE_FOUND, "Keys with a red keychain", "Keys", "Main Gate & Bus Stop", 0,
                "Found a small set of keys with a red keychain next to the bus stop bench.",
                Report.STATUS_APPROVED);
        sampleReport(db, yazan, Report.TYPE_LOST, "Black wallet", "Wallets", "Student Cafeteria", 4,
                "I lost my black wallet during lunch. It has my university card inside.",
                Report.STATUS_APPROVED);
        sampleReport(db, omar, Report.TYPE_FOUND, "Student ID card", "ID Cards", "IT Building", 0,
                "Found a student ID card in lab 3. Describe the photo or name to claim it.",
                Report.STATUS_PENDING);
        sampleReport(db, rana, Report.TYPE_LOST, "Wireless earbuds case", "Electronics", "IT Building", 6,
                "White earbuds charging case, small scratch on the lid.",
                Report.STATUS_RESOLVED);
    }

    private static long sampleStudent(SQLiteDatabase db, String first, String last, String number, String dept) {
        ContentValues cv = new ContentValues();
        cv.put("Email", number + "@student.birzeit.edu");
        cv.put("FirstName", first);
        cv.put("LastName", last);
        cv.put("StudentNumber", number);
        cv.put("Department", dept);
        cv.put("Phone", "0599" + number.substring(1));
        // Random secret: these sample accounts exist only to own sample reports
        cv.put("PasswordHash", PasswordUtils.hash(UUID.randomUUID().toString()));
        cv.put("Role", "STUDENT");
        cv.put("AccountStatus", "ACTIVE");
        cv.put("CreatedAt", DateUtils.now());
        return db.insert("User", null, cv);
    }

    private static void sampleReport(SQLiteDatabase db, long userId, String type, String title,
                                     String category, String location, int daysAgo,
                                     String description, String status) {
        ContentValues cv = new ContentValues();
        cv.put("UserID", userId);
        cv.put("Type", type);
        cv.put("Title", title);
        cv.put("CategoryID", idOf(db, "Category", "CategoryID", "CategoryName", category));
        cv.put("Description", description);
        cv.put("ItemDate", DateUtils.daysAgo(daysAgo));
        cv.put("LocationID", idOf(db, "CampusLocation", "LocationID", "LocationName", location));
        cv.put("ContactPreference", Report.CONTACT_IN_APP);
        cv.put("Status", status);
        String created = DateUtils.daysAgo(daysAgo) + " 10:00:00";
        cv.put("CreatedAt", created);
        cv.put("UpdatedAt", created);
        cv.put("ClientRef", UUID.randomUUID().toString());
        cv.put("SyncStatus", SyncItem.PENDING);
        long reportId = db.insert("Report", null, cv);

        // Upload the sample report on the first sync, like any other new report
        ContentValues q = new ContentValues();
        q.put("RecordType", SyncItem.TYPE_REPORT);
        q.put("RecordID", reportId);
        q.put("Operation", SyncItem.OP_CREATE);
        q.put("CreatedAt", DateUtils.now());
        q.put("SyncStatus", SyncItem.PENDING);
        db.insert("SyncQueue", null, q);
    }

    private static long idOf(SQLiteDatabase db, String table, String idColumn, String nameColumn, String name) {
        android.database.Cursor c = db.rawQuery(
                "SELECT " + idColumn + " FROM " + table + " WHERE " + nameColumn + " = ?", new String[]{name});
        long id = c.moveToFirst() ? c.getLong(0) : 1;
        c.close();
        return id;
    }
}
