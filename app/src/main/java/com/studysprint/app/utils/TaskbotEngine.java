package com.studysprint.app.utils;

import com.studysprint.app.interfaces.RepositoryCallback;
import com.studysprint.app.model.AcademicItem;
import com.studysprint.app.model.Assignment;
import com.studysprint.app.model.Exam;
import com.studysprint.app.model.MarkEntry;
import com.studysprint.app.model.StudyTask;
import com.studysprint.app.model.TaskStatus;
import com.studysprint.app.repository.StudyRepository;

import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Local rule-based Java assistant engine for Taskbot.
 * Uses Java Streams, Function transformations, runtime polymorphism over AcademicItem,
 * and ExecutorService async execution against live SQLite-backed StudyRepository state.
 */
public final class TaskbotEngine {

    private TaskbotEngine() {}

    public static java.util.concurrent.Future<?> generateReplyAsync(String userInput, StudyRepository repo,
                                          RepositoryCallback<String> callback) {
        return StudyExecutors.executeAsync(
                () -> generateReply(userInput, repo),
                callback::onSuccess,
                callback::onError
        );
    }

    public static String generateReply(String userInput, StudyRepository repo) {
        return generateReply(userInput, repo, null);
    }

    /**
     * Overloaded reply generator allowing optional focus subject filtering.
     */
    public static String generateReply(String userInput, StudyRepository repo, String focusSubject) {
        String text = userInput == null ? "" : userInput.trim().toLowerCase(Locale.US);
        String studentName = repo.getStudentProfile().getStudentName();

        if (focusSubject != null && !focusSubject.trim().isEmpty()) {
            return buildSubjectSummary(focusSubject.trim(), repo);
        }

        if (text.isEmpty()) {
            return "Ask me to plan your study day, check pending tasks, or review upcoming exams.";
        }

        if (text.contains("plan") || text.contains("schedule") || text.contains("study day")) {
            return buildStudyPlanResponse(studentName, repo);
        }

        if (text.contains("pending") || text.contains("overdue") || text.contains("todo") || text.contains("tasks")) {
            return buildPendingTasksResponse(repo);
        }

        if (text.contains("exam") || text.contains("test") || text.contains("midterm")) {
            return buildExamsResponse(repo);
        }

        if (text.contains("mark") || text.contains("grade") || text.contains("score") || text.contains("gpa")) {
            return buildMarksResponse(repo);
        }

        if (text.contains("assignment") || text.contains("homework") || text.contains("deadline")) {
            return buildAssignmentsResponse(repo);
        }

        if (text.contains("hi") || text.contains("hello") || text.contains("hey")) {
            return "Hello " + studentName + "! You have "
                    + repo.countTasksByStatus(TaskStatus.OVERDUE) + " overdue and "
                    + repo.countTasksByStatus(TaskStatus.IN_PROGRESS) + " in-progress tasks today. "
                    + "Would you like me to plan your study day?";
        }

        for (StudyTask task : repo.getAllTasks()) {
            if (task.getSubject() != null && text.contains(task.getSubject().toLowerCase(Locale.US))) {
                return buildSubjectSummary(task.getSubject(), repo);
            }
        }

        List<AcademicItem> actionable = repo.getAllActionableItems();
        return "Here is your quick study snapshot, " + studentName + ":\n"
                + "• Active actionable items: " + actionable.size() + "\n"
                + "• Completed tasks: " + repo.countTasksByStatus(TaskStatus.COMPLETED) + "\n"
                + "• Overdue tasks: " + repo.countTasksByStatus(TaskStatus.OVERDUE) + "\n"
                + "• Average marks: " + repo.getOverallAveragePercentage() + "%\n\n"
                + "Try asking: \"Plan my study day\", \"Show pending tasks\", or \"What exams are coming up?\"";
    }

