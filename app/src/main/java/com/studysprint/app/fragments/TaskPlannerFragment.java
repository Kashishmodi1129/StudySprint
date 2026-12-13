package com.studysprint.app.fragments;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.PopupMenu;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.chip.ChipGroup;
import com.studysprint.app.R;
import com.studysprint.app.activities.AddEditTaskActivity;
import com.studysprint.app.activities.MainActivity;
import com.studysprint.app.activities.TaskDetailActivity;
import com.studysprint.app.adapters.CalendarWeekAdapter;
import com.studysprint.app.adapters.TaskTimelineAdapter;
import com.studysprint.app.interfaces.DataChangeListener;
import com.studysprint.app.interfaces.OnTaskActionListener;
import com.studysprint.app.model.CalendarDay;
import com.studysprint.app.model.StudyTask;
import com.studysprint.app.model.TaskStatus;
import com.studysprint.app.repository.StudyRepository;
import com.studysprint.app.utils.DateUtils;

import java.util.List;

/**
 * Screen 2: Task Planner with weekly date selector, + Add Task form launch,
 * search/filter controls, and pastel vertical study timeline.
 */
public class TaskPlannerFragment extends Fragment implements DataChangeListener, OnTaskActionListener {

    private static final String ARG_DATE_ISO = "arg_date_iso";
    private static final String ARG_FILTER = "arg_filter";

    private final StudyRepository repository = StudyRepository.getInstance();

    private String selectedDateIso;
    private String activeFilter = "ALL";
    private String searchQuery = "";

    private TextView tvPlannerDayLabel, tvPlannerDateSub;
    private LinearLayout layoutSearchBox, layoutEmptyTasks;
    private RecyclerView rvTaskTimeline;
    private TaskTimelineAdapter timelineAdapter;
    private CalendarWeekAdapter calendarAdapter;

    public static TaskPlannerFragment newInstance(String dateIso, String filterMode) {
        TaskPlannerFragment fragment = new TaskPlannerFragment();
        Bundle args = new Bundle();
        if (dateIso != null) args.putString(ARG_DATE_ISO, dateIso);
        if (filterMode != null) args.putString(ARG_FILTER, filterMode);
        fragment.setArguments(args);
        return fragment;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_task_planner, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        Bundle args = getArguments();
        selectedDateIso = (args != null && args.getString(ARG_DATE_ISO) != null)
                ? args.getString(ARG_DATE_ISO)
                : DateUtils.getTodayIso();
        activeFilter = (args != null && args.getString(ARG_FILTER) != null)
                ? args.getString(ARG_FILTER)
                : "ALL";

        tvPlannerDayLabel = view.findViewById(R.id.tvPlannerDayLabel);
        tvPlannerDateSub = view.findViewById(R.id.tvPlannerDateSub);
        layoutSearchBox = view.findViewById(R.id.layoutSearchBox);
        layoutEmptyTasks = view.findViewById(R.id.layoutEmptyTasks);
        rvTaskTimeline = view.findViewById(R.id.rvTaskTimeline);

        setupHeaderAndActions(view);
        setupCalendar(view);
        setupFilters(view);
        setupTimeline();
        refreshTimeline();
    }

