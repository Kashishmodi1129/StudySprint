package com.studysprint.app.activities;

import android.app.AlertDialog;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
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
import com.studysprint.app.adapters.AssignmentAdapter;
import com.studysprint.app.interfaces.OnAssignmentActionListener;
import com.studysprint.app.model.Assignment;
import com.studysprint.app.model.PriorityLevel;
import com.studysprint.app.repository.StudyRepository;
import com.studysprint.app.utils.DateUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Assignment Management screen with live search, completion toggle, and add form.
 */
public class AssignmentsActivity extends AppCompatActivity implements OnAssignmentActionListener {

    private final StudyRepository repository = StudyRepository.getInstance();
    private AssignmentAdapter adapter;
    private String searchQuery = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_list_management);

        findViewById(R.id.btnHeaderBack).setOnClickListener(v -> finish());
        ((TextView) findViewById(R.id.tvHeaderTitle)).setText(R.string.title_assignments);

        ImageButton btnAdd = findViewById(R.id.btnHeaderAction);
        btnAdd.setVisibility(View.VISIBLE);
        btnAdd.setOnClickListener(v -> showAddAssignmentDialog());

        findViewById(R.id.layoutSearchContainer).setVisibility(View.VISIBLE);
        EditText etSearch = findViewById(R.id.etManageSearch);
        etSearch.setHint("Search assignments or subjects…");
        etSearch.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                searchQuery = s == null ? "" : s.toString().trim().toLowerCase(Locale.US);
                refreshList();
            }
            @Override public void afterTextChanged(Editable s) {}
        });

        RecyclerView rv = findViewById(R.id.rvManagementList);
        rv.setLayoutManager(new LinearLayoutManager(this));
        adapter = new AssignmentAdapter(this);
        rv.setAdapter(adapter);
        refreshList();
    }

    private void refreshList() {
        List<Assignment> all = repository.getAllAssignments();
        if (searchQuery.isEmpty()) {
            adapter.submitList(all);
            return;
        }
        List<Assignment> filtered = new ArrayList<>();
        for (Assignment a : all) {
            if (a.getTitle().toLowerCase(Locale.US).contains(searchQuery)
                    || a.getSubject().toLowerCase(Locale.US).contains(searchQuery)) {
                filtered.add(a);
            }
        }
        adapter.submitList(filtered);
    }

    private void showAddAssignmentDialog() {
        LinearLayout form = new LinearLayout(this);
        form.setOrientation(LinearLayout.VERTICAL);
        form.setPadding(56, 24, 56, 12);

        EditText etTitle = new EditText(this);
        etTitle.setHint("Assignment Title");
        EditText etSubject = new EditText(this);
        etSubject.setHint("Subject (e.g., Geography)");
        EditText etDueTime = new EditText(this);
        etDueTime.setHint("Due Time (e.g., 5:00 pm)");
        EditText etDesc = new EditText(this);
        etDesc.setHint("Description (optional)");

        form.addView(etTitle);
        form.addView(etSubject);
        form.addView(etDueTime);
        form.addView(etDesc);

        new AlertDialog.Builder(this)
                .setTitle("New Assignment")
                .setView(form)
                .setPositiveButton("Save", (d, w) -> {
                    String title = etTitle.getText().toString().trim();
                    String subject = etSubject.getText().toString().trim();
                    String time = etDueTime.getText().toString().trim();
                    String desc = etDesc.getText().toString().trim();
                    if (title.isEmpty() || subject.isEmpty()) {
                        Toast.makeText(this, "Title and Subject are required", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    repository.addAssignment(
                            title, subject, PriorityLevel.HIGH,
                            DateUtils.getTodayFormattedFull(),
                            time.isEmpty() ? "11:59 pm" : time,
                            desc.isEmpty() ? "Added from Assignment Manager" : desc
                    );
                    refreshList();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    @Override
    public void onAssignmentClick(Assignment assignment) {
        Toast.makeText(this, assignment.getTitle() + " • " + assignment.getPriority().getLabel(),
                Toast.LENGTH_SHORT).show();
    }

    @Override
    public void onAssignmentToggleComplete(Assignment assignment) {
        repository.toggleAssignmentCompleted(assignment.getId());
        refreshList();
    }

    @Override
    public void onAssignmentDelete(Assignment assignment) {
        repository.deleteAssignment(assignment.getId());
        refreshList();
    }
}
