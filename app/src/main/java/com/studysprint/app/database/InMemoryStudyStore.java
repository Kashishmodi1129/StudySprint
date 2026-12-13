package com.studysprint.app.database;

import com.studysprint.app.interfaces.StudyDataSource;
import com.studysprint.app.model.Assignment;
import com.studysprint.app.model.Exam;
import com.studysprint.app.model.MarkEntry;
import com.studysprint.app.model.PriorityLevel;
import com.studysprint.app.model.StudentProfile;
import com.studysprint.app.model.StudyTask;
import com.studysprint.app.model.Subject;
import com.studysprint.app.model.TaskStatus;
import com.studysprint.app.utils.DateUtils;
import com.studysprint.app.utils.PastelThemeUtils;

import java.util.ArrayList;
import java.util.List;

/**
 * Provides sample starter student data and acts as a lightweight in-memory
 * StudyDataSource for isolated unit tests that run without Android Context.
 */
public class InMemoryStudyStore implements StudyDataSource {

    private StudentProfile studentProfile;
    private final List<Subject> subjects = new ArrayList<>();
    private final List<StudyTask> tasks = new ArrayList<>();
    private final List<Assignment> assignments = new ArrayList<>();
    private final List<Exam> exams = new ArrayList<>();
    private final List<MarkEntry> marks = new ArrayList<>();

    public InMemoryStudyStore() {
        seedInitialData();
    }

    @Override
    public void resetToSeedData() {
        clearAllData();
        seedInitialData();
    }

    @Override
    public void clearAllData() {
        subjects.clear();
        tasks.clear();
        assignments.clear();
        exams.clear();
        marks.clear();
    }

    private void seedInitialData() {
        String todayIso = DateUtils.getTodayIso();
        String yesterdayIso = DateUtils.getOffsetIso(-1);
        String tomorrowIso = DateUtils.getOffsetIso(1);
        String dayAfterIso = DateUtils.getOffsetIso(2);
        String todayPretty = DateUtils.getTodayFormattedFull();

        studentProfile = new StudentProfile("James", "Fall Semester 2026", 4, true, true);

        subjects.add(new Subject("sub_math", "Math", "MATH-204", "Mj Zarif", 4, PastelThemeUtils.THEME_PINK));
        subjects.add(new Subject("sub_chem", "Chemistry", "CHEM-112", "Prof. Maria", 4, PastelThemeUtils.THEME_MINT));
        subjects.add(new Subject("sub_phys", "Physics", "PHYS-201", "Dr. Elena Vance", 4, PastelThemeUtils.THEME_INDIGO));
        subjects.add(new Subject("sub_geo", "Geography", "GEOG-108", "Prof. David Kim", 3, PastelThemeUtils.THEME_BLUE));
        subjects.add(new Subject("sub_cs", "Computer Science", "CS-302", "Dr. Priya Nair", 4, PastelThemeUtils.THEME_YELLOW));

        tasks.add(new StudyTask(
                "task_1", "Linear Differential Equations", "Math", "Chapter : 12",
                "Professor: Mj Zarif", "7:30", "8:20", todayIso,
                "Physical Class", TaskStatus.OVERDUE, PriorityLevel.HIGH,
                "Review boundary value problems and complete problem set #4 before lecture.",
                PastelThemeUtils.THEME_PINK
        ));
        tasks.add(new StudyTask(
                "task_2", "Organic Reaction Mechanisms", "Chemistry", "Chapter : 6",
                "Professor Maria", "8:30", "9:20", todayIso,
                "Class Documents", TaskStatus.IN_PROGRESS, PriorityLevel.HIGH,
                "Summarize SN1 vs SN2 stereochemistry notes from class handout.",
                PastelThemeUtils.THEME_MINT
        ));
        tasks.add(new StudyTask(
                "task_3", "Electromagnetism & Induction", "Physics", "Chapter : 5",
                "Dr. Elena Vance", "9:30", "10:20", todayIso,
                "Google Meet", TaskStatus.PENDING, PriorityLevel.MEDIUM,
                "Join live lab walkthrough and review Faraday's law derivations.",
                PastelThemeUtils.THEME_INDIGO
        ));
        tasks.add(new StudyTask(
                "task_4", "Cartography & Spatial Data", "Geography", "Chapter : 4",
                "Prof. David Kim", "14:00", "15:00", todayIso,
                "Self Study", TaskStatus.PAUSED, PriorityLevel.LOW,
                "Draft regional case study notes for World regional platform.",
                PastelThemeUtils.THEME_YELLOW
        ));
        tasks.add(new StudyTask(
                "task_5", "Data Structures Lab", "Computer Science", "Chapter : 3",
                "Dr. Priya Nair", "10:00", "11:15", yesterdayIso,
                "Physical Class", TaskStatus.COMPLETED, PriorityLevel.MEDIUM,
                "Implemented AVL tree rotations and passed unit checks.",
                PastelThemeUtils.THEME_BLUE
        ));
        tasks.add(new StudyTask(
                "task_6", "Matrix Algebra Practice", "Math", "Chapter : 11",
                "Professor: Mj Zarif", "15:00", "16:00", yesterdayIso,
                "Class Documents", TaskStatus.COMPLETED, PriorityLevel.MEDIUM,
                "Completed eigenvalue worksheet.",
                PastelThemeUtils.THEME_MINT
        ));
        tasks.add(new StudyTask(
                "task_7", "Thermodynamics Worksheet", "Chemistry", "Chapter : 5",
                "Professor Maria", "16:30", "17:20", yesterdayIso,
                "Self Study", TaskStatus.COMPLETED, PriorityLevel.LOW,
                "Reviewed enthalpy calculations.",
                PastelThemeUtils.THEME_PINK
        ));
        tasks.add(new StudyTask(
                "task_8", "Quantum Wave Functions", "Physics", "Chapter : 6",
                "Dr. Elena Vance", "9:00", "10:00", tomorrowIso,
                "Physical Class", TaskStatus.PENDING, PriorityLevel.HIGH,
                "Prepare formula sheet for upcoming midterm.",
                PastelThemeUtils.THEME_INDIGO
        ));
        tasks.add(new StudyTask(
                "task_9", "Graph Algorithms Seminar", "Computer Science", "Chapter : 7",
                "Dr. Priya Nair", "11:00", "12:00", dayAfterIso,
                "Google Meet", TaskStatus.PENDING, PriorityLevel.MEDIUM,
                "Read Dijkstra & Bellman-Ford comparison slides.",
                PastelThemeUtils.THEME_BLUE
        ));

        assignments.add(new Assignment(
                "asg_1", "World regional platform", "Geography", PriorityLevel.HIGH,
                todayPretty, "9:00 am", todayIso, false,
                "Prepare regional comparison brief covering economic corridors and climate zones."
        ));
        assignments.add(new Assignment(
                "asg_2", "Stoichiometry Lab Report", "Chemistry", PriorityLevel.MEDIUM,
                "Tomorrow", "5:00 pm", tomorrowIso, false,
                "Submit titration error analysis and balanced reaction tables."
        ));
        assignments.add(new Assignment(
                "asg_3", "Differential Equations Set 4", "Math", PriorityLevel.HIGH,
                "In 2 days", "11:59 pm", dayAfterIso, false,
                "Solve exercises 1 to 14 on second-order homogeneous equations."
        ));
        assignments.add(new Assignment(
                "asg_4", "Binary Search Tree Benchmark", "Computer Science", PriorityLevel.LOW,
                "Yesterday", "6:00 pm", yesterdayIso, true,
                "Compare insertion latency across balanced vs unbalanced trees."
        ));

        exams.add(new Exam(
                "ex_1", "Physics Midterm Exam", "Physics",
                "In 3 days", "9:30 AM", "Hall B-204",
                "Chapters 1–5: Kinematics, Gauss Law, Electromagnetism", 3, false
        ));
        exams.add(new Exam(
                "ex_2", "Organic Chemistry Quiz", "Chemistry",
                "In 6 days", "11:00 AM", "Science Lab 102",
                "Chapter 6: Nucleophilic Substitution & Stereochemistry", 6, false
        ));
        exams.add(new Exam(
                "ex_3", "Calculus & Linear Algebra", "Math",
                "In 11 days", "2:00 PM", "Main Auditorium",
                "Chapters 9–12: Eigenvalues, Laplace Transforms, ODEs", 11, false
        ));

        marks.add(new MarkEntry("mk_1", "Math", "Quiz 1: Vector Spaces", 23, 25, "Oct 28"));
        marks.add(new MarkEntry("mk_2", "Chemistry", "Lab Assessment 2", 44, 50, "Nov 04"));
        marks.add(new MarkEntry("mk_3", "Physics", "Mechanics Unit Test", 37, 40, "Nov 10"));
        marks.add(new MarkEntry("mk_4", "Computer Science", "Algorithms Project", 94, 100, "Nov 14"));
    }

