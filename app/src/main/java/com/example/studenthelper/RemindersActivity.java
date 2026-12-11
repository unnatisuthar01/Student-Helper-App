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

// Shows saved reminders and lets the user add, edit, or delete one.
public class RemindersActivity extends AppCompatActivity
        implements ReminderAdapter.ReminderClickListener {

    private DatabaseHelper databaseHelper;
    private RecyclerView remindersRecyclerView;
    private View emptyState;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_reminders);
        applySystemBarInsets();

        databaseHelper = new DatabaseHelper(this);
        remindersRecyclerView = findViewById(R.id.recycler_reminders);
        emptyState = findViewById(R.id.empty_state);
        MaterialButton addButton = findViewById(R.id.btn_add_reminder);
        MaterialButton emptyAddButton = findViewById(R.id.btn_empty_add);
        TextView backButton = findViewById(R.id.btn_back);

        remindersRecyclerView.setLayoutManager(new LinearLayoutManager(this));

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
        loadReminders();
    }

    private void loadReminders() {
        ArrayList<ReminderItem> reminderList = databaseHelper.getAllReminders();
        ReminderAdapter adapter = new ReminderAdapter(reminderList, this);
        remindersRecyclerView.setAdapter(adapter);

        if (reminderList.isEmpty()) {
            emptyState.setVisibility(View.VISIBLE);
            remindersRecyclerView.setVisibility(View.GONE);
            findViewById(R.id.btn_add_reminder).setVisibility(View.GONE);
        } else {
            emptyState.setVisibility(View.GONE);
            remindersRecyclerView.setVisibility(View.VISIBLE);
            findViewById(R.id.btn_add_reminder).setVisibility(View.VISIBLE);
        }
    }

    private void openAddForm() {
        Intent intent = new Intent(RemindersActivity.this, AddEditReminderActivity.class);
        startActivity(intent);
    }

    private void openEditForm(ReminderItem item) {
        Intent intent = new Intent(RemindersActivity.this, AddEditReminderActivity.class);
        intent.putExtra(AddEditReminderActivity.EXTRA_ID, item.getId());
        intent.putExtra(AddEditReminderActivity.EXTRA_TITLE, item.getTitle());
        intent.putExtra(AddEditReminderActivity.EXTRA_DATE, item.getReminderDate());
        startActivity(intent);
    }

    @Override
    public void onEditClick(ReminderItem item) {
        openEditForm(item);
    }

    @Override
    public void onDeleteClick(ReminderItem item) {
        boolean deleted = databaseHelper.deleteReminder(item.getId());
        if (deleted) {
            Toast.makeText(this, R.string.deleted, Toast.LENGTH_SHORT).show();
            loadReminders();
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
