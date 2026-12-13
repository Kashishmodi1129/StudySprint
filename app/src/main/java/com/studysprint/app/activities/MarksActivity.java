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
import com.studysprint.app.adapters.MarksAdapter;
import com.studysprint.app.exceptions.ValidationException;
import com.studysprint.app.repository.StudyRepository;
import com.studysprint.app.utils.DateUtils;
import com.studysprint.app.utils.ValidationUtils;

/**
 * Marks Tracker screen displaying scores, percentages, and overall average.
 */
public class MarksActivity extends AppCompatActivity {

    private final StudyRepository repository = StudyRepository.getInstance();
    private MarksAdapter adapter;
    private TextView tvSummaryStrip;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_list_management);

        findViewById(R.id.btnHeaderBack).setOnClickListener(v -> finish());
        ((TextView) findViewById(R.id.tvHeaderTitle)).setText(R.string.title_marks);

        ImageButton btnAdd = findViewById(R.id.btnHeaderAction);
        btnAdd.setVisibility(View.VISIBLE);
        btnAdd.setOnClickListener(v -> showAddMarkDialog());

        findViewById(R.id.cardSummaryStrip).setVisibility(View.VISIBLE);
        tvSummaryStrip = findViewById(R.id.tvSummaryStripText);

        RecyclerView rv = findViewById(R.id.rvManagementList);
        rv.setLayoutManager(new LinearLayoutManager(this));
        adapter = new MarksAdapter(entry -> new AlertDialog.Builder(this)
                .setTitle("Delete Mark")
                .setMessage("Remove \"" + entry.getAssessmentTitle() + "\"?")
                .setPositiveButton("Delete", (d, w) -> {
                    repository.deleteMark(entry.getId());
                    refreshList();
                })
                .setNegativeButton("Cancel", null)
                .show());
        rv.setAdapter(adapter);
        refreshList();
    }

    private void refreshList() {
        adapter.submitList(repository.getAllMarks());
        tvSummaryStrip.setText("Overall Average Score: " + repository.getOverallAveragePercentage() + "%");
    }

    private void showAddMarkDialog() {
        LinearLayout form = new LinearLayout(this);
        form.setOrientation(LinearLayout.VERTICAL);
        form.setPadding(56, 24, 56, 12);

        EditText etSubject = new EditText(this);
        etSubject.setHint("Subject (e.g., Physics)");
        EditText etTitle = new EditText(this);
        etTitle.setHint("Assessment (e.g., Quiz 2)");
        EditText etScore = new EditText(this);
        etScore.setHint("Score Obtained (e.g., 45)");
        EditText etMax = new EditText(this);
        etMax.setHint("Max Score (e.g., 50)");

        form.addView(etSubject);
        form.addView(etTitle);
        form.addView(etScore);
        form.addView(etMax);

        new AlertDialog.Builder(this)
                .setTitle("Log Marks")
                .setView(form)
                .setPositiveButton("Save", (d, w) -> {
                    try {
                        String subject = ValidationUtils.requireNonEmpty(etSubject.getText().toString(), "Subject", "Subject required");
                        String title = ValidationUtils.requireNonEmpty(etTitle.getText().toString(), "Assessment", "Assessment required");
                        double score = ValidationUtils.parseScore(etScore.getText().toString(), "Score");
                        double max = ValidationUtils.parseScore(etMax.getText().toString(), "Max Score");
                        if (max <= 0 || score > max) {
                            Toast.makeText(this, "Score must be <= Max Score (> 0)", Toast.LENGTH_SHORT).show();
                            return;
                        }
                        repository.addMark(subject, title, score, max, DateUtils.getTodayFormattedFull());
                        refreshList();
                    } catch (ValidationException ex) {
                        Toast.makeText(this, ex.getMessage(), Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }
}
