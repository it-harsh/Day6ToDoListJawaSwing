import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.util.ArrayList;

public class ToDoListApp extends JFrame {

    private DefaultListModel<String> taskListModel;
    private JList<String> taskList;
    private JTextField taskInput;
    private JLabel statusLabel;

    public ToDoListApp() {
        setTitle("To-Do List");
        setSize(800, 1000);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        // Task model & list
        taskListModel = new DefaultListModel<>();
        taskList = new JList<>(taskListModel);
        taskList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        taskList.setFont(new Font("SansSerif", Font.PLAIN, 16));



        JScrollPane scrollPane = new JScrollPane(taskList);

        // Input field
        taskInput = new JTextField();
        taskInput.setFont(new Font("SansSerif", Font.PLAIN, 16));

        // Buttons
        JButton addButton = new JButton("Add Task");
        JButton deleteButton = new JButton("Delete Task");
        JButton toggleButton = new JButton("Toggle Complete");
        JButton clearButton = new JButton("Clear All");

        // Status label
        statusLabel = new JLabel("Tasks: " + taskListModel.size());
        statusLabel.setHorizontalAlignment(SwingConstants.CENTER);

        // Panel for buttons
        JPanel buttonPanel = new JPanel(new GridLayout(2, 2, 5, 5));
        buttonPanel.add(addButton);
        buttonPanel.add(deleteButton);
        buttonPanel.add(toggleButton);
        buttonPanel.add(clearButton);

        // Combine buttons + status label into one panel
        JPanel bottomPanel = new JPanel(new BorderLayout());
        bottomPanel.add(buttonPanel, BorderLayout.CENTER);
        bottomPanel.add(statusLabel, BorderLayout.SOUTH);

        // Layout
        setLayout(new BorderLayout(5, 5));
        add(taskInput, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);
        add(bottomPanel, BorderLayout.SOUTH);

        // Button actions
        addButton.addActionListener(e -> addTask());
        deleteButton.addActionListener(e -> deleteTask());
        toggleButton.addActionListener(e -> toggleCompleted());
        clearButton.addActionListener(e -> clearAll());

        // Enter key to add task
        taskInput.addActionListener(e -> addTask());

        // Save tasks on close
        addWindowListener(new WindowAdapter() {
            public void windowClosing(WindowEvent e) {
                saveTasks();
            }
        });

        // Load saved tasks
        loadTasks();
    }

    private void addTask() {
        String task = taskInput.getText().trim();
        if (!task.isEmpty()) {
            taskListModel.addElement(task);
            taskInput.setText("");
            updateIndexing();
        }
    }

    private void deleteTask() {
        int selected = taskList.getSelectedIndex();
        if (selected != -1) {
            taskListModel.remove(selected);
            updateIndexing();
        }
    }

    private void toggleCompleted() {
        int selected = taskList.getSelectedIndex();
        if (selected != -1) {
            String task = taskListModel.get(selected);

            // Remove numbering & HTML wrapper
            task = task.replaceAll("^<html>\\d+\\.\\s*", "")
                    .replaceAll("^\\d+\\.\\s*", "")
                    .replaceAll("</html>$", "");

            boolean isCompleted = task.startsWith("<strike>");

            if (isCompleted) {
                // Remove strikethrough
                task = task.replace("<strike>", "").replace("</strike>", "");
            } else {
                // Add strikethrough
                task = "<strike>" + task + "</strike>";
            }

            taskListModel.set(selected, task);
            updateIndexing();
        }
    }

    private void clearAll() {
        if (JOptionPane.showConfirmDialog(this, "Clear all tasks?", "Confirm",
                JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
            taskListModel.clear();
            updateIndexing();
        }
    }

    private void updateIndexing() {
        for (int i = 0; i < taskListModel.size(); i++) {
            String task = taskListModel.get(i);

            // Remove old numbering & HTML wrapper except <strike>
            task = task.replaceAll("^<html>\\d+\\.\\s*", "")
                    .replaceAll("^\\d+\\.\\s*", "")
                    .replaceAll("</html>$", "");

            // Wrap in HTML so numbering + strike render properly
            taskListModel.set(i, "<html>" + (i + 1) + ". " + task + "</html>");
        }
        updateStatus();
    }

    private void updateStatus() {
        statusLabel.setText("Tasks: " + taskListModel.size());
    }

    private void saveTasks() {
        try (ObjectOutputStream out = new ObjectOutputStream(new FileOutputStream("tasks.dat"))) {
            ArrayList<String> tasks = new ArrayList<>();
            for (int i = 0; i < taskListModel.size(); i++) {
                tasks.add(taskListModel.get(i));
            }
            out.writeObject(tasks);
        } catch (IOException ex) {
            ex.printStackTrace();
        }
    }

    private void loadTasks() {
        try (ObjectInputStream in = new ObjectInputStream(new FileInputStream("tasks.dat"))) {
            ArrayList<String> tasks = (ArrayList<String>) in.readObject();
            for (String t : tasks) {
                taskListModel.addElement(t);
            }
            updateIndexing();
        } catch (IOException | ClassNotFoundException ignored) {
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new ToDoListApp().setVisible(true);
        });
    }
}
