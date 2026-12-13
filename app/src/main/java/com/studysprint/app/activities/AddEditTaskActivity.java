package com.studysprint.app.activities;

import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.ImageButton;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.textfield.TextInputEditText;
import com.studysprint.app.R;
import com.studysprint.app.exceptions.ValidationException;
import com.studysprint.app.model.PriorityLevel;
import com.studysprint.app.model.StudyTask;
import com.studysprint.app.repository.StudyRepository;
import com.studysprint.app.utils.DateUtils;
import com.studysprint.app.utils.ValidationUtils;

/**
 * Form screen for creating or editing a study timeline task.
 */
public class AddEditTaskActivity extends AppCompatActivity {

    public static final String EXTRA_TASK_ID = "extra_task_id";
    public static final String EXTRA_DATE_ISO = "extra_date_iso";

    private static final String[] TASK_TYPES = {
            "Physical Class", "Google Meet", "Class Documents", "Self Study", "Revision"
    };
    private static final String[] THEME_LABELS = {
            "Pastel Pink", "Mint Green", "Pastel Indigo", "Sky Blue", "Warm Yellow"
    };

    private final StudyRepository repository = StudyRepository.getInstance();

    private TextInputEditText etTitle, etSubject, etChapter, etProfessor, etStartTime, etEndTime, etNotes;
    private Spinner spinnerTaskType, spinnerPriority, spinnerCardTheme;

    private String editingTaskId;
    private String targetDateIso;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_edit_task);

        editingTaskId = getIntent().getStringExtra(EXTRA_TASK_ID);
        targetDateIso = getIntent().getStringExtra(EXTRA_DATE_ISO);
        if (targetDateIso == null) targetDateIso = DateUtils.getTodayIso();

        TextView tvHeader = findViewById(R.id.tvHeaderTitle);
        ImageButton btnBack = findViewById(R.id.btnHeaderBack);
        btnBack.setOnClickListener(v -> finish());
        tvHeader.setText(editingTaskId == null ? R.string.title_add_task : R.string.title_edit_task);

        etTitle = findViewById(R.id.etTaskTitle);
        etSubject = findViewById(R.id.etTaskSubject);
        etChapter = findViewById(R.id.etTaskChapter);
        etProfessor = findViewById(R.id.etTaskProfessor);
        etStartTime = findViewById(R.id.etStartTime);
        etEndTime = findViewById(R.id.etEndTime);
        etNotes = findViewById(R.id.etTaskNotes);

        spinnerTaskType = findViewById(R.id.spinnerTaskType);
        spinnerPriority = findViewById(R.id.spinnerPriority);
        spinnerCardTheme = findViewById(R.id.spinnerCardTheme);

        setupSpinners();
        if (editingTaskId != null) {
            populateExistingTask();
        }

        findViewById(R.id.btnSaveTask).setOnClickListener(v -> saveTask());
    }

    private void setupSpinners() {
        spinnerTaskType.setAdapter(new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_dropdown_item, TASK_TYPES));

        String[] priorities = {
                PriorityLevel.HIGH.getLabel(),
                PriorityLevel.MEDIUM.getLabel(),
                PriorityLevel.LOW.getLabel()
        };
        spinnerPriority.setAdapter(new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_dropdown_item, priorities));

        spinnerCardTheme.setAdapter(new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_dropdown_item, THEME_LABELS));
    }

    private void populateExistingTask() {
        StudyTask task = repository.getTaskById(editingTaskId);
        targetDateIso = task.getDateIso();
        etTitle.setText(task.getTitle());
        etSubject.setText(task.getSubject());
        etChapter.setText(task.getChapterTopic());
        etProfessor.setText(task.getProfessor());
        etStartTime.setText(task.getStartTime());
        etEndTime.setText(task.getEndTime());
        etNotes.setText(task.getNotes());

        for (int i = 0; i < TASK_TYPES.length; i++) {
            if (TASK_TYPES[i].equalsIgnoreCase(task.getTaskType())) {
                spinnerTaskType.setSelection(i);
                break;
            }
        }
        spinnerPriority.setSelection(task.getPriority().ordinal());
        spinnerCardTheme.setSelection(Math.abs(task.getCardThemeIndex()) % THEME_LABELS.length);
    }

    private void saveTask() {
        try {
            String title = ValidationUtils.requireNonEmpty(getText(etTitle), "Title", "Please enter a task title");
            String subject = ValidationUtils.requireNonEmpty(getText(etSubject), "Subject", "Please enter a subject");
            String chapter = ValidationUtils.requireNonEmpty(getText(etChapter), "Chapter", "Please enter chapter or topic");
            String professor = getText(etProfessor).trim();
            String start = ValidationUtils.requireNonEmpty(getText(etStartTime), "Start Time", "Enter start time");
            String end = ValidationUtils.requireNonEmpty(getText(etEndTime), "End Time", "Enter end time");
            String notes = getText(etNotes).trim();
            String taskType = TASK_TYPES[spinnerTaskType.getSelectedItemPosition()];
            PriorityLevel priority = PriorityLevel.values()[spinnerPriority.getSelectedItemPosition()];
            int themeIndex = spinnerCardTheme.getSelectedItemPosition();

            if (editingTaskId == null) {
                repository.addTask(title, subject, chapter, professor, start, end,
                        targetDateIso, taskType, priority, notes, themeIndex);
                Toast.makeText(this, "Study task added", Toast.LENGTH_SHORT).show();
            } else {
                StudyTask existing = repository.getTaskById(editingTaskId);
                existing.setTitle(title);
                existing.setSubject(subject);
                existing.setChapterTopic(chapter);
                existing.setProfessor(professor);
                existing.setStartTime(start);
                existing.setEndTime(end);
                existing.setTaskType(taskType);
                existing.setPriority(priority);
                existing.setNotes(notes);
                existing.setCardThemeIndex(themeIndex);
                repository.updateTask(existing);
                Toast.makeText(this, "Study task updated", Toast.LENGTH_SHORT).show();
            }
            finish();
        } catch (ValidationException ex) {
            Toast.makeText(this, ex.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    private String getText(TextInputEditText editText) {
        return editText.getText() == null ? "" : editText.getText().toString();
    }
}
