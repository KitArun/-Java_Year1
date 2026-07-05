import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.File;
import java.io.FileNotFoundException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Scanner;

public class MenuFrame extends JFrame {
    private JTextArea displayArea;
    private JTextField employeeIdField;
    private JLabel timeLabel;
    private JLabel storeNameLabel;

    public MenuFrame() {
        super("Menu");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(530, 450);
        setLayout(new BorderLayout());

        Font fontTitle = new Font("Arial", Font.BOLD, 24);
        storeNameLabel = new JLabel("NoteKub 2077");
        storeNameLabel.setFont(fontTitle);
        storeNameLabel.setForeground(Color.GREEN);
        storeNameLabel.setHorizontalAlignment(SwingConstants.CENTER);
        add(storeNameLabel, BorderLayout.NORTH);

        JPanel menuPanel = new JPanel();
        menuPanel.setLayout(new GridLayout(7, 1));

        String[] menuNames = { "Product", "Customer", "Employee", "Cashier", "Sales summary report",
                "Exit" };
        JButton[] buttons = new JButton[menuNames.length];
        for (int i = 0; i < buttons.length; i++) {
            buttons[i] = new JButton();
            buttons[i].setText(menuNames[i]);
            buttons[i].setActionCommand(Integer.toString(i + 1));
            buttons[i].addActionListener(new ButtonClickListener());
            menuPanel.add(buttons[i]);
        }


        Font fontId = new Font("Arial", Font.BOLD, 17);
        JLabel employeeIdLabel = new JLabel("Enter Employee ID:");
        employeeIdField = new JTextField();
        employeeIdLabel.setFont(fontId);
        menuPanel.add(employeeIdLabel);
        menuPanel.add(employeeIdField);

        add(menuPanel, BorderLayout.WEST);

        displayArea = new JTextArea();
        displayArea.setEditable(false);
        displayArea.setFont(new Font("Arial", Font.BOLD, 16));
        displayArea.setAlignmentX(Component.CENTER_ALIGNMENT);
        String menuText = "Menu:\n" +
                "1. Product\n" +
                "2. Customer\n" +
                "3. Employee\n" +
                "4. Cashier\n" +
                "5. Sales summary report\n" +
                "6. Exit\n";
        displayArea.setText(menuText);

        add(new JScrollPane(displayArea), BorderLayout.CENTER);

        timeLabel = new JLabel();
        timeLabel.setHorizontalAlignment(SwingConstants.CENTER);
        updateTime();
        add(timeLabel, BorderLayout.SOUTH);

        Timer timer = new Timer(1000, new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                updateTime();
            }
        });
        timer.start();

        setVisible(true);
    }

    private void updateTime() {
        Date now = new Date();
        SimpleDateFormat formatter = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        String formattedDate = formatter.format(now);
        Font font = new Font("Arial", Font.BOLD, 18);
        timeLabel.setFont(font);
        timeLabel.setText("Date & Time: " + formattedDate);
    }

    private class ButtonClickListener implements ActionListener {
        public void actionPerformed(ActionEvent e) {
            String command = e.getActionCommand();
            int choice = Integer.parseInt(command);

            if (isValidEmployeeId()) {
                processChoice(choice);
            } else {
                JOptionPane.showMessageDialog(null, "Invalid Employee ID", "Invalid ID", JOptionPane.ERROR_MESSAGE);
            }
        }

        private void processChoice(int choice) {
            switch (choice) {
                case 1:
                    ProductFrame productFrame = new ProductFrame();
                    productFrame.setVisible(true);
                    break;
                case 2:
                    CustomerFrame customerFrame = new CustomerFrame();
                    customerFrame.setVisible(true);
                    break;
                case 3:
                    EmployeeFrame EmployeeFrame = new EmployeeFrame();
                    EmployeeFrame.setVisible(true);
                    break;
                case 4:
                    Cashier Cashier = new Cashier();
                    Cashier.setVisible(true);
                    break;
                case 5:
                    SalesSummaryReport SummaryReport = new SalesSummaryReport();
                    SummaryReport.generateReport();
                    SummaryReport.setVisible(true);
                    break;
                case 6:
                    System.exit(0);
                    break;
            }
        }

        private boolean isValidEmployeeId() {
            String inputId = employeeIdField.getText();
            try (Scanner scanner = new Scanner(new File("Employee.txt"))) {
                while (scanner.hasNextLine()) {
                    String line = scanner.nextLine();
                    String[] parts = line.split(", ");
                    if (parts.length >= 1 && parts[0].equals(inputId)) {
                        return true;
                    }
                }
            } catch (FileNotFoundException e) {
                e.printStackTrace();
            }
            return false;
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(new Runnable() {
            public void run() {
                new MenuFrame();
            }
        });
    }
}
