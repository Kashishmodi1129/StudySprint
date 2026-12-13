# StudySprint — Smart Student Planner

**StudySprint** is a native Android application built exclusively with **Java** and **XML** using a calm, pastel student-productivity design system (soft off-white canvas `#F7F8FA`, muted mint green primary `#3CA57B`, and pastel lavender, pink, blue, and yellow cards). It helps students plan daily study timelines, track assignments, monitor upcoming exams, record assessment marks, view completion analytics, and query a local Java study assistant (**Taskbot**) backed by durable **SQLite** persistence.

---

## Features

- **Home Dashboard (`HomeFragment`)**
  - Editable student greeting (`"Hello, James!"`) synced with SQLite profile settings
  - Interactive 7-day mint horizontal calendar strip with active date indicator
  - Layered pastel `"Your task for Today"` assignment card with priority badge and one-tap completion
  - Live 2×2 **Tasks Progress** tiles (`Completed`, `In Progress`, `Overdue`, `Paused`) computed from SQLite
  - **Upcoming Exam** summary card with countdown badge
  - Dynamic **Notification Sheet** generated from active assignments, overdue tasks, and upcoming exams

- **Task Planner (`TaskPlannerFragment`)**
  - Light 7-day calendar strip filtering the daily vertical study timeline
  - Expandable search bar and status filter chips (`All`, `Pending`, `Completed`, `Overdue`)
  - Pastel timeline cards with start/end time rail, subject, chapter/topic, optional professor, task type (`Physical Class`, `Google Meet`, `Class Documents`, `Self Study`, `Revision`), quick completion toggle, and overflow actions
  - Full **Add / Edit Task** form (`AddEditTaskActivity`) and **Task Detail** view (`TaskDetailActivity`)

- **Taskbot Assistant (`TaskbotFragment` & `TaskbotEngine`)**
  - Minimalist AI-inspired interface with central circuit/neural illustration and quick prompt chips (`Plan my study day`, `Show pending tasks`, `What exams are coming up?`, `How are my marks?`)
  - Local Java rule-based engine running asynchronously via `ExecutorService` against live SQLite records

- **Academics Hub (`AcademicsHubFragment`) & Management Screens**
  - **Subjects** (`SubjectsActivity`): Add and delete enrolled courses, codes, professors, and credits
  - **Assignments** (`AssignmentsActivity`): Live search, priority badges, completion toggle, add/delete
  - **Exam Tracker** (`ExamsActivity`): Exam countdowns, rooms, syllabus topics, completion toggle, add/delete
  - **Marks Tracker** (`MarksActivity`): Assessment scores, percentages, live overall average, add/delete
  - **Progress Analytics** (`AnalyticsActivity`): Completion rate progress bar, marks average, assignments done, and per-subject workload & average breakdown
  - **Settings** (`SettingsActivity`): Edit student name, academic term, daily goal hours, notification toggles, and restore starter data

---

## Technology Stack

- **Language**: Java 17 (Zero Kotlin)
- **UI**: Android XML Layouts, Material Components (`Material 3`), `ConstraintLayout`, `RecyclerView`, `CardView`, Vector Drawables
- **Persistence**: Native Android `SQLiteOpenHelper` (`StudyDatabaseHelper`, `DatabaseContract`, `BaseSqliteDao<T>`)
- **Concurrency**: `java.util.concurrent.ExecutorService` (`StudyExecutors`) + main-thread `Handler` dispatch
- **Functional & Collections**: Java Streams API, `Predicate`, `Function`, `Consumer`, `CopyOnWriteArrayList`, `LinkedHashMap`
- **Build System**: Gradle 9.3.1 / Android Gradle Plugin 9.1.1 (`minSdk = 24`, `targetSdk = 35`, `compileSdk = 35`)
- **Testing**: JUnit 4 + Robolectric (`StudySprintCoreTest`, `SqlitePersistenceTest`)

---

## Application Architecture

```text
app/src/main/java/com/studysprint/app/
├── StudySprintApplication.java      # Initializes SQLite StudyRepository on app startup
├── activities/                      # MainActivity + 8 drill-down Activities
├── fragments/                       # HomeFragment, TaskPlannerFragment, TaskbotFragment, AcademicsHubFragment
├── adapters/                        # RecyclerView adapters for calendar, timeline, chat, and trackers
├── model/                           # AcademicItem hierarchy, Subject, MarkEntry, StudentProfile, enums
├── database/                        # DatabaseContract, StudyDatabaseHelper, BaseSqliteDao<T>, 5 DAOs, SqliteStudyDataSource
├── repository/                      # StudyRepository (thread-safe singleton + Streams + async dispatch)
├── interfaces/                      # Identifiable, StudyDataSource, RepositoryCallback<T>, UI/observer interfaces
├── exceptions/                      # StudySprintException, ValidationException, EntityNotFoundException, DatabaseOperationException
└── utils/                           # StudyExecutors, TaskbotEngine, DateUtils, PastelThemeUtils, ValidationUtils
```

