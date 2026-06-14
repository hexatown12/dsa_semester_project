import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.util.*;
import java.util.List;
import java.util.Timer;
import java.util.TimerTask;

/**
 * HEXATOWNGUI.java
 * ─────────────────────────────────────────────────────────────────────────────
 * ExamSphere AI – Full Java Swing GUI (AI Generator removed)
 *
 * Run alongside Student.java, Question.java, Result.java
 * Right-click HEXATOWNGUI.java → Run 'HEXATOWNGUI.main()'
 *
 * DSA Structures:
 *   1. ArrayList<Student>         – primary student list
 *   2. ArrayList<Question>        – primary question bank
 *   3. ArrayList<Result>          – persistent result list
 *   4. HashMap<Integer, Student>  – O(1) student lookup by ID
 *   5. Stack<Question>            – question history during exam
 *   6. Queue<Student>             – exam waiting queue
 *   7. PriorityQueue<Result>      – leaderboard (max-heap)
 * ─────────────────────────────────────────────────────────────────────────────
 */
public class HEXATOWNGUI {

    // =========================================================================
    //  CONSTANTS
    // =========================================================================

    private static final String ADMIN_USERNAME     = "admin";
    private static final String ADMIN_PASSWORD     = "admin123";
    private static final String STUDENTS_FILE      = "students.txt";
    private static final String QUESTIONS_FILE     = "questions.txt";
    private static final String RESULTS_FILE       = "results.txt";
    private static final int    QUESTIONS_PER_EXAM = 5;

    // =========================================================================
    //  COLOUR PALETTE
    // =========================================================================

    private static final Color CLR_BG         = new Color(15,  23,  42);   // dark navy
    private static final Color CLR_PANEL      = new Color(30,  41,  59);   // mid navy
    private static final Color CLR_CARD       = new Color(51,  65,  85);   // card bg
    private static final Color CLR_ACCENT     = new Color(99,  102, 241);  // indigo
    private static final Color CLR_ACCENT2    = new Color(139, 92,  246);  // violet
    private static final Color CLR_SUCCESS    = new Color(34,  197, 94);   // green
    private static final Color CLR_DANGER     = new Color(239, 68,  68);   // red
    private static final Color CLR_WARN       = new Color(251, 191, 36);   // amber
    private static final Color CLR_TEXT       = new Color(241, 245, 249);  // near-white
    private static final Color CLR_SUBTEXT    = new Color(148, 163, 184);  // slate
    private static final Color CLR_BORDER     = new Color(71,  85,  105);  // border

    // =========================================================================
    //  DSA STRUCTURES
    // =========================================================================

    // 1. ArrayList<Student>
    private static ArrayList<Student>          studentList   = new ArrayList<>();
    // 2. ArrayList<Question>
    private static ArrayList<Question>         questionList  = new ArrayList<>();
    // 3. ArrayList<Result>
    private static ArrayList<Result>           resultList    = new ArrayList<>();
    // 4. HashMap<Integer, Student>
    private static HashMap<Integer, Student>   studentMap    = new HashMap<>();
    // 5. Stack<Question>
    private static Stack<Question>             questionHistory = new Stack<>();
    // 6. Queue<Student>
    private static Queue<Student>              examQueue     = new LinkedList<>();
    // 7. PriorityQueue<Result>
    private static PriorityQueue<Result>       leaderboardPQ = new PriorityQueue<>();

    // =========================================================================
    //  ID COUNTERS
    // =========================================================================

    private static int nextStudentId  = 1001;
    private static int nextQuestionId = 1;

    // =========================================================================
    //  MAIN WINDOW FIELDS
    // =========================================================================

    private JFrame        mainFrame;
    private JPanel        rootPanel;      // CardLayout root
    private CardLayout    cardLayout;

    // Panel names for CardLayout
    private static final String CARD_LANDING       = "LANDING";
    private static final String CARD_ADMIN_LOGIN   = "ADMIN_LOGIN";
    private static final String CARD_STUDENT_LOGIN = "STUDENT_LOGIN";
    private static final String CARD_ADMIN_DASH    = "ADMIN_DASH";
    private static final String CARD_STUDENT_DASH  = "STUDENT_DASH";
    private static final String CARD_EXAM          = "EXAM";

    // Current logged-in student
    private Student currentStudent;

    // Exam state
    private List<Question> currentExamSet;
    private int            currentExamIndex;
    private int            currentExamScore;
    private JLabel         examQuestionLabel;
    private JRadioButton[] examOptions;
    private ButtonGroup    examGroup;
    private JLabel         examProgressLabel;
    private JPanel         examFeedbackPanel;
    private JLabel         examFeedbackLabel;
    private JButton        examNextBtn;

    // =========================================================================
    //  ENTRY POINT
    // =========================================================================

    public static void main(String[] args) {
        // Use system look & feel base then override colours
        try { UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName()); }
        catch (Exception ignored) {}

        // Init data
        initFiles();
        loadAllData();
        syncIdCounters();

