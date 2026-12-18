package gui;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.*;
import java.awt.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;

import model.Task;
import database.TaskStorage;

public class Dashboard extends JFrame {

    private final Color NAVY = new Color(24, 39, 68);
    private final Color BLUE = new Color(65, 105, 225);
    private final Color BG = new Color(245, 247, 251);
    private final Color TEXT = new Color(40, 50, 70);
    private final Color MUTED = new Color(130, 140, 155);
    private final Color GREEN = new Color(30, 155, 95);
    private final Color ORANGE = new Color(225, 145, 40);

    private ArrayList<Task> tasks;

    private JTable table;
    private DefaultTableModel model;

    private JLabel totalLabel;
    private JLabel doneLabel;
    private JLabel pendingLabel;
    private JLabel dateLabel;

    private JTextField searchField;

    public Dashboard() {

        tasks = TaskStorage.loadTasks();

        setTitle("My Online Notebook");
        setSize(1150, 720);
        setMinimumSize(new Dimension(900, 600));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        getContentPane().setBackground(BG);

        add(createSidebar(), BorderLayout.WEST);
        add(createMainContent(), BorderLayout.CENTER);

        refreshTable();

        setVisible(true);
    }

    // SIDEBAR
    private JPanel createSidebar() {

        JPanel sidebar = new JPanel();

        sidebar.setPreferredSize(new Dimension(210, 0));
        sidebar.setBackground(NAVY);
        sidebar.setLayout(
            new BoxLayout(sidebar, BoxLayout.Y_AXIS)
        );

        sidebar.setBorder(
            new EmptyBorder(28, 18, 20, 18)
        );

        JLabel logo = new JLabel("MY NOTEBOOK");

        logo.setFont(
            new Font("SansSerif", Font.BOLD, 19)
        );

        logo.setForeground(Color.WHITE);

        JLabel subtitle = new JLabel("DAILY PRODUCTIVITY");

        subtitle.setFont(
            new Font("SansSerif", Font.PLAIN, 9)
        );

        subtitle.setForeground(
            new Color(170, 185, 210)
        );

        sidebar.add(logo);
        sidebar.add(Box.createVerticalStrut(5));
        sidebar.add(subtitle);
        sidebar.add(Box.createVerticalStrut(45));

        sidebar.add(sideLabel("WORKSPACE"));
        sidebar.add(Box.createVerticalStrut(12));

        sidebar.add(sideButton("  Dashboard", true));
        sidebar.add(Box.createVerticalStrut(8));

        sidebar.add(sideButton("  All Tasks", false));
        sidebar.add(Box.createVerticalStrut(8));

        sidebar.add(sideButton("  Completed", false));
        sidebar.add(Box.createVerticalStrut(8));

        sidebar.add(sideButton("  Pending", false));

        sidebar.add(Box.createVerticalGlue());

        JLabel footer = new JLabel(
            "Personal Task Manager"
        );

        footer.setForeground(
            new Color(175, 185, 205)
        );

        footer.setFont(
            new Font("SansSerif", Font.PLAIN, 11)
        );

        sidebar.add(footer);

        return sidebar;
    }

    private JLabel sideLabel(String text) {

        JLabel label = new JLabel(text);

        label.setFont(
            new Font("SansSerif", Font.BOLD, 10)
        );

        label.setForeground(
            new Color(140, 155, 180)
        );

        return label;
    }

    private JButton sideButton(
        String text, boolean active
    ) {

        JButton button = new JButton(text);

        button.setMaximumSize(
            new Dimension(180, 42)
        );

        button.setAlignmentX(Component.LEFT_ALIGNMENT);

        button.setHorizontalAlignment(
            SwingConstants.LEFT
        );

        button.setFont(
            new Font("SansSerif", Font.BOLD, 13)
        );

        button.setForeground(Color.WHITE);

        button.setBackground(
            active ? new Color(55, 76, 116) : NAVY
        );

        button.setBorder(
            new EmptyBorder(12, 10, 12, 10)
        );

        button.setFocusPainted(false);
        button.setOpaque(true);

        button.addActionListener(e -> {

            String name = text.trim();

            if (name.equals("Completed")) {

                showFilteredTasks("Completed");

            } else if (name.equals("Pending")) {

                showFilteredTasks("Pending");

            } else {

                refreshTable();
            }
        });

        return button;
    }

