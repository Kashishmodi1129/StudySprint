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
import com.studysprint.app.adapters.SubjectAdapter;
import com.studysprint.app.repository.StudyRepository;

/**
 * Subject Management screen: view, add, and remove academic subjects.
 */
public class SubjectsActivity extends AppCompatActivity {

    private final StudyRepository repository = StudyRepository.getInstance();
    private SubjectAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_list_management);

        findViewById(R.id.btnHeaderBack).setOnClickListener(v -> finish());
        ((TextView) findViewById(R.id.tvHeaderTitle)).setText(R.string.title_subjects);

        ImageButton btnAdd = findViewById(R.id.btnHeaderAction);
        btnAdd.setVisibility(View.VISIBLE);
        btnAdd.setOnClickListener(v -> showAddSubjectDialog());

        RecyclerView rv = findViewById(R.id.rvManagementList);
        rv.setLayoutManager(new LinearLayoutManager(this));
        adapter = new SubjectAdapter(subject -> {
            repository.deleteSubject(subject.getId());
            refreshList();
        });
        rv.setAdapter(adapter);
        refreshList();
    }

    private void refreshList() {
        adapter.submitList(repository.getAllSubjects());
    }

    private void showAddSubjectDialog() {
        LinearLayout form = new LinearLayout(this);
        form.setOrientation(LinearLayout.VERTICAL);
        form.setPadding(56, 24, 56, 12);

        EditText etName = new EditText(this);
        etName.setHint("Subject Name (e.g., Biology)");
        EditText etCode = new EditText(this);
        etCode.setHint("Course Code (e.g., BIO-105)");
        EditText etProf = new EditText(this);
        etProf.setHint("Professor Name");

        form.addView(etName);
        form.addView(etCode);
        form.addView(etProf);

        new AlertDialog.Builder(this)
                .setTitle("Add Subject")
                .setView(form)
                .setPositiveButton("Add", (d, w) -> {
                    String name = etName.getText().toString().trim();
                    String code = etCode.getText().toString().trim();
                    String prof = etProf.getText().toString().trim();
                    if (name.isEmpty()) {
                        Toast.makeText(this, "Subject name is required", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    repository.addSubject(
                            name,
                            code.isEmpty() ? "GEN-101" : code,
                            prof.isEmpty() ? "TBA" : prof,
                            3,
                            repository.getAllSubjects().size() % 5
                    );
                    refreshList();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }
}
