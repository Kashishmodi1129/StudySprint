package com.studysprint.app.fragments;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.studysprint.app.R;
import com.studysprint.app.activities.AssignmentsActivity;
import com.studysprint.app.activities.ExamsActivity;
import com.studysprint.app.activities.MainActivity;
import com.studysprint.app.activities.SettingsActivity;
import com.studysprint.app.adapters.CalendarWeekAdapter;
import com.studysprint.app.interfaces.DataChangeListener;
import com.studysprint.app.model.Assignment;
import com.studysprint.app.model.CalendarDay;
import com.studysprint.app.model.Exam;
import com.studysprint.app.model.NotificationItem;
import com.studysprint.app.model.TaskStatus;
import com.studysprint.app.repository.StudyRepository;
import com.studysprint.app.utils.DateUtils;

import java.util.List;

/**
 * Screen 1: Home Dashboard featuring student greeting, mint weekly calendar,
 * layered pastel assignment card, task progress tiles, and upcoming exam card.
 */
public class HomeFragment extends Fragment implements DataChangeListener {

    private final StudyRepository repository = StudyRepository.getInstance();

    private TextView tvGreetingName, tvTodayDate, tvCalendarMonth;
    private TextView tvAssignmentPriority, tvAssignmentSubjectBadge, tvAssignmentTitle,
            tvAssignmentDate, tvAssignmentTime, btnQuickToggleAssignment;
    private TextView tvCountCompleted, tvCountInProgress, tvCountOverdue, tvCountPaused;
    private TextView tvHomeExamTitle, tvHomeExamMeta, tvHomeExamCountdown;
    private View viewNotificationBadge;

    private String selectedDateIso = DateUtils.getTodayIso();
    private CalendarWeekAdapter calendarAdapter;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_home, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        tvGreetingName = view.findViewById(R.id.tvGreetingName);
        tvTodayDate = view.findViewById(R.id.tvTodayDate);
        tvCalendarMonth = view.findViewById(R.id.tvCalendarMonth);
        viewNotificationBadge = view.findViewById(R.id.viewNotificationBadge);

        tvAssignmentPriority = view.findViewById(R.id.tvAssignmentPriority);
        tvAssignmentSubjectBadge = view.findViewById(R.id.tvAssignmentSubjectBadge);
        tvAssignmentTitle = view.findViewById(R.id.tvAssignmentTitle);
        tvAssignmentDate = view.findViewById(R.id.tvAssignmentDate);
        tvAssignmentTime = view.findViewById(R.id.tvAssignmentTime);
        btnQuickToggleAssignment = view.findViewById(R.id.btnQuickToggleAssignment);

        tvCountCompleted = view.findViewById(R.id.tvCountCompleted);
        tvCountInProgress = view.findViewById(R.id.tvCountInProgress);
        tvCountOverdue = view.findViewById(R.id.tvCountOverdue);
        tvCountPaused = view.findViewById(R.id.tvCountPaused);

        tvHomeExamTitle = view.findViewById(R.id.tvHomeExamTitle);
        tvHomeExamMeta = view.findViewById(R.id.tvHomeExamMeta);
        tvHomeExamCountdown = view.findViewById(R.id.tvHomeExamCountdown);