    // MAIN CONTENT
    private JPanel createMainContent() {

        JPanel main = new JPanel(
            new BorderLayout(0, 20)
        );

        main.setBackground(BG);

        main.setBorder(
            new EmptyBorder(25, 28, 25, 28)
        );

        // HEADER
        JPanel header = new JPanel(
            new BorderLayout()
        );

        header.setOpaque(false);

        JPanel titlePanel = new JPanel();

        titlePanel.setOpaque(false);

        titlePanel.setLayout(
            new BoxLayout(titlePanel, BoxLayout.Y_AXIS)
        );

        JLabel title = new JLabel("Dashboard");

        title.setFont(
            new Font("SansSerif", Font.BOLD, 27)
        );

        title.setForeground(TEXT);

        JLabel description = new JLabel(
            "Manage your daily tasks and stay productive."
        );

        description.setFont(
            new Font("SansSerif", Font.PLAIN, 12)
        );

        description.setForeground(MUTED);

        titlePanel.add(title);
        titlePanel.add(Box.createVerticalStrut(6));
        titlePanel.add(description);

        dateLabel = new JLabel(getTodayDate());

        dateLabel.setFont(
            new Font("SansSerif", Font.BOLD, 13)
        );

        dateLabel.setForeground(BLUE);

        header.add(titlePanel, BorderLayout.WEST);
        header.add(dateLabel, BorderLayout.EAST);

        // STATISTICS
        JPanel stats = new JPanel(
            new GridLayout(1, 3, 15, 0)
        );

        stats.setOpaque(false);

        totalLabel = new JLabel("0");
        doneLabel = new JLabel("0");
        pendingLabel = new JLabel("0");

        stats.add(
            createCard(
                "TOTAL TASKS",
                totalLabel,
                "All your tasks",
                BLUE
            )
        );

        stats.add(
            createCard(
                "COMPLETED",
                doneLabel,
                "Successfully finished",
                GREEN
            )
        );

        stats.add(
            createCard(
                "PENDING",
                pendingLabel,
                "Waiting to be done",
                ORANGE
            )
        );

        // TOOLBAR
        JPanel toolbar = new JPanel(
            new BorderLayout(10, 10)
        );

        toolbar.setOpaque(false);

        JLabel taskTitle = new JLabel("My Tasks");

        taskTitle.setFont(
            new Font("SansSerif", Font.BOLD, 19)
        );

        taskTitle.setForeground(TEXT);

        JPanel rightTools = new JPanel(
            new FlowLayout(FlowLayout.RIGHT, 8, 0)
        );

        rightTools.setOpaque(false);

        searchField = new JTextField(15);

        searchField.setPreferredSize(
            new Dimension(180, 36)
        );

        searchField.setFont(
            new Font("SansSerif", Font.PLAIN, 12)
        );

        JButton searchButton = new JButton("Search");

        styleButton(
            searchButton,
            new Color(230, 235, 245),
            TEXT
        );

        JButton addButton = new JButton("+ Add New Task");

        styleButton(
            addButton,
            BLUE,
            Color.WHITE
        );

        rightTools.add(searchField);
        rightTools.add(searchButton);
        rightTools.add(addButton);

        toolbar.add(taskTitle, BorderLayout.WEST);
        toolbar.add(rightTools, BorderLayout.EAST);

        // TASK TABLE
        String[] columns = {
            "ID",
            "TASK NAME",
            "DESCRIPTION",
            "DUE DATE",
            "CREATED AT",
            "STATUS"
        };

        model = new DefaultTableModel(columns, 0) {

            @Override
            public boolean isCellEditable(
                int row, int column
            ) {
                return false;
            }
        };

        table = new JTable(model);

        table.setRowHeight(42);

        table.setFont(
            new Font("SansSerif", Font.PLAIN, 12)
        );

        table.setForeground(TEXT);
        table.setBackground(Color.WHITE);

        table.setGridColor(
            new Color(235, 238, 244)
        );

        table.setSelectionBackground(
            new Color(225, 235, 255)
        );

        table.setSelectionForeground(TEXT);

        table.setShowVerticalLines(false);
        table.setFillsViewportHeight(true);

        JTableHeader tableHeader = table.getTableHeader();

        tableHeader.setPreferredSize(
            new Dimension(0, 42)
        );

        tableHeader.setFont(
            new Font("SansSerif", Font.BOLD, 11)
        );

        tableHeader.setForeground(MUTED);

        tableHeader.setBackground(
            new Color(248, 249, 252)
        );

        tableHeader.setReorderingAllowed(false);

        table.getColumnModel().getColumn(0)
            .setPreferredWidth(40);

        table.getColumnModel().getColumn(1)
            .setPreferredWidth(150);

        table.getColumnModel().getColumn(2)
            .setPreferredWidth(190);

        table.getColumnModel().getColumn(3)
            .setPreferredWidth(100);

        table.getColumnModel().getColumn(4)
            .setPreferredWidth(120);

        table.getColumnModel().getColumn(5)
            .setPreferredWidth(100);

        table.getColumnModel().getColumn(5)
            .setCellRenderer(new StatusRenderer());

        JScrollPane scroll = new JScrollPane(table);

        scroll.setBorder(
            BorderFactory.createLineBorder(
                new Color(230, 233, 240)
            )
        );

        scroll.getViewport().setBackground(Color.WHITE);

        // ACTION BUTTONS
        JPanel actions = new JPanel(
            new FlowLayout(FlowLayout.LEFT, 8, 0)
        );

        actions.setOpaque(false);

        JButton editButton = new JButton("Edit");

        JButton completeButton =
            new JButton("Complete / Undo");

        JButton deleteButton = new JButton("Delete");

        JButton allButton = new JButton("Show All");

        styleButton(
            editButton,
            new Color(230, 235, 245),
            TEXT
        );

        styleButton(
            completeButton,
            new Color(225, 245, 234),
            GREEN
        );

        styleButton(
            deleteButton,
            new Color(255, 232, 232),
            new Color(190, 60, 60)
        );

        styleButton(
            allButton,
            new Color(230, 235, 245),
            TEXT
        );

        actions.add(editButton);
        actions.add(completeButton);
        actions.add(deleteButton);
        actions.add(allButton);

        JPanel tableArea = new JPanel(
            new BorderLayout(0, 12)
        );

        tableArea.setOpaque(false);

        tableArea.add(toolbar, BorderLayout.NORTH);
        tableArea.add(scroll, BorderLayout.CENTER);
        tableArea.add(actions, BorderLayout.SOUTH);

        JPanel center = new JPanel(
            new BorderLayout(0, 20)
        );

        center.setOpaque(false);

        center.add(stats, BorderLayout.NORTH);
        center.add(tableArea, BorderLayout.CENTER);

        main.add(header, BorderLayout.NORTH);
        main.add(center, BorderLayout.CENTER);

        // BUTTON ACTIONS
        addButton.addActionListener(e -> addTask());

        editButton.addActionListener(e -> editTask());

        deleteButton.addActionListener(e -> deleteTask());

        completeButton.addActionListener(
            e -> toggleComplete()
        );

        allButton.addActionListener(e -> {
            searchField.setText("");
            refreshTable();
        });

        searchButton.addActionListener(e -> searchTask());

        searchField.addActionListener(e -> searchTask());

        return main;
    }

