import java.io.Serializable;

/**
 * Question.java
 * Represents a single MCQ question in the ExamSphere AI question bank.
 * Each question has four options and a correct answer.
 *
 * DSA Usage: Objects of this class are stored in ArrayList<Question>
 *            and pushed/popped from a Stack<Question> for review.
 */
public class Question implements Serializable {

    // ─── Fields ───────────────────────────────────────────────────────────────

    private int    questionId;      // Unique question identifier
    private String statement;       // The question text
    private String optionA;         // Choice A
    private String optionB;         // Choice B
    private String optionC;         // Choice C
    private String optionD;         // Choice D
    private char   correctAnswer;   // Correct option: 'A', 'B', 'C', or 'D'

    // ─── Constructor ──────────────────────────────────────────────────────────

    /**
     * Full constructor to create a new Question.
     *
     * @param questionId    Unique question ID
     * @param statement     Question text
     * @param optionA       Option A text
     * @param optionB       Option B text
     * @param optionC       Option C text
     * @param optionD       Option D text
     * @param correctAnswer Correct option letter (A/B/C/D)
     */
    public Question(int questionId, String statement,
                    String optionA, String optionB,
                    String optionC, String optionD,
                    char correctAnswer) {
        this.questionId    = questionId;
        this.statement     = statement;
        this.optionA       = optionA;
        this.optionB       = optionB;
        this.optionC       = optionC;
        this.optionD       = optionD;
        this.correctAnswer = Character.toUpperCase(correctAnswer);
    }

    // ─── Getters ──────────────────────────────────────────────────────────────

    public int    getQuestionId()    { return questionId; }
    public String getStatement()     { return statement; }
    public String getOptionA()       { return optionA; }
    public String getOptionB()       { return optionB; }
    public String getOptionC()       { return optionC; }
    public String getOptionD()       { return optionD; }
    public char   getCorrectAnswer() { return correctAnswer; }

    // ─── Setters ──────────────────────────────────────────────────────────────

    public void setStatement(String statement)         { this.statement = statement; }
    public void setOptionA(String optionA)             { this.optionA = optionA; }
    public void setOptionB(String optionB)             { this.optionB = optionB; }
    public void setOptionC(String optionC)             { this.optionC = optionC; }
    public void setOptionD(String optionD)             { this.optionD = optionD; }
    public void setCorrectAnswer(char correctAnswer)   { this.correctAnswer = Character.toUpperCase(correctAnswer); }

    // ─── Validation Helper ────────────────────────────────────────────────────

    /**
     * Checks whether a given answer character matches the correct answer.
     *
     * @param answer The student's answer ('A', 'B', 'C', or 'D')
     * @return true if correct, false otherwise
     */
    public boolean isCorrect(char answer) {
        return Character.toUpperCase(answer) == this.correctAnswer;
    }

    // ─── File I/O Helpers ─────────────────────────────────────────────────────

    /**
     * Converts the question to a pipe-delimited string for file storage.
     * Format: id|statement|optionA|optionB|optionC|optionD|correctAnswer
     *
     * @return pipe-delimited string
     */
    public String toFileString() {
        return questionId + "|" + statement + "|"
                + optionA + "|" + optionB + "|"
                + optionC + "|" + optionD + "|"
                + correctAnswer;
    }

    /**
     * Static factory method that rebuilds a Question from a file line.
     *
     * @param line pipe-delimited line read from questions.txt
     * @return reconstructed Question, or null on parse error
     */
    public static Question fromFileString(String line) {
        try {
            String[] parts = line.split("\\|");
            int    id      = Integer.parseInt(parts[0].trim());
            String stmt    = parts[1].trim();
            String a       = parts[2].trim();
            String b       = parts[3].trim();
            String c       = parts[4].trim();
            String d       = parts[5].trim();
            char   correct = parts[6].trim().charAt(0);
            return new Question(id, stmt, a, b, c, d, correct);
        } catch (Exception e) {
            // Malformed line – skip
            return null;
        }
    }

    // ─── Display Helpers ──────────────────────────────────────────────────────

    /**
     * Prints the question in a clean exam format.
     *
     * @param number The display number (e.g., Q1, Q2 …)
     */
    public void displayForExam(int number) {
        System.out.println("\n  Q" + number + ". " + statement);
        System.out.println("     A) " + optionA);
        System.out.println("     B) " + optionB);
        System.out.println("     C) " + optionC);
        System.out.println("     D) " + optionD);
        System.out.print("  Your Answer (A/B/C/D): ");
    }

    /**
     * Compact one-line representation used in the admin question list view.
     */
    @Override
    public String toString() {
        return String.format(
                "ID: %-4d | Q: %-50s | Ans: %c",
                questionId,
                (statement.length() > 50 ? statement.substring(0, 47) + "..." : statement),
                correctAnswer
        );
    }
}