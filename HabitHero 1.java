import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.format.TextStyle;
import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;
import java.util.ListIterator;
import java.util.Locale;
import java.util.Scanner;
import java.util.StringTokenizer;

/*
 * HabitHero - Habit & Productivity Tracker
 * Single-file Java Swing project.
 *
 * Syllabus concepts demonstrated:
 * 1. Classes and Objects       8. StringTokenizer
 * 2. Constructors              9. ArrayList
 * 3. Methods                   10. LinkedList
 * 4. Encapsulation              11. List Interface
 * 5. Scanner                    12. ListIterator
 * 6. 2D Arrays                  13. Searching, updating, inserting, removing
 * 7. Array of Objects
 *
 * Extra Java GUI/time APIs used only to make the requested desktop interface
 * and stopwatch: Swing, AWT, java.time.
 */

public class HabitHero extends JFrame {

    // ---------- Theme ----------
    private static final Color BG = new Color(17, 13, 31);
    private static final Color SIDEBAR = new Color(23, 18, 42);
    private static final Color PANEL = new Color(34, 27, 57);
    private static final Color PANEL_LIGHT = new Color(45, 36, 73);
    private static final Color PURPLE = new Color(151, 108, 255);
    private static final Color PURPLE_DARK = new Color(111, 75, 205);
    private static final Color TEXT = new Color(245, 241, 255);
    private static final Color MUTED = new Color(174, 164, 199);
    private static final Color GREEN = new Color(91, 214, 157);
    private static final Color RED = new Color(255, 112, 133);
    private static final Color GOLD = new Color(255, 202, 112);

    // ---------- Syllabus data structures ----------
    // List Interface implemented by ArrayList.
    private final List<Habit> habits = new ArrayList<Habit>();

    // LinkedList stores recent actions.
    private final LinkedList<String> activityHistory = new LinkedList<String>();

    // Array of Objects - kept in sync with the ArrayList.
    private Habit[] habitObjects = new Habit[100];

    // 2D Array: rows are habit IDs (ID - 1), columns are days Monday-Sunday.
    // 0 = pending, 1 = completed.
    private final int[][] weeklyCompletion = new int[100][7];

    private int nextHabitId = 1;
    private int selectedDay = LocalDate.now().getDayOfWeek().getValue() - 1;

    // ---------- Stopwatch ----------
    private int elapsedSeconds = 0;
    private boolean stopwatchRunning = false;
    private javax.swing.Timer stopwatchTimer;

    // ---------- Main UI ----------
    private final CardLayout cardLayout = new CardLayout();
    private final JPanel contentPanel = new JPanel(cardLayout);
    private final JPanel navButtons = new JPanel();
    private final JLabel pageTitle = new JLabel("Dashboard");
    private final JLabel clockLabel = new JLabel();
    private final JLabel dashboardPercent = new JLabel("0%");
    private final JLabel dashboardHabits = new JLabel("0");
    private final JLabel dashboardCompleted = new JLabel("0");
    private final JLabel dashboardPending = new JLabel("0");
    private final JProgressBar dashboardProgress = new JProgressBar(0, 100);
    private final JLabel stopwatchLabel = new JLabel("00:00:00");
    private final JLabel stopwatchStatus = new JLabel("Ready when you are");
    private final JButton stopwatchStartButton = new JButton("Start");
    private final JButton stopwatchPauseButton = new JButton("Pause");
    private final JButton stopwatchResetButton = new JButton("Reset");

    private final JPanel habitRowsPanel = new JPanel();
    private final JComboBox<String> daySelector = new JComboBox<String>();
    private final JLabel habitPageSummary = new JLabel();

    private final JPanel activityRowsPanel = new JPanel();
    private final JPanel reportRowsPanel = new JPanel();

    private final String[] dayNames = {
            "Monday", "Tuesday", "Wednesday", "Thursday",
            "Friday", "Saturday", "Sunday"
    };

    public HabitHero() {
        super("HabitHero | Habit & Productivity Tracker");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(1000, 680));
        setSize(1180, 780);
        setLocationRelativeTo(null);
        getContentPane().setBackground(BG);

        initialiseStopwatch();
        buildInterface();
        refreshAll();

