package com.studysprint.app.adapters;

import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Paint;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.card.MaterialCardView;
import com.studysprint.app.R;
import com.studysprint.app.interfaces.OnTaskActionListener;
import com.studysprint.app.model.StudyTask;
import com.studysprint.app.model.TaskStatus;
import com.studysprint.app.utils.PastelThemeUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Renders the vertical study timeline with left time rail and pastel task cards.
 */
public class TaskTimelineAdapter extends RecyclerView.Adapter<TaskTimelineAdapter.TaskViewHolder> {

    private final List<StudyTask> tasks = new ArrayList<>();
    private final OnTaskActionListener listener;

    public TaskTimelineAdapter(OnTaskActionListener listener) {
        this.listener = listener;
    }

    public void submitList(List<StudyTask> items) {
        tasks.clear();
        if (items != null) {
            tasks.addAll(items);
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public TaskViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_task_timeline, parent, false);
        return new TaskViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull TaskViewHolder holder, int position) {
        StudyTask task = tasks.get(position);
        Context ctx = holder.itemView.getContext();

        holder.tvStartTime.setText(task.getStartTime());
        holder.tvEndTime.setText(task.getEndTime());
        holder.viewTimelineLine.setVisibility(position == tasks.size() - 1 ? View.INVISIBLE : View.VISIBLE);

        int bgColor = PastelThemeUtils.getCardBackgroundColor(ctx, task.getCardThemeIndex());
        int dotColor = PastelThemeUtils.getTimelineDotColor(ctx, task.getCardThemeIndex());
        boolean darkText = PastelThemeUtils.isDarkTextOnCard(task.getCardThemeIndex());

        holder.cardTask.setCardBackgroundColor(bgColor);
        holder.viewTimelineDot.setBackgroundTintList(ColorStateList.valueOf(dotColor));

        int primaryTextColor = ContextCompat.getColor(ctx, darkText ? R.color.text_primary : R.color.text_on_color);
        int secondaryTextColor = ContextCompat.getColor(ctx, darkText ? R.color.text_secondary : R.color.mint_light);

        holder.tvSubject.setText(task.getSubject());
        holder.tvSubject.setTextColor(primaryTextColor);
        holder.tvChapter.setText(task.getChapterTopic());
        holder.tvChapter.setTextColor(secondaryTextColor);
        holder.tvTaskType.setText(task.getTaskType());
        holder.tvTaskType.setTextColor(secondaryTextColor);
        holder.ivTaskTypeIcon.setColorFilter(secondaryTextColor);
        holder.ivProfessorIcon.setColorFilter(secondaryTextColor);
        holder.btnMore.setColorFilter(primaryTextColor);

        if (task.getStatus() == TaskStatus.COMPLETED) {
            holder.tvSubject.setPaintFlags(holder.tvSubject.getPaintFlags() | Paint.STRIKE_THRU_TEXT_FLAG);
            holder.btnQuickToggle.setText("Completed ✓");
        } else {
            holder.tvSubject.setPaintFlags(holder.tvSubject.getPaintFlags() & (~Paint.STRIKE_THRU_TEXT_FLAG));
            holder.btnQuickToggle.setText("Mark Done");
        }

        // Professor optional
        if (task.getProfessor() != null && !task.getProfessor().trim().isEmpty()) {
            holder.layoutProfessor.setVisibility(View.VISIBLE);
            holder.tvProfessor.setText(task.getProfessor());
            holder.tvProfessor.setTextColor(secondaryTextColor);
        } else {
            holder.layoutProfessor.setVisibility(View.GONE);
        }

        // Status badge styling
        holder.tvStatusBadge.setText(task.getStatus().getDisplayLabel());
        if (task.getStatus() == TaskStatus.OVERDUE) {
            holder.tvStatusBadge.setTextColor(ContextCompat.getColor(ctx,
                    darkText ? R.color.status_overdue : R.color.text_on_color));
        } else {
            holder.tvStatusBadge.setTextColor(secondaryTextColor);
        }

        // Task type icon
        String typeLower = task.getTaskType() == null ? "" : task.getTaskType().toLowerCase(Locale.US);
        if (typeLower.contains("meet") || typeLower.contains("online")) {
            holder.ivTaskTypeIcon.setImageResource(R.drawable.ic_video);
        } else if (typeLower.contains("document")) {
            holder.ivTaskTypeIcon.setImageResource(R.drawable.ic_document);
        } else {
            holder.ivTaskTypeIcon.setImageResource(R.drawable.ic_book);
        }

        // Subtle card watermark matching Chemistry/Physics in reference screenshot
        String subLower = task.getSubject() == null ? "" : task.getSubject().toLowerCase(Locale.US);
        if (subLower.contains("chem")) {
            holder.ivWatermark.setVisibility(View.VISIBLE);
            holder.ivWatermark.setImageResource(R.drawable.ic_molecule);
        } else if (subLower.contains("phys")) {
            holder.ivWatermark.setVisibility(View.VISIBLE);
            holder.ivWatermark.setImageResource(R.drawable.ic_atom);
        } else {
            holder.ivWatermark.setVisibility(View.GONE);
        }

        holder.cardTask.setOnClickListener(v -> {
            if (listener != null) listener.onTaskClick(task);
        });
        holder.btnQuickToggle.setOnClickListener(v -> {
            if (listener != null) listener.onTaskToggleComplete(task);
        });
        holder.btnMore.setOnClickListener(v -> {
            if (listener != null) listener.onTaskOptionsClick(task);
        });
    }

    @Override
    public int getItemCount() {
        return tasks.size();
    }

    static class TaskViewHolder extends RecyclerView.ViewHolder {
        final TextView tvStartTime, tvEndTime, tvSubject, tvStatusBadge, tvChapter, tvProfessor, tvTaskType, btnQuickToggle;
        final View viewTimelineDot, viewTimelineLine;
        final MaterialCardView cardTask;
        final LinearLayout layoutProfessor;
        final ImageView ivProfessorIcon, ivTaskTypeIcon, ivWatermark;
        final ImageButton btnMore;

        TaskViewHolder(@NonNull View itemView) {
            super(itemView);
            tvStartTime = itemView.findViewById(R.id.tvStartTime);
            tvEndTime = itemView.findViewById(R.id.tvEndTime);
            viewTimelineDot = itemView.findViewById(R.id.viewTimelineDot);
            viewTimelineLine = itemView.findViewById(R.id.viewTimelineLine);
            cardTask = itemView.findViewById(R.id.cardTimelineTask);
            tvSubject = itemView.findViewById(R.id.tvTaskSubject);
            tvStatusBadge = itemView.findViewById(R.id.tvTaskStatusBadge);
            tvChapter = itemView.findViewById(R.id.tvTaskChapter);
            layoutProfessor = itemView.findViewById(R.id.layoutProfessor);
            tvProfessor = itemView.findViewById(R.id.tvTaskProfessor);
            ivProfessorIcon = itemView.findViewById(R.id.ivProfessorIcon);
            ivTaskTypeIcon = itemView.findViewById(R.id.ivTaskTypeIcon);
            tvTaskType = itemView.findViewById(R.id.tvTaskType);
            btnQuickToggle = itemView.findViewById(R.id.btnQuickToggleTask);
            btnMore = itemView.findViewById(R.id.btnTaskMore);
            ivWatermark = itemView.findViewById(R.id.ivCardWatermark);
        }
    }
}
