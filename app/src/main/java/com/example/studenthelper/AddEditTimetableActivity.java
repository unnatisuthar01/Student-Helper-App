package com.example.studenthelper;

import android.app.TimePickerDialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TimePicker;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.OnApplyWindowInsetsListener;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.button.MaterialButton;

import java.util.Locale;

// Form used to create a new timetable entry or change an existing one.
public class AddEditTimetableActivity extends AppCompatActivity {

    public static final String EXTRA_ID = "timetable_id";
    public static final String EXTRA_SUBJECT = "timetable_subject";
    public static final String EXTRA_DAY = "timetable_day";
    public static final String EXTRA_START_TIME = "timetable_start_time";
    public static final String EXTRA_END_TIME = "timetable_end_time";

    private EditText subjectEditText;
    private Spinner daySpinner;
    private MaterialButton startTimeButton;
    private MaterialButton endTimeButton;
    private DatabaseHelper databaseHelper;
    private int timetableId = -1;
    private String startTime = "09:00";
    private String endTime = "10:00";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_add_edit_timetable);
        applySystemBarInsets();

        databaseHelper = new DatabaseHelper(this);
        subjectEditText = findViewById(R.id.edit_subject);
        daySpinner = findViewById(R.id.spinner_day);
        startTimeButton = findViewById(R.id.btn_start_time);
        endTimeButton = findViewById(R.id.btn_end_time);
        MaterialButton saveButton = findViewById(R.id.btn_save);
        TextView formTitle = findViewById(R.id.text_form_title);

        startTimeButton.setText(startTime);
        endTimeButton.setText(endTime);
        loadExistingTimetable(formTitle);

        startTimeButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                showTimePicker(true);
            }
        });

        endTimeButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                showTimePicker(false);
            }
        });

        saveButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                saveTimetable();
            }
        });
    }

    private void applySystemBarInsets() {
        View rootView = findViewById(R.id.screen_root);
        ViewCompat.setOnApplyWindowInsetsListener(rootView, new OnApplyWindowInsetsListener() {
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
    }

    private void loadExistingTimetable(TextView formTitle) {
        Bundle extras = getIntent().getExtras();
        if (extras == null || !extras.containsKey(EXTRA_ID)) {
            return;
        }

        timetableId = extras.getInt(EXTRA_ID);
        subjectEditText.setText(extras.getString(EXTRA_SUBJECT, ""));
        startTime = extras.getString(EXTRA_START_TIME, "09:00");
        endTime = extras.getString(EXTRA_END_TIME, "10:00");
        startTimeButton.setText(startTime);
        endTimeButton.setText(endTime);
        formTitle.setText(R.string.edit_timetable_title);

        String savedDay = extras.getString(EXTRA_DAY, "Monday");
        for (int position = 0; position < daySpinner.getCount(); position++) {
            if (daySpinner.getItemAtPosition(position).toString().equals(savedDay)) {
                daySpinner.setSelection(position);
                break;
            }
        }
    }

    private void showTimePicker(final boolean selectingStartTime) {
        String currentTime;
        if (selectingStartTime) {
            currentTime = startTime;
        } else {
            currentTime = endTime;
        }
        String[] timeParts = currentTime.split(":");
        int hour = Integer.parseInt(timeParts[0]);
        int minute = Integer.parseInt(timeParts[1]);

        TimePickerDialog timePickerDialog = new TimePickerDialog(
                this,
                new TimePickerDialog.OnTimeSetListener() {
                    @Override
                    public void onTimeSet(TimePicker timePicker, int selectedHour, int selectedMinute) {
                        String selectedTime = String.format(
                                Locale.US, "%02d:%02d", selectedHour, selectedMinute);
                        if (selectingStartTime) {
                            startTime = selectedTime;
                            startTimeButton.setText(startTime);
                        } else {
                            endTime = selectedTime;
                            endTimeButton.setText(endTime);
                        }
                    }
                },
                hour,
                minute,
                true
        );
        timePickerDialog.show();
    }

    private void saveTimetable() {
        String subject = subjectEditText.getText().toString().trim();
        String day = daySpinner.getSelectedItem().toString();

        if (subject.isEmpty()) {
            Toast.makeText(this, R.string.enter_subject, Toast.LENGTH_SHORT).show();
            return;
        }

        if (endTime.compareTo(startTime) <= 0) {
            Toast.makeText(this, R.string.invalid_class_time, Toast.LENGTH_SHORT).show();
            return;
        }

        boolean saved;
        if (timetableId == -1) {
            saved = databaseHelper.addTimetable(subject, day, startTime, endTime);
        } else {
            saved = databaseHelper.updateTimetable(
                    timetableId, subject, day, startTime, endTime);
        }

        if (saved) {
            Intent intent = new Intent(this, SuccessActivity.class);
            intent.putExtra(SuccessActivity.EXTRA_MESSAGE, getString(
                    timetableId == -1 ? R.string.timetable_added_successfully
                            : R.string.timetable_updated_successfully));
            startActivity(intent);
            finish();
        } else {
            Toast.makeText(this, R.string.save_failed, Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    protected void onDestroy() {
        databaseHelper.close();
        super.onDestroy();
    }
}