        // Update the small date/time label without needing any external library.
        javax.swing.Timer headerTimer = new javax.swing.Timer(1000, e -> {
            clockLabel.setText(LocalDate.now().toString());
        });
        headerTimer.start();
    }

    // =========================
    // DATA MODEL: CLASSES / OBJECTS / CONSTRUCTOR / ENCAPSULATION
    // =========================
    private static class Habit {
        private final int id;
        private String name;
        private String category;

        public Habit(int id, String name, String category) {
            this.id = id;
            this.name = name;
            this.category = category;
        }

        public int getId() {
            return id;
        }

        public String getName() {
            return name;
        }

        public String getCategory() {
            return category;
        }

        public void setName(String name) {
            this.name = name;
        }

        public void setCategory(String category) {
            this.category = category;
        }
    }

    // =========================
    // INTERFACE CONSTRUCTION
    // =========================
    private void buildInterface() {
        setLayout(new BorderLayout());
        add(buildSidebar(), BorderLayout.WEST);

        JPanel rightSide = new JPanel(new BorderLayout());
        rightSide.setBackground(BG);
        rightSide.add(buildTopBar(), BorderLayout.NORTH);

        contentPanel.setBackground(BG);
        contentPanel.add(buildDashboardPage(), "Dashboard");
        contentPanel.add(buildHabitsPage(), "Habits");
        contentPanel.add(buildReportsPage(), "Reports");
        contentPanel.add(buildActivityPage(), "Activity");

        rightSide.add(contentPanel, BorderLayout.CENTER);
        add(rightSide, BorderLayout.CENTER);
    }

    private JPanel buildSidebar() {
        JPanel side = new JPanel();
        side.setPreferredSize(new Dimension(225, 0));
        side.setBackground(SIDEBAR);
        side.setBorder(new EmptyBorder(24, 16, 22, 16));
        side.setLayout(new BoxLayout(side, BoxLayout.Y_AXIS));

        JLabel brand = new JLabel("✦  HabitHero");
        brand.setFont(new Font("SansSerif", Font.BOLD, 25));
        brand.setForeground(TEXT);
        brand.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel subtitle = new JLabel("HABITS • FOCUS • GROWTH");
        subtitle.setFont(new Font("SansSerif", Font.BOLD, 9));
        subtitle.setForeground(MUTED);
        subtitle.setBorder(new EmptyBorder(8, 4, 30, 0));
        subtitle.setAlignmentX(Component.LEFT_ALIGNMENT);

        side.add(brand);
        side.add(subtitle);

        addNavButton(side, "Dashboard", "⌂");
        addNavButton(side, "Habits", "✓");
        addNavButton(side, "Reports", "▥");
        addNavButton(side, "Activity", "↻");

        side.add(Box.createVerticalGlue());

        JPanel tip = roundedPanel(PANEL, 18);
        tip.setLayout(new BoxLayout(tip, BoxLayout.Y_AXIS));
        tip.setBorder(new EmptyBorder(15, 14, 15, 14));
        JLabel tipTitle = new JLabel("A little reminder");
        tipTitle.setForeground(GOLD);
        tipTitle.setFont(new Font("SansSerif", Font.BOLD, 13));
        JLabel tipText = new JLabel("<html>Small steps every day<br>make big changes.</html>");
        tipText.setForeground(MUTED);
        tipText.setFont(new Font("SansSerif", Font.PLAIN, 12));
        tipText.setBorder(new EmptyBorder(8, 0, 0, 0));
        tip.add(tipTitle);
        tip.add(tipText);
        tip.setAlignmentX(Component.LEFT_ALIGNMENT);
        side.add(tip);

        JLabel version = new JLabel("JAVA EDITION  •  1.0");
        version.setForeground(new Color(115, 105, 143));
        version.setFont(new Font("SansSerif", Font.BOLD, 9));
        version.setBorder(new EmptyBorder(18, 3, 0, 0));
        version.setAlignmentX(Component.LEFT_ALIGNMENT);
        side.add(version);

        return side;
    }

    private void addNavButton(JPanel side, String name, String iconText) {
        JButton button = new JButton(iconText + "    " + name);
        button.setHorizontalAlignment(SwingConstants.LEFT);
        button.setFont(new Font("SansSerif", Font.BOLD, 14));
        button.setForeground(name.equals("Dashboard") ? TEXT : MUTED);
        button.setBackground(name.equals("Dashboard") ? PANEL_LIGHT : SIDEBAR);
        button.setFocusPainted(false);
        button.setBorder(new EmptyBorder(13, 14, 13, 10));
        button.setMaximumSize(new Dimension(Integer.MAX_VALUE, 46));
        button.setAlignmentX(Component.LEFT_ALIGNMENT);
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        button.addActionListener(e -> showPage(name));
        navButtons.add(button);
        side.add(button);
        side.add(Box.createVerticalStrut(8));
    }

    private JPanel buildTopBar() {
        JPanel top = new JPanel(new BorderLayout());
        top.setBackground(BG);
        top.setBorder(new EmptyBorder(23, 30, 18, 30));

        pageTitle.setForeground(TEXT);
        pageTitle.setFont(new Font("SansSerif", Font.BOLD, 24));

        clockLabel.setForeground(MUTED);
        clockLabel.setFont(new Font("SansSerif", Font.PLAIN, 12));
        clockLabel.setText(LocalDate.now().toString());

        top.add(pageTitle, BorderLayout.WEST);
        top.add(clockLabel, BorderLayout.EAST);
        return top;
    }

    private JPanel buildDashboardPage() {
        JPanel page = pagePanel();
        page.setLayout(new BorderLayout(0, 18));

        JPanel welcome = roundedPanel(PANEL, 22);
        welcome.setLayout(new BorderLayout());
        welcome.setBorder(new EmptyBorder(22, 25, 22, 25));

        JPanel welcomeText = new JPanel();
        welcomeText.setOpaque(false);
        welcomeText.setLayout(new BoxLayout(welcomeText, BoxLayout.Y_AXIS));
        JLabel hello = new JLabel("Your progress, your pace.");
        hello.setFont(new Font("SansSerif", Font.BOLD, 23));
        hello.setForeground(TEXT);
        JLabel sub = new JLabel("Build consistency one habit at a time.");
        sub.setFont(new Font("SansSerif", Font.PLAIN, 13));
        sub.setForeground(MUTED);
        sub.setBorder(new EmptyBorder(7, 0, 0, 0));
        welcomeText.add(hello);
        welcomeText.add(sub);

        JButton addQuick = primaryButton("+  Add a habit");
        addQuick.addActionListener(e -> addHabitDialog());
        welcome.add(welcomeText, BorderLayout.CENTER);
        welcome.add(addQuick, BorderLayout.EAST);

        JPanel stats = new JPanel(new GridLayout(1, 3, 14, 0));
        stats.setOpaque(false);
        stats.add(statCard("TOTAL HABITS", dashboardHabits, "Your personal routine", PURPLE));
        stats.add(statCard("COMPLETED TODAY", dashboardCompleted, "Habits checked today", GREEN));
        stats.add(statCard("STILL TO DO", dashboardPending, "One step at a time", GOLD));

        JPanel progressCard = roundedPanel(PANEL, 22);
        progressCard.setLayout(new BorderLayout(15, 10));
        progressCard.setBorder(new EmptyBorder(20, 23, 20, 23));

        JPanel progressTop = new JPanel(new BorderLayout());
        progressTop.setOpaque(false);
        JLabel progressTitle = sectionLabel("Today's productivity");
        dashboardPercent.setFont(new Font("SansSerif", Font.BOLD, 29));
        dashboardPercent.setForeground(PURPLE);
        progressTop.add(progressTitle, BorderLayout.WEST);
        progressTop.add(dashboardPercent, BorderLayout.EAST);

        dashboardProgress.setStringPainted(false);
        dashboardProgress.setForeground(PURPLE);
        dashboardProgress.setBackground(PANEL_LIGHT);
        dashboardProgress.setBorderPainted(false);
        dashboardProgress.setPreferredSize(new Dimension(100, 13));

        JLabel progressHint = new JLabel("Complete your habits to fill up your progress bar.");
        progressHint.setForeground(MUTED);
        progressHint.setFont(new Font("SansSerif", Font.PLAIN, 12));

        progressCard.add(progressTop, BorderLayout.NORTH);
        progressCard.add(dashboardProgress, BorderLayout.CENTER);
        progressCard.add(progressHint, BorderLayout.SOUTH);

        JPanel timerCard = buildStopwatchCard();

        JPanel lower = new JPanel(new GridLayout(1, 2, 14, 0));
        lower.setOpaque(false);
        lower.add(progressCard);
        lower.add(timerCard);

        page.add(welcome, BorderLayout.NORTH);
        JPanel center = new JPanel(new BorderLayout(0, 15));
        center.setOpaque(false);
        center.add(stats, BorderLayout.NORTH);
        center.add(lower, BorderLayout.CENTER);
        page.add(center, BorderLayout.CENTER);

        return page;
    }

    private JPanel statCard(String title, JLabel value, String note, Color accent) {
        JPanel card = roundedPanel(PANEL, 18);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(new EmptyBorder(17, 19, 17, 19));

        JLabel t = new JLabel(title);
        t.setForeground(MUTED);
        t.setFont(new Font("SansSerif", Font.BOLD, 10));

        value.setForeground(accent);
        value.setFont(new Font("SansSerif", Font.BOLD, 30));

        JLabel n = new JLabel(note);
        n.setForeground(MUTED);
        n.setFont(new Font("SansSerif", Font.PLAIN, 11));

        card.add(t);
        card.add(Box.createVerticalStrut(8));
        card.add(value);
        card.add(Box.createVerticalStrut(5));
        card.add(n);
        return card;
    }

    private JPanel buildStopwatchCard() {
        JPanel card = roundedPanel(PANEL, 22);
        card.setLayout(new BorderLayout(10, 12));
        card.setBorder(new EmptyBorder(18, 20, 18, 20));

        JLabel title = sectionLabel("Focus stopwatch");
        stopwatchLabel.setForeground(TEXT);
        stopwatchLabel.setFont(new Font("Monospaced", Font.BOLD, 34));
        stopwatchLabel.setHorizontalAlignment(SwingConstants.CENTER);

        stopwatchStatus.setForeground(MUTED);
        stopwatchStatus.setFont(new Font("SansSerif", Font.PLAIN, 11));
        stopwatchStatus.setHorizontalAlignment(SwingConstants.CENTER);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.CENTER, 7, 0));
        buttons.setOpaque(false);

        stopwatchStartButton.addActionListener(e -> startStopwatch());
        stopwatchPauseButton.addActionListener(e -> pauseStopwatch());
        stopwatchResetButton.addActionListener(e -> resetStopwatch());

        styleButton(stopwatchStartButton, PURPLE_DARK, TEXT);
        styleButton(stopwatchPauseButton, PANEL_LIGHT, TEXT);
        styleButton(stopwatchResetButton, PANEL_LIGHT, MUTED);

        buttons.add(stopwatchStartButton);
        buttons.add(stopwatchPauseButton);
        buttons.add(stopwatchResetButton);

        JPanel center = new JPanel();
        center.setOpaque(false);
        center.setLayout(new BoxLayout(center, BoxLayout.Y_AXIS));
        center.add(Box.createVerticalGlue());
        center.add(stopwatchLabel);
        center.add(Box.createVerticalStrut(5));
        center.add(stopwatchStatus);
        center.add(Box.createVerticalStrut(13));
        center.add(buttons);
        center.add(Box.createVerticalGlue());

        card.add(title, BorderLayout.NORTH);
        card.add(center, BorderLayout.CENTER);
        return card;
    }

    private JPanel buildHabitsPage() {
        JPanel page = pagePanel();
        page.setLayout(new BorderLayout(0, 15));

        JPanel top = new JPanel(new BorderLayout(10, 10));
        top.setOpaque(false);

        JPanel intro = new JPanel();
        intro.setOpaque(false);
        intro.setLayout(new BoxLayout(intro, BoxLayout.Y_AXIS));
        JLabel title = sectionLabel("Your habits");
        JLabel subtitle = new JLabel("Add routines, check them off, and keep moving forward.");
        subtitle.setForeground(MUTED);
        subtitle.setFont(new Font("SansSerif", Font.PLAIN, 12));
        intro.add(title);
        intro.add(Box.createVerticalStrut(5));
        intro.add(subtitle);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        actions.setOpaque(false);

        daySelector.removeAllItems();
        for (String day : dayNames) {
            daySelector.addItem(day);
        }
        daySelector.setSelectedIndex(selectedDay);
        daySelector.addActionListener(e -> {
            if (daySelector.getSelectedIndex() >= 0) {
                selectedDay = daySelector.getSelectedIndex();
                refreshHabitRows();
                refreshDashboard();
            }
        });
        styleCombo(daySelector);

        JButton add = primaryButton("+ Add habit");
        add.addActionListener(e -> addHabitDialog());

        actions.add(daySelector);
        actions.add(add);

        top.add(intro, BorderLayout.WEST);
        top.add(actions, BorderLayout.EAST);

        habitPageSummary.setForeground(MUTED);
        habitPageSummary.setFont(new Font("SansSerif", Font.PLAIN, 12));

        habitRowsPanel.setOpaque(false);
        habitRowsPanel.setLayout(new BoxLayout(habitRowsPanel, BoxLayout.Y_AXIS));

        JScrollPane scroll = new JScrollPane(habitRowsPanel);
        styleScrollPane(scroll);

        JPanel bottom = new JPanel(new BorderLayout());
        bottom.setOpaque(false);
        bottom.add(habitPageSummary, BorderLayout.WEST);

        page.add(top, BorderLayout.NORTH);
        page.add(scroll, BorderLayout.CENTER);
        page.add(bottom, BorderLayout.SOUTH);
        return page;
    }

    private JPanel buildReportsPage() {
        JPanel page = pagePanel();
        page.setLayout(new BorderLayout(0, 15));

        JLabel intro = sectionLabel("Weekly report");
        JLabel sub = new JLabel("Your completion percentage for each day of the week.");
        sub.setForeground(MUTED);
        sub.setFont(new Font("SansSerif", Font.PLAIN, 12));

        JPanel header = new JPanel();
        header.setOpaque(false);
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
        header.add(intro);
        header.add(Box.createVerticalStrut(5));
        header.add(sub);

        reportRowsPanel.setOpaque(false);
        reportRowsPanel.setLayout(new BoxLayout(reportRowsPanel, BoxLayout.Y_AXIS));

        JScrollPane scroll = new JScrollPane(reportRowsPanel);
        styleScrollPane(scroll);

        page.add(header, BorderLayout.NORTH);
        page.add(scroll, BorderLayout.CENTER);
        return page;
    }

    private JPanel buildActivityPage() {
        JPanel page = pagePanel();
        page.setLayout(new BorderLayout(0, 15));

        JLabel intro = sectionLabel("Recent activity");
        JLabel sub = new JLabel("A simple timeline of the actions you have taken.");
        sub.setForeground(MUTED);
        sub.setFont(new Font("SansSerif", Font.PLAIN, 12));

        JPanel header = new JPanel();
        header.setOpaque(false);
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
        header.add(intro);
        header.add(Box.createVerticalStrut(5));
        header.add(sub);

        activityRowsPanel.setOpaque(false);
        activityRowsPanel.setLayout(new BoxLayout(activityRowsPanel, BoxLayout.Y_AXIS));

        JScrollPane scroll = new JScrollPane(activityRowsPanel);
        styleScrollPane(scroll);

        page.add(header, BorderLayout.NORTH);
        page.add(scroll, BorderLayout.CENTER);
        return page;
    }

    // =========================
    // HABIT OPERATIONS
    // =========================

    private void addHabitDialog() {
        if (habits.size() >= 100) {
            showMessage("You have reached the 100-habit limit.");
            return;
        }

        JTextField details = new JTextField();
        details.setBackground(PANEL_LIGHT);
        details.setForeground(TEXT);
        details.setCaretColor(TEXT);
        details.setBorder(new CompoundBorder(
                new LineBorder(new Color(83, 69, 119), 1, true),
                new EmptyBorder(9, 10, 9, 10)));

        JPanel form = new JPanel(new BorderLayout(0, 8));
        form.setBackground(PANEL);
        JLabel label = new JLabel("Habit name, category (example: Read, Personal)");
        label.setForeground(MUTED);
        label.setFont(new Font("SansSerif", Font.PLAIN, 12));
        form.add(label, BorderLayout.NORTH);
        form.add(details, BorderLayout.CENTER);

        int result = JOptionPane.showConfirmDialog(
                this, form, "Add a new habit",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);

        if (result == JOptionPane.OK_OPTION) {
            String raw = details.getText().trim();

            // Scanner concept: parse the comma-separated user input.
            String name = "";
            String category = "";
            try (Scanner inputScanner = new Scanner(raw)) {
                inputScanner.useDelimiter(",");
                if (inputScanner.hasNext())
                    name = inputScanner.next().trim();
                if (inputScanner.hasNext())
                    category = inputScanner.next().trim();
            }

            // StringTokenizer concept: validate and tokenize the same input.
            StringTokenizer tokenizer = new StringTokenizer(raw, ",");
            if (tokenizer.countTokens() != 2 || name.isEmpty() || category.isEmpty()) {
                showMessage("Please enter exactly: Habit name, Category");
                return;
            }

            addHabit(name, category);
        }
    }

    private void addHabit(String name, String category) {
        Habit habit = new Habit(nextHabitId++, name, category);
        habits.add(habit);
        syncHabitArray();
        addHistory("Added habit: " + name);
        refreshAll();
    }

    private void editHabit(Habit habit) {
        JTextField nameField = new JTextField(habit.getName());
        JTextField categoryField = new JTextField(habit.getCategory());
        styleTextField(nameField);
        styleTextField(categoryField);

        JPanel form = new JPanel(new GridLayout(2, 2, 8, 8));
        form.setBackground(PANEL);
        JLabel nameLabel = new JLabel("Habit name");
        JLabel categoryLabel = new JLabel("Category");
        nameLabel.setForeground(TEXT);
        categoryLabel.setForeground(TEXT);
        form.add(nameLabel);
        form.add(nameField);
        form.add(categoryLabel);
        form.add(categoryField);

        int result = JOptionPane.showConfirmDialog(
                this, form, "Update habit",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);

        if (result == JOptionPane.OK_OPTION) {
            String newName = nameField.getText().trim();
            String newCategory = categoryField.getText().trim();

            if (newName.isEmpty() || newCategory.isEmpty()) {
                showMessage("Habit name and category cannot be empty.");
                return;
            }

            habit.setName(newName);
            habit.setCategory(newCategory);
            syncHabitArray();
            addHistory("Updated habit: " + newName);
            refreshAll();
        }
    }

    private void removeHabit(Habit habit) {
        int answer = JOptionPane.showConfirmDialog(
                this, "Remove \"" + habit.getName() + "\"?",
                "Confirm removal", JOptionPane.YES_NO_OPTION);

        if (answer == JOptionPane.YES_OPTION) {
            habits.remove(habit);
            addHistory("Removed habit: " + habit.getName());
            syncHabitArray();
            refreshAll();
        }
    }

    private void searchHabitDialog() {
        String query = JOptionPane.showInputDialog(
                this, "Enter a habit name or ID to search:", "Search habit",
                JOptionPane.QUESTION_MESSAGE);

        if (query == null || query.trim().isEmpty())
            return;

        Habit found = null;
        ListIterator<Habit> iterator = habits.listIterator();

        while (iterator.hasNext()) {
            Habit current = iterator.next();
            if (String.valueOf(current.getId()).equalsIgnoreCase(query.trim())
                    || current.getName().equalsIgnoreCase(query.trim())) {
                found = current;
                break;
            }
        }

        if (found == null) {
            showMessage("No matching habit was found.");
        } else {
            showMessage("Found habit\n\nName: " + found.getName()
                    + "\nCategory: " + found.getCategory()
                    + "\nID: " + found.getId());
        }
    }

    private void insertHabitDialog() {
        if (habits.size() >= 100) {
            showMessage("You have reached the 100-habit limit.");
            return;
        }

        String positionText = JOptionPane.showInputDialog(
                this, "Insert position (1 to " + (habits.size() + 1) + "):",
                "Insert habit", JOptionPane.QUESTION_MESSAGE);
        if (positionText == null)
            return;

        try {
            int position = Integer.parseInt(positionText.trim());
            if (position < 1 || position > habits.size() + 1) {
                showMessage("That position is not valid.");
                return;
            }

            String raw = JOptionPane.showInputDialog(
                    this, "Enter habit as: Name,Category",
                    "Habit details", JOptionPane.QUESTION_MESSAGE);
            if (raw == null)
                return;

            StringTokenizer tokenizer = new StringTokenizer(raw, ",");
            if (tokenizer.countTokens() != 2) {
                showMessage("Please enter exactly: Habit name, Category");
                return;
            }

            String name = tokenizer.nextToken().trim();
            String category = tokenizer.nextToken().trim();
            if (name.isEmpty() || category.isEmpty()) {
                showMessage("Fields cannot be empty.");
                return;
            }

            Habit newHabit = new Habit(nextHabitId++, name, category);
            habits.add(position - 1, newHabit);
            syncHabitArray();
            addHistory("Inserted habit: " + name + " at position " + position);
            refreshAll();
        } catch (NumberFormatException ex) {
            showMessage("Please enter a whole number for the position.");
        }
    }

    private void markHabit(Habit habit) {
        int habitRow = habit.getId() - 1;
        weeklyCompletion[habitRow][selectedDay] = 1;
        addHistory("Completed " + habit.getName() + " on " + dayNames[selectedDay]);
        refreshAll();
    }

    private void unmarkHabit(Habit habit) {
        int habitRow = habit.getId() - 1;
        weeklyCompletion[habitRow][selectedDay] = 0;
        addHistory("Unmarked " + habit.getName() + " on " + dayNames[selectedDay]);
        refreshAll();
    }

    private void syncHabitArray() {
        habitObjects = new Habit[100];
        for (int i = 0; i < habits.size(); i++) {
            habitObjects[i] = habits.get(i);
        }
    }

    private void addHistory(String action) {
        activityHistory.addFirst(action);
        if (activityHistory.size() > 100) {
            activityHistory.removeLast();
        }
    }

    // =========================
    // STOPWATCH
    // =========================

    private void initialiseStopwatch() {
        stopwatchTimer = new javax.swing.Timer(1000, e -> {
            elapsedSeconds++;
            updateStopwatchDisplay();
        });
    }

    private void startStopwatch() {
        if (!stopwatchRunning) {
            stopwatchTimer.start();
            stopwatchRunning = true;
            stopwatchStatus.setText("You're in a focus session");
            stopwatchStartButton.setEnabled(false);
            stopwatchPauseButton.setEnabled(true);
        }
    }

    private void pauseStopwatch() {
        if (stopwatchRunning) {
            stopwatchTimer.stop();
            stopwatchRunning = false;
            stopwatchStatus.setText("Paused — take a breath");
            stopwatchStartButton.setEnabled(true);
            stopwatchPauseButton.setEnabled(false);
        }
    }

    private void resetStopwatch() {
        stopwatchTimer.stop();
        stopwatchRunning = false;
        elapsedSeconds = 0;
        updateStopwatchDisplay();
        stopwatchStatus.setText("Ready when you are");
        stopwatchStartButton.setEnabled(true);
        stopwatchPauseButton.setEnabled(false);
    }

    private void updateStopwatchDisplay() {
        int hours = elapsedSeconds / 3600;
        int minutes = (elapsedSeconds % 3600) / 60;
        int seconds = elapsedSeconds % 60;
        stopwatchLabel.setText(String.format(
                Locale.ROOT, "%02d:%02d:%02d", hours, minutes, seconds));
    }

    // =========================
    // REFRESH / REPORTS
    // =========================

    private void refreshAll() {
        syncHabitArray();
        refreshDashboard();
        refreshHabitRows();
        refreshReports();
        refreshActivity();
    }

    private void refreshDashboard() {
        int total = habits.size();
        int completed = countCompletedForDay(selectedDay);
        int pending = total - completed;
        int percent = total == 0 ? 0 : completed * 100 / total;

        dashboardHabits.setText(String.valueOf(total));
        dashboardCompleted.setText(String.valueOf(completed));
        dashboardPending.setText(String.valueOf(pending));
        dashboardPercent.setText(percent + "%");
        dashboardProgress.setValue(percent);
    }

    private int countCompletedForDay(int day) {
        int count = 0;
        for (Habit habit : habits) {
            if (weeklyCompletion[habit.getId() - 1][day] == 1) {
                count++;
            }
        }
        return count;
    }

    private void refreshHabitRows() {
        habitRowsPanel.removeAll();

        if (habits.isEmpty()) {
            habitRowsPanel.add(emptyState("No habits yet", "Click “Add habit” to create your first routine."));
        } else {
            ListIterator<Habit> iterator = habits.listIterator();
            while (iterator.hasNext()) {
                Habit habit = iterator.next();
                habitRowsPanel.add(habitRow(habit));
                habitRowsPanel.add(Box.createVerticalStrut(10));
            }
        }

        int completed = countCompletedForDay(selectedDay);
        habitPageSummary.setText(
                completed + " of " + habits.size() + " habits completed on " + dayNames[selectedDay]);

        habitRowsPanel.revalidate();
        habitRowsPanel.repaint();
    }

    private JPanel habitRow(Habit habit) {
        JPanel row = roundedPanel(PANEL, 17);
        row.setLayout(new BorderLayout(12, 0));
        row.setBorder(new EmptyBorder(13, 16, 13, 14));
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 88));

        boolean done = weeklyCompletion[habit.getId() - 1][selectedDay] == 1;

        JPanel textPanel = new JPanel();
        textPanel.setOpaque(false);
        textPanel.setLayout(new BoxLayout(textPanel, BoxLayout.Y_AXIS));

        JLabel name = new JLabel(habit.getName());
        name.setForeground(done ? GREEN : TEXT);
        name.setFont(new Font("SansSerif", Font.BOLD, 14));

        JLabel category = new JLabel(habit.getCategory() + "   •   Habit #" + habit.getId());
        category.setForeground(MUTED);
        category.setFont(new Font("SansSerif", Font.PLAIN, 11));
        category.setBorder(new EmptyBorder(5, 0, 0, 0));

        textPanel.add(name);
        textPanel.add(category);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        actions.setOpaque(false);

        JButton complete = new JButton(done ? "✓ Done" : "Mark done");
        styleButton(complete, done ? new Color(37, 105, 83) : PURPLE_DARK, TEXT);
        complete.addActionListener(e -> {
            if (done)
                unmarkHabit(habit);
            else
                markHabit(habit);
        });

        JButton edit = new JButton("Edit");
        styleButton(edit, PANEL_LIGHT, TEXT);
        edit.addActionListener(e -> editHabit(habit));

        JButton remove = new JButton("Delete");
        styleButton(remove, new Color(83, 42, 65), new Color(255, 180, 193));
        remove.addActionListener(e -> removeHabit(habit));

        actions.add(complete);
        actions.add(edit);
        actions.add(remove);

        row.add(textPanel, BorderLayout.CENTER);
        row.add(actions, BorderLayout.EAST);
        return row;
    }

    private void refreshReports() {
        reportRowsPanel.removeAll();

        if (habits.isEmpty()) {
            reportRowsPanel.add(
                    emptyState("Nothing to report yet", "Add habits and mark them done to see your weekly progress."));
        } else {
            int weeklyDone = 0;
            int possible = habits.size() * 7;

            for (int day = 0; day < 7; day++) {
                int done = countCompletedForDay(day);
                weeklyDone += done;
                int percent = habits.isEmpty() ? 0 : done * 100 / habits.size();

                JPanel row = roundedPanel(PANEL, 16);
                row.setLayout(new BorderLayout(12, 8));
                row.setBorder(new EmptyBorder(13, 16, 13, 16));
                row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 76));

                JLabel dayLabel = new JLabel(dayNames[day]);
                dayLabel.setForeground(TEXT);
                dayLabel.setFont(new Font("SansSerif", Font.BOLD, 13));

                JProgressBar bar = new JProgressBar(0, 100);
                bar.setValue(percent);
                bar.setStringPainted(false);
                bar.setForeground(PURPLE);
                bar.setBackground(PANEL_LIGHT);
                bar.setBorderPainted(false);

                JLabel percentLabel = new JLabel(percent + "%   (" + done + "/" + habits.size() + ")");
                percentLabel.setForeground(PURPLE);
                percentLabel.setFont(new Font("SansSerif", Font.BOLD, 12));

                row.add(dayLabel, BorderLayout.WEST);
                row.add(bar, BorderLayout.CENTER);
                row.add(percentLabel, BorderLayout.EAST);

                reportRowsPanel.add(row);
                reportRowsPanel.add(Box.createVerticalStrut(9));
            }

            int overall = possible == 0 ? 0 : weeklyDone * 100 / possible;
            JPanel totalCard = roundedPanel(PANEL_LIGHT, 17);
            totalCard.setLayout(new BorderLayout());
            totalCard.setBorder(new EmptyBorder(16, 18, 16, 18));
            JLabel totalLabel = new JLabel("WEEKLY OVERALL PRODUCTIVITY");
            totalLabel.setForeground(MUTED);
            totalLabel.setFont(new Font("SansSerif", Font.BOLD, 10));
            JLabel totalValue = new JLabel(overall + "%");
            totalValue.setForeground(GREEN);
            totalValue.setFont(new Font("SansSerif", Font.BOLD, 27));
            totalCard.add(totalLabel, BorderLayout.WEST);
            totalCard.add(totalValue, BorderLayout.EAST);
            reportRowsPanel.add(Box.createVerticalStrut(8));
            reportRowsPanel.add(totalCard);
        }

        reportRowsPanel.revalidate();
        reportRowsPanel.repaint();
    }

    private void refreshActivity() {
        activityRowsPanel.removeAll();

        if (activityHistory.isEmpty()) {
            activityRowsPanel
                    .add(emptyState("Your timeline is clear", "Adding or completing habits will show up here."));
        } else {
            ListIterator<String> iterator = activityHistory.listIterator();
            while (iterator.hasNext()) {
                String item = iterator.next();
                JPanel row = roundedPanel(PANEL, 15);
                row.setLayout(new BorderLayout());
                row.setBorder(new EmptyBorder(13, 16, 13, 16));
                row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 52));

                JLabel dot = new JLabel("●");
                dot.setForeground(PURPLE);
                dot.setBorder(new EmptyBorder(0, 0, 0, 10));

                JLabel text = new JLabel(item);
                text.setForeground(TEXT);
                text.setFont(new Font("SansSerif", Font.PLAIN, 12));

                JPanel left = new JPanel(new BorderLayout());
                left.setOpaque(false);
                left.add(dot, BorderLayout.WEST);
                left.add(text, BorderLayout.CENTER);
                row.add(left, BorderLayout.WEST);
                activityRowsPanel.add(row);
                activityRowsPanel.add(Box.createVerticalStrut(8));
            }
        }

        activityRowsPanel.revalidate();
        activityRowsPanel.repaint();
    }

    // =========================
    // NAVIGATION
    // =========================

    private void showPage(String name) {
        pageTitle.setText(name);
        cardLayout.show(contentPanel, name);

        Component[] components = navButtons.getComponents();
        for (Component component : components) {
            if (component instanceof JButton) {
                JButton button = (JButton) component;
                boolean active = button.getText().endsWith(name);
                button.setBackground(active ? PANEL_LIGHT : SIDEBAR);
                button.setForeground(active ? TEXT : MUTED);
            }
        }

        if (name.equals("Habits"))
            refreshHabitRows();
        if (name.equals("Reports"))
            refreshReports();
        if (name.equals("Activity"))
            refreshActivity();
    }

    // =========================
    // SMALL UI HELPERS
    // =========================

    private JPanel pagePanel() {
        JPanel panel = new JPanel();
        panel.setBackground(BG);
        panel.setBorder(new EmptyBorder(5, 30, 28, 30));
        return panel;
    }

    private JPanel roundedPanel(Color color, int radius) {
        return new RoundedPanel(color, radius);
    }

    private JLabel sectionLabel(String text) {
        JLabel label = new JLabel(text);
        label.setForeground(TEXT);
        label.setFont(new Font("SansSerif", Font.BOLD, 17));
        return label;
    }

    private JButton primaryButton(String text) {
        JButton button = new JButton(text);
        styleButton(button, PURPLE_DARK, TEXT);
        return button;
    }

    private void styleButton(JButton button, Color background, Color foreground) {
        button.setFont(new Font("SansSerif", Font.BOLD, 11));
        button.setForeground(foreground);
        button.setBackground(background);
        button.setFocusPainted(false);
        button.setBorder(new EmptyBorder(9, 13, 9, 13));
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    }

    private void styleCombo(JComboBox<String> combo) {
        combo.setBackground(PANEL_LIGHT);
        combo.setForeground(TEXT);
        combo.setFont(new Font("SansSerif", Font.PLAIN, 11));
        combo.setBorder(new LineBorder(new Color(83, 69, 119), 1, true));
    }

    private void styleTextField(JTextField field) {
        field.setBackground(PANEL_LIGHT);
        field.setForeground(TEXT);
        field.setCaretColor(TEXT);
        field.setBorder(new CompoundBorder(
                new LineBorder(new Color(83, 69, 119), 1, true),
                new EmptyBorder(7, 8, 7, 8)));
    }

    private void styleScrollPane(JScrollPane scroll) {
        scroll.setBorder(null);
        scroll.getViewport().setBackground(BG);
        scroll.setBackground(BG);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        scroll.getVerticalScrollBar().setBackground(BG);
    }

    private JPanel emptyState(String title, String message) {
        JPanel panel = roundedPanel(PANEL, 17);
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(new EmptyBorder(25, 20, 25, 20));
        JLabel heading = new JLabel(title);
        heading.setForeground(TEXT);
        heading.setFont(new Font("SansSerif", Font.BOLD, 15));
        heading.setAlignmentX(Component.CENTER_ALIGNMENT);
        JLabel detail = new JLabel(message);
        detail.setForeground(MUTED);
        detail.setFont(new Font("SansSerif", Font.PLAIN, 11));
        detail.setAlignmentX(Component.CENTER_ALIGNMENT);
        panel.add(heading);
        panel.add(Box.createVerticalStrut(7));
        panel.add(detail);
        panel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 100));
        return panel;
    }

    private void showMessage(String message) {
        JOptionPane.showMessageDialog(this, message, "HabitHero", JOptionPane.INFORMATION_MESSAGE);
    }

    // Custom rounded panel, using only Java Swing/AWT.
    private static class RoundedPanel extends JPanel {
        private final Color fill;
        private final int radius;

        RoundedPanel(Color fill, int radius) {
            this.fill = fill;
            this.radius = radius;
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(fill);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), radius, radius);
            g2.dispose();
            super.paintComponent(g);
        }
    }

    // =========================
    // APPLICATION ENTRY POINT
    // =========================
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
            } catch (Exception ignored) {
                // Default Swing look and feel is fine if this setting is unavailable.
            }
            HabitHero app = new HabitHero();
            app.setVisible(true);
        });
    }
}
