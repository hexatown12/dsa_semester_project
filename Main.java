import java.util.*;
import java.util.List;
import java.io.*;

/**
 * ExamSphere.java
 * ─────────────────────────────────────────────────────────────────────────────
 * ExamSphere AI – Intelligent Online Examination & Assessment Management System
 * Main entry point. Contains all menus, business logic, file I/O, and DSA usage.
 *
 * DSA Structures used:
 *   1. ArrayList<Student>         – primary student list
 *   2. ArrayList<Question>        – primary question bank
 *   3. ArrayList<Result>          – persistent result list
 *   4. HashMap<Integer, Student>  – O(1) student lookup by ID
 *   5. Stack<Question>            – question history / review during exam
 *   6. Queue<Student>             – exam waiting queue (LinkedList as Queue)
 *   7. PriorityQueue<Result>      – leaderboard (max-heap by marks)
 *
 * File handling:
 *   students.txt  – persists all student records
 *   questions.txt – persists all questions
 *   results.txt   – persists all exam results
 * ─────────────────────────────────────────────────────────────────────────────
 */
public class Main {

    // ═══════════════════════════════════════════════════════════════════════════
    //  CONSTANTS
    // ═══════════════════════════════════════════════════════════════════════════

    private static final String ADMIN_USERNAME    = "admin";
    private static final String ADMIN_PASSWORD    = "admin123";
    private static final String STUDENTS_FILE     = "students.txt";
    private static final String QUESTIONS_FILE    = "questions.txt";
    private static final String RESULTS_FILE      = "results.txt";
    private static final int    QUESTIONS_PER_EXAM = 5; // number of Qs per sitting

    // ═══════════════════════════════════════════════════════════════════════════
    //  DSA STRUCTURES  ← All seven are declared here
    // ═══════════════════════════════════════════════════════════════════════════

    // 1. ArrayList<Student> – stores every registered student
    private static ArrayList<Student> studentList = new ArrayList<>();

    // 2. ArrayList<Question> – stores every question in the bank
    private static ArrayList<Question> questionList = new ArrayList<>();

    // 3. ArrayList<Result> – stores all exam results (one per student attempt)
    private static ArrayList<Result> resultList = new ArrayList<>();

    // 4. HashMap<Integer, Student> – fast O(1) lookup: studentId → Student
    private static HashMap<Integer, Student> studentMap = new HashMap<>();

    // 5. Stack<Question> – tracks questions answered during an exam session
    //    (could be used to let a student review previous Qs in future extension)
    private static Stack<Question> questionHistory = new Stack<>();

    // 6. Queue<Student> – waiting queue; students join before exam starts
    private static Queue<Student> examQueue = new LinkedList<>();

    // 7. PriorityQueue<Result> – auto-sorted leaderboard (highest marks first)
    private static PriorityQueue<Result> leaderboardPQ = new PriorityQueue<>();

    // ─── shared scanner ───────────────────────────────────────────────────────
    private static Scanner sc = new Scanner(System.in);

    // ─── ID counters ──────────────────────────────────────────────────────────
    private static int nextStudentId  = 1001;
    private static int nextQuestionId = 1;

    // ═══════════════════════════════════════════════════════════════════════════
    //  MAIN
    // ═══════════════════════════════════════════════════════════════════════════

    public static void main(String[] args) {
        printBanner();
        initFiles();          // Create files if missing
        loadAllData();        // Load data from files into DSA structures
        syncIdCounters();     // Set ID counters from loaded data

        boolean running = true;
        while (running) {
            printMainMenu();
            int choice = readInt("Enter choice: ");
            switch (choice) {
                case 1 -> adminLogin();
                case 2 -> studentLogin();
                case 3 -> {
                    System.out.println("\n  Thank you for using ExamSphere AI. Goodbye!");
                    running = false;
                }
                default -> System.out.println("  [!] Invalid choice. Please try again.");
            }
        }
        sc.close();
    }

