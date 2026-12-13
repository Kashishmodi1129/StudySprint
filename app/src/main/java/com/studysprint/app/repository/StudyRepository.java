package com.studysprint.app.repository;

import android.content.Context;

import com.studysprint.app.database.InMemoryStudyStore;
import com.studysprint.app.database.SqliteStudyDataSource;
import com.studysprint.app.exceptions.EntityNotFoundException;
import com.studysprint.app.interfaces.DataChangeListener;
import com.studysprint.app.interfaces.RepositoryCallback;
import com.studysprint.app.interfaces.StudyDataSource;
import com.studysprint.app.model.AcademicItem;
import com.studysprint.app.model.Assignment;
import com.studysprint.app.model.ChatMessage;
import com.studysprint.app.model.Exam;
import com.studysprint.app.model.MarkEntry;
import com.studysprint.app.model.NotificationItem;
import com.studysprint.app.model.PriorityLevel;
import com.studysprint.app.model.StudentProfile;
import com.studysprint.app.model.StudyTask;
import com.studysprint.app.model.Subject;
import com.studysprint.app.model.TaskStatus;
import com.studysprint.app.utils.DateUtils;
import com.studysprint.app.utils.StudyExecutors;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.stream.Collectors;

/**
 * Central repository mediating between UI layers and SQLite persistence.
 * Demonstrates Singleton synchronization, Generics, Streams API, Predicate/Function
 * functional interfaces, runtime polymorphism over AcademicItem, and ExecutorService
 * background execution.
 */
public class StudyRepository {

    private static volatile StudyRepository instance;

    private StudyDataSource dataSource;
    private final List<DataChangeListener> listeners = new CopyOnWriteArrayList<>();
    private final List<ChatMessage> chatHistory = new CopyOnWriteArrayList<>();

    private StudyRepository(StudyDataSource dataSource) {
        this.dataSource = dataSource;
    }

    public static void init(Context context) {
        synchronized (StudyRepository.class) {
            SqliteStudyDataSource sqlite = new SqliteStudyDataSource(context.getApplicationContext());
            if (instance == null) {
                instance = new StudyRepository(sqlite);
            } else {
                instance.dataSource = sqlite;
            }
        }
    }

    public static void initForTesting(StudyDataSource customDataSource) {
        synchronized (StudyRepository.class) {
            if (instance == null) {
                instance = new StudyRepository(customDataSource);
            } else {
                instance.dataSource = customDataSource;
                instance.chatHistory.clear();
            }
        }
    }

    public static StudyRepository getInstance() {
        if (instance == null) {
            synchronized (StudyRepository.class) {
                if (instance == null) {
                    instance = new StudyRepository(new InMemoryStudyStore());
                }
            }
        }
        return instance;
    }

    public void addListener(DataChangeListener listener) {
        if (listener != null && !listeners.contains(listener)) {
            listeners.add(listener);
        }
    }

    public void removeListener(DataChangeListener listener) {
        listeners.remove(listener);
    }

    private void notifyListeners() {
        StudyExecutors.dispatchToMain(() -> {
            for (DataChangeListener listener : listeners) {
                listener.onStudyDataChanged();
            }
        });
    }

    /**
     * Generic filtering helper utilizing Predicate<T> and Java Streams.
     */
    public <T> List<T> filterItems(List<T> source, Predicate<T> predicate) {
        if (source == null) return new ArrayList<>();
        return source.stream()
                .filter(predicate)
                .collect(Collectors.toList());
    }

    /**
     * Collects all actionable AcademicItem entities (tasks, assignments, exams)
     * demonstrating runtime polymorphism across the AcademicItem hierarchy.
     */
    public List<AcademicItem> getAllActionableItems() {
        List<AcademicItem> combined = new ArrayList<>();
        combined.addAll(getAllTasks());
        combined.addAll(getAllAssignments());
        combined.addAll(getAllExams());
        return combined.stream()
                .filter(AcademicItem::isActionable)
                .collect(Collectors.toList());
    }

    // --- Student Profile ---

    public StudentProfile getStudentProfile() {
        return dataSource.getStudentProfile();
    }

