package com.studysprint.app.activities;

import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.switchmaterial.SwitchMaterial;
import com.google.android.material.textfield.TextInputEditText;
import com.studysprint.app.R;
import com.studysprint.app.exceptions.ValidationException;
import com.studysprint.app.model.StudentProfile;
import com.studysprint.app.repository.StudyRepository;
import com.studysprint.app.utils.ValidationUtils;

/**
 * Settings screen allowing the student to update their greeting name, term,
 * daily study goal, notification preferences, or reset sample data.
 */
public class SettingsActivity extends AppCompatActivity {

    private final StudyRepository repository = StudyRepository.getInstance();

    private TextInputEditText etName, etTerm, etGoal;
    private SwitchMaterial switchNotifications, switchDailyReminder;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);

        findViewById(R.id.btnHeaderBack).setOnClickListener(v -> finish());
        ((TextView) findViewById(R.id.tvHeaderTitle)).setText(R.string.title_settings);

        etName = findViewById(R.id.etSettingsName);
        etTerm = findViewById(R.id.etSettingsTerm);
        etGoal = findViewById(R.id.etSettingsGoalHours);
        switchNotifications = findViewById(R.id.switchNotifications);
        switchDailyReminder = findViewById(R.id.switchDailyReminder);

        loadProfile();

        findViewById(R.id.btnSaveSettings).setOnClickListener(v -> saveProfile());
        findViewById(R.id.btnResetDemoData).setOnClickListener(v -> {
            repository.resetSampleData();
            loadProfile();
            Toast.makeText(this, "Sample student data restored", Toast.LENGTH_SHORT).show();
        });
    }

    private void loadProfile() {
        StudentProfile profile = repository.getStudentProfile();
        etName.setText(profile.getStudentName());
        etTerm.setText(profile.getAcademicTerm());
        etGoal.setText(String.valueOf(profile.getDailyGoalHours()));
        switchNotifications.setChecked(profile.isNotificationsEnabled());
        switchDailyReminder.setChecked(profile.isDailyReminderEnabled());
    }

    private void saveProfile() {
        try {
            String rawName = etName.getText() == null ? "" : etName.getText().toString();
            String rawTerm = etTerm.getText() == null ? "" : etTerm.getText().toString();
            String rawGoal = etGoal.getText() == null ? "" : etGoal.getText().toString();

            String name = ValidationUtils.requireNonEmpty(rawName, "Student Name", "Student name cannot be empty");
            String term = rawTerm.trim().isEmpty() ? "Fall Semester 2026" : rawTerm.trim();
            int goalHours = ValidationUtils.parsePositiveInt(rawGoal, "Daily Study Goal", 4);

            repository.updateStudentProfile(
                    name,
                    term,
                    goalHours,
                    switchNotifications.isChecked(),
                    switchDailyReminder.isChecked()
            );
            Toast.makeText(this, "Settings saved", Toast.LENGTH_SHORT).show();
            finish();
        } catch (ValidationException ex) {
            Toast.makeText(this, ex.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }
}
