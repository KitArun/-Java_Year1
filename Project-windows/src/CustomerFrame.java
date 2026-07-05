import javax.swing.*;
import java.io.File;
import java.io.FileNotFoundException;
import java.util.Scanner;


public class CustomerFrame extends PersonFrame {

    public CustomerFrame() {
        super("Customer");
    }

    @Override
    protected void displayPersonData() {
        try {
            File file = new File("Customer.txt");
            Scanner scanner = new Scanner(file);

            StringBuilder customerData = new StringBuilder();
            while (scanner.hasNextLine()) {
                String line = scanner.nextLine();
                customerData.append(line).append("\n");
            }
            personTextArea.setText(customerData.toString());

            scanner.close();
        } catch (FileNotFoundException e) {
            personTextArea.setText("Customer file not found.");
        }
    }

    @Override
    protected String getFileName() {
        return "Customer.txt";
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(new Runnable() {
            public void run() {
                new CustomerFrame().setVisible(true);
            }
        });
    }
}