package com.studysprint.app.activities;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.studysprint.app.R;
import com.studysprint.app.model.Assignment;
import com.studysprint.app.model.TaskStatus;
import com.studysprint.app.repository.StudyRepository;
import com.studysprint.app.utils.StudyExecutors;

import java.util.Map;

/**
 * Progress Analytics screen showing task completion metrics, marks average,
 * and subject workload bars computed in background threads from SQLite data.
 */
public class AnalyticsActivity extends AppCompatActivity {

    private final StudyRepository repository = StudyRepository.getInstance();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_analytics);

        findViewById(R.id.btnHeaderBack).setOnClickListener(v -> finish());
        ((TextView) findViewById(R.id.tvHeaderTitle)).setText(R.string.title_analytics);
    }

    @Override
    protected void onResume() {
        super.onResume();
        bindAnalyticsAsync();
    }

    private void bindAnalyticsAsync() {
        StudyExecutors.executeAsync(() -> {
            int totalTasks = repository.getAllTasks().size();
            int completedTasks = repository.countTasksByStatus(TaskStatus.COMPLETED);
            int completionPct = totalTasks == 0 ? 0 : Math.round((completedTasks * 100f) / totalTasks);
            int avgMarks = repository.getOverallAveragePercentage();
            int totalAsg = repository.getAllAssignments().size();
            int doneAsg = (int) repository.getAllAssignments().stream().filter(Assignment::isCompleted).count();
            Map<String, Integer> breakdown = repository.getSubjectTaskBreakdown();
            Map<String, Integer> subjectMarks = repository.getSubjectAveragePercentages();
            return new AnalyticsSnapshot(totalTasks, completedTasks, completionPct, avgMarks,
                    totalAsg, doneAsg, breakdown, subjectMarks);
        }, snapshot -> {
            if (isFinishing() || isDestroyed()) return;
            ((TextView) findViewById(R.id.tvAnalyticsCompletionRate)).setText(snapshot.completionPct + "%");
            ((ProgressBar) findViewById(R.id.progressOverallCompletion)).setProgress(snapshot.completionPct);
            ((TextView) findViewById(R.id.tvAnalyticsSummaryLine))
                    .setText(snapshot.completedTasks + " of " + snapshot.totalTasks + " scheduled tasks completed");

            ((TextView) findViewById(R.id.tvAnalyticsAvgMarks)).setText(snapshot.avgMarks + "%");
            ((TextView) findViewById(R.id.tvAnalyticsAssignmentsDone))
                    .setText(snapshot.doneAsg + " / " + snapshot.totalAsg);

            LinearLayout container = findViewById(R.id.layoutSubjectBreakdownContainer);
            container.removeAllViews();

            for (Map.Entry<String, Integer> entry : snapshot.breakdown.entrySet()) {
                View item = LayoutInflater.from(this).inflate(R.layout.item_analytics_subject, container, false);
                Integer avg = snapshot.subjectMarks.get(entry.getKey());
                String label = avg == null ? entry.getKey() : entry.getKey() + " (Avg " + avg + "%)";
                ((TextView) item.findViewById(R.id.tvBreakdownSubject)).setText(label);
                ((TextView) item.findViewById(R.id.tvBreakdownCount)).setText(entry.getValue() + " tasks");
                int pct = snapshot.totalTasks == 0 ? 0 : Math.round((entry.getValue() * 100f) / snapshot.totalTasks);
                ((ProgressBar) item.findViewById(R.id.progressBreakdown)).setProgress(pct);
                container.addView(item);
            }
        }, null);
    }

    private static final class AnalyticsSnapshot {
        final int totalTasks, completedTasks, completionPct, avgMarks, totalAsg, doneAsg;
        final Map<String, Integer> breakdown;
        final Map<String, Integer> subjectMarks;

        AnalyticsSnapshot(int totalTasks, int completedTasks, int completionPct, int avgMarks,
                          int totalAsg, int doneAsg, Map<String, Integer> breakdown,
                          Map<String, Integer> subjectMarks) {
            this.totalTasks = totalTasks;
            this.completedTasks = completedTasks;
            this.completionPct = completionPct;
            this.avgMarks = avgMarks;
            this.totalAsg = totalAsg;
            this.doneAsg = doneAsg;
            this.breakdown = breakdown;
            this.subjectMarks = subjectMarks;
        }
    }
}