        SwingUtilities.invokeLater(() -> new HEXATOWNGUI().buildAndShow());
    }

    // =========================================================================
    //  BUILD MAIN WINDOW
    // =========================================================================

    private void buildAndShow() {
        mainFrame = new JFrame("ExamSphere AI – Exam Management System");
        mainFrame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        mainFrame.setSize(1100, 720);
        mainFrame.setMinimumSize(new Dimension(900, 600));
        mainFrame.setLocationRelativeTo(null);

        cardLayout = new CardLayout();
        rootPanel  = new JPanel(cardLayout);
        rootPanel.setBackground(CLR_BG);

        // Build all screens
        rootPanel.add(buildLandingPanel(),      CARD_LANDING);
        rootPanel.add(buildAdminLoginPanel(),   CARD_ADMIN_LOGIN);
        rootPanel.add(buildStudentLoginPanel(), CARD_STUDENT_LOGIN);
        rootPanel.add(buildAdminDashboard(),    CARD_ADMIN_DASH);
        rootPanel.add(buildStudentDashboard(),  CARD_STUDENT_DASH);
        rootPanel.add(buildExamPanel(),         CARD_EXAM);

        mainFrame.setContentPane(rootPanel);
        mainFrame.setVisible(true);

        showCard(CARD_LANDING);
    }

    private void showCard(String name) {
        cardLayout.show(rootPanel, name);
    }

    // =========================================================================
    //  SCREEN 1 — LANDING PAGE
    // =========================================================================

    private JPanel buildLandingPanel() {
        JPanel panel = darkPanel(new BorderLayout());

        // ── Top brand bar ────────────────────────────────────────────────────
        JPanel topBar = darkPanel(new FlowLayout(FlowLayout.CENTER, 0, 30));
        topBar.setBackground(CLR_PANEL);
        topBar.setBorder(new MatteBorder(0, 0, 1, 0, CLR_BORDER));

        JLabel logo = new JLabel("⬡  ExamSphere AI");
        logo.setFont(new Font("SansSerif", Font.BOLD, 28));
        logo.setForeground(CLR_TEXT);
        topBar.add(logo);

        JLabel sub = new JLabel("   Intelligent Online Examination & Assessment System");
        sub.setFont(new Font("SansSerif", Font.PLAIN, 14));
        sub.setForeground(CLR_SUBTEXT);
        topBar.add(sub);
        panel.add(topBar, BorderLayout.NORTH);

        // ── Centre hero ──────────────────────────────────────────────────────
        JPanel centre = darkPanel(new GridBagLayout());
        GridBagConstraints gc = new GridBagConstraints();
        gc.insets = new Insets(12, 12, 12, 12);

        JLabel hero = new JLabel("Welcome Back");
        hero.setFont(new Font("SansSerif", Font.BOLD, 42));
        hero.setForeground(CLR_TEXT);
        gc.gridy = 0; gc.gridwidth = 2;
        centre.add(hero, gc);

        JLabel heroSub = new JLabel("Sign in to access your dashboard");
        heroSub.setFont(new Font("SansSerif", Font.PLAIN, 16));
        heroSub.setForeground(CLR_SUBTEXT);
        gc.gridy = 1;
        centre.add(heroSub, gc);

        // Cards row
        gc.gridy = 2; gc.gridwidth = 1; gc.insets = new Insets(40, 20, 10, 20);

        JPanel adminCard  = buildRoleCard("🔐", "Admin Portal",
                "Manage students, questions,\nresults and leaderboard",
                CLR_ACCENT, () -> showCard(CARD_ADMIN_LOGIN));

        JPanel stuCard    = buildRoleCard("🎓", "Student Portal",
                "Take exams, view results\nand check leaderboard",
                CLR_ACCENT2, () -> showCard(CARD_STUDENT_LOGIN));

        gc.gridx = 0; centre.add(adminCard, gc);
        gc.gridx = 1; centre.add(stuCard,   gc);

        panel.add(centre, BorderLayout.CENTER);

        // ── Footer ───────────────────────────────────────────────────────────
        JLabel footer = new JLabel("ExamSphere AI  •  DSA University Project",
                SwingConstants.CENTER);
        footer.setFont(new Font("SansSerif", Font.PLAIN, 12));
        footer.setForeground(CLR_SUBTEXT);
        footer.setBorder(new EmptyBorder(12, 0, 12, 0));
        panel.add(footer, BorderLayout.SOUTH);

        return panel;
    }

    /** Builds one of the two role selection cards on the landing page. */
    private JPanel buildRoleCard(String icon, String title, String desc,
                                 Color accent, Runnable onClick) {
        JPanel card = new JPanel(new GridBagLayout());
        card.setBackground(CLR_CARD);
        card.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(accent, 2, true),
                new EmptyBorder(30, 40, 30, 40)));
        card.setPreferredSize(new Dimension(280, 220));
        card.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(6, 0, 6, 0);

        JLabel iconLbl = new JLabel(icon);
        iconLbl.setFont(new Font("SansSerif", Font.PLAIN, 40));
        g.gridy = 0; card.add(iconLbl, g);

        JLabel titleLbl = new JLabel(title);
        titleLbl.setFont(new Font("SansSerif", Font.BOLD, 18));
        titleLbl.setForeground(CLR_TEXT);
        g.gridy = 1; card.add(titleLbl, g);

        for (String line : desc.split("\n")) {
            JLabel l = new JLabel(line, SwingConstants.CENTER);
            l.setFont(new Font("SansSerif", Font.PLAIN, 13));
            l.setForeground(CLR_SUBTEXT);
            g.gridy++;
            card.add(l, g);
        }

        JButton btn = accentButton("Enter", accent);
        g.gridy++; g.insets = new Insets(16, 0, 0, 0);
        card.add(btn, g);

        btn.addActionListener(e -> onClick.run());
        card.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) { onClick.run(); }
            public void mouseEntered(MouseEvent e) { card.setBackground(CLR_PANEL); }
            public void mouseExited(MouseEvent e)  { card.setBackground(CLR_CARD);  }
        });
        return card;
    }

    // =========================================================================
    //  SCREEN 2 — ADMIN LOGIN
    // =========================================================================

    private JPanel buildAdminLoginPanel() {
        JPanel panel = darkPanel(new GridBagLayout());
        JPanel card  = buildLoginCard("🔐  Admin Login", "",
                CLR_ACCENT, (user, pass) -> {
                    if (user.equals(ADMIN_USERNAME) && pass.equals(ADMIN_PASSWORD)) {
                        refreshAdminDashboard();
                        showCard(CARD_ADMIN_DASH);
                    } else {
                        showError("Invalid admin credentials.");
                    }
                },
                () -> showCard(CARD_LANDING));
        panel.add(card);
        return panel;
    }

    // =========================================================================
    //  SCREEN 3 — STUDENT LOGIN
    // =========================================================================

    private JPanel buildStudentLoginPanel() {
        JPanel panel = darkPanel(new GridBagLayout());
        JPanel card  = buildLoginCard("🎓  Student Login", "Enter your username & password",
                CLR_ACCENT2, (user, pass) -> {
                    Student s = findStudentByCredentials(user, pass);
                    if (s != null) {
                        currentStudent = s;
                        refreshStudentDashboard();
                        showCard(CARD_STUDENT_DASH);
                    } else {
                        showError("Invalid student credentials.");
                    }
                },
                () -> showCard(CARD_LANDING));
        panel.add(card);
        return panel;
    }

    /** Generic login card shared by admin and student login screens. */
    private JPanel buildLoginCard(String title, String hint, Color accent,
                                  java.util.function.BiConsumer<String,String> onLogin,
                                  Runnable onBack) {
        JPanel card = new JPanel(new GridBagLayout());
        card.setBackground(CLR_PANEL);
        card.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(accent, 2, true),
                new EmptyBorder(40, 50, 40, 50)));
        card.setPreferredSize(new Dimension(420, 380));

        GridBagConstraints g = new GridBagConstraints();
        g.fill = GridBagConstraints.HORIZONTAL;
        g.insets = new Insets(8, 0, 8, 0);

        JLabel titleLbl = new JLabel(title);
        titleLbl.setFont(new Font("SansSerif", Font.BOLD, 22));
        titleLbl.setForeground(CLR_TEXT);
        g.gridy = 0; card.add(titleLbl, g);

        JLabel hintLbl = new JLabel(hint);
        hintLbl.setFont(new Font("SansSerif", Font.PLAIN, 13));
        hintLbl.setForeground(CLR_SUBTEXT);
        g.gridy = 1; card.add(hintLbl, g);

        // separator
        JSeparator sep = new JSeparator();
        sep.setForeground(CLR_BORDER);
        g.gridy = 2; g.insets = new Insets(4, 0, 16, 0);
        card.add(sep, g);
        g.insets = new Insets(8, 0, 8, 0);

        g.gridy = 3; card.add(fieldLabel("Username"), g);
        JTextField userField = styledField();
        g.gridy = 4; card.add(userField, g);

        g.gridy = 5; card.add(fieldLabel("Password"), g);
        JPasswordField passField = new JPasswordField();
        styleTextField(passField);
        g.gridy = 6; card.add(passField, g);

        JButton loginBtn = accentButton("Sign In", accent);
        g.gridy = 7; g.insets = new Insets(22, 0, 8, 0);
        card.add(loginBtn, g);
        g.insets = new Insets(4, 0, 0, 0);

        JButton backBtn = ghostButton("← Back to Home");
        g.gridy = 8; card.add(backBtn, g);

        // Actions
        ActionListener doLogin = e -> {
            String u = userField.getText().trim();
            String p = new String(passField.getPassword()).trim();
            if (u.isEmpty() || p.isEmpty()) { showError("Please fill in all fields."); return; }
            onLogin.accept(u, p);
        };
        loginBtn.addActionListener(doLogin);
        passField.addActionListener(doLogin);
        backBtn.addActionListener(e -> { userField.setText(""); passField.setText(""); onBack.run(); });

        return card;
    }

    // =========================================================================
    //  SCREEN 4 — ADMIN DASHBOARD (tabbed)
    // =========================================================================

    // Table models — kept as fields so we can refresh them
    private DefaultTableModel studentTableModel;
    private DefaultTableModel questionTableModel;
    private DefaultTableModel resultTableModel;
    private DefaultTableModel leaderboardTableModel;

    private JPanel buildAdminDashboard() {
        JPanel panel = darkPanel(new BorderLayout());

        // ── Top bar ──────────────────────────────────────────────────────────
        panel.add(buildTopBar("Admin Dashboard", "🔐  Administrator", CLR_ACCENT,
                () -> showCard(CARD_LANDING)), BorderLayout.NORTH);

        // ── Tabbed pane ──────────────────────────────────────────────────────
        JTabbedPane tabs = new JTabbedPane();
        tabs.setBackground(CLR_BG);
        tabs.setForeground(CLR_TEXT);
        tabs.setFont(new Font("SansSerif", Font.BOLD, 13));

        tabs.addTab("👥  Students",   buildStudentsTab());
        tabs.addTab("❓  Questions",  buildQuestionsTab());
        tabs.addTab("📊  Results",    buildResultsTab());
        tabs.addTab("🏆  Leaderboard", buildLeaderboardTab());

        // Style tabs
        UIManager.put("TabbedPane.selected",    CLR_PANEL);
        UIManager.put("TabbedPane.background",  CLR_BG);
        UIManager.put("TabbedPane.foreground",  CLR_TEXT);

        panel.add(tabs, BorderLayout.CENTER);
        return panel;
    }

    /** Refreshes all table data — call after any data change. */
    private void refreshAdminDashboard() {
        refreshStudentTable();
        refreshQuestionTable();
        refreshResultTable();
        refreshLeaderboardTable();
    }

    // ── Students Tab ──────────────────────────────────────────────────────────

    private JPanel buildStudentsTab() {
        JPanel panel = darkPanel(new BorderLayout(0, 10));
        panel.setBorder(new EmptyBorder(16, 16, 16, 16));

        // ── Top action bar ────────────────────────────────────────────────────
        JPanel actions = darkPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));

        JTextField searchField = styledField();
        searchField.setPreferredSize(new Dimension(200, 35));
        searchField.putClientProperty("placeholder", "Search students...");

        JButton searchBtn = accentButton("🔍 Search", CLR_ACCENT);
        JButton addBtn    = accentButton("➕ Add Student", CLR_SUCCESS);
        JButton delBtn    = accentButton("🗑 Delete", CLR_DANGER);
        JButton refreshBtn = ghostButton("↻ Refresh");

        actions.add(new JLabel("  ")); // spacer
        actions.add(searchField);
        actions.add(searchBtn);
        actions.add(Box.createHorizontalStrut(20));
        actions.add(addBtn);
        actions.add(delBtn);
        actions.add(refreshBtn);
        panel.add(actions, BorderLayout.NORTH);

        // ── Table ──────────────────────────────────────────────────────────────
        String[] cols = {"ID", "Name", "Username", "Exam Taken", "Marks", "Total", "Grade"};
        studentTableModel = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable table = styledTable(studentTableModel);
        JScrollPane tableScroll = new JScrollPane(table);
        panel.add(tableScroll, BorderLayout.CENTER);
        styleScrollPane(tableScroll);

        // ── Actions ────────────────────────────────────────────────────────────
        addBtn.addActionListener(e -> showAddStudentDialog());

        delBtn.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row < 0) { showError("Select a student row first."); return; }
            int id = (int) studentTableModel.getValueAt(row, 0);
            if (confirmDialog("Delete student ID " + id + "?")) {
                deleteStudentById(id);
                refreshStudentTable();
                refreshResultTable();
                refreshLeaderboardTable();
                showSuccess("Student deleted.");
            }
        });

        searchBtn.addActionListener(e -> {
            String q = searchField.getText().trim().toLowerCase();
            filterStudentTable(q);
        });
        searchField.addActionListener(e -> searchBtn.doClick());

        refreshBtn.addActionListener(e -> { searchField.setText(""); refreshStudentTable(); });

        return panel;
    }

    private void showAddStudentDialog() {
        JDialog dlg = styledDialog(mainFrame, "Add New Student", 400, 320);
        JPanel  form = darkPanel(new GridBagLayout());
        form.setBorder(new EmptyBorder(20, 30, 20, 30));
        GridBagConstraints g = new GridBagConstraints();
        g.fill = GridBagConstraints.HORIZONTAL; g.insets = new Insets(6, 0, 6, 0);

        JTextField nameField = styledField();
        JTextField userField = styledField();
        JPasswordField passField = new JPasswordField(); styleTextField(passField);

        g.gridy = 0; form.add(fieldLabel("Full Name"), g);
        g.gridy = 1; form.add(nameField, g);
        g.gridy = 2; form.add(fieldLabel("Username"), g);
        g.gridy = 3; form.add(userField, g);
        g.gridy = 4; form.add(fieldLabel("Password"), g);
        g.gridy = 5; form.add(passField, g);

        JButton save = accentButton("Save Student", CLR_SUCCESS);
        g.gridy = 6; g.insets = new Insets(20, 0, 0, 0);
        form.add(save, g);

        save.addActionListener(e -> {
            String name = nameField.getText().trim();
            String user = userField.getText().trim();
            String pass = new String(passField.getPassword()).trim();
            if (name.isEmpty() || user.isEmpty() || pass.isEmpty()) {
                showError("All fields are required."); return;
            }
            if (isUsernameExists(user)) {
                showError("Username already taken."); return;
            }
            Student s = new Student(nextStudentId++, name, user, pass);
            studentList.add(s);
            studentMap.put(s.getStudentId(), s);
            examQueue.offer(s);
            saveStudents();
            refreshStudentTable();
            dlg.dispose();
            showSuccess("Student added! ID: " + s.getStudentId());
        });

        dlg.add(form);
        dlg.setVisible(true);
    }

    private void refreshStudentTable() {
        studentTableModel.setRowCount(0);
        for (Student s : studentList) {
            studentTableModel.addRow(new Object[]{
                    s.getStudentId(), s.getName(), s.getUsername(),
                    s.isExamTaken() ? "Yes" : "No",
                    s.getMarksObtained(), s.getTotalMarks(), s.getGrade()
            });
        }
    }

    private void filterStudentTable(String query) {
        studentTableModel.setRowCount(0);
        for (Student s : studentList) {
            if (s.getName().toLowerCase().contains(query)
                    || s.getUsername().toLowerCase().contains(query)
                    || String.valueOf(s.getStudentId()).contains(query)) {
                studentTableModel.addRow(new Object[]{
                        s.getStudentId(), s.getName(), s.getUsername(),
                        s.isExamTaken() ? "Yes" : "No",
                        s.getMarksObtained(), s.getTotalMarks(), s.getGrade()
                });
            }
        }
    }

    // ── Questions Tab ─────────────────────────────────────────────────────────

    private JPanel buildQuestionsTab() {
        JPanel panel = darkPanel(new BorderLayout(0, 10));
        panel.setBorder(new EmptyBorder(16, 16, 16, 16));

        JPanel actions = darkPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        JButton addBtn = accentButton("➕ Add Question", CLR_SUCCESS);
        JButton delBtn = accentButton("🗑 Delete", CLR_DANGER);
        JButton refBtn = ghostButton("↻ Refresh");
        actions.add(new JLabel("  "));
        actions.add(addBtn); actions.add(delBtn); actions.add(refBtn);
        panel.add(actions, BorderLayout.NORTH);

        String[] cols = {"ID", "Question", "A", "B", "C", "D", "Answer"};
        questionTableModel = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable table = styledTable(questionTableModel);
        // Wider question column
        table.getColumnModel().getColumn(1).setPreferredWidth(300);
        JScrollPane tableScroll = new JScrollPane(table);
        panel.add(tableScroll, BorderLayout.CENTER);
        styleScrollPane(tableScroll);

        addBtn.addActionListener(e -> showAddQuestionDialog());
        delBtn.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row < 0) { showError("Select a question first."); return; }
            int id = (int) questionTableModel.getValueAt(row, 0);
            if (confirmDialog("Delete question ID " + id + "?")) {
                questionList.removeIf(q -> q.getQuestionId() == id);
                saveQuestions();
                refreshQuestionTable();
                showSuccess("Question deleted.");
            }
        });
        refBtn.addActionListener(e -> refreshQuestionTable());

        return panel;
    }

    private void showAddQuestionDialog() {
        JDialog dlg = styledDialog(mainFrame, "Add New Question", 520, 480);
        JPanel form = darkPanel(new GridBagLayout());
        form.setBorder(new EmptyBorder(20, 30, 20, 30));
        GridBagConstraints g = new GridBagConstraints();
        g.fill = GridBagConstraints.HORIZONTAL; g.insets = new Insets(5, 0, 5, 0);

        JTextArea stmtArea = new JTextArea(3, 30);
        stmtArea.setLineWrap(true); stmtArea.setWrapStyleWord(true);
        stmtArea.setBackground(CLR_CARD); stmtArea.setForeground(CLR_TEXT);
        stmtArea.setCaretColor(CLR_TEXT); stmtArea.setFont(new Font("SansSerif", Font.PLAIN, 13));
        JScrollPane stmtScroll = new JScrollPane(stmtArea);
        stmtScroll.setBorder(new LineBorder(CLR_BORDER));

        JTextField fA = styledField(), fB = styledField(), fC = styledField(), fD = styledField();

        String[] ansChoices = {"A", "B", "C", "D"};
        JComboBox<String> ansCombo = new JComboBox<>(ansChoices);
        ansCombo.setBackground(CLR_CARD); ansCombo.setForeground(CLR_TEXT);
        ansCombo.setFont(new Font("SansSerif", Font.BOLD, 13));

        g.gridy = 0; form.add(fieldLabel("Question Statement"), g);
        g.gridy = 1; form.add(stmtScroll, g);
        g.gridy = 2; form.add(fieldLabel("Option A"), g);
        g.gridy = 3; form.add(fA, g);
        g.gridy = 4; form.add(fieldLabel("Option B"), g);
        g.gridy = 5; form.add(fB, g);
        g.gridy = 6; form.add(fieldLabel("Option C"), g);
        g.gridy = 7; form.add(fC, g);
        g.gridy = 8; form.add(fieldLabel("Option D"), g);
        g.gridy = 9; form.add(fD, g);
        g.gridy = 10; form.add(fieldLabel("Correct Answer"), g);
        g.gridy = 11; form.add(ansCombo, g);

        JButton save = accentButton("Save Question", CLR_SUCCESS);
        g.gridy = 12; g.insets = new Insets(18, 0, 0, 0);
        form.add(save, g);

        save.addActionListener(e -> {
            String stmt = stmtArea.getText().trim();
            String a = fA.getText().trim(), b = fB.getText().trim();
            String c = fC.getText().trim(), d = fD.getText().trim();
            if (stmt.isEmpty() || a.isEmpty() || b.isEmpty() || c.isEmpty() || d.isEmpty()) {
                showError("All fields required."); return;
            }
            char ans = ((String) ansCombo.getSelectedItem()).charAt(0);
            Question q = new Question(nextQuestionId++, stmt, a, b, c, d, ans);
            questionList.add(q);
            saveQuestions();
            refreshQuestionTable();
            dlg.dispose();
            showSuccess("Question added! ID: " + q.getQuestionId());
        });

        dlg.add(new JScrollPane(form));
        dlg.setVisible(true);
    }

    private void refreshQuestionTable() {
        questionTableModel.setRowCount(0);
        for (Question q : questionList) {
            String stmt = q.getStatement();
            if (stmt.length() > 60) stmt = stmt.substring(0, 57) + "...";
            questionTableModel.addRow(new Object[]{
                    q.getQuestionId(), stmt,
                    q.getOptionA(), q.getOptionB(), q.getOptionC(), q.getOptionD(),
                    q.getCorrectAnswer()
            });
        }
    }

    // ── Results Tab ──────────────────────────────────────────────────────────

    private JPanel buildResultsTab() {
        JPanel panel = darkPanel(new BorderLayout(0, 10));
        panel.setBorder(new EmptyBorder(16, 16, 16, 16));

        JPanel top = darkPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        JButton refBtn = ghostButton("↻ Refresh");
        top.add(new JLabel("  ")); top.add(refBtn);
        panel.add(top, BorderLayout.NORTH);

        String[] cols = {"Student ID", "Name", "Username", "Marks", "Total", "Percentage", "Grade"};
        resultTableModel = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable table = styledTable(resultTableModel);
        JScrollPane tableScroll = new JScrollPane(table);
        panel.add(tableScroll, BorderLayout.CENTER);
        styleScrollPane(tableScroll);

        refBtn.addActionListener(e -> refreshResultTable());
        return panel;
    }

    private void refreshResultTable() {
        resultTableModel.setRowCount(0);
        for (Result r : resultList) {
            resultTableModel.addRow(new Object[]{
                    r.getStudentId(), r.getStudentName(), r.getUsername(),
                    r.getMarksObtained(), r.getTotalMarks(),
                    String.format("%.1f%%", r.getPercentage()), r.getGrade()
            });
        }
    }

    // ── Leaderboard Tab ───────────────────────────────────────────────────────

    private JPanel buildLeaderboardTab() {
        JPanel panel = darkPanel(new BorderLayout(0, 10));
        panel.setBorder(new EmptyBorder(16, 16, 16, 16));

        JPanel top = darkPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        JButton refBtn = ghostButton("↻ Refresh");
        top.add(new JLabel("  ")); top.add(refBtn);
        panel.add(top, BorderLayout.NORTH);

        String[] cols = {"Rank", "Name", "Username", "Marks", "Total", "Percentage", "Grade"};
        leaderboardTableModel = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable table = styledTable(leaderboardTableModel);
        JScrollPane tableScroll = new JScrollPane(table);
        panel.add(tableScroll, BorderLayout.CENTER);
        styleScrollPane(tableScroll);

        refBtn.addActionListener(e -> refreshLeaderboardTable());
        return panel;
    }

    private void refreshLeaderboardTable() {
        leaderboardTableModel.setRowCount(0);
        // Drain a copy of PriorityQueue (DSA #7) in sorted order
        PriorityQueue<Result> pqCopy = new PriorityQueue<>(leaderboardPQ);
        int rank = 1;
        while (!pqCopy.isEmpty()) {
            Result r = pqCopy.poll();
            leaderboardTableModel.addRow(new Object[]{
                    rank++, r.getStudentName(), r.getUsername(),
                    r.getMarksObtained(), r.getTotalMarks(),
                    String.format("%.1f%%", r.getPercentage()), r.getGrade()
            });
        }
    }

    // =========================================================================
    //  SCREEN 5 — STUDENT DASHBOARD (tabbed)
    // =========================================================================

    private DefaultTableModel myResultModel;
    private DefaultTableModel stuLeaderboardModel;

    private JPanel buildStudentDashboard() {
        JPanel panel = darkPanel(new BorderLayout());

        panel.add(buildTopBar("Student Dashboard", "🎓  Student Portal", CLR_ACCENT2,
                () -> { currentStudent = null; showCard(CARD_LANDING); }), BorderLayout.NORTH);

        JTabbedPane tabs = new JTabbedPane();
        tabs.setBackground(CLR_BG);
        tabs.setForeground(CLR_TEXT);
        tabs.setFont(new Font("SansSerif", Font.BOLD, 13));

        tabs.addTab("🏠  Home",       buildStudentHomeTab());
        tabs.addTab("📊  My Result",  buildMyResultTab());
        tabs.addTab("🏆  Leaderboard", buildStuLeaderboardTab());

        panel.add(tabs, BorderLayout.CENTER);
        return panel;
    }

    private void refreshStudentDashboard() {
        refreshMyResult();
        refreshStuLeaderboard();
    }

    private JPanel buildStudentHomeTab() {
        JPanel panel = darkPanel(new GridBagLayout());
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(12, 12, 12, 12);

        JLabel welcome = new JLabel("Ready to take your exam?");
        welcome.setFont(new Font("SansSerif", Font.BOLD, 28));
        welcome.setForeground(CLR_TEXT);
        g.gridy = 0; g.gridwidth = 1;
        panel.add(welcome, g);

        JLabel info = new JLabel("The exam has " + QUESTIONS_PER_EXAM
                + " random questions. You can only attempt it once.");
        info.setFont(new Font("SansSerif", Font.PLAIN, 14));
        info.setForeground(CLR_SUBTEXT);
        g.gridy = 1;
        panel.add(info, g);

        JButton startBtn = accentButton("▶  Start Exam", CLR_ACCENT2);
        startBtn.setFont(new Font("SansSerif", Font.BOLD, 16));
        startBtn.setPreferredSize(new Dimension(200, 50));
        g.gridy = 2; g.insets = new Insets(30, 12, 12, 12);
        panel.add(startBtn, g);

        startBtn.addActionListener(e -> {
            if (currentStudent == null) return;
            if (currentStudent.isExamTaken()) {
                showError("You have already taken the exam.\nCheck 'My Result' tab.");
                return;
            }
            if (questionList.size() < 1) {
                showError("No questions available yet. Contact admin.");
                return;
            }
            if (!confirmDialog("Start the exam now?\nYou can only attempt it once.")) return;
            launchExam(currentStudent);
        });

        return panel;
    }

    private JPanel buildMyResultTab() {
        JPanel panel = darkPanel(new BorderLayout(0, 10));
        panel.setBorder(new EmptyBorder(16, 16, 16, 16));

        String[] cols = {"Marks", "Total", "Percentage", "Grade"};
        myResultModel = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable table = styledTable(myResultModel);
        JScrollPane tableScroll = new JScrollPane(table);
        panel.add(tableScroll, BorderLayout.CENTER);
        styleScrollPane(tableScroll);

        JButton refBtn = ghostButton("↻ Refresh");
        refBtn.addActionListener(e -> refreshMyResult());
        JPanel top = darkPanel(new FlowLayout(FlowLayout.LEFT));
        top.add(new JLabel("  ")); top.add(refBtn);
        panel.add(top, BorderLayout.NORTH);

        return panel;
    }

    private void refreshMyResult() {
        if (myResultModel == null || currentStudent == null) return;
        myResultModel.setRowCount(0);
        if (!currentStudent.isExamTaken()) return;
        myResultModel.addRow(new Object[]{
                currentStudent.getMarksObtained(), currentStudent.getTotalMarks(),
                String.format("%.1f%%", currentStudent.getPercentage()), currentStudent.getGrade()
        });
    }

    private JPanel buildStuLeaderboardTab() {
        JPanel panel = darkPanel(new BorderLayout(0, 10));
        panel.setBorder(new EmptyBorder(16, 16, 16, 16));

        JPanel top = darkPanel(new FlowLayout(FlowLayout.LEFT));
        JButton refBtn = ghostButton("↻ Refresh");
        refBtn.addActionListener(e -> refreshStuLeaderboard());
        top.add(new JLabel("  ")); top.add(refBtn);
        panel.add(top, BorderLayout.NORTH);

        String[] cols = {"Rank", "Name", "Marks", "Total", "Percentage", "Grade"};
        stuLeaderboardModel = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable table = styledTable(stuLeaderboardModel);
        JScrollPane tableScroll = new JScrollPane(table);
        panel.add(tableScroll, BorderLayout.CENTER);
        styleScrollPane(tableScroll);

        return panel;
    }

    private void refreshStuLeaderboard() {
        if (stuLeaderboardModel == null) return;
        stuLeaderboardModel.setRowCount(0);
        PriorityQueue<Result> copy = new PriorityQueue<>(leaderboardPQ);
        int rank = 1;
        while (!copy.isEmpty()) {
            Result r = copy.poll();
            stuLeaderboardModel.addRow(new Object[]{
                    rank++, r.getStudentName(), r.getMarksObtained(), r.getTotalMarks(),
                    String.format("%.1f%%", r.getPercentage()), r.getGrade()
            });
        }
    }

    // =========================================================================
    //  SCREEN 6 — EXAM PANEL
    // =========================================================================

    private JPanel buildExamPanel() {
        JPanel panel = darkPanel(new BorderLayout(0, 0));

        // ── Header ────────────────────────────────────────────────────────────
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(CLR_PANEL);
        header.setBorder(BorderFactory.createCompoundBorder(
                new MatteBorder(0, 0, 1, 0, CLR_BORDER),
                new EmptyBorder(16, 24, 16, 24)));

        JLabel title = new JLabel("📝  ExamSphere AI — Live Exam");
        title.setFont(new Font("SansSerif", Font.BOLD, 18));
        title.setForeground(CLR_TEXT);

        examProgressLabel = new JLabel("Question 0 of 0");
        examProgressLabel.setFont(new Font("SansSerif", Font.PLAIN, 14));
        examProgressLabel.setForeground(CLR_SUBTEXT);
        examProgressLabel.setHorizontalAlignment(SwingConstants.RIGHT);

        header.add(title,             BorderLayout.WEST);
        header.add(examProgressLabel, BorderLayout.EAST);
        panel.add(header, BorderLayout.NORTH);

        // ── Question area ────────────────────────────────────────────────────
        JPanel qArea = darkPanel(new GridBagLayout());
        qArea.setBorder(new EmptyBorder(30, 60, 20, 60));
        GridBagConstraints g = new GridBagConstraints();
        g.fill = GridBagConstraints.HORIZONTAL; g.weightx = 1;
        g.insets = new Insets(8, 0, 8, 0);

        examQuestionLabel = new JLabel("<html>Question text here</html>");
        examQuestionLabel.setFont(new Font("SansSerif", Font.BOLD, 16));
        examQuestionLabel.setForeground(CLR_TEXT);
        examQuestionLabel.setPreferredSize(new Dimension(700, 80));
        g.gridy = 0; qArea.add(examQuestionLabel, g);

        examGroup   = new ButtonGroup();
        examOptions = new JRadioButton[4];
        String[] optLabels = {"A", "B", "C", "D"};
        for (int i = 0; i < 4; i++) {
            examOptions[i] = new JRadioButton();
            styleRadioButton(examOptions[i], optLabels[i]);
            examGroup.add(examOptions[i]);
            g.gridy = i + 1;
            qArea.add(examOptions[i], g);
        }

        // Feedback panel (shown after answering)
        examFeedbackPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        examFeedbackPanel.setBackground(CLR_BG);
        examFeedbackLabel = new JLabel("");
        examFeedbackLabel.setFont(new Font("SansSerif", Font.BOLD, 14));
        examFeedbackPanel.add(examFeedbackLabel);
        examFeedbackPanel.setVisible(false);
        g.gridy = 5; qArea.add(examFeedbackPanel, g);

        examNextBtn = accentButton("Next Question →", CLR_ACCENT);
        examNextBtn.setPreferredSize(new Dimension(200, 44));
        g.gridy = 6; g.insets = new Insets(24, 0, 0, 0);
        qArea.add(examNextBtn, g);

        panel.add(qArea, BorderLayout.CENTER);

        // ── Next button listener ──────────────────────────────────────────────
        examNextBtn.addActionListener(e -> handleExamNext());

        return panel;
    }

    private void launchExam(Student student) {
        // Prepare exam set using shuffled ArrayList slice
        List<Question> shuffled = new ArrayList<>(questionList);
        Collections.shuffle(shuffled);
        currentExamSet   = new ArrayList<>(shuffled.subList(0, Math.min(QUESTIONS_PER_EXAM, shuffled.size())));
        currentExamIndex = 0;
        currentExamScore = 0;
        questionHistory.clear();

        showCard(CARD_EXAM);
        loadExamQuestion();
    }

    private void loadExamQuestion() {
        if (currentExamIndex >= currentExamSet.size()) {
            finishExam();
            return;
        }
        Question q = currentExamSet.get(currentExamIndex);
        examProgressLabel.setText("Question " + (currentExamIndex + 1)
                + " of " + currentExamSet.size());
        examQuestionLabel.setText("<html>" + q.getStatement() + "</html>");

        String[] opts = {q.getOptionA(), q.getOptionB(), q.getOptionC(), q.getOptionD()};
        String[] labels = {"A", "B", "C", "D"};
        for (int i = 0; i < 4; i++) {
            examOptions[i].setText("<html><b>" + labels[i] + "</b>  " + opts[i] + "</html>");
            examOptions[i].setSelected(false);
            examOptions[i].setEnabled(true);
        }

        examFeedbackPanel.setVisible(false);
        examNextBtn.setText(currentExamIndex == currentExamSet.size() - 1
                ? "Finish Exam ✔" : "Next Question →");
        examNextBtn.setEnabled(true);
    }

    private void handleExamNext() {
        // Check an option is selected
        boolean selected = false;
        int     chosen   = -1;
        for (int i = 0; i < 4; i++) {
            if (examOptions[i].isSelected()) { selected = true; chosen = i; break; }
        }
        if (!selected) { showError("Please select an answer before continuing."); return; }

        Question q = currentExamSet.get(currentExamIndex);
        char userAns = (char) ('A' + chosen);
        boolean correct = q.isCorrect(userAns);

        if (correct) {
            currentExamScore++;
            examFeedbackLabel.setText("  ✔  Correct!");
            examFeedbackLabel.setForeground(CLR_SUCCESS);
        } else {
            examFeedbackLabel.setText("  ✘  Wrong! Correct answer: " + q.getCorrectAnswer());
            examFeedbackLabel.setForeground(CLR_DANGER);
        }
        examFeedbackPanel.setVisible(true);

        // Push to Stack (DSA #5)
        questionHistory.push(q);

        // Disable options after answering
        for (JRadioButton rb : examOptions) rb.setEnabled(false);
        examNextBtn.setEnabled(false);

        // Advance
        currentExamIndex++;

        // Delay then move to next question / finish using a Swing Timer
        javax.swing.Timer t = new javax.swing.Timer(1200, ev -> loadExamQuestion());
        t.setRepeats(false);
        t.start();
    }

    private void finishExam() {
        int total = currentExamSet.size();

        // Update student
        currentStudent.setMarksObtained(currentExamScore);
        currentStudent.setTotalMarks(total);
        currentStudent.setExamTaken(true);
        saveStudents();

        // Create Result
        Result result = new Result(currentStudent.getStudentId(), currentStudent.getName(),
                currentStudent.getUsername(), currentExamScore, total);

        // 3. Add to ArrayList<Result>
        resultList.add(result);
        // 7. Add to PriorityQueue<Result>
        leaderboardPQ.offer(result);
        saveResults();

        // Show result dialog
        showResultDialog(result);

        // Back to student dashboard
        refreshStudentDashboard();
        showCard(CARD_STUDENT_DASH);
    }

    private void showResultDialog(Result r) {
        JDialog dlg = styledDialog(mainFrame, "Exam Result", 420, 380);
        JPanel panel = darkPanel(new GridBagLayout());
        panel.setBorder(new EmptyBorder(30, 40, 30, 40));
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(8, 0, 8, 0);
        g.fill   = GridBagConstraints.HORIZONTAL;

        Color gradeColor = r.getGrade().equals("F") ? CLR_DANGER
                : r.getGrade().equals("A+") || r.getGrade().equals("A") ? CLR_SUCCESS
                : CLR_WARN;

        JLabel gradeLabel = new JLabel(r.getGrade(), SwingConstants.CENTER);
        gradeLabel.setFont(new Font("SansSerif", Font.BOLD, 64));
        gradeLabel.setForeground(gradeColor);
        g.gridy = 0; panel.add(gradeLabel, g);

        addResultRow(panel, g, 1, "Student",    r.getStudentName());
        addResultRow(panel, g, 2, "Marks",      r.getMarksObtained() + " / " + r.getTotalMarks());
        addResultRow(panel, g, 3, "Percentage", String.format("%.1f%%", r.getPercentage()));
        addResultRow(panel, g, 4, "Grade",      r.getGrade());

        JButton ok = accentButton("Close", CLR_ACCENT);
        g.gridy = 5; g.insets = new Insets(24, 0, 0, 0);
        panel.add(ok, g);
        ok.addActionListener(e -> dlg.dispose());

        dlg.add(panel);
        dlg.setVisible(true);
    }

    private void addResultRow(JPanel p, GridBagConstraints g, int row, String label, String val) {
        JPanel row2 = darkPanel(new BorderLayout());
        JLabel lbl = new JLabel(label + ":");
        lbl.setForeground(CLR_SUBTEXT);
        lbl.setFont(new Font("SansSerif", Font.PLAIN, 13));
        JLabel v = new JLabel(val);
        v.setForeground(CLR_TEXT);
        v.setFont(new Font("SansSerif", Font.BOLD, 14));
        row2.add(lbl, BorderLayout.WEST);
        row2.add(v,   BorderLayout.EAST);
        g.gridy = row;
        p.add(row2, g);
    }

    // =========================================================================
    //  SHARED UI HELPERS
    // =========================================================================

    /** Dark background panel with any LayoutManager. */
    private JPanel darkPanel(LayoutManager lm) {
        JPanel p = new JPanel(lm);
        p.setBackground(CLR_BG);
        return p;
    }

    /** Styled top navigation bar shared across dashboards. */
    private JPanel buildTopBar(String title, String roleLabel, Color accent, Runnable onLogout) {
        JPanel bar = new JPanel(new BorderLayout());
        bar.setBackground(CLR_PANEL);
        bar.setBorder(BorderFactory.createCompoundBorder(
                new MatteBorder(0, 0, 1, 0, CLR_BORDER),
                new EmptyBorder(12, 20, 12, 20)));

        JLabel titleLbl = new JLabel("⬡  ExamSphere AI  •  " + title);
        titleLbl.setFont(new Font("SansSerif", Font.BOLD, 16));
        titleLbl.setForeground(CLR_TEXT);

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 0));
        right.setBackground(CLR_PANEL);
        JLabel role = new JLabel(roleLabel);
        role.setForeground(accent);
        role.setFont(new Font("SansSerif", Font.BOLD, 13));
        JButton logoutBtn = ghostButton("Logout");
        logoutBtn.addActionListener(e -> {
            if (confirmDialog("Log out?")) onLogout.run();
        });
        right.add(role);
        right.add(logoutBtn);

        bar.add(titleLbl, BorderLayout.WEST);
        bar.add(right,    BorderLayout.EAST);
        return bar;
    }

    /** Creates an accent-coloured button. */
    private JButton accentButton(String text, Color bg) {
        JButton btn = new JButton(text);
        btn.setBackground(bg);
        btn.setForeground(Color.WHITE);
        btn.setFont(new Font("SansSerif", Font.BOLD, 13));
        btn.setBorder(new EmptyBorder(8, 18, 8, 18));
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.addMouseListener(new MouseAdapter() {
            Color orig = bg;
            public void mouseEntered(MouseEvent e) { btn.setBackground(orig.brighter()); }
            public void mouseExited(MouseEvent e)  { btn.setBackground(orig); }
        });
        return btn;
    }

    /** Creates a ghost (outline-style) button. */
    private JButton ghostButton(String text) {
        JButton btn = new JButton(text);
        btn.setBackground(CLR_CARD);
        btn.setForeground(CLR_SUBTEXT);
        btn.setFont(new Font("SansSerif", Font.PLAIN, 13));
        btn.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(CLR_BORDER, 1, true),
                new EmptyBorder(6, 14, 6, 14)));
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return btn;
    }

    /** Creates a styled dark text field. */
    private JTextField styledField() {
        JTextField f = new JTextField();
        styleTextField(f);
        return f;
    }

    private void styleTextField(JTextField f) {
        f.setBackground(CLR_CARD);
        f.setForeground(CLR_TEXT);
        f.setCaretColor(CLR_TEXT);
        f.setFont(new Font("SansSerif", Font.PLAIN, 14));
        f.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(CLR_BORDER, 1, true),
                new EmptyBorder(8, 12, 8, 12)));
    }

    /** Small grey label above a field. */
    private JLabel fieldLabel(String text) {
        JLabel l = new JLabel(text);
        l.setFont(new Font("SansSerif", Font.PLAIN, 12));
        l.setForeground(CLR_SUBTEXT);
        return l;
    }

    /** Styles a JTable to match the dark theme. */
    private JTable styledTable(DefaultTableModel model) {
        JTable table = new JTable(model);
        table.setBackground(CLR_PANEL);
        table.setForeground(CLR_TEXT);
        table.setGridColor(CLR_BORDER);
        table.setSelectionBackground(CLR_ACCENT);
        table.setSelectionForeground(Color.WHITE);
        table.setFont(new Font("SansSerif", Font.PLAIN, 13));
        table.setRowHeight(34);
        table.setShowGrid(true);
        table.setIntercellSpacing(new Dimension(1, 1));
        table.setFillsViewportHeight(true);

        JTableHeader header = table.getTableHeader();
        header.setBackground(CLR_CARD);
        header.setForeground(CLR_TEXT);
        header.setFont(new Font("SansSerif", Font.BOLD, 13));
        header.setBorder(new MatteBorder(0, 0, 1, 0, CLR_BORDER));

        // Alternating row colours
        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            public Component getTableCellRendererComponent(JTable t, Object v,
                                                           boolean sel, boolean foc, int row, int col) {
                super.getTableCellRendererComponent(t, v, sel, foc, row, col);
                if (!sel) {
                    setBackground(row % 2 == 0 ? CLR_PANEL : new Color(38, 52, 72));
                    setForeground(CLR_TEXT);
                }
                setBorder(new EmptyBorder(0, 10, 0, 10));
                return this;
            }
        });
        return table;
    }

    private void styleScrollPane(JScrollPane sp) {
        sp.setBorder(new LineBorder(CLR_BORDER));
        sp.getViewport().setBackground(CLR_PANEL);
    }

    private void styleRadioButton(JRadioButton rb, String optLabel) {
        rb.setBackground(CLR_CARD);
        rb.setForeground(CLR_TEXT);
        rb.setFont(new Font("SansSerif", Font.PLAIN, 14));
        rb.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(CLR_BORDER, 1, true),
                new EmptyBorder(10, 16, 10, 16)));
        rb.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        rb.addChangeListener(e -> {
            if (rb.isSelected()) {
                rb.setBackground(new Color(49, 46, 129));
                rb.setBorder(BorderFactory.createCompoundBorder(
                        new LineBorder(CLR_ACCENT, 2, true),
                        new EmptyBorder(10, 16, 10, 16)));
            } else {
                rb.setBackground(CLR_CARD);
                rb.setBorder(BorderFactory.createCompoundBorder(
                        new LineBorder(CLR_BORDER, 1, true),
                        new EmptyBorder(10, 16, 10, 16)));
            }
        });
    }

    private JDialog styledDialog(JFrame parent, String title, int w, int h) {
        JDialog dlg = new JDialog(parent, title, true);
        dlg.setSize(w, h);
        dlg.setLocationRelativeTo(parent);
        dlg.getContentPane().setBackground(CLR_BG);
        dlg.setBackground(CLR_BG);
        return dlg;
    }

    private void showError(String msg) {
        JOptionPane.showMessageDialog(mainFrame, msg, "Error", JOptionPane.ERROR_MESSAGE);
    }

    private void showSuccess(String msg) {
        JOptionPane.showMessageDialog(mainFrame, msg, "Success", JOptionPane.INFORMATION_MESSAGE);
    }

    private boolean confirmDialog(String msg) {
        return JOptionPane.showConfirmDialog(mainFrame, msg, "Confirm",
                JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION;
    }

    // =========================================================================
    //  DATA / BUSINESS LOGIC (same as CLI)
    // =========================================================================

    private static void initFiles() {
        createIfMissing(STUDENTS_FILE);
        createIfMissing(QUESTIONS_FILE);
        createIfMissing(RESULTS_FILE);
    }

    private static void createIfMissing(String path) {
        File f = new File(path);
        if (!f.exists()) { try { f.createNewFile(); } catch (IOException ignored) {} }
    }

    private static void loadAllData() {
        loadStudents(); loadQuestions(); loadResults(); rebuildLeaderboardPQ();
    }

    private static void loadStudents() {
        try (BufferedReader br = new BufferedReader(new FileReader(STUDENTS_FILE))) {
            String line;
            while ((line = br.readLine()) != null) {
                line = line.trim();
                if (!line.isEmpty()) {
                    Student s = Student.fromFileString(line);
                    if (s != null) { studentList.add(s); studentMap.put(s.getStudentId(), s); examQueue.offer(s); }
                }
            }
        } catch (IOException ignored) {}
    }

    private static void loadQuestions() {
        try (BufferedReader br = new BufferedReader(new FileReader(QUESTIONS_FILE))) {
            String line;
            while ((line = br.readLine()) != null) {
                line = line.trim();
                if (!line.isEmpty()) { Question q = Question.fromFileString(line); if (q != null) questionList.add(q); }
            }
        } catch (IOException ignored) {}
    }

    private static void loadResults() {
        try (BufferedReader br = new BufferedReader(new FileReader(RESULTS_FILE))) {
            String line;
            while ((line = br.readLine()) != null) {
                line = line.trim();
                if (!line.isEmpty()) { Result r = Result.fromFileString(line); if (r != null) resultList.add(r); }
            }
        } catch (IOException ignored) {}
    }

    private static void saveStudents() {
        try (PrintWriter pw = new PrintWriter(new FileWriter(STUDENTS_FILE, false))) {
            for (Student s : studentList) pw.println(s.toFileString());
        } catch (IOException ignored) {}
    }

    private static void saveQuestions() {
        try (PrintWriter pw = new PrintWriter(new FileWriter(QUESTIONS_FILE, false))) {
            for (Question q : questionList) pw.println(q.toFileString());
        } catch (IOException ignored) {}
    }

    private static void saveResults() {
        try (PrintWriter pw = new PrintWriter(new FileWriter(RESULTS_FILE, false))) {
            for (Result r : resultList) pw.println(r.toFileString());
        } catch (IOException ignored) {}
    }

    private static void rebuildLeaderboardPQ() {
        leaderboardPQ.clear(); leaderboardPQ.addAll(resultList);
    }

    private static void syncIdCounters() {
        for (Student s : studentList)
            if (s.getStudentId() >= nextStudentId) nextStudentId = s.getStudentId() + 1;
        for (Question q : questionList)
            if (q.getQuestionId() >= nextQuestionId) nextQuestionId = q.getQuestionId() + 1;
    }

    private static Student findStudentByCredentials(String u, String p) {
        for (Student s : studentList)
            if (s.getUsername().equalsIgnoreCase(u) && s.getPassword().equals(p)) return s;
        return null;
    }

    private static boolean isUsernameExists(String u) {
        for (Student s : studentList) if (s.getUsername().equalsIgnoreCase(u)) return true;
        return false;
    }

    private static void deleteStudentById(int id) {
        studentList.removeIf(s -> s.getStudentId() == id);
        studentMap.remove(id);
        resultList.removeIf(r -> r.getStudentId() == id);
        rebuildLeaderboardPQ();
        saveStudents(); saveResults();
    }
}