    // STATISTICS CARD
    private JPanel createCard(
        String name,
        JLabel number,
        String detail,
        Color accent
    ) {

        JPanel card = new JPanel();

        card.setLayout(
            new BoxLayout(card, BoxLayout.Y_AXIS)
        );

        card.setBackground(Color.WHITE);

        card.setBorder(
            new EmptyBorder(18, 18, 18, 18)
        );

        JLabel heading = new JLabel(name);

        heading.setFont(
            new Font("SansSerif", Font.BOLD, 11)
        );

        heading.setForeground(MUTED);

        number.setFont(
            new Font("SansSerif", Font.BOLD, 30)
        );

        number.setForeground(accent);

        JLabel info = new JLabel(detail);

        info.setFont(
            new Font("SansSerif", Font.PLAIN, 11)
        );

        info.setForeground(MUTED);

        card.add(heading);
        card.add(Box.createVerticalStrut(10));
        card.add(number);
        card.add(Box.createVerticalStrut(5));
        card.add(info);

        return card;
    }

    // BUTTON STYLE
    private void styleButton(
        JButton button,
        Color bg,
        Color fg
    ) {

        button.setFont(
            new Font("SansSerif", Font.BOLD, 12)
        );

        button.setForeground(fg);
        button.setBackground(bg);
        button.setFocusPainted(false);

        button.setBorder(
            new EmptyBorder(10, 15, 10, 15)
        );

        button.setOpaque(true);

        button.setCursor(
            new Cursor(Cursor.HAND_CURSOR)
        );
    }