    // ═══════════════════════════════════════════════════════════════════════════
    //  BANNER & MENUS
    // ═══════════════════════════════════════════════════════════════════════════

    /** Prints a stylised welcome banner. */
    private static void printBanner() {
        System.out.println("\n  ╔══════════════════════════════════════════════════════╗");
        System.out.println(  "  ║       HEXA TOWN TUTION – Exam Management System         ║");
        System.out.println(  "  ║   Intelligent Online Examination & Assessment        ║");
        System.out.println(  "  ╚══════════════════════════════════════════════════════╝");
    }

    /** Prints the main (landing) menu. */
    private static void printMainMenu() {
        System.out.println("\n  ┌─────────────────────────────┐");
        System.out.println(  "  │         MAIN  MENU          │");
        System.out.println(  "  ├─────────────────────────────┤");
        System.out.println(  "  │  1. Admin Login             │");
        System.out.println(  "  │  2. Student Login           │");
        System.out.println(  "  │  3. Exit                    │");
        System.out.println(  "  └─────────────────────────────┘");
    }

    /** Prints the admin menu. */
    private static void printAdminMenu() {
        System.out.println("\n  ┌──────────────────────────────────────┐");
        System.out.println(  "  │             ADMIN  MENU              │");
        System.out.println(  "  ├──────────────────────────────────────┤");
        System.out.println(  "  │  1.  Add Student                     │");
        System.out.println(  "  │  2.  View Students                   │");
        System.out.println(  "  │  3.  Search Student                  │");
        System.out.println(  "  │  4.  Delete Student                  │");
        System.out.println(  "  │  5.  Add Question  (Manual)          │");
        System.out.println(  "  │  6.  View Questions                  │");
        System.out.println(  "  │  7.  Delete Question                 │");
        System.out.println(  "  │  8.  View All Results                │");
        System.out.println(  "  │  9.  Leaderboard                     │");
        System.out.println(  "  │  10. Logout                          │");
        System.out.println(  "  └──────────────────────────────────────┘");
    }

    /** Prints the student menu. */
    private static void printStudentMenu() {
        System.out.println("\n  ┌─────────────────────────────┐");
        System.out.println(  "  │        STUDENT MENU         │");
        System.out.println(  "  ├─────────────────────────────┤");
        System.out.println(  "  │  1. Start Exam              │");
        System.out.println(  "  │  2. View My Result          │");
        System.out.println(  "  │  3. View Leaderboard        │");
        System.out.println(  "  │  4. Logout                  │");
        System.out.println(  "  └─────────────────────────────┘");
    }

    // ═══════════════════════════════════════════════════════════════════════════
    //  LOGIN MODULES
    // ═══════════════════════════════════════════════════════════════════════════

    /**
     * Admin login flow.
     * Uses hardcoded credentials; redirects to admin menu on success.
     */
    private static void adminLogin() {
        System.out.println("\n  ── Admin Login ─────────────────");
        System.out.print("  Username: ");
        String user = sc.nextLine().trim();
        System.out.print("  Password: ");
        String pass = sc.nextLine().trim();

        if (user.equals(ADMIN_USERNAME) && pass.equals(ADMIN_PASSWORD)) {
            System.out.println("  [✓] Admin login successful. Welcome!");
            adminMenu();
        } else {
            System.out.println("  [✗] Invalid admin credentials.");
        }
    }

    /**
     * Student login flow.
     * Searches studentList by matching username + password.
     */
    private static void studentLogin() {
        System.out.println("\n  ── Student Login ───────────────");
        System.out.print("  Username: ");
        String user = sc.nextLine().trim();
        System.out.print("  Password: ");
        String pass = sc.nextLine().trim();

        Student loggedIn = findStudentByCredentials(user, pass);
        if (loggedIn != null) {
            System.out.println("  [✓] Welcome, " + loggedIn.getName() + "!");
            studentMenu(loggedIn);
        } else {
            System.out.println("  [✗] Invalid student credentials.");
        }
    }