    private static String buildStudyPlanResponse(String name, StudyRepository repo) {
        List<StudyTask> todayTasks = repo.getTasksForDate(DateUtils.getTodayIso());
        List<StudyTask> ordered = todayTasks.stream()
                .filter(StudyTask::isActionable)
                .sorted(Comparator.comparingInt(TaskbotEngine::priorityRank))
                .collect(Collectors.toList());

        StringBuilder sb = new StringBuilder();
        sb.append("Here is your focused plan for today, ").append(name).append(":\n\n");

        Assignment topAsg = repo.getPrimaryTodayAssignment();
        if (topAsg != null && !topAsg.isCompleted()) {
            sb.append("1. Top Deadline: ").append(topAsg.getSummaryLine()).append("\n");
        }

        int step = (topAsg != null && !topAsg.isCompleted()) ? 2 : 1;
        for (StudyTask t : ordered) {
            sb.append(step++).append(". ").append(t.getSummaryLine()).append("\n");
        }

        if (ordered.isEmpty()) {
            sb.append("All scheduled tasks for today are cleared! Use 30 mins to revise for your next exam.");
        } else {
            sb.append("\nTip: Clear any OverDue block first with a 25-minute Pomodoro sprint.");
        }
        return sb.toString().trim();
    }

    private static int priorityRank(StudyTask task) {
        if (task.getStatus() == TaskStatus.OVERDUE) return 0;
        if (task.getStatus() == TaskStatus.IN_PROGRESS) return 1;
        if (task.getStatus() == TaskStatus.PENDING) return 2;
        return 3;
    }

    private static String buildPendingTasksResponse(StudyRepository repo) {
        List<StudyTask> pending = repo.getAllTasks().stream()
                .filter(StudyTask::isActionable)
                .collect(Collectors.toList());

        if (pending.isEmpty()) {
            return "You have zero pending tasks! Every scheduled study block is completed.";
        }

        Function<StudyTask, String> formatter = t -> "• " + t.getSummaryLine();
        String body = pending.stream()
                .limit(6)
                .map(formatter)
                .collect(Collectors.joining("\n"));
        return "You currently have " + pending.size() + " pending tasks:\n\n" + body;
    }

    private static String buildExamsResponse(StudyRepository repo) {
        List<Exam> upcoming = repo.getAllExams().stream()
                .filter(Exam::isActionable)
                .sorted(Comparator.comparingInt(Exam::getDaysRemaining))
                .collect(Collectors.toList());

        if (upcoming.isEmpty()) {
            return "No upcoming exams on your tracker right now. Add one in Exam Tracker!";
        }

        String details = upcoming.stream()
                .map(e -> "• " + e.getSummaryLine() + "\n  Syllabus: " + e.getSyllabus())
                .collect(Collectors.joining("\n"));
        return "Upcoming exams on your schedule:\n\n" + details;
    }

    private static String buildMarksResponse(StudyRepository repo) {
        List<MarkEntry> marks = repo.getAllMarks();
        if (marks.isEmpty()) {
            return "No marks recorded yet. Open Marks Tracker to log your latest assessment.";
        }
        String rows = marks.stream()
                .map(m -> "• " + m.getSubject() + " — " + m.getAssessmentTitle()
                        + ": " + (int) m.getScoreObtained() + "/" + (int) m.getMaxScore()
                        + " (" + m.getPercentage() + "%)")
                .collect(Collectors.joining("\n"));
        return "Your current overall average is "
                + repo.getOverallAveragePercentage() + "%:\n\n" + rows;
    }

    private static String buildAssignmentsResponse(StudyRepository repo) {
        List<Assignment> active = repo.getAllAssignments().stream()
                .filter(Assignment::isActionable)
                .collect(Collectors.toList());
        if (active.isEmpty()) {
            return "All your assignments are marked complete!";
        }
        String body = active.stream()
                .map(a -> "• " + a.getSummaryLine() + " [" + a.getPriority().getLabel() + "]")
                .collect(Collectors.joining("\n"));
        return "Active assignments:\n\n" + body;
    }

    private static String buildSubjectSummary(String subject, StudyRepository repo) {
        List<StudyTask> matching = repo.getAllTasks().stream()
                .filter(t -> t.getSubject() != null && t.getSubject().equalsIgnoreCase(subject))
                .collect(Collectors.toList());
        if (matching.isEmpty()) {
            return "No tasks found for " + subject + ".";
        }
        String lines = matching.stream()
                .map(t -> "• " + t.getSummaryLine())
                .collect(Collectors.joining("\n"));
        return "Summary for " + subject + ":\n\n" + lines;
    }
}