    @Override public StudentProfile getStudentProfile() { return studentProfile; }
    @Override public void saveStudentProfile(StudentProfile profile) { this.studentProfile = profile; }

    @Override public List<Subject> getSubjects() { return new ArrayList<>(subjects); }
    @Override public void insertSubject(Subject subject) { subjects.add(subject); }
    @Override public void deleteSubject(String subjectId) { subjects.removeIf(s -> s.getId().equals(subjectId)); }

    @Override public List<StudyTask> getTasks() { return new ArrayList<>(tasks); }
    @Override public StudyTask getTaskById(String taskId) {
        return tasks.stream().filter(t -> t.getId().equals(taskId)).findFirst().orElse(null);
    }
    @Override public void insertTask(StudyTask task) { tasks.add(task); }
    @Override public void updateTask(StudyTask task) {
        for (int i = 0; i < tasks.size(); i++) {
            if (tasks.get(i).getId().equals(task.getId())) {
                tasks.set(i, task);
                return;
            }
        }
        tasks.add(task);
    }
    @Override public void deleteTask(String taskId) { tasks.removeIf(t -> t.getId().equals(taskId)); }

    @Override public List<Assignment> getAssignments() { return new ArrayList<>(assignments); }
    @Override public void insertAssignment(Assignment assignment) { assignments.add(0, assignment); }
    @Override public void updateAssignment(Assignment assignment) {
        for (int i = 0; i < assignments.size(); i++) {
            if (assignments.get(i).getId().equals(assignment.getId())) {
                assignments.set(i, assignment);
                return;
            }
        }
    }
    @Override public void deleteAssignment(String assignmentId) { assignments.removeIf(a -> a.getId().equals(assignmentId)); }

    @Override public List<Exam> getExams() { return new ArrayList<>(exams); }
    @Override public void insertExam(Exam exam) { exams.add(exam); }
    @Override public void updateExam(Exam exam) {
        for (int i = 0; i < exams.size(); i++) {
            if (exams.get(i).getId().equals(exam.getId())) {
                exams.set(i, exam);
                return;
            }
        }
    }
    @Override public void deleteExam(String examId) { exams.removeIf(e -> e.getId().equals(examId)); }

    @Override public List<MarkEntry> getMarks() { return new ArrayList<>(marks); }
    @Override public void insertMark(MarkEntry mark) { marks.add(0, mark); }
    @Override public void deleteMark(String markId) { marks.removeIf(m -> m.getId().equals(markId)); }
}