    // ═══════════════════════════════════════════════════════════════════════════
    //  ADMIN MENU HANDLER
    // ═══════════════════════════════════════════════════════════════════════════

    /** Loops the admin menu until logout is chosen. */
    private static void adminMenu() {
        boolean loggedIn = true;
        while (loggedIn) {
            printAdminMenu();
            int choice = readInt("Enter choice: ");
            switch (choice) {
                case 1  -> addStudent();
                case 2  -> viewStudents();
                case 3  -> searchStudent();
                case 4  -> deleteStudent();
                case 5  -> addQuestion();
                case 6  -> viewQuestions();
                case 7  -> deleteQuestion();
                case 8  -> viewAllResults();
                case 9  -> viewLeaderboard();
                case 10 -> {
                    System.out.println("  [✓] Admin logged out.");
                    loggedIn = false;
                }
                default -> System.out.println("  [!] Invalid choice.");
            }
        }
    }

    // ═══════════════════════════════════════════════════════════════════════════
    //  STUDENT MENU HANDLER
    // ═══════════════════════════════════════════════════════════════════════════

    /** Loops the student menu until logout is chosen. */
    private static void studentMenu(Student student) {
        boolean loggedIn = true;
        while (loggedIn) {
            printStudentMenu();
            int choice = readInt("Enter choice: ");
            switch (choice) {
                case 1  -> startExam(student);
                case 2  -> viewStudentResult(student);
                case 3  -> viewLeaderboard();
                case 4  -> {
                    System.out.println("  [✓] " + student.getName() + " logged out.");
                    loggedIn = false;
                }
                default -> System.out.println("  [!] Invalid choice.");
            }
        }
    }

    // ═══════════════════════════════════════════════════════════════════════════
    //  ADMIN FEATURES – STUDENT MANAGEMENT
    // ═══════════════════════════════════════════════════════════════════════════

    /**
     * Admin: Add a new student.
     * Creates a Student, adds it to ArrayList and HashMap, then saves to file.
     */
    private static void addStudent() {
        System.out.println("\n  ── Add Student ─────────────────");
        System.out.print("  Full Name    : ");
        String name = sc.nextLine().trim();
        System.out.print("  Username     : ");
        String username = sc.nextLine().trim();

        // Check for duplicate username
        if (isUsernameExists(username)) {
            System.out.println("  [!] Username already exists. Choose a different one.");
            return;
        }

        System.out.print("  Password     : ");
        String password = sc.nextLine().trim();

        Student student = new Student(nextStudentId, name, username, password);
        nextStudentId++;

        // 1. Add to ArrayList<Student>
        studentList.add(student);

        // 4. Add to HashMap<Integer, Student>
        studentMap.put(student.getStudentId(), student);

        // 6. Add to Queue<Student> (exam waiting queue)
        examQueue.offer(student);

        saveStudents(); // persist to file
        System.out.println("  [✓] Student added successfully! ID: " + student.getStudentId());
    }

    /**
     * Admin: Display all registered students.
     * Iterates over ArrayList<Student>.
     */
    private static void viewStudents() {
        System.out.println("\n  ── All Students ────────────────");
        if (studentList.isEmpty()) {
            System.out.println("  [!] No students registered yet.");
            return;
        }
        System.out.println("  Total students: " + studentList.size());
        System.out.println("  " + "─".repeat(90));
        // Iterating ArrayList<Student>
        for (Student s : studentList) {
            System.out.println("  " + s);
        }
        System.out.println("  " + "─".repeat(90));
    }

