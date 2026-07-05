import javax.swing.*;
import java.io.File;
import java.io.FileNotFoundException;
import java.util.Scanner;

public class EmployeeFrame extends PersonFrame {

    public EmployeeFrame() {
        super("Employee");
    }

    @Override
    protected void displayPersonData() {
        try {
            File file = new File("Employee.txt");
            Scanner scanner = new Scanner(file);

            StringBuilder employeeData = new StringBuilder();
            while (scanner.hasNextLine()) {
                String line = scanner.nextLine();
                employeeData.append(line).append("\n");
            }
            personTextArea.setText(employeeData.toString());

            scanner.close();
        } catch (FileNotFoundException e) {
            personTextArea.setText("Employee file not found.");
        }
    }

    @Override
    protected String getFileName() {
        return "Employee.txt";
    }
    
    public static void main(String[] args) {
        SwingUtilities.invokeLater(new Runnable() {
            public void run() {
                new EmployeeFrame().setVisible(true);
            }
        });
    }
}
