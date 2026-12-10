package com.example.studenthelper;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;

import java.util.ArrayList;

// Connects timetable data to the timetable RecyclerView.
public class TimetableAdapter extends RecyclerView.Adapter<TimetableAdapter.TimetableViewHolder> {

    public interface TimetableClickListener {
        void onEditClick(TimetableItem item);
        void onDeleteClick(TimetableItem item);
    }

    private ArrayList<TimetableItem> timetableList;
    private TimetableClickListener listener;

    public TimetableAdapter(ArrayList<TimetableItem> timetableList,
                            TimetableClickListener listener) {
        this.timetableList = timetableList;
        this.listener = listener;
    }

    @Override
    public TimetableViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View rowView = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_timetable, parent, false);
        return new TimetableViewHolder(rowView);
    }

    @Override
    public void onBindViewHolder(TimetableViewHolder holder, int position) {
        final TimetableItem item = timetableList.get(position);
        holder.subjectText.setText(item.getSubject());
        holder.dayTimeText.setText(item.getDay() + "  •  "
                + item.getStartTime() + " - " + item.getEndTime());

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
        return timetableList.size();
    }

    // Holds references to the views in one row.
    static class TimetableViewHolder extends RecyclerView.ViewHolder {

        TextView subjectText;
        TextView dayTimeText;
        MaterialButton editButton;
        MaterialButton deleteButton;

        TimetableViewHolder(View itemView) {
            super(itemView);
            subjectText = itemView.findViewById(R.id.text_subject);
            dayTimeText = itemView.findViewById(R.id.text_day_time);
            editButton = itemView.findViewById(R.id.btn_edit);
            deleteButton = itemView.findViewById(R.id.btn_delete);
        }
    }
}
