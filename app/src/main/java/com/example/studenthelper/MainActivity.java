package com.example.studenthelper;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.OnApplyWindowInsetsListener;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    private DatabaseHelper databaseHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        databaseHelper = new DatabaseHelper(this);
        ViewCompat.setOnApplyWindowInsetsListener(
                findViewById(R.id.main), new OnApplyWindowInsetsListener() {
                    @Override
                    public WindowInsetsCompat onApplyWindowInsets(View view, WindowInsetsCompat insets) {
                        Insets systemBars = insets.getInsets(
                                WindowInsetsCompat.Type.systemBars()
                                        | WindowInsetsCompat.Type.displayCutout());
                        view.setPadding(
                                systemBars.left, systemBars.top,
                                systemBars.right, systemBars.bottom);
                        return insets;
                    }
        });

        findViewById(R.id.card_timetable).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                openTimetable();
            }
        });

        findViewById(R.id.nav_timetable).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                openTimetable();
            }
        });

        findViewById(R.id.card_exams).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                openExams();
            }
        });

        findViewById(R.id.nav_exams).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                openExams();
            }
        });

        findViewById(R.id.card_reminders).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                openReminders();
            }
        });

        findViewById(R.id.nav_reminders).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                openReminders();
            }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        updateHomeHeader();
        updateDashboardCounts();
    }

    private void updateHomeHeader() {
        Calendar currentCalendar = Calendar.getInstance();
        int hour = currentCalendar.get(Calendar.HOUR_OF_DAY);
        String greeting;

        if (hour >= 5 && hour < 12) {
            greeting = getString(R.string.welcome_morning);
        } else if (hour >= 12 && hour < 17) {
            greeting = getString(R.string.welcome_afternoon);
        } else if (hour >= 17 && hour < 21) {
            greeting = getString(R.string.welcome_evening);
        } else {
            greeting = getString(R.string.welcome_night);
        }

        TextView welcomeText = findViewById(R.id.welcome_text);
        welcomeText.setText(greeting);

        SimpleDateFormat dateFormat = new SimpleDateFormat("EEEE, MMMM d", Locale.getDefault());
        TextView todayDate = findViewById(R.id.today_date);
        todayDate.setText(dateFormat.format(currentCalendar.getTime()));
    }

    private void updateDashboardCounts() {
        Calendar todayCalendar = Calendar.getInstance();
        String todayName = new SimpleDateFormat("EEEE", Locale.US)
                .format(todayCalendar.getTime());
        String todayDate = new SimpleDateFormat("yyyy-MM-dd", Locale.US)
                .format(todayCalendar.getTime());

        ArrayList<TimetableItem> timetableList = databaseHelper.getAllTimetable();
        int classesToday = 0;
        for (int position = 0; position < timetableList.size(); position++) {
            if (timetableList.get(position).getDay().equals(todayName)) {
                classesToday++;
            }
        }

        ArrayList<ExamItem> examList = databaseHelper.getAllExams();
        int upcomingExams = 0;
        for (int position = 0; position < examList.size(); position++) {
            if (examList.get(position).getExamDate().compareTo(todayDate) >= 0) {
                upcomingExams++;
            }
        }

        ArrayList<ReminderItem> reminderList = databaseHelper.getAllReminders();
        int pendingReminders = 0;
        for (int position = 0; position < reminderList.size(); position++) {
            if (reminderList.get(position).getReminderDate().compareTo(todayDate) >= 0) {
                pendingReminders++;
            }
        }

        TextView classesCountText = findViewById(R.id.summary_classes_count);
        TextView examsCountText = findViewById(R.id.summary_exams_count);
        TextView remindersCountText = findViewById(R.id.summary_reminders_count);
        classesCountText.setText(String.valueOf(classesToday));
        examsCountText.setText(String.valueOf(upcomingExams));
        remindersCountText.setText(String.valueOf(pendingReminders));
    }

    private void openTimetable() {
        Intent intent = new Intent(MainActivity.this, TimetableActivity.class);
        startActivity(intent);
    }

    private void openExams() {
        Intent intent = new Intent(MainActivity.this, ExamsActivity.class);
        startActivity(intent);
    }

    private void openReminders() {
        Intent intent = new Intent(MainActivity.this, RemindersActivity.class);
        startActivity(intent);
    }

    @Override
    protected void onDestroy() {
        databaseHelper.close();
        super.onDestroy();
    }
}