    /**
     * Admin: Search for a student by name or username.
     * Demonstrates linear search on ArrayList<Student> and O(1) lookup on HashMap.
     */
    private static void searchStudent() {
        System.out.println("\n  ── Search Student ──────────────");
        System.out.println("  1. Search by ID");
        System.out.println("  2. Search by Name");
        System.out.println("  3. Search by Username");
        int mode = readInt("  Enter mode: ");

        switch (mode) {
            case 1 -> {
                int id = readInt("  Enter Student ID: ");
                // 4. HashMap O(1) lookup
                Student found = studentMap.get(id);
                if (found != null) {
                    System.out.println("  [✓] Student found:");
                    System.out.println("  " + found);
                } else {
                    System.out.println("  [!] No student with ID " + id);
                }
            }
            case 2 -> {
                System.out.print("  Enter Name (or part): ");
                String nameQuery = sc.nextLine().trim().toLowerCase();
                boolean any = false;
                // Linear search on ArrayList
                for (Student s : studentList) {
                    if (s.getName().toLowerCase().contains(nameQuery)) {
                        System.out.println("  " + s);
                        any = true;
                    }
                }
                if (!any) System.out.println("  [!] No match found.");
            }
            case 3 -> {
                System.out.print("  Enter Username: ");
                String uQuery = sc.nextLine().trim().toLowerCase();
                boolean any = false;
                for (Student s : studentList) {
                    if (s.getUsername().toLowerCase().contains(uQuery)) {
                        System.out.println("  " + s);
                        any = true;
                    }
                }
                if (!any) System.out.println("  [!] No match found.");
            }
            default -> System.out.println("  [!] Invalid search mode.");
        }
    }

    /**
     * Admin: Delete a student by ID.
     * Removes from ArrayList, HashMap, and refreshes the leaderboard PQ.
     */
    private static void deleteStudent() {
        System.out.println("\n  ── Delete Student ──────────────");
        int id = readInt("  Enter Student ID to delete: ");

        // 4. Check HashMap first
        if (!studentMap.containsKey(id)) {
            System.out.println("  [!] Student with ID " + id + " not found.");
            return;
        }

        // Remove from ArrayList
        studentList.removeIf(s -> s.getStudentId() == id);

        // Remove from HashMap
        studentMap.remove(id);

        // Remove associated result
        resultList.removeIf(r -> r.getStudentId() == id);

        // Rebuild PriorityQueue (easiest way to remove one element safely)
        rebuildLeaderboardPQ();

        saveStudents();
        saveResults();
        System.out.println("  [✓] Student with ID " + id + " deleted successfully.");
    }

    // ═══════════════════════════════════════════════════════════════════════════
    //  ADMIN FEATURES – QUESTION MANAGEMENT
    // ═══════════════════════════════════════════════════════════════════════════

    /**
     * Admin: Add a new question to the question bank.
     * Validates that the correct answer is one of A/B/C/D.
     */
    private static void addQuestion() {
        System.out.println("\n  ── Add Question ────────────────");
        System.out.print("  Question Statement : ");
        String stmt = sc.nextLine().trim();
        System.out.print("  Option A           : ");
        String a = sc.nextLine().trim();
        System.out.print("  Option B           : ");
        String b = sc.nextLine().trim();
        System.out.print("  Option C           : ");
        String c = sc.nextLine().trim();
        System.out.print("  Option D           : ");
        String d = sc.nextLine().trim();

        char correct;
        while (true) {
            System.out.print("  Correct Answer (A/B/C/D): ");
            String ans = sc.nextLine().trim().toUpperCase();
            if (ans.length() == 1 && "ABCD".contains(ans)) {
                correct = ans.charAt(0);
                break;
            }
            System.out.println("  [!] Please enter A, B, C, or D only.");
        }

        Question q = new Question(nextQuestionId, stmt, a, b, c, d, correct);
        nextQuestionId++;

        // 2. Add to ArrayList<Question>
        questionList.add(q);

        saveQuestions();
        System.out.println("  [✓] Question added! ID: " + q.getQuestionId());
    }