    public void updateStudentProfile(String name, String term, int dailyGoalHours,
                                     boolean notificationsEnabled, boolean dailyReminderEnabled) {
        StudentProfile profile = dataSource.getStudentProfile();
        profile.setStudentName(name);
        profile.setAcademicTerm(term);
        profile.setDailyGoalHours(dailyGoalHours);
        profile.setNotificationsEnabled(notificationsEnabled);
        profile.setDailyReminderEnabled(dailyReminderEnabled);
        dataSource.saveStudentProfile(profile);
        notifyListeners();
    }

    public void resetSampleData() {
        dataSource.resetToSeedData();
        chatHistory.clear();
        notifyListeners();
    }

    // --- Tasks ---

    public List<StudyTask> getAllTasks() {
        return dataSource.getTasks();
    }

    /**
     * Overloaded convenience method returning all tasks for a specific date.
     */
    public List<StudyTask> getTasksForDate(String dateIso) {
        return getTasksForDate(dateIso, "", "ALL");
    }

    public List<StudyTask> getTasksForDate(String dateIso, String query, String filterMode) {
        String q = query == null ? "" : query.trim().toLowerCase(Locale.US);

        Predicate<StudyTask> datePredicate = task ->
                dateIso == null || dateIso.isEmpty() || dateIso.equals(task.getDateIso());
        Predicate<StudyTask> statusPredicate = task -> matchesFilter(task, filterMode);
        Predicate<StudyTask> searchPredicate = task -> q.isEmpty() || matchesQuery(task, q);

        return dataSource.getTasks().stream()
                .filter(datePredicate.and(statusPredicate).and(searchPredicate))
                .sorted(Comparator.comparing(StudyTask::getStartTime, Comparator.nullsLast(String::compareTo)))
                .collect(Collectors.toList());
    }

    public java.util.concurrent.Future<?> getTasksForDateAsync(String dateIso, String query, String filterMode,
                                     RepositoryCallback<List<StudyTask>> callback) {
        return StudyExecutors.executeAsync(
                () -> getTasksForDate(dateIso, query, filterMode),
                callback::onSuccess,
                callback::onError
        );
    }

    private boolean matchesFilter(StudyTask task, String filterMode) {
        if (filterMode == null || "ALL".equals(filterMode)) return true;
        if ("COMPLETED".equals(filterMode)) return task.getStatus() == TaskStatus.COMPLETED;
        if ("OVERDUE".equals(filterMode)) return task.getStatus() == TaskStatus.OVERDUE;
        if ("PENDING".equals(filterMode)) {
            return task.getStatus() == TaskStatus.PENDING
                    || task.getStatus() == TaskStatus.IN_PROGRESS
                    || task.getStatus() == TaskStatus.PAUSED;
        }
        return true;
    }

    private boolean matchesQuery(StudyTask task, String q) {
        return contains(task.getSubject(), q)
                || contains(task.getTitle(), q)
                || contains(task.getChapterTopic(), q)
                || contains(task.getProfessor(), q)
                || contains(task.getTaskType(), q);
    }

    private boolean contains(String source, String q) {
        return source != null && source.toLowerCase(Locale.US).contains(q);
    }

    public StudyTask getTaskById(String id) {
        StudyTask task = dataSource.getTaskById(id);
        if (task == null) {
            throw new EntityNotFoundException("Task", id);
        }
        return task;
    }

    public StudyTask addTask(StudyTask task) {
        dataSource.insertTask(task);
        notifyListeners();
        return task;
    }

    public StudyTask addTask(String title, String subject, String chapterTopic, String professor,
                             String startTime, String endTime, String dateIso,
                             String taskType, PriorityLevel priority, String notes, int themeIndex) {
        StudyTask task = new StudyTask(
                "task_" + UUID.randomUUID().toString().substring(0, 8),
                title, subject, chapterTopic, professor, startTime, endTime,
                dateIso, taskType, TaskStatus.PENDING, priority, notes, themeIndex
        );
        return addTask(task);
    }

    public void updateTask(StudyTask updated) {
        getTaskById(updated.getId());
        dataSource.updateTask(updated);
        notifyListeners();
    }

