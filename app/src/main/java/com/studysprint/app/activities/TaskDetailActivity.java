package com.studysprint.app.activities;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.google.android.material.card.MaterialCardView;
import com.studysprint.app.R;
import com.studysprint.app.exceptions.EntityNotFoundException;
import com.studysprint.app.model.StudyTask;
import com.studysprint.app.model.TaskStatus;
import com.studysprint.app.repository.StudyRepository;
import com.studysprint.app.utils.PastelThemeUtils;

/**
 * Displays complete details of a StudyTask with status controls, edit, and delete actions.
 */
public class TaskDetailActivity extends AppCompatActivity {

    public static final String EXTRA_TASK_ID = "extra_task_id";

    private final StudyRepository repository = StudyRepository.getInstance();
    private String taskId;

    private MaterialCardView cardHero;
    private TextView tvStatus, tvPriority, tvSubject, tvTitle, tvChapter, tvTime, tvProfessor, tvType, tvNotes;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_task_detail);

        taskId = getIntent().getStringExtra(EXTRA_TASK_ID);
        findViewById(R.id.btnHeaderBack).setOnClickListener(v -> finish());
        ((TextView) findViewById(R.id.tvHeaderTitle)).setText(R.string.title_task_detail);

        cardHero = findViewById(R.id.cardDetailHero);
        tvStatus = findViewById(R.id.tvDetailStatus);
        tvPriority = findViewById(R.id.tvDetailPriority);
        tvSubject = findViewById(R.id.tvDetailSubject);
        tvTitle = findViewById(R.id.tvDetailTitle);
        tvChapter = findViewById(R.id.tvDetailChapter);
        tvTime = findViewById(R.id.tvDetailTime);
        tvProfessor = findViewById(R.id.tvDetailProfessor);
        tvType = findViewById(R.id.tvDetailType);
        tvNotes = findViewById(R.id.tvDetailNotes);

        findViewById(R.id.btnMarkCompleted).setOnClickListener(v -> updateStatus(TaskStatus.COMPLETED));
        findViewById(R.id.btnMarkInProgress).setOnClickListener(v -> updateStatus(TaskStatus.IN_PROGRESS));
        findViewById(R.id.btnMarkPaused).setOnClickListener(v -> updateStatus(TaskStatus.PAUSED));

        findViewById(R.id.btnEditTask).setOnClickListener(v -> {
            Intent intent = new Intent(this, AddEditTaskActivity.class);
            intent.putExtra(AddEditTaskActivity.EXTRA_TASK_ID, taskId);
            startActivity(intent);
        });

        findViewById(R.id.btnDeleteTask).setOnClickListener(v -> {
            repository.deleteTask(taskId);
            Toast.makeText(this, "Task deleted", Toast.LENGTH_SHORT).show();
            finish();
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        bindTask();
    }

    private void updateStatus(TaskStatus status) {
        repository.updateTaskStatus(taskId, status);
        bindTask();
        Toast.makeText(this, "Marked " + status.getDisplayLabel(), Toast.LENGTH_SHORT).show();
    }

    private void bindTask() {
        try {
            StudyTask task = repository.getTaskById(taskId);
            int bg = PastelThemeUtils.getCardBackgroundColor(this, task.getCardThemeIndex());
            boolean dark = PastelThemeUtils.isDarkTextOnCard(task.getCardThemeIndex());
            int primary = ContextCompat.getColor(this, dark ? R.color.text_primary : R.color.text_on_color);
            int secondary = ContextCompat.getColor(this, dark ? R.color.text_secondary : R.color.mint_light);

            cardHero.setCardBackgroundColor(bg);
            tvSubject.setTextColor(primary);
            tvTitle.setTextColor(primary);
            tvChapter.setTextColor(secondary);
            tvPriority.setTextColor(primary);

            tvStatus.setText(task.getStatus().getDisplayLabel());
            tvPriority.setText(task.getPriority().getLabel());
            tvSubject.setText(task.getSubject());
            tvTitle.setText(task.getTitle());
            tvChapter.setText(task.getChapterTopic());
            tvTime.setText("Time: " + task.getStartTime() + " – " + task.getEndTime() + " (" + task.getDateIso() + ")");
            tvProfessor.setText((task.getProfessor() == null || task.getProfessor().isEmpty())
                    ? "Professor: Self-paced"
                    : task.getProfessor());
            tvType.setText("Mode: " + task.getTaskType());
            tvNotes.setText((task.getNotes() == null || task.getNotes().isEmpty())
                    ? "No additional study notes added."
                    : task.getNotes());
        } catch (EntityNotFoundException ex) {
            finish();
        }
    }
}
