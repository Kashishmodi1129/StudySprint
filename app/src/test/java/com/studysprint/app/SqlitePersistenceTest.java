package com.studysprint.app;

import android.content.Context;

import androidx.test.core.app.ApplicationProvider;

import com.studysprint.app.database.SqliteStudyDataSource;
import com.studysprint.app.exceptions.DatabaseOperationException;
import com.studysprint.app.model.Assignment;
import com.studysprint.app.model.Exam;
import com.studysprint.app.model.MarkEntry;
import com.studysprint.app.model.PriorityLevel;
import com.studysprint.app.model.StudentProfile;
import com.studysprint.app.model.StudyTask;
import com.studysprint.app.model.Subject;
import com.studysprint.app.model.TaskStatus;
import com.studysprint.app.repository.StudyRepository;
import com.studysprint.app.utils.DateUtils;
import com.studysprint.app.utils.TaskbotEngine;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

/**
 * End-to-end SQLite CRUD, persistence across reopen, empty DB safety,
 * and ExecutorService async integration tests.
 */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 34)
public class SqlitePersistenceTest {

    private Context context;
    private SqliteStudyDataSource dataSource;
    private StudyRepository repository;

    @Before
    public void setUp() {
        context = ApplicationProvider.getApplicationContext();
        context.deleteDatabase("studysprint.db");
        context.getSharedPreferences("studysprint_db_prefs", Context.MODE_PRIVATE).edit().clear().commit();
        dataSource = new SqliteStudyDataSource(context);
        StudyRepository.initForTesting(dataSource);
        repository = StudyRepository.getInstance();
    }

    @After
    public void tearDown() {
        if (dataSource != null) {
            dataSource.close();
        }
    }

    @Test
    public void sqlitePersistsAllEntitiesAcrossDatabaseReopen() {
        // 1. Update student profile
        repository.updateStudentProfile("Aarav", "Spring 2027", 5, false, true);

        // 2. Insert Task, Subject, Assignment, Exam, Mark
        StudyTask createdTask = repository.addTask(
                "Neural Networks Lab", "AI & ML", "Chapter : 3", "Prof. Sen",
                "16:00", "17:00", DateUtils.getTodayIso(),
                "Physical Class", PriorityLevel.HIGH, "Bring laptop", 1
        );
        repository.toggleTaskCompletion(createdTask.getId()); // -> COMPLETED

        Subject createdSubject = repository.addSubject("Artificial Intelligence", "CS-410", "Prof. Sen", 4, 2);
        Assignment createdAsg = repository.addAssignment(
                "Backprop Derivation", "AI & ML", PriorityLevel.HIGH,
                "Tomorrow", "8:00 pm", "Handwritten proof"
        );
        Exam createdExam = repository.addExam(
                "AI Final", "AI & ML", "In 2 days", "10:00 AM",
                "Lab 3", "Perceptrons & MLPs", 2
        );
        MarkEntry createdMark = repository.addMark("AI & ML", "Quiz 1", 19, 20, "Today");

        // Close and reopen SQLite on a fresh SqliteStudyDataSource instance
        dataSource.close();
        dataSource = new SqliteStudyDataSource(context);
        StudyRepository.initForTesting(dataSource);
        StudyRepository reopenedRepo = StudyRepository.getInstance();

        // Verify persisted Profile
        StudentProfile profile = reopenedRepo.getStudentProfile();
        assertEquals("Aarav", profile.getStudentName());
        assertEquals(5, profile.getDailyGoalHours());
        assertFalse(profile.isNotificationsEnabled());

        // Verify persisted Task & status update
        StudyTask persistedTask = reopenedRepo.getTaskById(createdTask.getId());
        assertEquals("Neural Networks Lab", persistedTask.getTitle());
        assertEquals(TaskStatus.COMPLETED, persistedTask.getStatus());

        // Verify persisted Subject, Assignment, Exam, Mark
        assertTrue(reopenedRepo.getAllSubjects().stream().anyMatch(s -> s.getId().equals(createdSubject.getId())));
        assertTrue(reopenedRepo.getAllAssignments().stream().anyMatch(a -> a.getId().equals(createdAsg.getId())));
        assertTrue(reopenedRepo.getAllExams().stream().anyMatch(e -> e.getId().equals(createdExam.getId())));
        assertTrue(reopenedRepo.getAllMarks().stream().anyMatch(m -> m.getId().equals(createdMark.getId())));

        // Verify Taskbot uses actual saved SQLite data
        String botReply = TaskbotEngine.generateReply("What exams are coming up?", reopenedRepo);
        assertTrue(botReply.contains("AI Final"));

        // Verify DELETE persists across reopen
        reopenedRepo.deleteTask(createdTask.getId());
        reopenedRepo.deleteSubject(createdSubject.getId());
        reopenedRepo.deleteAssignment(createdAsg.getId());
        reopenedRepo.deleteExam(createdExam.getId());
        reopenedRepo.deleteMark(createdMark.getId());

        dataSource.close();
        dataSource = new SqliteStudyDataSource(context);
        StudyRepository.initForTesting(dataSource);
        assertFalse(StudyRepository.getInstance().getAllTasks().stream()
                .anyMatch(t -> t.getId().equals(createdTask.getId())));
    }

    @Test
    public void emptyDatabaseDoesNotCrashOrReseedUnexpectedly() {
        dataSource.clearAllData();
        dataSource.close();

        dataSource = new SqliteStudyDataSource(context);
        StudyRepository.initForTesting(dataSource);
        StudyRepository emptyRepo = StudyRepository.getInstance();

        assertEquals(0, emptyRepo.getAllTasks().size());
        assertEquals(0, emptyRepo.getAllAssignments().size());
        assertEquals(0, emptyRepo.getAllSubjects().size());
        assertEquals(0, emptyRepo.getAllExams().size());
        assertEquals(0, emptyRepo.getAllMarks().size());
        assertEquals(0, emptyRepo.getOverallAveragePercentage());
        assertNotNull(emptyRepo.getNotifications());
        assertFalse(TaskbotEngine.generateReply("Plan my study day", emptyRepo).isEmpty());
    }

    @Test(expected = DatabaseOperationException.class)
    public void insertingNullTaskThrowsDatabaseOperationException() {
        dataSource.insertTask(null);
    }

    @Test
    public void executorServiceRunsQueriesOffMainThread() throws Exception {
        CountDownLatch latch = new CountDownLatch(1);
        AtomicReference<List<StudyTask>> resultRef = new AtomicReference<>();

        java.util.concurrent.Future<?> future = repository.getTasksForDateAsync(
                DateUtils.getTodayIso(), "", "ALL", tasks -> {
                    resultRef.set(tasks);
                    latch.countDown();
                });

        future.get(5, TimeUnit.SECONDS);
        org.robolectric.Shadows.shadowOf(android.os.Looper.getMainLooper()).idle();

        assertEquals(0, latch.getCount());
        assertNotNull(resultRef.get());
        assertFalse(resultRef.get().isEmpty());
    }
}
