package com.peerbridge.app.data;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import com.peerbridge.app.model.Resource;
import com.peerbridge.app.model.Session;

import java.util.ArrayList;
import java.util.List;

/**
 * Single SQLite database for the app: registered users, peer-shared resources
 * and requested study sessions (with their alarm trigger times).
 */
public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DB_NAME = "peerbridge.db";
    private static final int DB_VERSION = 1;

    private static final String T_USERS = "users";
    private static final String T_RESOURCES = "resources";
    private static final String T_SESSIONS = "sessions";

    private static DatabaseHelper instance;

    public static synchronized DatabaseHelper getInstance(Context context) {
        if (instance == null) {
            instance = new DatabaseHelper(context.getApplicationContext());
        }
        return instance;
    }

    private DatabaseHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE " + T_USERS + " ("
                + "username TEXT PRIMARY KEY, "
                + "password_hash TEXT NOT NULL, "
                + "created_at INTEGER)");

        db.execSQL("CREATE TABLE " + T_RESOURCES + " ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "title TEXT NOT NULL, "
                + "subject TEXT NOT NULL, "
                + "type TEXT NOT NULL, "
                + "shared_by TEXT NOT NULL, "
                + "description TEXT, "
                + "link TEXT, "
                + "likes INTEGER DEFAULT 0, "
                + "requested INTEGER DEFAULT 0, "
                + "created_at INTEGER)");

        db.execSQL("CREATE TABLE " + T_SESSIONS + " ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "topic TEXT NOT NULL, "
                + "peer TEXT NOT NULL, "
                + "date TEXT NOT NULL, "
                + "time_of_day TEXT NOT NULL, "
                + "message TEXT, "
                + "trigger_at INTEGER, "
                + "status TEXT DEFAULT '" + Session.STATUS_UPCOMING + "')");

        seedResources(db);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + T_USERS);
        db.execSQL("DROP TABLE IF EXISTS " + T_RESOURCES);
        db.execSQL("DROP TABLE IF EXISTS " + T_SESSIONS);
        onCreate(db);
    }

    private void seedResources(SQLiteDatabase db) {
        Object[][] seed = {
                {"DSA Complete Handwritten Notes", "Data Structures", Resource.TYPE_NOTES, "Ananya R",
                        "Arrays, linked lists, stacks, queues, trees and graphs with solved examples.", 42},
                {"DBMS Normalization Cheat Sheet", "DBMS", Resource.TYPE_NOTES, "Rahul K",
                        "1NF to BCNF with worked examples and practice questions.", 31},
                {"Operating System Concepts (Galvin)", "Operating Systems", Resource.TYPE_BOOK, "Meera S",
                        "Physical copy available to borrow for 2 weeks. Good condition.", 18},
                {"Android Lab Manual 22CSL54", "Mobile App Dev", Resource.TYPE_LAB, "Karthik P",
                        "All lab programs with output screenshots and viva questions.", 56},
                {"Java OOP Crash Course", "Java", Resource.TYPE_VIDEO, "Nidhi M",
                        "2-hour recorded session covering classes, inheritance and interfaces.", 24},
                {"Engineering Maths - Previous Papers", "Mathematics", Resource.TYPE_PAPER, "Arjun V",
                        "Last 5 years of semester exam papers with answer keys.", 37},
                {"Web Development Starter Kit", "Web Development", Resource.TYPE_NOTES, "Sneha T",
                        "HTML, CSS and JavaScript notes with mini-project ideas.", 15},
        };
        long now = System.currentTimeMillis();
        for (int i = 0; i < seed.length; i++) {
            ContentValues cv = new ContentValues();
            cv.put("title", (String) seed[i][0]);
            cv.put("subject", (String) seed[i][1]);
            cv.put("type", (String) seed[i][2]);
            cv.put("shared_by", (String) seed[i][3]);
            cv.put("description", (String) seed[i][4]);
            cv.put("likes", (Integer) seed[i][5]);
            cv.put("created_at", now - i * 3_600_000L);
            db.insert(T_RESOURCES, null, cv);
        }
    }

    // ---------------------------------------------------------------- users

    public boolean userExists(String username) {
        try (Cursor c = getReadableDatabase().query(T_USERS, new String[]{"username"},
                "username = ?", new String[]{username}, null, null, null)) {
            return c.moveToFirst();
        }
    }

    public boolean registerUser(String username, String password) {
        ContentValues cv = new ContentValues();
        cv.put("username", username);
        cv.put("password_hash", PasswordUtils.hash(password));
        cv.put("created_at", System.currentTimeMillis());
        return getWritableDatabase().insert(T_USERS, null, cv) != -1;
    }

    public boolean checkUser(String username, String password) {
        try (Cursor c = getReadableDatabase().query(T_USERS, new String[]{"password_hash"},
                "username = ?", new String[]{username}, null, null, null)) {
            return c.moveToFirst() && c.getString(0).equals(PasswordUtils.hash(password));
        }
    }

    // ------------------------------------------------------------ resources

    public List<Resource> getResources(String query, String type) {
        StringBuilder where = new StringBuilder("1=1");
        List<String> args = new ArrayList<>();
        if (query != null && !query.trim().isEmpty()) {
            where.append(" AND (title LIKE ? OR subject LIKE ? OR shared_by LIKE ?)");
            String like = "%" + query.trim() + "%";
            args.add(like);
            args.add(like);
            args.add(like);
        }
        if (type != null) {
            where.append(" AND type = ?");
            args.add(type);
        }
        List<Resource> list = new ArrayList<>();
        try (Cursor c = getReadableDatabase().query(T_RESOURCES, null, where.toString(),
                args.toArray(new String[0]), null, null, "created_at DESC")) {
            while (c.moveToNext()) {
                list.add(readResource(c));
            }
        }
        return list;
    }

    public List<Resource> getRecentResources(int limit) {
        List<Resource> list = new ArrayList<>();
        try (Cursor c = getReadableDatabase().query(T_RESOURCES, null, null, null,
                null, null, "created_at DESC", String.valueOf(limit))) {
            while (c.moveToNext()) {
                list.add(readResource(c));
            }
        }
        return list;
    }

    private Resource readResource(Cursor c) {
        Resource r = new Resource();
        r.id = c.getLong(c.getColumnIndexOrThrow("id"));
        r.title = c.getString(c.getColumnIndexOrThrow("title"));
        r.subject = c.getString(c.getColumnIndexOrThrow("subject"));
        r.type = c.getString(c.getColumnIndexOrThrow("type"));
        r.sharedBy = c.getString(c.getColumnIndexOrThrow("shared_by"));
        r.description = c.getString(c.getColumnIndexOrThrow("description"));
        r.link = c.getString(c.getColumnIndexOrThrow("link"));
        r.likes = c.getInt(c.getColumnIndexOrThrow("likes"));
        r.requested = c.getInt(c.getColumnIndexOrThrow("requested")) == 1;
        r.createdAt = c.getLong(c.getColumnIndexOrThrow("created_at"));
        return r;
    }

    public long addResource(Resource r) {
        ContentValues cv = new ContentValues();
        cv.put("title", r.title);
        cv.put("subject", r.subject);
        cv.put("type", r.type);
        cv.put("shared_by", r.sharedBy);
        cv.put("description", r.description);
        cv.put("link", r.link);
        cv.put("created_at", System.currentTimeMillis());
        return getWritableDatabase().insert(T_RESOURCES, null, cv);
    }

    public void setRequested(long id, boolean requested) {
        ContentValues cv = new ContentValues();
        cv.put("requested", requested ? 1 : 0);
        getWritableDatabase().update(T_RESOURCES, cv, "id = ?", new String[]{String.valueOf(id)});
    }

    public void likeResource(long id) {
        getWritableDatabase().execSQL("UPDATE " + T_RESOURCES + " SET likes = likes + 1 WHERE id = ?",
                new Object[]{id});
    }

    public void deleteResource(long id) {
        getWritableDatabase().delete(T_RESOURCES, "id = ?", new String[]{String.valueOf(id)});
    }

    public int countResourcesSharedBy(String user) {
        return count(T_RESOURCES, "shared_by = ?", user);
    }

    // ------------------------------------------------------------- sessions

    public long insertSession(Session s) {
        ContentValues cv = new ContentValues();
        cv.put("topic", s.topic);
        cv.put("peer", s.peer);
        cv.put("date", s.date);
        cv.put("time_of_day", s.timeOfDay);
        cv.put("message", s.message);
        cv.put("trigger_at", s.triggerAt);
        cv.put("status", Session.STATUS_UPCOMING);
        return getWritableDatabase().insert(T_SESSIONS, null, cv);
    }

    public List<Session> getSessions(String status) {
        List<Session> list = new ArrayList<>();
        try (Cursor c = getReadableDatabase().query(T_SESSIONS, null, "status = ?",
                new String[]{status}, null, null, "trigger_at ASC")) {
            while (c.moveToNext()) {
                list.add(readSession(c));
            }
        }
        return list;
    }

    public Session getSession(long id) {
        try (Cursor c = getReadableDatabase().query(T_SESSIONS, null, "id = ?",
                new String[]{String.valueOf(id)}, null, null, null)) {
            return c.moveToFirst() ? readSession(c) : null;
        }
    }

    private Session readSession(Cursor c) {
        Session s = new Session();
        s.id = c.getLong(c.getColumnIndexOrThrow("id"));
        s.topic = c.getString(c.getColumnIndexOrThrow("topic"));
        s.peer = c.getString(c.getColumnIndexOrThrow("peer"));
        s.date = c.getString(c.getColumnIndexOrThrow("date"));
        s.timeOfDay = c.getString(c.getColumnIndexOrThrow("time_of_day"));
        s.message = c.getString(c.getColumnIndexOrThrow("message"));
        s.triggerAt = c.getLong(c.getColumnIndexOrThrow("trigger_at"));
        s.status = c.getString(c.getColumnIndexOrThrow("status"));
        return s;
    }

    public void updateSessionStatus(long id, String status) {
        ContentValues cv = new ContentValues();
        cv.put("status", status);
        getWritableDatabase().update(T_SESSIONS, cv, "id = ?", new String[]{String.valueOf(id)});
    }

    public void deleteSession(long id) {
        getWritableDatabase().delete(T_SESSIONS, "id = ?", new String[]{String.valueOf(id)});
    }

    public int countSessions() {
        return count(T_SESSIONS, null);
    }

    private int count(String table, String where, String... args) {
        try (Cursor c = getReadableDatabase().rawQuery("SELECT COUNT(*) FROM " + table
                + (where != null ? " WHERE " + where : ""), args)) {
            return c.moveToFirst() ? c.getInt(0) : 0;
        }
    }
}
