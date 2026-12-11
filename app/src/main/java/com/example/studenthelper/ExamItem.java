package com.example.studenthelper;

// Holds the information for one exam.
public class ExamItem {

    private int id;
    private String subject;
    private String examDate;

    public ExamItem(int id, String subject, String examDate) {
        this.id = id;
        this.subject = subject;
        this.examDate = examDate;
    }

    public int getId() {
        return id;
    }

    public String getSubject() {
        return subject;
    }

    public String getExamDate() {
        return examDate;
    }
}