        setupCalendar(view);
        setupClickActions(view);
        bindDashboardData();
    }

    private void setupCalendar(View root) {
        RecyclerView rvCalendar = root.findViewById(R.id.rvHomeCalendar);
        rvCalendar.setLayoutManager(new LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, false));
        List<CalendarDay> weekDays = DateUtils.buildCurrentWeek();
        calendarAdapter = new CalendarWeekAdapter(
                weekDays,
                selectedDateIso,
                CalendarWeekAdapter.STYLE_MINT_HERO,
                day -> {
                    selectedDateIso = day.getDateIso();
                    tvCalendarMonth.setText(day.getMonthYearDisplay() + " ▾");
                    tvTodayDate.setText(day.getFullDateDisplay());
                }
        );
        rvCalendar.setAdapter(calendarAdapter);
        tvCalendarMonth.setText(DateUtils.getCurrentMonthName() + " ▾");
        tvTodayDate.setText(DateUtils.getTodayFormattedFull());
    }

    private void setupClickActions(View root) {
        View.OnClickListener openSettings = v ->
                startActivity(new Intent(requireContext(), SettingsActivity.class));
        root.findViewById(R.id.ivStudentAvatar).setOnClickListener(openSettings);
        root.findViewById(R.id.layoutGreetingText).setOnClickListener(openSettings);

        root.findViewById(R.id.btnNotifications).setOnClickListener(v -> showNotificationsSheet());

        View.OnClickListener openAssignments = v ->
                startActivity(new Intent(requireContext(), AssignmentsActivity.class));
        root.findViewById(R.id.tvViewAllAssignments).setOnClickListener(openAssignments);
        root.findViewById(R.id.cardPrimaryAssignment).setOnClickListener(openAssignments);

        btnQuickToggleAssignment.setOnClickListener(v -> {
            Assignment primary = repository.getPrimaryTodayAssignment();
            if (primary != null) {
                repository.toggleAssignmentCompleted(primary.getId());
            } else {
                startActivity(new Intent(requireContext(), AssignmentsActivity.class));
            }
        });

        root.findViewById(R.id.cardStatCompleted).setOnClickListener(v -> navigatePlanner("COMPLETED"));
        root.findViewById(R.id.cardStatInProgress).setOnClickListener(v -> navigatePlanner("PENDING"));
        root.findViewById(R.id.cardStatOverdue).setOnClickListener(v -> navigatePlanner("OVERDUE"));
        root.findViewById(R.id.cardStatPaused).setOnClickListener(v -> navigatePlanner("PENDING"));

        View.OnClickListener openExams = v ->
                startActivity(new Intent(requireContext(), ExamsActivity.class));
        root.findViewById(R.id.tvViewAllExams).setOnClickListener(openExams);
        root.findViewById(R.id.cardUpcomingExam).setOnClickListener(openExams);
    }

    private void navigatePlanner(String filter) {
        if (getActivity() instanceof MainActivity) {
            ((MainActivity) getActivity()).navigateToPlanner(null, filter);
        }
    }

    private void bindDashboardData() {
        String name = repository.getStudentProfile().getStudentName();
        tvGreetingName.setText("Hello, " + name + "!");

        boolean notifEnabled = repository.getStudentProfile().isNotificationsEnabled();
        viewNotificationBadge.setVisibility(notifEnabled ? View.VISIBLE : View.GONE);

        Assignment primary = repository.getPrimaryTodayAssignment();
        if (primary != null) {
            tvAssignmentPriority.setText(primary.getPriority().getLabel());
            tvAssignmentSubjectBadge.setText(primary.getSubject());
            tvAssignmentTitle.setText(primary.getTitle());
            tvAssignmentDate.setText(primary.getDueDateDisplay());
            tvAssignmentTime.setText(primary.getDueTimeDisplay());
            btnQuickToggleAssignment.setText(primary.isCompleted() ? "Completed ✓" : "Mark Done");
        } else {
            tvAssignmentPriority.setText("No Deadlines");
            tvAssignmentSubjectBadge.setText("All Clear");
            tvAssignmentTitle.setText("No assignments pending today");
            tvAssignmentDate.setText(DateUtils.getTodayFormattedFull());
            tvAssignmentTime.setText("Anytime");
            btnQuickToggleAssignment.setText("Add New");
        }

        tvCountCompleted.setText(String.valueOf(repository.countTasksByStatus(TaskStatus.COMPLETED)));
        tvCountInProgress.setText(String.valueOf(repository.countTasksByStatus(TaskStatus.IN_PROGRESS)));
        tvCountOverdue.setText(String.valueOf(repository.countTasksByStatus(TaskStatus.OVERDUE)));
        tvCountPaused.setText(String.valueOf(repository.countTasksByStatus(TaskStatus.PAUSED)));

        Exam nextExam = repository.getNextUpcomingExam();
        if (nextExam != null) {
            tvHomeExamTitle.setText(nextExam.getTitle());
            tvHomeExamMeta.setText(nextExam.getTimeDisplay() + " • " + nextExam.getRoom());
            tvHomeExamCountdown.setText("In " + nextExam.getDaysRemaining() + " days");
        } else {
            tvHomeExamTitle.setText("No upcoming exams");
            tvHomeExamMeta.setText("Tap to add an exam");
            tvHomeExamCountdown.setText("Clear");
        }
    }

    private void showNotificationsSheet() {
        BottomSheetDialog dialog = new BottomSheetDialog(requireContext());
        View sheetView = LayoutInflater.from(requireContext())
                .inflate(R.layout.dialog_notifications, null);
        LinearLayout listContainer = sheetView.findViewById(R.id.layoutNotificationsList);

        for (NotificationItem item : repository.getNotifications()) {
            View row = LayoutInflater.from(requireContext())
                    .inflate(R.layout.item_notification, listContainer, false);
            ((TextView) row.findViewById(R.id.tvNotifTitle)).setText(item.getTitle());
            ((TextView) row.findViewById(R.id.tvNotifSubtitle)).setText(item.getSubtitle());
            ((TextView) row.findViewById(R.id.tvNotifTime)).setText(item.getTimeAgo());
            listContainer.addView(row);
        }
        dialog.setContentView(sheetView);
        dialog.show();
    }

    @Override
    public void onStart() {
        super.onStart();
        repository.addListener(this);
        bindDashboardData();
    }

    @Override
    public void onStop() {
        super.onStop();
        repository.removeListener(this);
    }

    @Override
    public void onStudyDataChanged() {
        if (isAdded()) {
            bindDashboardData();
        }
    }
}
