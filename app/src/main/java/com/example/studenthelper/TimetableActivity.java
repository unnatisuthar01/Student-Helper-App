package com.example.studenthelper;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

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

// Shows saved classes and lets the user add, edit, or delete a class.
public class TimetableActivity extends AppCompatActivity
        implements TimetableAdapter.TimetableClickListener {

    private DatabaseHelper databaseHelper;
    private RecyclerView timetableRecyclerView;
    private TextView emptyText;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_timetable);
        applySystemBarInsets();

        databaseHelper = new DatabaseHelper(this);
        timetableRecyclerView = findViewById(R.id.recycler_timetable);
        emptyText = findViewById(R.id.text_empty);
        MaterialButton addButton = findViewById(R.id.btn_add_timetable);
        TextView backButton = findViewById(R.id.btn_back);

        timetableRecyclerView.setLayoutManager(new LinearLayoutManager(this));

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
        loadTimetable();
    }

    private void loadTimetable() {
        ArrayList<TimetableItem> timetableList = databaseHelper.getAllTimetable();
        TimetableAdapter adapter = new TimetableAdapter(timetableList, this);
        timetableRecyclerView.setAdapter(adapter);

        if (timetableList.isEmpty()) {
            emptyText.setVisibility(View.VISIBLE);
            timetableRecyclerView.setVisibility(View.GONE);
        } else {
            emptyText.setVisibility(View.GONE);
            timetableRecyclerView.setVisibility(View.VISIBLE);
        }
    }

    private void openAddForm() {
        Intent intent = new Intent(TimetableActivity.this, AddEditTimetableActivity.class);
        startActivity(intent);
    }

    private void openEditForm(TimetableItem item) {
        Intent intent = new Intent(TimetableActivity.this, AddEditTimetableActivity.class);
        intent.putExtra(AddEditTimetableActivity.EXTRA_ID, item.getId());
        intent.putExtra(AddEditTimetableActivity.EXTRA_SUBJECT, item.getSubject());
        intent.putExtra(AddEditTimetableActivity.EXTRA_DAY, item.getDay());
        intent.putExtra(AddEditTimetableActivity.EXTRA_START_TIME, item.getStartTime());
        intent.putExtra(AddEditTimetableActivity.EXTRA_END_TIME, item.getEndTime());
        startActivity(intent);
    }

    @Override
    public void onEditClick(TimetableItem item) {
        openEditForm(item);
    }

    @Override
    public void onDeleteClick(TimetableItem item) {
        boolean deleted = databaseHelper.deleteTimetable(item.getId());
        if (deleted) {
            Toast.makeText(this, R.string.deleted, Toast.LENGTH_SHORT).show();
            loadTimetable();
        } else {
            Toast.makeText(this, R.string.delete_failed, Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    protected void onDestroy() {
        databaseHelper.close();
        super.onDestroy();
    }
}
