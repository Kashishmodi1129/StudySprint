package com.studysprint.app.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.studysprint.app.R;
import com.studysprint.app.model.MarkEntry;

import java.util.ArrayList;
import java.util.List;

/**
 * Adapter for displaying exam and assessment mark entries.
 */
public class MarksAdapter extends RecyclerView.Adapter<MarksAdapter.MarkViewHolder> {

    public interface OnMarkLongClickListener {
        void onMarkLongClick(MarkEntry entry);
    }

    private final List<MarkEntry> entries = new ArrayList<>();
    private final OnMarkLongClickListener longClickListener;

    public MarksAdapter() {
        this(null);
    }

    public MarksAdapter(OnMarkLongClickListener longClickListener) {
        this.longClickListener = longClickListener;
    }

    public void submitList(List<MarkEntry> items) {
        entries.clear();
        if (items != null) entries.addAll(items);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public MarkViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_mark, parent, false);
        return new MarkViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull MarkViewHolder holder, int position) {
        MarkEntry item = entries.get(position);
        holder.tvSubject.setText(item.getSubject());
        holder.tvAssessment.setText(item.getAssessmentTitle());
        holder.tvDate.setText("Recorded " + item.getDateDisplay());
        holder.tvPercent.setText(item.getPercentage() + "%");
        holder.tvRawScore.setText((int) item.getScoreObtained() + " / " + (int) item.getMaxScore());
        holder.itemView.setOnLongClickListener(v -> {
            if (longClickListener != null) {
                longClickListener.onMarkLongClick(item);
                return true;
            }
            return false;
        });
    }

    @Override
    public int getItemCount() {
        return entries.size();
    }

    static class MarkViewHolder extends RecyclerView.ViewHolder {
        final TextView tvSubject, tvAssessment, tvDate, tvPercent, tvRawScore;

        MarkViewHolder(@NonNull View itemView) {
            super(itemView);
            tvSubject = itemView.findViewById(R.id.tvMarkSubject);
            tvAssessment = itemView.findViewById(R.id.tvMarkAssessment);
            tvDate = itemView.findViewById(R.id.tvMarkDate);
            tvPercent = itemView.findViewById(R.id.tvMarkPercent);
            tvRawScore = itemView.findViewById(R.id.tvMarkRawScore);
        }
    }
}
