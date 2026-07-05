import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.*;
import java.util.HashSet;
import java.util.Random;
import java.util.Scanner;
import java.util.Set;

public abstract class PersonFrame extends JFrame {
    protected JTextArea personTextArea;
    protected JTextField firstNameField;
    protected JTextField lastNameField;

    public PersonFrame(String title) {
        super(title);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(500, 450);
        setLayout(new BorderLayout());

        JPanel inputPanel = new JPanel(new GridLayout(3, 2));
        JLabel firstNameLabel = new JLabel("First Name:");
        JLabel lastNameLabel = new JLabel("Last Name:");
        firstNameField = new JTextField();
        lastNameField = new JTextField();
        inputPanel.add(firstNameLabel);
        inputPanel.add(firstNameField);
        inputPanel.add(lastNameLabel);
        inputPanel.add(lastNameField);

        JPanel buttonPanel = new JPanel();
        JButton addButton = new JButton("Add");
        addButton.addActionListener(new AddButtonClickListener());
        JButton saveButton = new JButton("Save");
        saveButton.addActionListener(new SaveButtonClickListener());
        JButton backButton = new JButton("Back");
        backButton.addActionListener(new BackButtonClickListener());
        buttonPanel.add(addButton);
        buttonPanel.add(saveButton);
        buttonPanel.add(backButton);

        personTextArea = new JTextArea();
        personTextArea.setFont(new Font("Arial", Font.BOLD, 18));
        JScrollPane scrollPane = new JScrollPane(personTextArea);
        add(inputPanel, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);

        displayPersonData();
    }

    protected abstract void displayPersonData();

    protected abstract String getFileName();

    protected void savePersonData() {
        try {
            String content = personTextArea.getText();
            FileWriter writer = new FileWriter(getFileName());
            writer.write(content);
            writer.close();
            JOptionPane.showMessageDialog(PersonFrame.this, "Data saved successfully.");
        } catch (IOException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(PersonFrame.this, "Error saving data.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private class AddButtonClickListener implements ActionListener {
        public void actionPerformed(ActionEvent e) {
            String firstName = firstNameField.getText().trim();
            String lastName = lastNameField.getText().trim();

            if (firstName.isEmpty() || lastName.isEmpty()) {
                JOptionPane.showMessageDialog(PersonFrame.this, "Please enter both first name and last name.",
                        "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            String id = generateID();
            String data = id + ", " + firstName + ", " + lastName;

            try {
                FileWriter writer = new FileWriter(getFileName(), true);
                writer.write(data + "\n");
                writer.close();
                JOptionPane.showMessageDialog(PersonFrame.this, "Data added successfully.");
                displayPersonData();
                firstNameField.setText("");
                lastNameField.setText("");
            } catch (IOException ex) {
                ex.printStackTrace();
                JOptionPane.showMessageDialog(PersonFrame.this, "Error adding data.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private String generateID() {
        String id;
        Set<String> existingIDs = new HashSet<>();
        try {
            File file = new File(getFileName());
            Scanner scanner = new Scanner(file);
            while (scanner.hasNextLine()) {
                String line = scanner.nextLine();
                String[] parts = line.split(", ");
                existingIDs.add(parts[0]);
            }
            scanner.close();
        } catch (FileNotFoundException e) {
            // Do nothing if file not found
        }

        Random random = new Random();
        do {
            id = String.format("%05d", random.nextInt(100000));
        } while (existingIDs.contains(id));

        return id;
    }

    private class SaveButtonClickListener implements ActionListener {
        public void actionPerformed(ActionEvent e) {
            savePersonData();
        }
    }

    private class BackButtonClickListener implements ActionListener {
        public void actionPerformed(ActionEvent e) {
            dispose();
        }
    }
}
