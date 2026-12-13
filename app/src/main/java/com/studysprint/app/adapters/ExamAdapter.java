package com.studysprint.app.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.studysprint.app.R;
import com.studysprint.app.model.Exam;

import java.util.ArrayList;
import java.util.List;

/**
 * Adapter for displaying tracked exams with countdown badges and room details.
 */
public class ExamAdapter extends RecyclerView.Adapter<ExamAdapter.ExamViewHolder> {

    public interface OnExamClickListener {
        void onExamClick(Exam exam);
        default void onExamLongClick(Exam exam) {}
    }

    private final List<Exam> exams = new ArrayList<>();
    private final OnExamClickListener listener;

    public ExamAdapter(OnExamClickListener listener) {
        this.listener = listener;
    }

    public void submitList(List<Exam> items) {
        exams.clear();
        if (items != null) exams.addAll(items);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ExamViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_exam, parent, false);
        return new ExamViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull ExamViewHolder holder, int position) {
        Exam exam = exams.get(position);
        holder.tvSubject.setText(exam.getSubject());
        holder.tvTitle.setText(exam.getTitle());
        holder.tvRoomTime.setText(exam.getDateDisplay() + " • " + exam.getTimeDisplay() + " • " + exam.getRoom());
        holder.tvSyllabus.setText("Syllabus: " + exam.getSyllabus());
        holder.tvCountdown.setText(exam.isCompleted() ? "Completed" : "In " + exam.getDaysRemaining() + " days");
        holder.itemView.setOnClickListener(v -> {
            if (listener != null) listener.onExamClick(exam);
        });
        holder.itemView.setOnLongClickListener(v -> {
            if (listener != null) {
                listener.onExamLongClick(exam);
                return true;
            }
            return false;
        });
    }

    @Override
    public int getItemCount() {
        return exams.size();
    }

    static class ExamViewHolder extends RecyclerView.ViewHolder {
        final TextView tvSubject, tvCountdown, tvTitle, tvRoomTime, tvSyllabus;

        ExamViewHolder(@NonNull View itemView) {
            super(itemView);
            tvSubject = itemView.findViewById(R.id.tvExamSubject);
            tvCountdown = itemView.findViewById(R.id.tvExamCountdown);
            tvTitle = itemView.findViewById(R.id.tvExamTitle);
            tvRoomTime = itemView.findViewById(R.id.tvExamRoomTime);
            tvSyllabus = itemView.findViewById(R.id.tvExamSyllabus);
        }
    }
}
