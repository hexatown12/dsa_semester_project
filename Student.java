import java.io.Serializable;

/**
 * Student.java
 * Represents a student entity in the ExamSphere AI system.
 * Stores all student-related data including credentials and exam performance.
 *
 * DSA Usage: Objects of this class are stored in ArrayList<Student> and HashMap<Integer, Student>
 */
public class Student implements Comparable<Student>, Serializable {

    // ─── Fields ───────────────────────────────────────────────────────────────

    private int    studentId;       // Unique ID for each student
    private String name;            // Full name of the student
    private String username;        // Login username
    private String password;        // Login password
    private int    marksObtained;   // Marks scored in the exam (out of total)
    private int    totalMarks;      // Total marks in the exam
    private boolean examTaken;      // Whether the student has attempted the exam

    // ─── Constructor ──────────────────────────────────────────────────────────

    /**
     * Parameterized constructor to create a new Student object.
     *
     * @param studentId Unique student ID
     * @param name      Full name
     * @param username  Login username
     * @param password  Login password
     */
    public Student(int studentId, String name, String username, String password) {
        this.studentId     = studentId;
        this.name          = name;
        this.username      = username;
        this.password      = password;
        this.marksObtained = 0;
        this.totalMarks    = 0;
        this.examTaken     = false;
    }

    // ─── Getters ──────────────────────────────────────────────────────────────

    public int     getStudentId()     { return studentId; }
    public String  getName()          { return name; }
    public String  getUsername()      { return username; }
    public String  getPassword()      { return password; }
    public int     getMarksObtained() { return marksObtained; }
    public int     getTotalMarks()    { return totalMarks; }
    public boolean isExamTaken()      { return examTaken; }

    // ─── Setters ──────────────────────────────────────────────────────────────

    public void setName(String name)                   { this.name = name; }
    public void setPassword(String password)           { this.password = password; }
    public void setMarksObtained(int marksObtained)    { this.marksObtained = marksObtained; }
    public void setTotalMarks(int totalMarks)          { this.totalMarks = totalMarks; }
    public void setExamTaken(boolean examTaken)        { this.examTaken = examTaken; }

    // ─── Computed Properties ──────────────────────────────────────────────────

    /**
     * Calculates the percentage score of the student.
     * Returns 0 if no exam has been taken or totalMarks is 0.
     *
     * @return percentage (0.0 – 100.0)
     */
    public double getPercentage() {
        if (totalMarks == 0) return 0.0;
        return ((double) marksObtained / totalMarks) * 100.0;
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
     * @return grade as a String
     */
    public String getGrade() {
        double pct = getPercentage();
        if (pct >= 90) return "A+";
        if (pct >= 80) return "A";
        if (pct >= 70) return "B";
        if (pct >= 60) return "C";
        if (pct >= 50) return "D";
        return "F";
    }

    // ─── Comparable (used by PriorityQueue / sorting) ─────────────────────────

    /**
     * Compares students by marks (descending) so highest scorer ranks first.
     * Used by PriorityQueue<Result> and Collections.sort().
     */
    @Override
    public int compareTo(Student other) {
        // Descending order: higher marks → smaller "priority" value
        return Integer.compare(other.marksObtained, this.marksObtained);
    }

    // ─── File I/O Helpers ─────────────────────────────────────────────────────

    /**
     * Converts the student object to a single pipe-delimited line for file storage.
     * Format: id|name|username|password|marksObtained|totalMarks|examTaken
     *
     * @return pipe-delimited string
     */
    public String toFileString() {
        return studentId + "|" + name + "|" + username + "|" + password
                + "|" + marksObtained + "|" + totalMarks + "|" + examTaken;
    }

    /**
     * Static factory method that reconstructs a Student from a file line.
     *
     * @param line pipe-delimited line read from students.txt
     * @return reconstructed Student object, or null on parse error
     */
    public static Student fromFileString(String line) {
        try {
            String[] parts = line.split("\\|");
            int     id          = Integer.parseInt(parts[0].trim());
            String  name        = parts[1].trim();
            String  username    = parts[2].trim();
            String  password    = parts[3].trim();
            int     marks       = Integer.parseInt(parts[4].trim());
            int     total       = Integer.parseInt(parts[5].trim());
            boolean examTaken   = Boolean.parseBoolean(parts[6].trim());

            Student s = new Student(id, name, username, password);
            s.setMarksObtained(marks);
            s.setTotalMarks(total);
            s.setExamTaken(examTaken);
            return s;
        } catch (Exception e) {
            // Malformed line – skip
            return null;
        }
    }

    // ─── Display Helper ───────────────────────────────────────────────────────

    /**
     * Returns a formatted display string for console output.
     */
    @Override
    public String toString() {
        return String.format(
                "ID: %-5d | Name: %-20s | Username: %-15s | Exam Taken: %-5s | Marks: %d/%d | Grade: %s",
                studentId, name, username, examTaken, marksObtained, totalMarks, getGrade()
        );
    }
}