package com.studysprint.app.adapters;

import android.content.res.ColorStateList;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.studysprint.app.R;
import com.studysprint.app.model.Subject;
import com.studysprint.app.utils.PastelThemeUtils;

import java.util.ArrayList;
import java.util.List;

/**
 * Adapter for displaying and deleting enrolled subjects.
 */
public class SubjectAdapter extends RecyclerView.Adapter<SubjectAdapter.SubjectViewHolder> {

    public interface OnSubjectDeleteListener {
        void onDeleteSubject(Subject subject);
    }

    private final List<Subject> subjects = new ArrayList<>();
    private final OnSubjectDeleteListener deleteListener;

    public SubjectAdapter(OnSubjectDeleteListener deleteListener) {
        this.deleteListener = deleteListener;
    }

    public void submitList(List<Subject> items) {
        subjects.clear();
        if (items != null) subjects.addAll(items);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public SubjectViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_subject, parent, false);
        return new SubjectViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull SubjectViewHolder holder, int position) {
        Subject subject = subjects.get(position);
        int accent = PastelThemeUtils.getTimelineDotColor(holder.itemView.getContext(), subject.getCardThemeIndex());
        holder.viewDot.setBackgroundTintList(ColorStateList.valueOf(accent));
        holder.tvName.setText(subject.getName());
        holder.tvMeta.setText(subject.getCode() + " • " + subject.getProfessor());
        holder.tvCredits.setText(subject.getCredits() + " Credits");
        holder.btnDelete.setOnClickListener(v -> {
            if (deleteListener != null) deleteListener.onDeleteSubject(subject);
        });
    }

    @Override
    public int getItemCount() {
        return subjects.size();
    }

    static class SubjectViewHolder extends RecyclerView.ViewHolder {
        final View viewDot;
        final TextView tvName, tvMeta, tvCredits;
        final ImageButton btnDelete;

        SubjectViewHolder(@NonNull View itemView) {
            super(itemView);
            viewDot = itemView.findViewById(R.id.viewSubjectDot);
            tvName = itemView.findViewById(R.id.tvSubjectName);
            tvMeta = itemView.findViewById(R.id.tvSubjectMeta);
            tvCredits = itemView.findViewById(R.id.tvSubjectCredits);
            btnDelete = itemView.findViewById(R.id.btnDeleteSubject);
        }
    }
}
