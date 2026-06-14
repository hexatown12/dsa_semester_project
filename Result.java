import java.io.Serializable;

/**
 * Result.java
 * Stores the exam result for a single student attempt.
 * Implements Comparable so it can be ranked inside a PriorityQueue<Result>.
 *
 * DSA Usage: Objects of this class are stored in ArrayList<Result>
 *            and ordered by PriorityQueue<Result> (max-heap via reversed compare).
 */
public class Result implements Comparable<Result>, Serializable {

    // ─── Fields ───────────────────────────────────────────────────────────────

    private int    studentId;       // Reference to the student
    private String studentName;     // Cached name for display
    private String username;        // Cached username for display
    private int    marksObtained;   // Marks the student scored
    private int    totalMarks;      // Maximum possible marks
    private double percentage;      // Calculated percentage
    private String grade;           // Calculated grade

    // ─── Constructor ──────────────────────────────────────────────────────────

    /**
     * Creates a Result object and auto-computes percentage and grade.
     *
     * @param studentId     The student's unique ID
     * @param studentName   The student's name
     * @param username      The student's username
     * @param marksObtained Marks scored by the student
     * @param totalMarks    Maximum marks available
     */
    public Result(int studentId, String studentName, String username,
                  int marksObtained, int totalMarks) {
        this.studentId     = studentId;
        this.studentName   = studentName;
        this.username      = username;
        this.marksObtained = marksObtained;
        this.totalMarks    = totalMarks;
        this.percentage    = computePercentage(marksObtained, totalMarks);
        this.grade         = computeGrade(this.percentage);
    }

    // ─── Static computation helpers ───────────────────────────────────────────

    /**
     * Computes the percentage from marks and total.
     *
     * @param marks obtained marks
     * @param total total possible marks
     * @return percentage value between 0.0 and 100.0
     */
    public static double computePercentage(int marks, int total) {
        if (total == 0) return 0.0;
        return ((double) marks / total) * 100.0;
    }

    /**
     * Determines the letter grade based on percentage.
     * Grade scale:
     *   90+ → A+
     *   80+ → A
     *   70+ → B
     *   60+ → C
     *   50+ → D
     *   <50 → F
     *
     * @param pct percentage value
     * @return grade string
     */
    public static String computeGrade(double pct) {
        if (pct >= 90) return "A+";
        if (pct >= 80) return "A";
        if (pct >= 70) return "B";
        if (pct >= 60) return "C";
        if (pct >= 50) return "D";
        return "F";
    }

    // ─── Getters ──────────────────────────────────────────────────────────────

    public int    getStudentId()     { return studentId; }
    public String getStudentName()   { return studentName; }
    public String getUsername()      { return username; }
    public int    getMarksObtained() { return marksObtained; }
    public int    getTotalMarks()    { return totalMarks; }
    public double getPercentage()    { return percentage; }
    public String getGrade()         { return grade; }

    // ─── Comparable (PriorityQueue sorts descending by marks) ─────────────────

    /**
     * Comparison for PriorityQueue: higher marks = higher priority (comes first).
     * Java's PriorityQueue is a min-heap, so we invert the comparison.
     */
    @Override
    public int compareTo(Result other) {
        // Descending order → negate the natural int comparison
        return Integer.compare(other.marksObtained, this.marksObtained);
    }

    // ─── File I/O Helpers ─────────────────────────────────────────────────────

    /**
     * Converts the Result to a pipe-delimited line for file storage.
     * Format: studentId|studentName|username|marksObtained|totalMarks
     *
     * @return pipe-delimited string
     */
    public String toFileString() {
        return studentId + "|" + studentName + "|" + username
                + "|" + marksObtained + "|" + totalMarks;
    }

    /**
     * Static factory: rebuilds a Result from a file line.
     *
     * @param line pipe-delimited line from results.txt
     * @return reconstructed Result, or null on error
     */
    public static Result fromFileString(String line) {
        try {
            String[] parts       = line.split("\\|");
            int      studentId   = Integer.parseInt(parts[0].trim());
            String   name        = parts[1].trim();
            String   username    = parts[2].trim();
            int      marks       = Integer.parseInt(parts[3].trim());
            int      total       = Integer.parseInt(parts[4].trim());
            return new Result(studentId, name, username, marks, total);
        } catch (Exception e) {
            return null;
        }
    }

    // ─── Display Helpers ──────────────────────────────────────────────────────

    /**
     * Prints a formatted result card to the console.
     */
    public void printResultCard() {
        System.out.println("\n  ╔══════════════════════════════════════╗");
        System.out.println(  "  ║           EXAM RESULT CARD           ║");
        System.out.println(  "  ╠══════════════════════════════════════╣");
        System.out.printf(   "  ║  Student Name : %-21s ║%n", studentName);
        System.out.printf(   "  ║  Username     : %-21s ║%n", username);
        System.out.printf(   "  ║  Marks        : %-3d / %-16d ║%n", marksObtained, totalMarks);
        System.out.printf(   "  ║  Percentage   : %-21.2f ║%n", percentage);
        System.out.printf(   "  ║  Grade        : %-21s ║%n", grade);
        System.out.println(  "  ╚══════════════════════════════════════╝");
    }

    /**
     * One-line summary used in leaderboard and admin result tables.
     */
    @Override
    public String toString() {
        return String.format(
                "ID: %-5d | Name: %-20s | Marks: %3d/%-3d | Pct: %6.2f%% | Grade: %s",
                studentId, studentName, marksObtained, totalMarks, percentage, grade
        );
    }
}