    // ADD TASK
    private void addTask() {

        JTextField titleField = new JTextField();

        JTextArea descriptionArea = new JTextArea(4, 22);

        JTextField dateField = new JTextField(
            LocalDate.now().toString()
        );

        JPanel panel = new JPanel(
            new GridLayout(0, 1, 6, 6)
        );

        panel.add(new JLabel("Task Name"));
        panel.add(titleField);

        panel.add(new JLabel("Description"));
        panel.add(new JScrollPane(descriptionArea));

        panel.add(new JLabel("Due Date (YYYY-MM-DD)"));
        panel.add(dateField);

        int result = JOptionPane.showConfirmDialog(
            this,
            panel,
            "Create New Task",
            JOptionPane.OK_CANCEL_OPTION,
            JOptionPane.PLAIN_MESSAGE
        );

        if (result == JOptionPane.OK_OPTION) {

            String title = titleField.getText().trim();

            String description =
                descriptionArea.getText().trim();

            String date = dateField.getText().trim();

            if (title.isEmpty() || !isValidDate(date)) {

                JOptionPane.showMessageDialog(
                    this,
                    "Enter a valid task name and date."
                );

                return;
            }

            int id = getNextId();

            String createdAt = LocalDateTime.now().format(
                DateTimeFormatter.ofPattern(
                    "yyyy-MM-dd HH:mm"
                )
            );

            tasks.add(
                new Task(
                    id,
                    title,
                    description,
                    date,
                    createdAt
                )
            );

            saveAndRefresh();
        }
    }

    // EDIT TASK
    private void editTask() {

        Task task = getSelectedTask();

        if (task == null) return;

        JTextField titleField =
            new JTextField(task.getTitle());

        JTextArea descriptionArea =
            new JTextArea(task.getDescription(), 4, 22);

        JTextField dateField =
            new JTextField(task.getDueDate());

        JPanel panel = new JPanel(
            new GridLayout(0, 1, 6, 6)
        );

        panel.add(new JLabel("Task Name"));
        panel.add(titleField);

        panel.add(new JLabel("Description"));
        panel.add(new JScrollPane(descriptionArea));

        panel.add(new JLabel("Due Date"));
        panel.add(dateField);

        int result = JOptionPane.showConfirmDialog(
            this,
            panel,
            "Edit Task",
            JOptionPane.OK_CANCEL_OPTION
        );

        if (result == JOptionPane.OK_OPTION) {

            String title = titleField.getText().trim();

            String date = dateField.getText().trim();

            if (title.isEmpty() || !isValidDate(date)) {

                JOptionPane.showMessageDialog(
                    this,
                    "Invalid task name or date."
                );

                return;
            }

            task.setTitle(title);

            task.setDescription(
                descriptionArea.getText().trim()
            );

            task.setDueDate(date);

            saveAndRefresh();
        }
    }

    // DELETE TASK
    private void deleteTask() {

        Task task = getSelectedTask();

        if (task == null) return;

        int confirm = JOptionPane.showConfirmDialog(
            this,
            "Delete this task?",
            "Confirm Delete",
            JOptionPane.YES_NO_OPTION
        );

        if (confirm == JOptionPane.YES_OPTION) {

            tasks.remove(task);

            saveAndRefresh();
        }
    }

