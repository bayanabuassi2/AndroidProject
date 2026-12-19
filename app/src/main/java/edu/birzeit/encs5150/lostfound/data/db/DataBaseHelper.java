package edu.birzeit.encs5150.lostfound.data.db;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

/**
 * The SQLite database of the app (Exp 4), made a Singleton (Exp 6) so the
 * whole app shares one helper and one connection.
 *
 * Tables follow the project specification: User, Report, Category,
 * CampusLocation, Claim, Favorite, SavedSearch, Notification, ActivityLog
 * and SyncQueue.
 *
 * Note from Exp 4: if you change the schema, uninstall the app (or raise
 * DB_VERSION) so onCreate runs again.
 */
public class DataBaseHelper extends SQLiteOpenHelper {

    public static final String DB_NAME = "lost_found.db";
    public static final int DB_VERSION = 1;

    private static DataBaseHelper instance = null;

    public static synchronized DataBaseHelper getInstance(Context context) {
        if (instance == null) {
            instance = new DataBaseHelper(context.getApplicationContext(), DB_NAME, null, DB_VERSION);
        }
        return instance;
    }

    private DataBaseHelper(Context context, String name, SQLiteDatabase.CursorFactory factory, int version) {
        super(context, name, factory, version);
    }

    /** Foreign keys are off by default in SQLite, so turn them on for every connection. */
    @Override
    public void onConfigure(SQLiteDatabase db) {
        super.onConfigure(db);
        db.setForeignKeyConstraintsEnabled(true);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE User ("
                + "UserID INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "Email TEXT NOT NULL COLLATE NOCASE UNIQUE, "
                + "FirstName TEXT NOT NULL, "
                + "LastName TEXT NOT NULL, "
                + "StudentNumber TEXT UNIQUE, "
                + "Department TEXT, "
                + "Phone TEXT, "
                + "PasswordHash TEXT NOT NULL, "
                + "Role TEXT NOT NULL DEFAULT 'STUDENT' CHECK (Role IN ('STUDENT','ADMIN')), "
                + "AccountStatus TEXT NOT NULL DEFAULT 'ACTIVE' CHECK (AccountStatus IN ('ACTIVE','DEACTIVATED')), "
                + "CreatedAt TEXT NOT NULL)");

        db.execSQL("CREATE TABLE Category ("
                + "CategoryID INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "CategoryName TEXT NOT NULL COLLATE NOCASE UNIQUE, "
                + "IsActive INTEGER NOT NULL DEFAULT 1, "
                + "ServerID INTEGER, "
                + "SyncStatus TEXT NOT NULL DEFAULT 'SYNCED')");

        db.execSQL("CREATE TABLE CampusLocation ("
                + "LocationID INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "LocationName TEXT NOT NULL COLLATE NOCASE UNIQUE, "
                + "AreaDescription TEXT, "
                + "IsActive INTEGER NOT NULL DEFAULT 1, "
                + "ServerID INTEGER, "
                + "SyncStatus TEXT NOT NULL DEFAULT 'SYNCED')");

        db.execSQL("CREATE TABLE Report ("
                + "ReportID INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "UserID INTEGER NOT NULL REFERENCES User(UserID), "
                + "Type TEXT NOT NULL CHECK (Type IN ('LOST','FOUND')), "
                + "Title TEXT NOT NULL, "
                + "CategoryID INTEGER NOT NULL REFERENCES Category(CategoryID), "
                + "Description TEXT NOT NULL, "
                + "ItemDate TEXT NOT NULL, "
                + "ItemTime TEXT, "
                + "LocationID INTEGER NOT NULL REFERENCES CampusLocation(LocationID), "
                + "ImagePath TEXT, "
                + "ContactPreference TEXT NOT NULL DEFAULT 'IN_APP', "
                + "Status TEXT NOT NULL DEFAULT 'PENDING' CHECK (Status IN "
                + "('PENDING','APPROVED','REJECTED','RESOLVED','CLOSED','WITHDRAWN')), "
                + "CreatedAt TEXT NOT NULL, "
                + "UpdatedAt TEXT NOT NULL, "
                + "ClientRef TEXT NOT NULL UNIQUE, "
                + "ServerID INTEGER, "
                + "SyncStatus TEXT NOT NULL DEFAULT 'PENDING_SYNC')");

        db.execSQL("CREATE TABLE Claim ("
                + "ClaimID INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "ReportID INTEGER NOT NULL REFERENCES Report(ReportID), "
                + "ClaimantID INTEGER NOT NULL REFERENCES User(UserID), "
                + "Explanation TEXT NOT NULL, "
                + "PrivateDetail TEXT NOT NULL, "
                + "Status TEXT NOT NULL DEFAULT 'PENDING' CHECK (Status IN "
                + "('PENDING','UNDER_REVIEW','APPROVED','REJECTED','CLOSED')), "
                + "SubmittedAt TEXT NOT NULL, "
                + "DecisionNote TEXT, "
                + "UpdatedAt TEXT, "
                + "ClientRef TEXT NOT NULL UNIQUE, "
                + "ServerID INTEGER, "
                + "SyncStatus TEXT NOT NULL DEFAULT 'PENDING_SYNC')");

        // One user can have only ONE active claim on the same report.
        // A partial unique index enforces it inside the database itself.
        db.execSQL("CREATE UNIQUE INDEX IX_Claim_OneActive ON Claim(ReportID, ClaimantID) "
                + "WHERE Status IN ('PENDING','UNDER_REVIEW','APPROVED')");

        db.execSQL("CREATE TABLE Favorite ("
                + "FavoriteID INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "UserID INTEGER NOT NULL REFERENCES User(UserID), "
                + "ReportID INTEGER NOT NULL REFERENCES Report(ReportID), "
                + "CreatedAt TEXT NOT NULL, "
                + "UNIQUE (UserID, ReportID))");

        db.execSQL("CREATE TABLE SavedSearch ("
                + "SearchID INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "UserID INTEGER NOT NULL REFERENCES User(UserID), "
                + "Name TEXT NOT NULL, "
                + "ReportType TEXT, "
                + "CategoryID INTEGER REFERENCES Category(CategoryID), "
                + "LocationID INTEGER REFERENCES CampusLocation(LocationID), "
                + "Keyword TEXT, "
                + "CreatedAt TEXT NOT NULL)");

        db.execSQL("CREATE TABLE Notification ("
                + "NotificationID INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "UserID INTEGER NOT NULL REFERENCES User(UserID), "
                + "Message TEXT NOT NULL, "
                + "CreatedAt TEXT NOT NULL, "
                + "IsRead INTEGER NOT NULL DEFAULT 0, "
                + "RelatedReportID INTEGER REFERENCES Report(ReportID))");

        db.execSQL("CREATE TABLE ActivityLog ("
                + "ActivityID INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "UserID INTEGER NOT NULL REFERENCES User(UserID), "
                + "ActionType TEXT NOT NULL, "
                + "RelatedRecordID INTEGER, "
                + "ActionDate TEXT NOT NULL, "
                + "Details TEXT)");

        db.execSQL("CREATE TABLE SyncQueue ("
                + "QueueID INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "RecordType TEXT NOT NULL, "
                + "RecordID INTEGER NOT NULL, "
                + "Operation TEXT NOT NULL, "
                + "CreatedAt TEXT NOT NULL, "
                + "SyncStatus TEXT NOT NULL DEFAULT 'PENDING_SYNC', "
                + "LastError TEXT, "
                + "Attempts INTEGER NOT NULL DEFAULT 0)");

        db.execSQL("CREATE INDEX IX_Report_Type_Status ON Report(Type, Status)");
        db.execSQL("CREATE INDEX IX_Report_User ON Report(UserID)");
        db.execSQL("CREATE INDEX IX_Notification_User ON Notification(UserID, IsRead)");

        // Default categories, campus locations and a few realistic sample reports
        SampleData.seed(db);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        // Simple approach for a course project: drop everything and start again.
        String[] tables = {"SyncQueue", "ActivityLog", "Notification", "SavedSearch", "Favorite",
                "Claim", "Report", "CampusLocation", "Category", "User"};
        for (String table : tables) {
            db.execSQL("DROP TABLE IF EXISTS " + table);
        }
        onCreate(db);
    }
}
