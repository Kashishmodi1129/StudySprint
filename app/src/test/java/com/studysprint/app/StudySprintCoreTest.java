package com.studysprint.app;

import com.studysprint.app.database.InMemoryStudyStore;
import com.studysprint.app.exceptions.EntityNotFoundException;
import com.studysprint.app.exceptions.ValidationException;
import com.studysprint.app.model.AcademicItem;
import com.studysprint.app.model.PriorityLevel;
import com.studysprint.app.model.StudyTask;
import com.studysprint.app.model.Subject;
import com.studysprint.app.model.TaskStatus;
import com.studysprint.app.repository.StudyRepository;
import com.studysprint.app.utils.DateUtils;
import com.studysprint.app.utils.TaskbotEngine;
import com.studysprint.app.utils.ValidationUtils;

import org.junit.Before;
import org.junit.Test;

import java.util.List;
import java.util.Map;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/**
 * Verifies domain OOP hierarchy, generics, Streams API, custom exceptions,
 * repository filtering, and local TaskbotEngine logic.
 */
public class StudySprintCoreTest {

    private StudyRepository repository;

    @Before
    public void setUp() {
        StudyRepository.initForTesting(new InMemoryStudyStore());
        repository = StudyRepository.getInstance();
    }

    @Test
    public void seedCountsMatchDashboardInitialState() {
        assertEquals(3, repository.countTasksByStatus(TaskStatus.COMPLETED));
        assertEquals(1, repository.countTasksByStatus(TaskStatus.IN_PROGRESS));
        assertEquals(1, repository.countTasksByStatus(TaskStatus.OVERDUE));
        assertEquals(1, repository.countTasksByStatus(TaskStatus.PAUSED));
    }

    @Test
    public void runtimePolymorphismWorksAcrossAcademicItems() {
        List<AcademicItem> actionable = repository.getAllActionableItems();
        assertFalse(actionable.isEmpty());
        for (AcademicItem item : actionable) {
            assertTrue(item.isActionable());
            assertFalse(item.getCategoryLabel().isEmpty());
            assertFalse(item.getSummaryLine().isEmpty());
        }
    }

    @Test
    public void overloadedConstructorsAndGenericsWorkCleanly() {
        StudyTask task = new StudyTask("Calculus Revision", "Math", "Chapter 14",
                "17:00", "18:00", DateUtils.getTodayIso(), "Self Study");
        assertEquals(TaskStatus.PENDING, task.getStatus());

        Subject subject = new Subject("Algorithms", "CS-401", "Dr. Rao");
        assertEquals(3, subject.getCredits());

        List<StudyTask> highPriority = repository.filterItems(
                repository.getAllTasks(),
                t -> t.getPriority() == PriorityLevel.HIGH
        );
        assertFalse(highPriority.isEmpty());

        Map<String, Integer> subjectAverages = repository.getSubjectAveragePercentages();
        assertTrue(subjectAverages.containsKey("Math"));
    }

    @Test(expected = ValidationException.class)
    public void validationRejectsEmptyInput() {
        ValidationUtils.requireNonEmpty("   ", "Subject");
    }

    @Test(expected = EntityNotFoundException.class)
    public void missingTaskThrowsEntityNotFound() {
        repository.getTaskById("non_existent_id");
    }

    @Test
    public void taskbotGeneratesContextualResponses() {
        String planReply = TaskbotEngine.generateReply("Plan my study day", repository);
        assertTrue(planReply.contains("James"));
        assertTrue(planReply.contains("Math"));

        String examReply = TaskbotEngine.generateReply("What exams are coming up?", repository);
        assertTrue(examReply.contains("Physics Midterm"));

        String pendingReply = TaskbotEngine.generateReply("Show pending tasks", repository);
        assertTrue(pendingReply.contains("pending"));

        String subjectReply = TaskbotEngine.generateReply("", repository, "Chemistry");
        assertTrue(subjectReply.contains("Chemistry"));
    }
}