    public void toggleTaskCompletion(String taskId) {
        StudyTask task = getTaskById(taskId);
        if (task.getStatus() == TaskStatus.COMPLETED) {
            task.setStatus(TaskStatus.IN_PROGRESS);
        } else {
            task.setStatus(TaskStatus.COMPLETED);
        }
        dataSource.updateTask(task);
        notifyListeners();
    }

    public void updateTaskStatus(String taskId, TaskStatus status) {
        StudyTask task = getTaskById(taskId);
        task.setStatus(status);
        dataSource.updateTask(task);
        notifyListeners();
    }

    public void deleteTask(String taskId) {
        getTaskById(taskId);
        dataSource.deleteTask(taskId);
        notifyListeners();
    }

    public int countTasksByStatus(TaskStatus status) {
        return (int) dataSource.getTasks().stream()
                .filter(task -> task.getStatus() == status)
                .count();
    }

    // --- Assignments ---

    public List<Assignment> getAllAssignments() {
        return dataSource.getAssignments();
    }

    public Assignment getPrimaryTodayAssignment() {
        String todayIso = DateUtils.getTodayIso();
        List<Assignment> all = dataSource.getAssignments();
        return all.stream()
                .filter(a -> !a.isCompleted() && todayIso.equals(a.getDateIso()))
                .findFirst()
                .orElseGet(() -> all.stream()
                        .filter(a -> !a.isCompleted())
                        .findFirst()
                        .orElse(all.isEmpty() ? null : all.get(0)));
    }

    public Assignment addAssignment(String title, String subject, PriorityLevel priority,
                                    String dueDateDisplay, String dueTimeDisplay, String description) {
        Assignment assignment = new Assignment(
                "asg_" + UUID.randomUUID().toString().substring(0, 8),
                title, subject, priority, dueDateDisplay, dueTimeDisplay,
                DateUtils.getTodayIso(), false, description
        );
        dataSource.insertAssignment(assignment);
        notifyListeners();
        return assignment;
    }

    public void toggleAssignmentCompleted(String assignmentId) {
        dataSource.getAssignments().stream()
                .filter(a -> a.getId().equals(assignmentId))
                .findFirst()
                .ifPresent(a -> {
                    a.setCompleted(!a.isCompleted());
                    dataSource.updateAssignment(a);
                    notifyListeners();
                });
    }

    public void deleteAssignment(String assignmentId) {
        dataSource.deleteAssignment(assignmentId);
        notifyListeners();
    }

    // --- Subjects ---

    public List<Subject> getAllSubjects() {
        return dataSource.getSubjects();
    }

    public Subject addSubject(String name, String code, String professor, int credits, int themeIndex) {
        Subject subject = new Subject(
                "sub_" + UUID.randomUUID().toString().substring(0, 8),
                name, code, professor, credits, themeIndex
        );
        dataSource.insertSubject(subject);
        notifyListeners();
        return subject;
    }

    public void deleteSubject(String subjectId) {
        dataSource.deleteSubject(subjectId);
        notifyListeners();
    }

    // --- Exams ---

    public List<Exam> getAllExams() {
        return dataSource.getExams();
    }

    public Exam getNextUpcomingExam() {
        return dataSource.getExams().stream()
                .filter(exam -> !exam.isCompleted())
                .min(Comparator.comparingInt(Exam::getDaysRemaining))
                .orElse(null);
    }

    public Exam addExam(String title, String subject, String dateDisplay, String timeDisplay,
                        String room, String syllabus, int daysRemaining) {
        Exam exam = new Exam(
                "ex_" + UUID.randomUUID().toString().substring(0, 8),
                title, subject, dateDisplay, timeDisplay, room, syllabus, daysRemaining, false
        );
        dataSource.insertExam(exam);
        notifyListeners();
        return exam;
    }

    public void toggleExamCompleted(String examId) {
        dataSource.getExams().stream()
                .filter(e -> e.getId().equals(examId))
                .findFirst()
                .ifPresent(e -> {
                    e.setCompleted(!e.isCompleted());
                    dataSource.updateExam(e);
                    notifyListeners();
                });
    }