---

## Database Structure (`studysprint.db`, Version 2)

| Table | Purpose | Primary Key | Key Columns |
| :--- | :--- | :--- | :--- |
| `student_profile` | Stores editable student name, term, goal, and toggles | `id` | `student_name`, `academic_term`, `daily_goal_hours`, `notifications_enabled`, `daily_reminder_enabled` |
| `subjects` | Enrolled academic subjects | `id` | `name`, `code`, `professor`, `credits`, `card_theme_index` |
| `study_tasks` | Timeline study sessions & statuses | `id` | `title`, `subject`, `chapter_topic`, `professor`, `start_time`, `end_time`, `date_iso`, `task_type`, `status`, `priority`, `notes`, `card_theme_index` |
| `assignments` | Tracked assignments & deadlines | `id` | `title`, `subject`, `priority`, `due_date_display`, `due_time_display`, `date_iso`, `completed`, `description` |
| `exams` | Scheduled exams & syllabus | `id` | `title`, `subject`, `date_display`, `time_display`, `room`, `syllabus`, `days_remaining`, `completed` |
| `marks` | Assessment & quiz scores | `id` | `subject`, `assessment_title`, `score_obtained`, `max_score`, `date_display` |

Starter data is seeded **once** on initial install (`SharedPreferences` flag `has_seeded_initial_data`). Subsequent additions, updates, and deletions persist across app restarts, and an empty database is handled safely without unexpected re-seeding.

---

## Java Concepts Implemented (Quick Summary)

See [JAVA_CONCEPT_MAPPING.md](JAVA_CONCEPT_MAPPING.md) for the complete faculty evaluation mapping. Key highlights:
- **Inheritance & Runtime Polymorphism**: `AcademicItem` extended by `StudyTask`, `Assignment`, and `Exam` (`StudyRepository.getAllActionableItems()`).
- **Generics & Abstract DAO**: `BaseSqliteDao<T extends Identifiable>` and `RepositoryCallback<T>`.
- **Streams, Lambdas & Functional Interfaces**: `Predicate`, `Function`, `Consumer`, and `stream().filter().sorted().collect()` in `StudyRepository`, `TaskbotEngine`, and `StudyExecutors`.
- **Multithreading**: `ExecutorService` (`Executors.newFixedThreadPool(2)`) in `StudyExecutors` for off-main-thread SQLite queries and Taskbot analysis.
- **Custom Exceptions**: `StudySprintException`, `ValidationException`, `EntityNotFoundException`, `DatabaseOperationException`.

---

## Setup & Execution Instructions

### Prerequisites
- Android Studio (Ladybug or newer) or Android SDK (`compileSdk = 35`, `build-tools = 35.0.0`)
- JDK 17 (recommended for Android Gradle Plugin `jlink` compatibility)

### Build & Run Tests from Terminal
```bash
# Build debug APK
./gradlew assembleDebug

# Run all unit & SQLite persistence tests
./gradlew testDebugUnitTest
```

The generated debug APK will be located at:
`app/build/outputs/apk/debug/app-debug.apk`

### Installing on an Android Phone
1. Enable **Developer Options** and **USB Debugging** on your Android phone (Android 7.0+ / API 24+).
2. Connect the phone via USB and verify connection:
   ```bash
   adb devices
   ```
3. Install and launch StudySprint:
   ```bash
   adb install -r app/build/outputs/apk/debug/app-debug.apk
   ```
   Alternatively, open the project folder in **Android Studio** and click **Run ▶** targeting your physical device or Android Emulator.

---

## Screenshots

- **Home Dashboard**: Greeting header, mint weekly calendar card, layered pastel assignment card, 2×2 progress grid, and upcoming exam card.
- **Task Planner**: Weekly strip, `+ Add Task`, search/filter chips, and pastel timeline cards.
- **Taskbot**: Central neural circuit illustration, quick prompts, and live study assistant chat.
- **Academics Hub & Trackers**: Subjects, Assignments, Exams, Marks, Analytics, and Settings.
