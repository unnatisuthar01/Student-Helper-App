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

// Connects exam data to the exams RecyclerView.
public class ExamAdapter extends RecyclerView.Adapter<ExamAdapter.ExamViewHolder> {

    public interface ExamClickListener {
        void onEditClick(ExamItem item);
    }

    private ArrayList<ExamItem> examList;
    private ExamClickListener listener;

    public ExamAdapter(ArrayList<ExamItem> examList, ExamClickListener listener) {
        this.examList = examList;
        this.listener = listener;
    }

    @Override
    public ExamViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View rowView = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_exam, parent, false);
        return new ExamViewHolder(rowView);
    }

    @Override
    public void onBindViewHolder(ExamViewHolder holder, int position) {
        final ExamItem item = examList.get(position);
        holder.subjectText.setText(item.getSubject());
        holder.dateText.setText(formatDate(item.getExamDate()));

        holder.editButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                listener.onEditClick(item);
            }
        });
    }

    @Override
    public int getItemCount() {
        return examList.size();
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
    static class ExamViewHolder extends RecyclerView.ViewHolder {

        TextView subjectText;
        TextView dateText;
        MaterialButton editButton;

        ExamViewHolder(View itemView) {
            super(itemView);
            subjectText = itemView.findViewById(R.id.text_subject);
            dateText = itemView.findViewById(R.id.text_exam_date);
            editButton = itemView.findViewById(R.id.btn_edit);
        }
    }
}
