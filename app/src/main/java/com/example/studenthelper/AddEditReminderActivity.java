package com.example.studenthelper;

import android.app.DatePickerDialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.DatePicker;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.OnApplyWindowInsetsListener;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.button.MaterialButton;

import java.util.Calendar;
import java.util.Locale;

// Form used to create a new reminder or edit an existing one.
public class AddEditReminderActivity extends AppCompatActivity {

    public static final String EXTRA_ID = "reminder_id";
    public static final String EXTRA_TITLE = "reminder_title";
    public static final String EXTRA_DATE = "reminder_date";

    private EditText titleEditText;
    private MaterialButton dateButton;
    private DatabaseHelper databaseHelper;
    private int reminderId = -1;
    private String reminderDate;
    private int selectedYear;
    private int selectedMonth;
    private int selectedDay;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_add_edit_reminder);
        applySystemBarInsets();

        databaseHelper = new DatabaseHelper(this);
        titleEditText = findViewById(R.id.edit_reminder_title);
        dateButton = findViewById(R.id.btn_reminder_date);
        MaterialButton saveButton = findViewById(R.id.btn_save);
        TextView formTitle = findViewById(R.id.text_form_title);

        Calendar calendar = Calendar.getInstance();
        selectedYear = calendar.get(Calendar.YEAR);
        selectedMonth = calendar.get(Calendar.MONTH);
        selectedDay = calendar.get(Calendar.DAY_OF_MONTH);
        updateSavedDate();
        loadExistingReminder(formTitle);

        dateButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                showDatePicker();
            }
        });

        saveButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                saveReminder();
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

    private void loadExistingReminder(TextView formTitle) {
        Bundle extras = getIntent().getExtras();
        if (extras == null || !extras.containsKey(EXTRA_ID)) {
            return;
        }

        reminderId = extras.getInt(EXTRA_ID);
        titleEditText.setText(extras.getString(EXTRA_TITLE, ""));
        String savedDate = extras.getString(EXTRA_DATE, reminderDate);
        String[] dateParts = savedDate.split("-");
        if (dateParts.length == 3) {
            selectedYear = Integer.parseInt(dateParts[0]);
            selectedMonth = Integer.parseInt(dateParts[1]) - 1;
            selectedDay = Integer.parseInt(dateParts[2]);
            updateSavedDate();
        }
        formTitle.setText(R.string.edit_reminder_title);
    }

    private void showDatePicker() {
        DatePickerDialog datePickerDialog = new DatePickerDialog(
                this,
                new DatePickerDialog.OnDateSetListener() {
                    @Override
                    public void onDateSet(DatePicker datePicker, int year, int month, int day) {
                        selectedYear = year;
                        selectedMonth = month;
                        selectedDay = day;
                        updateSavedDate();
                    }
                },
                selectedYear,
                selectedMonth,
                selectedDay
        );
        datePickerDialog.show();
    }

    private void updateSavedDate() {
        reminderDate = String.format(
                Locale.US, "%04d-%02d-%02d",
                selectedYear, selectedMonth + 1, selectedDay);
        dateButton.setText(String.format(
                Locale.getDefault(), "%02d/%02d/%04d",
                selectedDay, selectedMonth + 1, selectedYear));
    }

    private void saveReminder() {
        String title = titleEditText.getText().toString().trim();
        if (title.isEmpty()) {
            Toast.makeText(this, R.string.enter_reminder_title, Toast.LENGTH_SHORT).show();
            return;
        }

        boolean saved;
        if (reminderId == -1) {
            saved = databaseHelper.addReminder(title, reminderDate);
        } else {
            saved = databaseHelper.updateReminder(reminderId, title, reminderDate);
        }

        if (saved) {
            Intent intent = new Intent(this, SuccessActivity.class);
            intent.putExtra(SuccessActivity.EXTRA_MESSAGE, getString(
                    reminderId == -1 ? R.string.reminder_added_successfully
                            : R.string.reminder_updated_successfully));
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
