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

// Form used to add an exam or edit an existing exam.
public class AddEditExamActivity extends AppCompatActivity {

    public static final String EXTRA_ID = "exam_id";
    public static final String EXTRA_SUBJECT = "exam_subject";
    public static final String EXTRA_DATE = "exam_date";

    private EditText subjectEditText;
    private MaterialButton dateButton;
    private DatabaseHelper databaseHelper;
    private int examId = -1;
    private String examDate;
    private int selectedYear;
    private int selectedMonth;
    private int selectedDay;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_add_edit_exam);
        applySystemBarInsets();

        databaseHelper = new DatabaseHelper(this);
        subjectEditText = findViewById(R.id.edit_subject);
        dateButton = findViewById(R.id.btn_exam_date);
        MaterialButton saveButton = findViewById(R.id.btn_save);
        TextView formTitle = findViewById(R.id.text_form_title);

        Calendar calendar = Calendar.getInstance();
        selectedYear = calendar.get(Calendar.YEAR);
        selectedMonth = calendar.get(Calendar.MONTH);
        selectedDay = calendar.get(Calendar.DAY_OF_MONTH);
        updateSavedDate();
        loadExistingExam(formTitle);

        dateButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                showDatePicker();
            }
        });

        saveButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                saveExam();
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

    private void loadExistingExam(TextView formTitle) {
        Bundle extras = getIntent().getExtras();
        if (extras == null || !extras.containsKey(EXTRA_ID)) {
            return;
        }

        examId = extras.getInt(EXTRA_ID);
        subjectEditText.setText(extras.getString(EXTRA_SUBJECT, ""));
        String savedDate = extras.getString(EXTRA_DATE, examDate);
        String[] dateParts = savedDate.split("-");
        if (dateParts.length == 3) {
            selectedYear = Integer.parseInt(dateParts[0]);
            selectedMonth = Integer.parseInt(dateParts[1]) - 1;
            selectedDay = Integer.parseInt(dateParts[2]);
            updateSavedDate();
        }
        formTitle.setText(R.string.edit_exam_title);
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
        examDate = String.format(
                Locale.US, "%04d-%02d-%02d",
                selectedYear, selectedMonth + 1, selectedDay);
        dateButton.setText(String.format(
                Locale.getDefault(), "%02d/%02d/%04d",
                selectedDay, selectedMonth + 1, selectedYear));
    }

    private void saveExam() {
        String subject = subjectEditText.getText().toString().trim();
        if (subject.isEmpty()) {
            Toast.makeText(this, R.string.enter_subject, Toast.LENGTH_SHORT).show();
            return;
        }

        boolean saved;
        if (examId == -1) {
            saved = databaseHelper.addExam(subject, examDate);
        } else {
            saved = databaseHelper.updateExam(examId, subject, examDate);
        }

        if (saved) {
            Intent intent = new Intent(this, SuccessActivity.class);
            intent.putExtra(SuccessActivity.EXTRA_MESSAGE, getString(
                    examId == -1 ? R.string.exam_added_successfully
                            : R.string.exam_updated_successfully));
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