    /**
     * Admin: Display all questions in the bank.
     */
    private static void viewQuestions() {
        System.out.println("\n  ── Question Bank ───────────────");
        if (questionList.isEmpty()) {
            System.out.println("  [!] No questions in the bank yet.");
            return;
        }
        System.out.println("  Total questions: " + questionList.size());
        System.out.println("  " + "─".repeat(70));
        int idx = 1;
        for (Question q : questionList) {
            System.out.println("  " + idx + ". " + q);
            idx++;
        }
        System.out.println("  " + "─".repeat(70));
    }

    /**
     * Admin: Delete a question by its ID.
     */
    private static void deleteQuestion() {
        System.out.println("\n  ── Delete Question ─────────────");
        int id = readInt("  Enter Question ID to delete: ");
        boolean removed = questionList.removeIf(q -> q.getQuestionId() == id);
        if (removed) {
            saveQuestions();
            System.out.println("  [✓] Question " + id + " deleted.");
        } else {
            System.out.println("  [!] Question with ID " + id + " not found.");
        }
    }

    // ═══════════════════════════════════════════════════════════════════════════
    //  ADMIN FEATURES – RESULTS & LEADERBOARD
    // ═══════════════════════════════════════════════════════════════════════════

    /**
     * Admin: View all stored exam results.
     * Iterates over ArrayList<Result>.
     */
    private static void viewAllResults() {
        System.out.println("\n  ── All Exam Results ────────────");
        if (resultList.isEmpty()) {
            System.out.println("  [!] No results recorded yet.");
            return;
        }
        System.out.println("  Total results : " + resultList.size());
        System.out.println("  " + "─".repeat(80));
        for (Result r : resultList) {
            System.out.println("  " + r);
        }
        System.out.println("  " + "─".repeat(80));
    }

    /**
     * Leaderboard – available to both Admin and Students.
     * Uses PriorityQueue<Result> (DSA #7) to drain results in rank order.
     * The PQ is rebuilt after draining so it remains usable.
     */
    private static void viewLeaderboard() {
        System.out.println("\n  ╔══════════════════════════════════════════════╗");
        System.out.println(  "  ║              LEADERBOARD                     ║");
        System.out.println(  "  ╚══════════════════════════════════════════════╝");

        if (leaderboardPQ.isEmpty()) {
            System.out.println("  [!] Leaderboard is empty. No exams taken yet.");
            return;
        }

        // Drain the PQ into a temp list to print in order (highest first)
        List<Result> sorted = new ArrayList<>();
        // Copy PQ elements without destroying the original
        PriorityQueue<Result> tempPQ = new PriorityQueue<>(leaderboardPQ);

        int rank = 1;
        System.out.printf("  %-6s %-20s %-10s %-10s %-10s %s%n",
                "Rank", "Name", "Marks", "Total", "Pct%", "Grade");
        System.out.println("  " + "─".repeat(70));
        while (!tempPQ.isEmpty()) {
            Result r = tempPQ.poll();
            System.out.printf("  %-6d %-20s %-10d %-10d %-10.2f %s%n",
                    rank, r.getStudentName(), r.getMarksObtained(),
                    r.getTotalMarks(), r.getPercentage(), r.getGrade());
            rank++;
        }
        System.out.println("  " + "─".repeat(70));
    }

    // ═══════════════════════════════════════════════════════════════════════════
    //  EXAM ENGINE
    // ═══════════════════════════════════════════════════════════════════════════

