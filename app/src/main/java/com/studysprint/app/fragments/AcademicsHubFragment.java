package com.studysprint.app.fragments;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.studysprint.app.R;
import com.studysprint.app.activities.AnalyticsActivity;
import com.studysprint.app.activities.AssignmentsActivity;
import com.studysprint.app.activities.ExamsActivity;
import com.studysprint.app.activities.MarksActivity;
import com.studysprint.app.activities.SettingsActivity;
import com.studysprint.app.activities.SubjectsActivity;
import com.studysprint.app.repository.StudyRepository;

/**
 * Academics Hub tab connecting the 6 secondary StudySprint management screens.
 */
public class AcademicsHubFragment extends Fragment {

    private final StudyRepository repository = StudyRepository.getInstance();
    private TextView tvSubjectCount, tvExamCount, tvAvgMarks;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_academics_hub, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        tvSubjectCount = view.findViewById(R.id.tvHubSubjectCount);
        tvExamCount = view.findViewById(R.id.tvHubExamCount);
        tvAvgMarks = view.findViewById(R.id.tvHubAvgMarks);

        view.findViewById(R.id.cardOpenSubjects).setOnClickListener(v ->
                startActivity(new Intent(requireContext(), SubjectsActivity.class)));
        view.findViewById(R.id.cardOpenAssignments).setOnClickListener(v ->
                startActivity(new Intent(requireContext(), AssignmentsActivity.class)));
        view.findViewById(R.id.cardOpenExams).setOnClickListener(v ->
                startActivity(new Intent(requireContext(), ExamsActivity.class)));
        view.findViewById(R.id.cardOpenMarks).setOnClickListener(v ->
                startActivity(new Intent(requireContext(), MarksActivity.class)));
        view.findViewById(R.id.cardOpenAnalytics).setOnClickListener(v ->
                startActivity(new Intent(requireContext(), AnalyticsActivity.class)));
        view.findViewById(R.id.cardOpenSettings).setOnClickListener(v ->
                startActivity(new Intent(requireContext(), SettingsActivity.class)));
    }

    @Override
    public void onResume() {
        super.onResume();
        tvSubjectCount.setText(String.valueOf(repository.getAllSubjects().size()));
        tvExamCount.setText(String.valueOf(repository.getAllExams().size()));
        tvAvgMarks.setText(repository.getOverallAveragePercentage() + "%");
    }
}
