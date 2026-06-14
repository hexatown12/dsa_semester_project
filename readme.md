# hexa town tution 🧠
### Intelligent Online Examination & Assessment Management System

hexatown tution is a Java-based exam management system featuring both a **Command-Line Interface (CLI)** and a **Graphical User Interface (GUI)** built with Java Swing. It allows administrators to manage students and a question bank, while students can take MCQ exams, view their results, and check the leaderboard.

---

## 📁 Project Structure

| File | Description |
|---|---|
| `Student.java` | Student model — stores ID, name, credentials, marks, and grade |
| `Question.java` | MCQ model — statement, four options (A–D), and correct answer |
| `Result.java` | Exam result model — marks, percentage, and grade, ranked via `PriorityQueue` |
| `Main.java` | CLI entry point — menu-driven console application |
| `HEXATOWNGUI.java` | GUI entry point — full Swing dashboard (dark theme) |
| `students.txt` | Auto-generated — stores all student records |
| `questions.txt` | Auto-generated — stores the question bank |
| `results.txt` | Auto-generated — stores all exam results |

---

## ✨ Features

### Admin Portal
- Login with admin credentials
- Add, search, view, and delete students
- Add, view, and delete MCQ questions
- View all exam results
- View live leaderboard (ranked by marks)

### Student Portal
- Secure login with username & password
- Take a randomized MCQ exam (one attempt only)
- Instant feedback after each question (✔ / ✘)
- View personal result (marks, percentage, grade)
- View leaderboard

### Core Logic
- Automatic grading and percentage calculation
- Grade scale:

  | Percentage | Grade |
    |---|---|
  | 90% and above | A+ |
  | 80% – 89% | A |
  | 70% – 79% | B |
  | 60% – 69% | C |
  | 50% – 59% | D |
  | Below 50% | F |

- File-based persistence — all data is saved automatically to `.txt` files and reloaded on startup

---

## 🧩 Data Structures & Algorithms (DSA) Used

| # | Structure | Purpose |
|---|---|---|
| 1 | `ArrayList<Student>` | Stores all registered students |
| 2 | `ArrayList<Question>` | Stores the full question bank |
| 3 | `ArrayList<Result>` | Stores all exam results |
| 4 | `HashMap<Integer, Student>` | O(1) student lookup by ID |
| 5 | `Stack<Question>` | Tracks the question history during an exam |
| 6 | `Queue<Student>` | Manages students waiting to take the exam |
| 7 | `PriorityQueue<Result>` | Maintains the leaderboard, ranked by marks (max-heap) |

---

##  How to Run

### Requirements
- Java JDK 17 or later
- IntelliJ IDEA (recommended) or any Java IDE

### Running the GUI (Recommended)
1. Open the project in IntelliJ IDEA
2. Ensure these files are in the same source folder:
    - `Student.java`
    - `Question.java`
    - `Result.java`
    - `HEXATOWNGUI.java`
3. Right-click `HEXATOWNGUI.java` → **Run 'HEXATOWNGUI.main()'**
4. The dashboard opens — choose **Admin Portal** or **Student Portal**

### Running the CLI
1. Ensure these files are in the same source folder:
    - `Student.java`
    - `Question.java`
    - `Result.java`
    - `Main.java`
2. Right-click `Main.java` → **Run 'Main.main()'**
3. Follow the on-screen menu prompts

> Run only **one** entry point at a time (`HEXATOWNGUI.java` or `Main.java`), not both together, since both define a `main()` method.

---

##  Default Login Credentials

### Admin
| Username | Password |
|---|---|
| `admin` | `admin123` |

### Students
Students must first be added by the Admin (via **Add Student**). Once added, they can log in with the username and password set during registration.

---

## 🗃️ Data Files

The following files are created automatically in the project's root directory on first run — no manual setup needed:

- `students.txt` — `id|name|username|password|marksObtained|totalMarks|examTaken`
- `questions.txt` — `id|statement|optionA|optionB|optionC|optionD|correctAnswer`
- `results.txt` — `studentId|studentName|username|marksObtained|totalMarks`

All values are pipe-delimited (`|`) for simple, human-readable storage.

---

##  GUI Design (HEXATOWNGUI.java)

- Dark navy theme with indigo/violet accents
- `CardLayout` navigation between Landing, Login, Dashboards, and Exam screens
- Tabbed Admin Dashboard: **Students | Questions | Results | Leaderboard**
- Tabbed Student Dashboard: **Home | My Result | Leaderboard**
- Live exam screen with instant correct/incorrect feedback before auto-advancing

---

##  Notes

- Each student can attempt the exam **only once** — `examTaken` flag prevents re-attempts
- The exam randomly selects **5 questions** (`QUESTIONS_PER_EXAM`) from the question bank each time
- The leaderboard automatically re-sorts whenever a new result is added or a student is deleted
- Deleting a student also removes their associated result and updates the leaderboard
