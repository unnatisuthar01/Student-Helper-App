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
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;

import java.util.ArrayList;

// Shows exams in date order and opens the form to add or edit an exam.
public class ExamsActivity extends AppCompatActivity implements ExamAdapter.ExamClickListener {

    private DatabaseHelper databaseHelper;
    private RecyclerView examsRecyclerView;
    private View emptyState;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_exams);
        applySystemBarInsets();

        databaseHelper = new DatabaseHelper(this);
        examsRecyclerView = findViewById(R.id.recycler_exams);
        emptyState = findViewById(R.id.empty_state);
        MaterialButton addButton = findViewById(R.id.btn_add_exam);
        MaterialButton emptyAddButton = findViewById(R.id.btn_empty_add);
        TextView backButton = findViewById(R.id.btn_back);

        examsRecyclerView.setLayoutManager(new LinearLayoutManager(this));

        backButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                finish();
            }
        });

        addButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                openAddForm();
            }
        });
        emptyAddButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                openAddForm();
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

    @Override
    protected void onResume() {
        super.onResume();
        loadExams();
    }

    private void loadExams() {
        ArrayList<ExamItem> examList = databaseHelper.getAllExams();
        ExamAdapter adapter = new ExamAdapter(examList, this);
        examsRecyclerView.setAdapter(adapter);

        if (examList.isEmpty()) {
            emptyState.setVisibility(View.VISIBLE);
            examsRecyclerView.setVisibility(View.GONE);
            findViewById(R.id.btn_add_exam).setVisibility(View.GONE);
        } else {
            emptyState.setVisibility(View.GONE);
            examsRecyclerView.setVisibility(View.VISIBLE);
            findViewById(R.id.btn_add_exam).setVisibility(View.VISIBLE);
        }
    }

    private void openAddForm() {
        Intent intent = new Intent(ExamsActivity.this, AddEditExamActivity.class);
        startActivity(intent);
    }

    private void openEditForm(ExamItem item) {
        Intent intent = new Intent(ExamsActivity.this, AddEditExamActivity.class);
        intent.putExtra(AddEditExamActivity.EXTRA_ID, item.getId());
        intent.putExtra(AddEditExamActivity.EXTRA_SUBJECT, item.getSubject());
        intent.putExtra(AddEditExamActivity.EXTRA_DATE, item.getExamDate());
        startActivity(intent);
    }

    @Override
    public void onEditClick(ExamItem item) {
        openEditForm(item);
    }

    @Override
    protected void onDestroy() {
        databaseHelper.close();
        super.onDestroy();
    }
}