    // COMPLETE / UNDO
    private void toggleComplete() {

        Task task = getSelectedTask();

        if (task == null) return;

        task.setCompleted(!task.isCompleted());

        saveAndRefresh();
    }

    // SEARCH
    private void searchTask() {

        String keyword = searchField.getText()
            .trim().toLowerCase();

        model.setRowCount(0);

        for (Task task : tasks) {

            if (
                task.getTitle().toLowerCase().contains(keyword)
                || task.getDescription().toLowerCase()
                    .contains(keyword)
                || task.getDueDate().contains(keyword)
            ) {

                addRow(task);
            }
        }

        updateStatistics();
    }

    // FILTER
    private void showFilteredTasks(String status) {

        model.setRowCount(0);

        for (Task task : tasks) {

            if (
                status.equals("Completed")
                && task.isCompleted()
            ) {

                addRow(task);

            } else if (
                status.equals("Pending")
                && !task.isCompleted()
            ) {

                addRow(task);
            }
        }

        updateStatistics();
    }

    // REFRESH TABLE
    private void refreshTable() {

        model.setRowCount(0);

        for (Task task : tasks) {
            addRow(task);
        }

        updateStatistics();
    }

    // ADD TABLE ROW
    private void addRow(Task task) {

        String status = task.isCompleted()
            ? "Completed"
            : "Pending";

        model.addRow(new Object[] {
            task.getId(),
            task.getTitle(),
            task.getDescription(),
            task.getDueDate(),
            task.getCreatedAt(),
            status
        });
    }

    // UPDATE STATISTICS
    private void updateStatistics() {

        int completed = 0;

        for (Task task : tasks) {

            if (task.isCompleted()) {
                completed++;
            }
        }

        totalLabel.setText(
            String.valueOf(tasks.size())
        );

        doneLabel.setText(
            String.valueOf(completed)
        );

        pendingLabel.setText(
            String.valueOf(tasks.size() - completed)
        );
    }

    // GET SELECTED TASK
    private Task getSelectedTask() {

        int row = table.getSelectedRow();

        if (row == -1) {

            JOptionPane.showMessageDialog(
                this,
                "Please select a task first."
            );

            return null;
        }

        int id = (int) model.getValueAt(row, 0);

        for (Task task : tasks) {

            if (task.getId() == id) {
                return task;
            }
        }

        return null;
    }

    // GENERATE ID
    private int getNextId() {

        int max = 0;

        for (Task task : tasks) {

            max = Math.max(max, task.getId());
        }

        return max + 1;
    }

    // DATE VALIDATION
    private boolean isValidDate(String date) {

        try {

            LocalDate.parse(date);

            return true;

        } catch (Exception e) {

            return false;
        }
    }

    // CURRENT DATE
    private String getTodayDate() {

        return LocalDate.now().format(
            DateTimeFormatter.ofPattern(
                "EEEE, dd MMMM yyyy"
            )
        );
    }

    // SAVE AND REFRESH
    private void saveAndRefresh() {

        TaskStorage.saveTasks(tasks);

        refreshTable();
    }

    // STATUS COLOR
    private class StatusRenderer
        extends DefaultTableCellRenderer {

        @Override
        public Component getTableCellRendererComponent(
            JTable table,
            Object value,
            boolean selected,
            boolean focus,
            int row,
            int column
        ) {

            JLabel label = (JLabel)
                super.getTableCellRendererComponent(
                    table,
                    value,
                    selected,
                    focus,
                    row,
                    column
                );

            label.setHorizontalAlignment(
                SwingConstants.CENTER
            );

            label.setFont(
                new Font("SansSerif", Font.BOLD, 11)
            );

            if (!selected) {

                if ("Completed".equals(value)) {

                    label.setForeground(GREEN);

                    label.setBackground(
                        new Color(232, 248, 239)
                    );

                } else {

                    label.setForeground(ORANGE);

                    label.setBackground(
                        new Color(255, 246, 230)
                    );
                }
            }

            return label;
        }
    }
}