    /**
     * Start the exam for a logged-in student.
     *
     * Workflow:
     *   1. Check if the student has already taken the exam.
     *   2. Enqueue the student in the Queue<Student> (DSA #6).
     *   3. Randomly select QUESTIONS_PER_EXAM questions.
     *   4. Display each question; accept student answer.
     *   5. Push each answered question onto Stack<Question> (DSA #5) for history.
     *   6. Compute marks, create Result, update student record.
     *   7. Save everything to files.
     *
     * @param student The logged-in student
     */
    private static void startExam(Student student) {
        // Guard: already attempted
        if (student.isExamTaken()) {
            System.out.println("\n  [!] You have already taken the exam.");
            System.out.println("  [!] Use 'View My Result' to see your score.");
            return;
        }

        // Need at least one question
        if (questionList.isEmpty()) {
            System.out.println("\n  [!] No questions available. Please contact admin.");
            return;
        }

        System.out.println("\n  ╔══════════════════════════════════════════════╗");
        System.out.println(  "  ║                EXAM  STARTED                 ║");
        System.out.println(  "  ╠══════════════════════════════════════════════╣");
        System.out.printf(   "  ║  Student : %-34s ║%n", student.getName());
        System.out.println(  "  ║  Read each question carefully.               ║");
        System.out.println(  "  ╚══════════════════════════════════════════════╝");
        System.out.println("  Press ENTER to begin...");
        sc.nextLine();

        // 6. Add student to exam Queue (demonstrates Queue DSA)
        if (!examQueue.contains(student)) {
            examQueue.offer(student);
        }
        // Dequeue to signify they are now sitting the exam
        examQueue.poll();

        // 5. Clear question history stack for this session
        questionHistory.clear();

        // Shuffle and pick questions
        List<Question> shuffled = new ArrayList<>(questionList);
        Collections.shuffle(shuffled);
        int numQuestions = Math.min(QUESTIONS_PER_EXAM, shuffled.size());
        List<Question> examSet = shuffled.subList(0, numQuestions);

        int score = 0;
        int qNum  = 1;

        for (Question q : examSet) {
            // Display question
            q.displayForExam(qNum);

            // Read and validate answer
            char answer = readAnswer();

            // Check correctness
            if (q.isCorrect(answer)) {
                System.out.println("  ✔ Correct!\n");
                score++;
            } else {
                System.out.println("  ✘ Wrong! Correct answer: " + q.getCorrectAnswer() + "\n");
            }

            // 5. Push question onto Stack<Question> (history)
            questionHistory.push(q);
            qNum++;
        }

        // Compute totals
        int totalMarks = numQuestions;

        // Update student record
        student.setMarksObtained(score);
        student.setTotalMarks(totalMarks);
        student.setExamTaken(true);

        // Create and store Result
        Result result = new Result(
                student.getStudentId(), student.getName(),
                student.getUsername(), score, totalMarks
        );

        // 3. Add to ArrayList<Result>
        resultList.add(result);

        // 7. Add to PriorityQueue<Result> for leaderboard
        leaderboardPQ.offer(result);

        // Persist all changes
        saveStudents();
        saveResults();

        // Print result card
        System.out.println("\n  ═══════════════════════════════════════════");
        System.out.println("            EXAM COMPLETED!");
        System.out.println("  ═══════════════════════════════════════════");
        result.printResultCard();

        // Show question history (demonstrate Stack DSA)
        System.out.println("\n  ── Questions you answered (history stack) ──");
        Stack<Question> historyDisplay = new Stack<>();
        historyDisplay.addAll(questionHistory);
        int i = historyDisplay.size();
        while (!historyDisplay.isEmpty()) {
            Question hq = historyDisplay.pop();
            System.out.println("  Q" + i + ": " + hq.getStatement()
                    + " (Correct: " + hq.getCorrectAnswer() + ")");
            i--;
        }
    }

    // ═══════════════════════════════════════════════════════════════════════════
    //  STUDENT FEATURES
    // ═══════════════════════════════════════════════════════════════════════════

    /**
     * Student: View own exam result.
     * Searches resultList for the student's entry.
     */
    private static void viewStudentResult(Student student) {
        System.out.println("\n  ── My Result ───────────────────");
        if (!student.isExamTaken()) {
            System.out.println("  [!] You have not taken the exam yet.");
            return;
        }
        // Find in resultList
        for (Result r : resultList) {
            if (r.getStudentId() == student.getStudentId()) {
                r.printResultCard();
                return;
            }
        }
        // Fallback: create from student object directly
        Result r = new Result(
                student.getStudentId(), student.getName(),
                student.getUsername(), student.getMarksObtained(), student.getTotalMarks()
        );
        r.printResultCard();
    }

