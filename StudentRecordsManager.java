import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.*;
import java.io.*;

public class StudentRecordsManager extends JFrame {
        // Stores all student records in memory
    private Vector<String> students = new Vector<>();

    // Stores recently added records for Undo
    private Stack<String> undoStack = new Stack<>();

    // Generates student IDs
    private Random random = new Random();

    // Text fields for entering student details
    private JTextField nameField;
    private JTextField courseField;
    private JTextField markField;

    // Buttons for managing records
    private JButton addButton;
    private JButton saveButton;
    private JButton loadButton;
    private JButton displayButton;
    private JButton undoButton;

    // Constructor: builds the graphical window
    public StudentRecordsManager() {

        // Set window title
        setTitle("Student Records Manager");

        // Set window size
        setSize(500, 350);

        // Position window at the center of the screen
        setLocationRelativeTo(null);

        // Create labels
        JLabel nameLabel = new JLabel("Student Name:");
        JLabel courseLabel = new JLabel("Course:");
        JLabel markLabel = new JLabel("Mark:");

        // Create text fields
        nameField = new JTextField(20);
        courseField = new JTextField(20);
        markField = new JTextField(20);

        // Create buttons
        addButton = new JButton("Add");
        saveButton = new JButton("Save");
        loadButton = new JButton("Load");
        displayButton = new JButton("Display");
        undoButton = new JButton("Undo");

        // Create a panel for student input
        JPanel inputPanel = new JPanel(new GridLayout(3, 2, 10, 10));

        inputPanel.add(nameLabel);
        inputPanel.add(nameField);

        inputPanel.add(courseLabel);
        inputPanel.add(courseField);

        inputPanel.add(markLabel);
        inputPanel.add(markField);

        // Create a panel for buttons
        JPanel buttonPanel = new JPanel();

        buttonPanel.add(addButton);
        buttonPanel.add(saveButton);
        buttonPanel.add(loadButton);
        buttonPanel.add(displayButton);
        buttonPanel.add(undoButton);

        // Add panels to the window
        add(inputPanel, BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);

        // Close the window properly
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                System.exit(0);
            }
        });
                // Handle the Add button
        addButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {

                // Get information entered by the user
                String name = nameField.getText().trim();
                String course = courseField.getText().trim();
                String markText = markField.getText().trim();

                // Check if fields are empty
                if (name.isEmpty() || course.isEmpty() || markText.isEmpty()) {
                    JOptionPane.showMessageDialog(
                        StudentRecordsManager.this,
                        "Please fill in all fields."
                    );
                    
                    return;
                }

                // Prevent commas in names and course names
                if (name.contains(",") || course.contains(",")) {
                    JOptionPane.showMessageDialog(
                        StudentRecordsManager.this,
                        "Names and courses must not contain commas."
                    );
                    return;
                }

                try {
                    // Convert mark into a number
                    double mark = Double.parseDouble(markText);

                    // Validate the mark
                    if (mark < 0 || mark > 100) {
                        JOptionPane.showMessageDialog(
                            StudentRecordsManager.this,
                            "Mark must be between 0 and 100."
                        );
                        return;
                    }

                    // Generate a random student ID
                    int studentId;
                    do {
                        studentId = 10000 + random.nextInt(90000);
                    } while (containsStudentId(studentId));

                    // Get the current date and time
                    Date date = new Date();
                    GregorianCalendar calendar = new GregorianCalendar();
                    calendar.setTime(date);

                    // Format date and time
                    String dateTime = String.format(
                        "%02d/%02d/%04d %02d:%02d:%02d",
                        calendar.get(Calendar.DAY_OF_MONTH),
                        calendar.get(Calendar.MONTH) + 1,
                        calendar.get(Calendar.YEAR),
                        calendar.get(Calendar.HOUR_OF_DAY),
                        calendar.get(Calendar.MINUTE),
                        calendar.get(Calendar.SECOND)
                    );

                    // Create student record
                    String record = studentId + "," + name + "," + course
                            + "," + mark + "," + dateTime;

                    // Store the record in Vector
                    students.add(record);
                   

                    // Push the record onto Stack
                    undoStack.push(record);

                    // Show success message
                    JOptionPane.showMessageDialog(
                        StudentRecordsManager.this,
                        "Student added successfully!\nStudent ID: " + studentId
                    );

                    // Clear the input fields
                    nameField.setText("");
                    courseField.setText("");
                    markField.setText("");

                } catch (NumberFormatException ex) {
                    JOptionPane.showMessageDialog(
                        StudentRecordsManager.this,
                        "Please enter a valid numeric mark."
                    );
                }
            }
        });
                // Handle the Display button
        displayButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                
                

                // Check whether there are student records
                if (students.isEmpty()) {
                    JOptionPane.showMessageDialog(
                        StudentRecordsManager.this,
                        "No student records available."
                    );
                    return;
                }

                // Prepare an area to display records
                StringBuilder output = new StringBuilder();

                // Use Enumeration to go through the Vector
                Enumeration<String> records = students.elements();

                while (records.hasMoreElements()) {
                    output.append(records.nextElement()).append("\n");
                }

                // Display all student records
                JTextArea textArea = new JTextArea(output.toString());
                textArea.setEditable(false);

                JScrollPane scrollPane = new JScrollPane(textArea);
                scrollPane.setPreferredSize(new Dimension(450, 200));

                JOptionPane.showMessageDialog(
                    StudentRecordsManager.this,
                    scrollPane,
                    "Student Records",
                    JOptionPane.INFORMATION_MESSAGE
                );
            }
        });
                // Handle the Save button
        saveButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {

                // Check whether there are records to save
                if (students.isEmpty()) {
                    JOptionPane.showMessageDialog(
                        StudentRecordsManager.this,
                        "There are no student records to save."
                    );
                    return;
                }

                try {
                    // Create a StringBuilder to collect all records
                    StringBuilder data = new StringBuilder();

                    // Add every student record to the data
                    for (String record : students) {
                        data.append(record).append("\n");
                    }

                    // Save records using FileWriter
                    FileWriter writer = new FileWriter("students.txt");

                    writer.write(data.toString());
                    writer.close();

                    // Create a backup using FileOutputStream
                    FileOutputStream backup = new FileOutputStream("students.bak");

                    backup.write(data.toString().getBytes());
                    backup.close();

                    // Display success message
                    JOptionPane.showMessageDialog(
                        StudentRecordsManager.this,
                        "Records saved successfully!\n"
                        + "Files: students.txt and students.bak"
                    );

                } catch (IOException ex) {

                    // Handle file errors
                    JOptionPane.showMessageDialog(
                        StudentRecordsManager.this,
                        "Error saving records: " + ex.getMessage()
                    );
                }
            }
        });
                // Handle the Load button
        loadButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {

                // Clear the existing records before loading
                students.clear();

                // Clear the Undo history
                undoStack.clear();

                try {
                    // Open students.txt for reading
                    FileReader file = new FileReader("students.txt");

                    // Read the file line by line
                    BufferedReader reader = new BufferedReader(file);

                    String line;

                    // Continue reading while lines are available
                    while ((line = reader.readLine()) != null) {

                        // Separate the record using commas
                        StringTokenizer tokenizer = new StringTokenizer(line, ",");

                        // Rebuild the student record
                        StringBuilder record = new StringBuilder();

                        while (tokenizer.hasMoreTokens()) {
                            if (record.length() > 0) {
                                record.append(",");
                            }

                            record.append(tokenizer.nextToken());
                        }

                        // Add the record to the Vector
                        students.add(record.toString());
                    }

                    // Close the reader
                    reader.close();

                    // Display the result
                    JOptionPane.showMessageDialog(
                        StudentRecordsManager.this,
                        "Student records loaded successfully!\n"
                        + "Total records: " + students.size()
                    );

                } catch (IOException ex) {

                    // Handle file reading errors
                    JOptionPane.showMessageDialog(
                        StudentRecordsManager.this,
                        "Error loading records: " + ex.getMessage()
                    );
                }
            }
        });
                // Handle the Undo button
        undoButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {

                // Check whether the Stack is empty
                if (undoStack.empty()) {
                    JOptionPane.showMessageDialog(
                        StudentRecordsManager.this,
                        "There are no recent records to undo."
                    );
                    return;
                }

                // Preview the most recently added record
                String lastRecord = undoStack.peek();

                // Ask the user to confirm
                int choice = JOptionPane.showConfirmDialog(
                    StudentRecordsManager.this,
                    "Do you want to remove this record?\n" + lastRecord,
                    "Confirm Undo",
                    JOptionPane.YES_NO_OPTION
                );

                // Remove the record if the user selects Yes
                if (choice == JOptionPane.YES_OPTION) {

                    // Remove the record from the Stack
                    lastRecord = undoStack.pop();

                    // Remove the record from the Vector
                    students.remove(lastRecord);

                    JOptionPane.showMessageDialog(
                        StudentRecordsManager.this,
                        "Last student record removed successfully!"
                    );
                }
            }
        });

        // Display the window
        setVisible(true);
    }
        // Checks whether a student ID already exists
    private boolean containsStudentId(int id) {

        // Loop through all student records
        for (String record : students) {

            // Extract the ID from the record
            String storedId = record.split(",")[0];

            // Compare the stored ID with the new ID
            if (storedId.equals(String.valueOf(id))) {
                return true;
            }
        }

        // ID does not exist
        return false;
    }
        // Console search using Scanner
    private void startConsoleSearch() {

        // Create a separate thread for console searching
        Thread searchThread = new Thread(() -> {

            // Create Scanner to read keyboard input
            Scanner scanner = new Scanner(System.in);

            System.out.println("\n===== STUDENT SEARCH =====");
            System.out.println("Enter a student name to search.");
            System.out.println("Type exit to stop searching.");

            // Keep searching until the user types exit
            while (true) {

                System.out.print("\nEnter student name: ");
                String searchName = scanner.nextLine().trim();

                // Stop searching
                if (searchName.equalsIgnoreCase("exit")) {
                    System.out.println("Search stopped.");
                    break;
                }

                boolean found = false;

                // Search through the student records
                Enumeration<String> records = students.elements();

                while (records.hasMoreElements()) {

                    String record = records.nextElement();

                    // Separate the student information
                    StringTokenizer tokenizer =
                            new StringTokenizer(record, ",");

                    String studentId = tokenizer.nextToken();
                    String studentName = tokenizer.nextToken();

                    // Compare the entered name with the stored name
                    if (studentName.equalsIgnoreCase(searchName)) {

                        System.out.println("\nStudent Found!");
                        System.out.println("Student ID: " + studentId);
                        System.out.println("Student Details: " + record);

                        found = true;
                        break;
                    }
                }

                // Display message if student does not exist
                if (!found) {
                    System.out.println("Student not found!");
                }
            }

        });

        // Run the search separately from the GUI
        searchThread.setDaemon(true);
        searchThread.start();
    }

    // Main method: starts the application
public static void main(String[] args) {

    SwingUtilities.invokeLater(() -> {

        // Create the application
        StudentRecordsManager app = new StudentRecordsManager();

        // Start console searching
        app.startConsoleSearch();
    });
}
}