    private void setupHeaderAndActions(View root) {
        root.findViewById(R.id.btnPlannerBack).setOnClickListener(v -> {
            if (getActivity() instanceof MainActivity) {
                ((MainActivity) getActivity()).navigateToHome();
            }
        });

        root.findViewById(R.id.btnAddTask).setOnClickListener(v -> {
            Intent intent = new Intent(requireContext(), AddEditTaskActivity.class);
            intent.putExtra(AddEditTaskActivity.EXTRA_DATE_ISO, selectedDateIso);
            startActivity(intent);
        });

        root.findViewById(R.id.btnToggleSearch).setOnClickListener(v -> {
            boolean visible = layoutSearchBox.getVisibility() == View.VISIBLE;
            layoutSearchBox.setVisibility(visible ? View.GONE : View.VISIBLE);
            if (visible) {
                ((EditText) root.findViewById(R.id.etSearchTasks)).setText("");
            }
        });

        EditText etSearch = root.findViewById(R.id.etSearchTasks);
        etSearch.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                searchQuery = s == null ? "" : s.toString();
                refreshTimeline();
            }
            @Override public void afterTextChanged(Editable s) {}
        });
    }

    private void setupCalendar(View root) {
        RecyclerView rvCal = root.findViewById(R.id.rvPlannerCalendar);
        rvCal.setLayoutManager(new LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, false));
        List<CalendarDay> days = DateUtils.buildCurrentWeek();
        calendarAdapter = new CalendarWeekAdapter(
                days,
                selectedDateIso,
                CalendarWeekAdapter.STYLE_LIGHT_STRIP,
                day -> {
                    selectedDateIso = day.getDateIso();
                    tvPlannerDayLabel.setText(day.isToday() ? getString(R.string.label_today) : day.getDayShort() + " " + day.getDayNumber());
                    tvPlannerDateSub.setText(day.getFullDateDisplay());
                    refreshTimeline();
                }
        );
        rvCal.setAdapter(calendarAdapter);
        tvPlannerDayLabel.setText(R.string.label_today);
        tvPlannerDateSub.setText(DateUtils.getTodayFormattedFull());
    }

    private void setupFilters(View root) {
        ChipGroup chipGroup = root.findViewById(R.id.chipGroupFilter);
        if ("COMPLETED".equals(activeFilter)) chipGroup.check(R.id.chipFilterCompleted);
        else if ("OVERDUE".equals(activeFilter)) chipGroup.check(R.id.chipFilterOverdue);
        else if ("PENDING".equals(activeFilter)) chipGroup.check(R.id.chipFilterPending);
        else chipGroup.check(R.id.chipFilterAll);

        chipGroup.setOnCheckedStateChangeListener((group, checkedIds) -> {
            if (checkedIds.isEmpty()) return;
            int id = checkedIds.get(0);
            if (id == R.id.chipFilterPending) activeFilter = "PENDING";
            else if (id == R.id.chipFilterCompleted) activeFilter = "COMPLETED";
            else if (id == R.id.chipFilterOverdue) activeFilter = "OVERDUE";
            else activeFilter = "ALL";
            refreshTimeline();
        });
    }

    private void setupTimeline() {
        rvTaskTimeline.setLayoutManager(new LinearLayoutManager(requireContext()));
        timelineAdapter = new TaskTimelineAdapter(this);
        rvTaskTimeline.setAdapter(timelineAdapter);
    }

    private void refreshTimeline() {
        String dateFilter = ("ALL".equals(activeFilter) && searchQuery.trim().isEmpty())
                ? selectedDateIso
                : null;
        repository.getTasksForDateAsync(dateFilter, searchQuery, activeFilter, tasks -> {
            if (!isAdded()) return;
            timelineAdapter.submitList(tasks);
            layoutEmptyTasks.setVisibility(tasks.isEmpty() ? View.VISIBLE : View.GONE);
        });
    }

    @Override
    public void onTaskClick(StudyTask task) {
        Intent intent = new Intent(requireContext(), TaskDetailActivity.class);
        intent.putExtra(TaskDetailActivity.EXTRA_TASK_ID, task.getId());
        startActivity(intent);
    }

    @Override
    public void onTaskToggleComplete(StudyTask task) {
        repository.toggleTaskCompletion(task.getId());
    }

    @Override
    public void onTaskOptionsClick(StudyTask task) {
        View anchor = rvTaskTimeline;
        PopupMenu menu = new PopupMenu(requireContext(), anchor);
        menu.getMenu().add(0, 1, 0, "Mark Completed");
        menu.getMenu().add(0, 2, 1, "Mark In Progress");
        menu.getMenu().add(0, 3, 2, "Pause Task");
        menu.getMenu().add(0, 4, 3, "Edit Task");
        menu.getMenu().add(0, 5, 4, "Delete Task");
        menu.setOnMenuItemClickListener(item -> {
            switch (item.getItemId()) {
                case 1:
                    repository.updateTaskStatus(task.getId(), TaskStatus.COMPLETED);
                    return true;
                case 2:
                    repository.updateTaskStatus(task.getId(), TaskStatus.IN_PROGRESS);
                    return true;
                case 3:
                    repository.updateTaskStatus(task.getId(), TaskStatus.PAUSED);
                    return true;
                case 4:
                    Intent edit = new Intent(requireContext(), AddEditTaskActivity.class);
                    edit.putExtra(AddEditTaskActivity.EXTRA_TASK_ID, task.getId());
                    startActivity(edit);
                    return true;
                case 5:
                    repository.deleteTask(task.getId());
                    return true;
                default:
                    return false;
            }
        });
        menu.show();
    }

    @Override
    public void onStart() {
        super.onStart();
        repository.addListener(this);
        refreshTimeline();
    }

    @Override
    public void onStop() {
        super.onStop();
        repository.removeListener(this);
    }

    @Override
    public void onStudyDataChanged() {
        if (isAdded()) {
            refreshTimeline();
        }
    }
}