    // ═══════════════════════════════════════════════════════════════════════════
    //  AI QUESTION GENERATION
    // ═══════════════════════════════════════════════════════════════════════════

    /**
     * Admin: Generate MCQ questions using Google Gemini AI.
     *
     * Flow:
     *   1. Admin enters a topic/prompt
     *   2. AIQuestionGenerator sends it to Gemini and parses the response
     *   3. Preview is shown to admin (all questions with answers)
     *   4. Admin approves → questions saved to bank
     *      Admin discards → nothing saved
     *   5. Admin can also approve individual questions (selective save)
     */

    // ═══════════════════════════════════════════════════════════════════════════
    //  FILE HANDLING
    // ═══════════════════════════════════════════════════════════════════════════

    /**
     * Creates the three data files if they don't already exist.
     */
    private static void initFiles() {
        createIfMissing(STUDENTS_FILE);
        createIfMissing(QUESTIONS_FILE);
        createIfMissing(RESULTS_FILE);
    }

    /** Creates a file at the given path if it doesn't exist. */
    private static void createIfMissing(String path) {
        File f = new File(path);
        if (!f.exists()) {
            try {
                if (f.createNewFile()) {
                    System.out.println("  [FILE] Created: " + path);
                }
            } catch (IOException e) {
                System.out.println("  [ERROR] Could not create " + path + ": " + e.getMessage());
            }
        }
    }

    /**
     * Loads all data from the three files into the DSA structures.
     * Called once at startup.
     */
    private static void loadAllData() {
        loadStudents();
        loadQuestions();
        loadResults();
        rebuildLeaderboardPQ();
        System.out.println("  [✓] Data loaded – Students: " + studentList.size()
                + "  Questions: " + questionList.size()
                + "  Results: " + resultList.size());
    }

    /** Reads students.txt and populates ArrayList<Student> and HashMap. */
    private static void loadStudents() {
        try (BufferedReader br = new BufferedReader(new FileReader(STUDENTS_FILE))) {
            String line;
            while ((line = br.readLine()) != null) {
                line = line.trim();
                if (!line.isEmpty()) {
                    Student s = Student.fromFileString(line);
                    if (s != null) {
                        studentList.add(s);                  // ArrayList
                        studentMap.put(s.getStudentId(), s); // HashMap
                        examQueue.offer(s);                  // Queue
                    }
                }
            }
        } catch (IOException e) {
            System.out.println("  [WARN] Could not read " + STUDENTS_FILE);
        }
    }

    /** Reads questions.txt and populates ArrayList<Question>. */
    private static void loadQuestions() {
        try (BufferedReader br = new BufferedReader(new FileReader(QUESTIONS_FILE))) {
            String line;
            while ((line = br.readLine()) != null) {
                line = line.trim();
                if (!line.isEmpty()) {
                    Question q = Question.fromFileString(line);
                    if (q != null) questionList.add(q);
                }
            }
        } catch (IOException e) {
            System.out.println("  [WARN] Could not read " + QUESTIONS_FILE);
        }
    }

    /** Reads results.txt and populates ArrayList<Result>. */
    private static void loadResults() {
        try (BufferedReader br = new BufferedReader(new FileReader(RESULTS_FILE))) {
            String line;
            while ((line = br.readLine()) != null) {
                line = line.trim();
                if (!line.isEmpty()) {
                    Result r = Result.fromFileString(line);
                    if (r != null) resultList.add(r);
                }
            }
        } catch (IOException e) {
            System.out.println("  [WARN] Could not read " + RESULTS_FILE);
        }
    }

