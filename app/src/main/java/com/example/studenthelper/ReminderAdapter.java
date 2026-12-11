package com.example.studenthelper;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.Locale;

// Connects reminder data to the reminders RecyclerView.
public class ReminderAdapter extends RecyclerView.Adapter<ReminderAdapter.ReminderViewHolder> {

    public interface ReminderClickListener {
        void onEditClick(ReminderItem item);
        void onDeleteClick(ReminderItem item);
    }

    private ArrayList<ReminderItem> reminderList;
    private ReminderClickListener listener;

    public ReminderAdapter(ArrayList<ReminderItem> reminderList,
                           ReminderClickListener listener) {
        this.reminderList = reminderList;
        this.listener = listener;
    }

    @Override
    public ReminderViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View rowView = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_reminder, parent, false);
        return new ReminderViewHolder(rowView);
    }

    @Override
    public void onBindViewHolder(ReminderViewHolder holder, int position) {
        final ReminderItem item = reminderList.get(position);
        holder.titleText.setText(item.getTitle());
        holder.dateText.setText(formatDate(item.getReminderDate()));

        holder.editButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                listener.onEditClick(item);
            }
        });

        holder.deleteButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                listener.onDeleteClick(item);
            }
        });
    }

    @Override
    public int getItemCount() {
        return reminderList.size();
    }

    private String formatDate(String dateText) {
        try {
            SimpleDateFormat databaseFormat = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
            Date date = databaseFormat.parse(dateText);
            SimpleDateFormat displayFormat = new SimpleDateFormat("dd MMM yyyy", Locale.getDefault());
            return displayFormat.format(date);
        } catch (ParseException exception) {
            return dateText;
        }
    }

    // Holds references to the views in one row.
    static class ReminderViewHolder extends RecyclerView.ViewHolder {

        TextView titleText;
        TextView dateText;
        MaterialButton editButton;
        MaterialButton deleteButton;

        ReminderViewHolder(View itemView) {
            super(itemView);
            titleText = itemView.findViewById(R.id.text_reminder_title);
            dateText = itemView.findViewById(R.id.text_reminder_date);
            editButton = itemView.findViewById(R.id.btn_edit);
            deleteButton = itemView.findViewById(R.id.btn_delete);
        }
    }
}
