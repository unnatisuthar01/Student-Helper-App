package com.example.studenthelper;

// Holds the information for one reminder.
public class ReminderItem {

    private int id;
    private String title;
    private String reminderDate;

    public ReminderItem(int id, String title, String reminderDate) {
        this.id = id;
        this.title = title;
        this.reminderDate = reminderDate;
    }

    public int getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getReminderDate() {
        return reminderDate;
    }
}
