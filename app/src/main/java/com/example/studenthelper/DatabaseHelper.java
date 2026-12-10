package com.example.studenthelper;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;

// Creates the app database and provides simple methods to read and write records.
public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "StudentHelper.db";
    private static final int DATABASE_VERSION = 1;

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase database) {
        String createTimetableTable = "CREATE TABLE timetable ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "subject TEXT NOT NULL, "
                + "day TEXT NOT NULL, "
                + "start_time TEXT NOT NULL, "
                + "end_time TEXT NOT NULL)";

        String createExamsTable = "CREATE TABLE exams ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "subject TEXT NOT NULL, "
                + "exam_date TEXT NOT NULL)";

        String createRemindersTable = "CREATE TABLE reminders ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "title TEXT NOT NULL, "
                + "reminder_date TEXT NOT NULL)";

        database.execSQL(createTimetableTable);
        database.execSQL(createExamsTable);
        database.execSQL(createRemindersTable);
    }

    @Override
    public void onUpgrade(SQLiteDatabase database, int oldVersion, int newVersion) {
        // This is the first database version. Add migration code here if the tables change.
    }

    // Adds one new class. Returns false if SQLite could not save it.
    public boolean addTimetable(String subject, String day, String startTime, String endTime) {
        SQLiteDatabase database = getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("subject", subject);
        values.put("day", day);
        values.put("start_time", startTime);
        values.put("end_time", endTime);

        long result = database.insert("timetable", null, values);
        return result != -1;
    }

    // Reads all classes, ordered by day and then start time.
    public ArrayList<TimetableItem> getAllTimetable() {
        ArrayList<TimetableItem> timetableList = new ArrayList<>();
        SQLiteDatabase database = getReadableDatabase();
        Cursor cursor = database.rawQuery(
                "SELECT id, subject, day, start_time, end_time FROM timetable "
                        + "ORDER BY day ASC, start_time ASC",
                null);

        try {
            while (cursor.moveToNext()) {
                int id = cursor.getInt(0);
                String subject = cursor.getString(1);
                String day = cursor.getString(2);
                String startTime = cursor.getString(3);
                String endTime = cursor.getString(4);
                timetableList.add(new TimetableItem(id, subject, day, startTime, endTime));
            }
        } finally {
            cursor.close();
        }

        return timetableList;
    }

    // Changes the saved details for the class with this ID.
    public boolean updateTimetable(int id, String subject, String day,
                                   String startTime, String endTime) {
        SQLiteDatabase database = getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("subject", subject);
        values.put("day", day);
        values.put("start_time", startTime);
        values.put("end_time", endTime);

        int rowsChanged = database.update(
                "timetable", values, "id = ?", new String[]{String.valueOf(id)});
        return rowsChanged > 0;
    }

    // Removes one class using its database ID.
    public boolean deleteTimetable(int id) {
        SQLiteDatabase database = getWritableDatabase();
        int rowsDeleted = database.delete(
                "timetable", "id = ?", new String[]{String.valueOf(id)});
        return rowsDeleted > 0;
    }

    // Adds one new exam.
    public boolean addExam(String subject, String examDate) {
        SQLiteDatabase database = getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("subject", subject);
        values.put("exam_date", examDate);

        long result = database.insert("exams", null, values);
        return result != -1;
    }

    // Reads exams in date order. Dates are stored as yyyy-MM-dd for correct sorting.
    public ArrayList<ExamItem> getAllExams() {
        ArrayList<ExamItem> examList = new ArrayList<>();
        SQLiteDatabase database = getReadableDatabase();
        Cursor cursor = database.rawQuery(
                "SELECT id, subject, exam_date FROM exams ORDER BY exam_date ASC",
                null);

        try {
            while (cursor.moveToNext()) {
                int id = cursor.getInt(0);
                String subject = cursor.getString(1);
                String examDate = cursor.getString(2);
                examList.add(new ExamItem(id, subject, examDate));
            }
        } finally {
            cursor.close();
        }

        return examList;
    }

    // Changes the saved subject and date of an exam.
    public boolean updateExam(int id, String subject, String examDate) {
        SQLiteDatabase database = getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("subject", subject);
        values.put("exam_date", examDate);

        int rowsChanged = database.update(
                "exams", values, "id = ?", new String[]{String.valueOf(id)});
        return rowsChanged > 0;
    }

    // Adds one new reminder.
    public boolean addReminder(String title, String reminderDate) {
        SQLiteDatabase database = getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("title", title);
        values.put("reminder_date", reminderDate);

        long result = database.insert("reminders", null, values);
        return result != -1;
    }

    // Reads all reminders, with the soonest date first.
    public ArrayList<ReminderItem> getAllReminders() {
        ArrayList<ReminderItem> reminderList = new ArrayList<>();
        SQLiteDatabase database = getReadableDatabase();
        Cursor cursor = database.rawQuery(
                "SELECT id, title, reminder_date FROM reminders ORDER BY reminder_date ASC",
                null);

        try {
            while (cursor.moveToNext()) {
                int id = cursor.getInt(0);
                String title = cursor.getString(1);
                String reminderDate = cursor.getString(2);
                reminderList.add(new ReminderItem(id, title, reminderDate));
            }
        } finally {
            cursor.close();
        }

        return reminderList;
    }

    // Changes the saved title and date of a reminder.
    public boolean updateReminder(int id, String title, String reminderDate) {
        SQLiteDatabase database = getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("title", title);
        values.put("reminder_date", reminderDate);

        int rowsChanged = database.update(
                "reminders", values, "id = ?", new String[]{String.valueOf(id)});
        return rowsChanged > 0;
    }

    // Removes one reminder using its database ID.
    public boolean deleteReminder(int id) {
        SQLiteDatabase database = getWritableDatabase();
        int rowsDeleted = database.delete(
                "reminders", "id = ?", new String[]{String.valueOf(id)});
        return rowsDeleted > 0;
    }
}
