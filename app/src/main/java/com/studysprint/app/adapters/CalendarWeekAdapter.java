package com.studysprint.app.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.studysprint.app.R;
import com.studysprint.app.interfaces.OnCalendarDaySelectedListener;
import com.studysprint.app.model.CalendarDay;

import java.util.List;

/**
 * Horizontal 7-day calendar strip adapter supporting both the Mint Hero card (Home)
 * and the Light Timeline strip (Task Planner).
 */
public class CalendarWeekAdapter extends RecyclerView.Adapter<CalendarWeekAdapter.DayViewHolder> {

    public static final int STYLE_MINT_HERO = 0;
    public static final int STYLE_LIGHT_STRIP = 1;

    private final List<CalendarDay> days;
    private final int style;
    private final OnCalendarDaySelectedListener listener;
    private String selectedDateIso;

    public CalendarWeekAdapter(List<CalendarDay> days, String selectedDateIso,
                               int style, OnCalendarDaySelectedListener listener) {
        this.days = days;
        this.selectedDateIso = selectedDateIso;
        this.style = style;
        this.listener = listener;
    }

    public void setSelectedDateIso(String selectedDateIso) {
        this.selectedDateIso = selectedDateIso;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public DayViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_calendar_day, parent, false);
        int totalWidth = parent.getMeasuredWidth();
        if (totalWidth > 0) {
            ViewGroup.LayoutParams lp = view.getLayoutParams();
            lp.width = totalWidth / Math.max(days.size(), 1);
            view.setLayoutParams(lp);
        }
        return new DayViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull DayViewHolder holder, int position) {
        CalendarDay day = days.get(position);
        Context ctx = holder.itemView.getContext();
        boolean isSelected = day.getDateIso().equals(selectedDateIso);

        holder.tvDayShort.setText(day.getDayShort());
        holder.tvDayNumber.setText(day.getDayNumber());

        if (style == STYLE_MINT_HERO) {
            holder.viewDayIndicator.setVisibility(View.GONE);
            if (isSelected) {
                holder.container.setBackgroundResource(R.drawable.bg_pill_white);
                holder.tvDayShort.setTextColor(ContextCompat.getColor(ctx, R.color.mint_primary_dark));
                holder.tvDayNumber.setTextColor(ContextCompat.getColor(ctx, R.color.text_primary));
            } else {
                holder.container.setBackground(null);
                holder.tvDayShort.setTextColor(ContextCompat.getColor(ctx, R.color.mint_calendar_day_inactive));
                holder.tvDayNumber.setTextColor(ContextCompat.getColor(ctx, R.color.text_on_color));
            }
        } else {
            holder.container.setBackground(null);
            if (isSelected) {
                holder.tvDayShort.setTextColor(ContextCompat.getColor(ctx, R.color.mint_primary));
                holder.tvDayNumber.setTextColor(ContextCompat.getColor(ctx, R.color.mint_primary));
                holder.viewDayIndicator.setVisibility(View.VISIBLE);
            } else {
                holder.tvDayShort.setTextColor(ContextCompat.getColor(ctx, R.color.text_muted));
                holder.tvDayNumber.setTextColor(ContextCompat.getColor(ctx, R.color.text_primary));
                holder.viewDayIndicator.setVisibility(View.INVISIBLE);
            }
        }

        holder.itemView.setOnClickListener(v -> {
            selectedDateIso = day.getDateIso();
            notifyDataSetChanged();
            if (listener != null) {
                listener.onCalendarDaySelected(day);
            }
        });
    }

    @Override
    public int getItemCount() {
        return days.size();
    }

    static class DayViewHolder extends RecyclerView.ViewHolder {
        final LinearLayout container;
        final TextView tvDayShort;
        final TextView tvDayNumber;
        final View viewDayIndicator;

        DayViewHolder(@NonNull View itemView) {
            super(itemView);
            container = itemView.findViewById(R.id.calendarDayContainer);
            tvDayShort = itemView.findViewById(R.id.tvDayShort);
            tvDayNumber = itemView.findViewById(R.id.tvDayNumber);
            viewDayIndicator = itemView.findViewById(R.id.viewDayIndicator);
        }
    }
}