    /** Writes the entire studentList to students.txt (overwrite). */
    private static void saveStudents() {
        try (PrintWriter pw = new PrintWriter(new FileWriter(STUDENTS_FILE, false))) {
            for (Student s : studentList) {
                pw.println(s.toFileString());
            }
        } catch (IOException e) {
            System.out.println("  [ERROR] Could not save students: " + e.getMessage());
        }
    }

    /** Writes the entire questionList to questions.txt (overwrite). */
    private static void saveQuestions() {
        try (PrintWriter pw = new PrintWriter(new FileWriter(QUESTIONS_FILE, false))) {
            for (Question q : questionList) {
                pw.println(q.toFileString());
            }
        } catch (IOException e) {
            System.out.println("  [ERROR] Could not save questions: " + e.getMessage());
        }
    }

    /** Writes the entire resultList to results.txt (overwrite). */
    private static void saveResults() {
        try (PrintWriter pw = new PrintWriter(new FileWriter(RESULTS_FILE, false))) {
            for (Result r : resultList) {
                pw.println(r.toFileString());
            }
        } catch (IOException e) {
            System.out.println("  [ERROR] Could not save results: " + e.getMessage());
        }
    }

    // ═══════════════════════════════════════════════════════════════════════════
    //  DSA UTILITY METHODS
    // ═══════════════════════════════════════════════════════════════════════════

    /**
     * Rebuilds the PriorityQueue<Result> from the current resultList.
     * Called after deleting a student or on startup after loading data.
     */
    private static void rebuildLeaderboardPQ() {
        leaderboardPQ.clear();
        leaderboardPQ.addAll(resultList); // PQ auto-heapifies on insertion
    }

    // ═══════════════════════════════════════════════════════════════════════════
    //  HELPER METHODS
    // ═══════════════════════════════════════════════════════════════════════════

    /**
     * Finds a student by matching username AND password.
     *
     * @param username entered username
     * @param password entered password
     * @return matching Student, or null if not found
     */
    private static Student findStudentByCredentials(String username, String password) {
        for (Student s : studentList) {
            if (s.getUsername().equalsIgnoreCase(username)
                    && s.getPassword().equals(password)) {
                return s;
            }
        }
        return null;
    }

    /**
     * Checks whether a username already exists in studentList.
     *
     * @param username candidate username
     * @return true if taken
     */
    private static boolean isUsernameExists(String username) {
        for (Student s : studentList) {
            if (s.getUsername().equalsIgnoreCase(username)) return true;
        }
        return false;
    }

    /**
     * Syncs the ID counters so new IDs don't clash with loaded data.
     * Should be called right after loadAllData().
     */
    private static void syncIdCounters() {
        for (Student s : studentList) {
            if (s.getStudentId() >= nextStudentId) {
                nextStudentId = s.getStudentId() + 1;
            }
        }
        for (Question q : questionList) {
            if (q.getQuestionId() >= nextQuestionId) {
                nextQuestionId = q.getQuestionId() + 1;
            }
        }
    }

    /**
     * Reads an integer from standard input.
     * Keeps prompting until a valid integer is entered.
     *
     * @param prompt Message to display before reading
     * @return parsed integer
     */
    private static int readInt(String prompt) {
        while (true) {
            System.out.print("  " + prompt);
            try {
                String line = sc.nextLine().trim();
                return Integer.parseInt(line);
            } catch (NumberFormatException e) {
                System.out.println("  [!] Please enter a valid number.");
            }
        }
    }

    /**
     * Reads a single MCQ answer character (A/B/C/D) from the student.
     * Keeps prompting until a valid character is entered.
     *
     * @return uppercase valid answer character
     */
    private static char readAnswer() {
        while (true) {
            String input = sc.nextLine().trim().toUpperCase();
            if (input.length() == 1 && "ABCD".contains(input)) {
                return input.charAt(0);
            }
            System.out.print("  [!] Invalid input. Enter A, B, C, or D: ");
        }
    }
}