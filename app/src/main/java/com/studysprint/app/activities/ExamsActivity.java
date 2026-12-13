package com.studysprint.app.activities;

import android.app.AlertDialog;
import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.studysprint.app.R;
import com.studysprint.app.adapters.ExamAdapter;
import com.studysprint.app.repository.StudyRepository;

/**
 * Exam Tracker screen showing upcoming exams, rooms, syllabus, and add form.
 */
public class ExamsActivity extends AppCompatActivity {

    private final StudyRepository repository = StudyRepository.getInstance();
    private ExamAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_list_management);

        findViewById(R.id.btnHeaderBack).setOnClickListener(v -> finish());
        ((TextView) findViewById(R.id.tvHeaderTitle)).setText(R.string.title_exams);

        ImageButton btnAdd = findViewById(R.id.btnHeaderAction);
        btnAdd.setVisibility(View.VISIBLE);
        btnAdd.setOnClickListener(v -> showAddExamDialog());

        RecyclerView rv = findViewById(R.id.rvManagementList);
        rv.setLayoutManager(new LinearLayoutManager(this));
        adapter = new ExamAdapter(new ExamAdapter.OnExamClickListener() {
            @Override
            public void onExamClick(com.studysprint.app.model.Exam exam) {
                repository.toggleExamCompleted(exam.getId());
                refreshList();
            }

            @Override
            public void onExamLongClick(com.studysprint.app.model.Exam exam) {
                new AlertDialog.Builder(ExamsActivity.this)
                        .setTitle("Delete Exam")
                        .setMessage("Remove \"" + exam.getTitle() + "\"?")
                        .setPositiveButton("Delete", (d, w) -> {
                            repository.deleteExam(exam.getId());
                            refreshList();
                        })
                        .setNegativeButton("Cancel", null)
                        .show();
            }
        });
        rv.setAdapter(adapter);
        refreshList();
    }

    private void refreshList() {
        adapter.submitList(repository.getAllExams());
    }

    private void showAddExamDialog() {
        LinearLayout form = new LinearLayout(this);
        form.setOrientation(LinearLayout.VERTICAL);
        form.setPadding(56, 24, 56, 12);

        EditText etTitle = new EditText(this);
        etTitle.setHint("Exam Title (e.g., Biology Midterm)");
        EditText etSubject = new EditText(this);
        etSubject.setHint("Subject");
        EditText etTime = new EditText(this);
        etTime.setHint("Time (e.g., 10:00 AM)");
        EditText etRoom = new EditText(this);
        etRoom.setHint("Room / Hall");
        EditText etSyllabus = new EditText(this);
        etSyllabus.setHint("Syllabus Topics");
        EditText etDays = new EditText(this);
        etDays.setHint("Days Remaining (e.g., 5)");

        form.addView(etTitle);
        form.addView(etSubject);
        form.addView(etTime);
        form.addView(etRoom);
        form.addView(etSyllabus);
        form.addView(etDays);

        new AlertDialog.Builder(this)
                .setTitle("Add Exam")
                .setView(form)
                .setPositiveButton("Save", (d, w) -> {
                    String title = etTitle.getText().toString().trim();
                    String subject = etSubject.getText().toString().trim();
                    if (title.isEmpty() || subject.isEmpty()) {
                        Toast.makeText(this, "Title and Subject are required", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    int days = 5;
                    try {
                        String rawDays = etDays.getText().toString().trim();
                        if (!rawDays.isEmpty()) days = Math.max(0, Integer.parseInt(rawDays));
                    } catch (NumberFormatException ignored) {}

                    String time = etTime.getText().toString().trim();
                    String room = etRoom.getText().toString().trim();
                    String syllabus = etSyllabus.getText().toString().trim();
                    repository.addExam(
                            title,
                            subject,
                            "In " + days + " days",
                            time.isEmpty() ? "9:00 AM" : time,
                            room.isEmpty() ? "Main Hall" : room,
                            syllabus.isEmpty() ? "Core Units" : syllabus,
                            days
                    );
                    refreshList();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }
}
