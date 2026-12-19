package edu.birzeit.encs5150.lostfound.data.db;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import java.util.ArrayList;
import java.util.List;

import edu.birzeit.encs5150.lostfound.model.User;

/** SQL for the User table. */
public class UserDao {

    private final DataBaseHelper helper;

    public UserDao(Context context) {
        helper = DataBaseHelper.getInstance(context);
    }

    /** Returns the new UserID, or -1 if the email or student number already exists. */
    public long insert(User user) {
        SQLiteDatabase db = helper.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put("Email", user.getEmail().trim().toLowerCase());
        cv.put("FirstName", user.getFirstName());
        cv.put("LastName", user.getLastName());
        cv.put("StudentNumber", user.getStudentNumber());
        cv.put("Department", user.getDepartment());
        cv.put("Phone", user.getPhone());
        cv.put("PasswordHash", user.getPasswordHash());
        cv.put("Role", user.getRole());
        cv.put("AccountStatus", user.getAccountStatus());
        cv.put("CreatedAt", user.getCreatedAt());
        return db.insert("User", null, cv);   // -1 when a UNIQUE rule fails
    }

    public User getById(long id) {
        return getOne("SELECT * FROM User WHERE UserID = ?", String.valueOf(id));
    }

    public User getByEmail(String email) {
        return getOne("SELECT * FROM User WHERE Email = ?", email.trim().toLowerCase());
    }

    public boolean emailExists(String email) {
        return getByEmail(email) != null;
    }

    public boolean studentNumberExists(String number) {
        return getOne("SELECT * FROM User WHERE StudentNumber = ?", number.trim()) != null;
    }

    public boolean updateProfile(long id, String firstName, String lastName, String phone, String department) {
        ContentValues cv = new ContentValues();
        cv.put("FirstName", firstName);
        cv.put("LastName", lastName);
        cv.put("Phone", phone);
        cv.put("Department", department);
        return helper.getWritableDatabase().update("User", cv, "UserID = ?",
                new String[]{String.valueOf(id)}) == 1;
    }

    public boolean updatePasswordHash(long id, String hash) {
        ContentValues cv = new ContentValues();
        cv.put("PasswordHash", hash);
        return helper.getWritableDatabase().update("User", cv, "UserID = ?",
                new String[]{String.valueOf(id)}) == 1;
    }

    /** Deactivate instead of delete, so the user's reports and claims stay in the history. */
    public boolean setAccountStatus(long id, String status) {
        ContentValues cv = new ContentValues();
        cv.put("AccountStatus", status);
        return helper.getWritableDatabase().update("User", cv, "UserID = ?",
                new String[]{String.valueOf(id)}) == 1;
    }

    /** All registered users (administrators first). */
    public List<User> getAll() {
        String sql = "SELECT * FROM User ORDER BY Role, FirstName, LastName";
        String[] args = null;
        List<User> users = new ArrayList<>();
        Cursor cursor = helper.getReadableDatabase().rawQuery(sql, args);
        while (cursor.moveToNext()) {
            users.add(read(cursor));
        }
        cursor.close();
        return users;
    }

    public int countStudents() {
        Cursor c = helper.getReadableDatabase().rawQuery(
                "SELECT COUNT(*) FROM User WHERE Role = 'STUDENT'", null);
        int n = c.moveToFirst() ? c.getInt(0) : 0;
        c.close();
        return n;
    }

    private User getOne(String sql, String arg) {
        Cursor cursor = helper.getReadableDatabase().rawQuery(sql, new String[]{arg});
        User user = null;
        if (cursor.moveToFirst()) {
            user = read(cursor);
        }
        cursor.close();
        return user;
    }

    private User read(Cursor c) {
        User u = new User();
        u.setId(c.getLong(c.getColumnIndexOrThrow("UserID")));
        u.setEmail(c.getString(c.getColumnIndexOrThrow("Email")));
        u.setFirstName(c.getString(c.getColumnIndexOrThrow("FirstName")));
        u.setLastName(c.getString(c.getColumnIndexOrThrow("LastName")));
        u.setStudentNumber(c.getString(c.getColumnIndexOrThrow("StudentNumber")));
        u.setDepartment(c.getString(c.getColumnIndexOrThrow("Department")));
        u.setPhone(c.getString(c.getColumnIndexOrThrow("Phone")));
        u.setPasswordHash(c.getString(c.getColumnIndexOrThrow("PasswordHash")));
        u.setRole(c.getString(c.getColumnIndexOrThrow("Role")));
        u.setAccountStatus(c.getString(c.getColumnIndexOrThrow("AccountStatus")));
        u.setCreatedAt(c.getString(c.getColumnIndexOrThrow("CreatedAt")));
        return u;
    }
}
