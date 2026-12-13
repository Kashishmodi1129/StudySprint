package com.studysprint.app.adapters;

import android.graphics.Paint;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.studysprint.app.R;
import com.studysprint.app.interfaces.OnAssignmentActionListener;
import com.studysprint.app.model.Assignment;

import java.util.ArrayList;
import java.util.List;

/**
 * Adapter for managing student assignments with completion toggle and deletion.
 */
public class AssignmentAdapter extends RecyclerView.Adapter<AssignmentAdapter.AsgViewHolder> {

    private final List<Assignment> assignments = new ArrayList<>();
    private final OnAssignmentActionListener listener;

    public AssignmentAdapter(OnAssignmentActionListener listener) {
        this.listener = listener;
    }

    public void submitList(List<Assignment> items) {
        assignments.clear();
        if (items != null) assignments.addAll(items);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public AsgViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_assignment, parent, false);
        return new AsgViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull AsgViewHolder holder, int position) {
        Assignment item = assignments.get(position);
        holder.tvPriority.setText(item.getPriority().getLabel());
        holder.tvSubject.setText(item.getSubject());
        holder.tvTitle.setText(item.getTitle());
        holder.tvDesc.setText(item.getDescription());
        holder.tvDue.setText("Due " + item.getDueDateDisplay() + " • " + item.getDueTimeDisplay());

        if (item.isCompleted()) {
            holder.tvTitle.setPaintFlags(holder.tvTitle.getPaintFlags() | Paint.STRIKE_THRU_TEXT_FLAG);
        } else {
            holder.tvTitle.setPaintFlags(holder.tvTitle.getPaintFlags() & (~Paint.STRIKE_THRU_TEXT_FLAG));
        }

        holder.cbDone.setOnCheckedChangeListener(null);
        holder.cbDone.setChecked(item.isCompleted());
        holder.cbDone.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (listener != null) listener.onAssignmentToggleComplete(item);
        });
        holder.btnDelete.setOnClickListener(v -> {
            if (listener != null) listener.onAssignmentDelete(item);
        });
        holder.itemView.setOnClickListener(v -> {
            if (listener != null) listener.onAssignmentClick(item);
        });
    }

    @Override
    public int getItemCount() {
        return assignments.size();
    }

    static class AsgViewHolder extends RecyclerView.ViewHolder {
        final TextView tvPriority, tvSubject, tvTitle, tvDesc, tvDue;
        final CheckBox cbDone;
        final ImageButton btnDelete;

        AsgViewHolder(@NonNull View itemView) {
            super(itemView);
            tvPriority = itemView.findViewById(R.id.tvAsgPriorityBadge);
            tvSubject = itemView.findViewById(R.id.tvAsgSubject);
            tvTitle = itemView.findViewById(R.id.tvAsgTitle);
            tvDesc = itemView.findViewById(R.id.tvAsgDesc);
            tvDue = itemView.findViewById(R.id.tvAsgDue);
            cbDone = itemView.findViewById(R.id.cbAssignmentDone);
            btnDelete = itemView.findViewById(R.id.btnDeleteAssignment);
        }
    }
}