    public void deleteExam(String examId) {
        dataSource.deleteExam(examId);
        notifyListeners();
    }

    // --- Marks ---

    public List<MarkEntry> getAllMarks() {
        return dataSource.getMarks();
    }

    public MarkEntry addMark(String subject, String assessment, double score, double maxScore, String dateDisplay) {
        MarkEntry entry = new MarkEntry(
                "mk_" + UUID.randomUUID().toString().substring(0, 8),
                subject, assessment, score, maxScore, dateDisplay
        );
        dataSource.insertMark(entry);
        notifyListeners();
        return entry;
    }

    public void deleteMark(String markId) {
        dataSource.deleteMark(markId);
        notifyListeners();
    }

    public int getOverallAveragePercentage() {
        List<MarkEntry> marks = dataSource.getMarks();
        if (marks.isEmpty()) return 0;
        double totalObtained = marks.stream().mapToDouble(MarkEntry::getScoreObtained).sum();
        double totalMax = marks.stream().mapToDouble(MarkEntry::getMaxScore).sum();
        if (totalMax <= 0) return 0;
        return (int) Math.round((totalObtained / totalMax) * 100.0);
    }

    public Map<String, Integer> getSubjectAveragePercentages() {
        Function<List<MarkEntry>, Integer> avgMapper = entries -> {
            double obtained = entries.stream().mapToDouble(MarkEntry::getScoreObtained).sum();
            double max = entries.stream().mapToDouble(MarkEntry::getMaxScore).sum();
            return max <= 0 ? 0 : (int) Math.round((obtained / max) * 100.0);
        };

        Map<String, List<MarkEntry>> grouped = dataSource.getMarks().stream()
                .collect(Collectors.groupingBy(MarkEntry::getSubject, LinkedHashMap::new, Collectors.toList()));

        Map<String, Integer> averages = new LinkedHashMap<>();
        grouped.forEach((subject, list) -> averages.put(subject, avgMapper.apply(list)));
        return averages;
    }

    public Map<String, Integer> getSubjectTaskBreakdown() {
        return dataSource.getTasks().stream()
                .collect(Collectors.groupingBy(
                        StudyTask::getSubject,
                        LinkedHashMap::new,
                        Collectors.collectingAndThen(Collectors.counting(), Long::intValue)
                ));
    }

    // --- Dynamic Notifications & Chat ---

    /**
     * Generates live notifications directly from persisted SQLite tasks,
     * assignments, and upcoming exams rather than static placeholders.
     */
    public List<NotificationItem> getNotifications() {
        List<NotificationItem> items = new ArrayList<>();

        Assignment topAsg = getPrimaryTodayAssignment();
        if (topAsg != null && !topAsg.isCompleted()) {
            items.add(new NotificationItem(
                    "Active Assignment Reminder",
                    "\"" + topAsg.getTitle() + "\" (" + topAsg.getSubject() + ") due at " + topAsg.getDueTimeDisplay(),
                    topAsg.getPriority().getLabel()
            ));
        }

        dataSource.getTasks().stream()
                .filter(t -> t.getStatus() == TaskStatus.OVERDUE)
                .forEach(t -> items.add(new NotificationItem(
                        "Overdue Task: " + t.getSubject(),
                        t.getChapterTopic() + " (" + t.getStartTime() + "–" + t.getEndTime() + ") needs attention.",
                        "OverDue"
                )));

        Exam nextExam = getNextUpcomingExam();
        if (nextExam != null) {
            items.add(new NotificationItem(
                    "Upcoming: " + nextExam.getTitle(),
                    nextExam.getDateDisplay() + " at " + nextExam.getTimeDisplay() + " • " + nextExam.getRoom(),
                    "Exam"
            ));
        }

        if (items.isEmpty()) {
            items.add(new NotificationItem(
                    "All Caught Up",
                    "No overdue tasks or pending deadlines right now.",
                    "Now"
            ));
        }
        return items;
    }

    public List<ChatMessage> getChatHistory() {
        return new ArrayList<>(chatHistory);
    }

    public void addChatMessage(ChatMessage message) {
        chatHistory.add(message);
    }

    public void clearChatHistory() {
        chatHistory.clear();
    }
}
