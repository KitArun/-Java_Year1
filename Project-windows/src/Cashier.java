import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.util.Scanner;

public class Cashier extends JFrame {
    private JTextField productNameField;
    private JTextField quantityField;
    private JTextArea displayArea;
    private ProductFrame productFrame;
    private double totalPrice = 0.0;
    private String saleRecord; // เพิ่มตัวแปร saleRecord

    public Cashier() {
        super("Cashier");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(500, 450);
        setLayout(new BorderLayout());

        JPanel inputPanel = new JPanel(new GridLayout(3, 2));
        JLabel productNameLabel = new JLabel("Product Name:");
        JLabel quantityLabel = new JLabel("Quantity:");
        productNameField = new JTextField();
        quantityField = new JTextField();
        inputPanel.add(productNameLabel);
        inputPanel.add(productNameField);
        inputPanel.add(quantityLabel);
        inputPanel.add(quantityField);

        JButton addButton = new JButton("Add");
        addButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                addSale();
            }
        });

        JButton cashButton = new JButton("Cash");
        cashButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                showCustomerInputDialog();
                showEmployeeInputDialog();
                addSaleRecord();
            }
        });

        JButton cancelButton = new JButton("Cancel");
        cancelButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                clear();
            }
        });

        displayArea = new JTextArea();
        displayArea.setFont(new Font("Arial", Font.BOLD, 16));
        displayArea.setEditable(false);
        JScrollPane scrollPane = new JScrollPane(displayArea);
        JButton backButton = new JButton("Back");
        backButton.addActionListener(new BackButtonClickListener());

        JPanel buttonPanel = new JPanel();
        buttonPanel.add(addButton);
        buttonPanel.add(cashButton);
        buttonPanel.add(cancelButton);
        buttonPanel.add(backButton);

        add(inputPanel, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);

        // Initialize ProductFrame
        productFrame = new ProductFrame();
    }

    private boolean checkProductExists(String productName) {
        try {
            File inputFile = new File("Product.txt");
            Scanner scanner = new Scanner(inputFile);

            while (scanner.hasNextLine()) {
                String line = scanner.nextLine();
                String[] parts = line.split(", ");
                if (parts.length >= 1 && parts[0].trim().equalsIgnoreCase(productName)) {
                    scanner.close();
                    return true; // Product found
                }
            }
            scanner.close();
        } catch (IOException e) {
            e.printStackTrace();
        }
        return false; // Product not found
    }

    private void addSale() {
        String productName = productNameField.getText().toUpperCase(); // Convert to uppercase
        String quantityStr = quantityField.getText();

        if (productName.isEmpty() || quantityStr.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please fill in all fields.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        try {
            int quantity = Integer.parseInt(quantityStr);

            // Check if the product exists
            if (!checkProductExists(productName)) {
                JOptionPane.showMessageDialog(this, "Product not found.", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            // Get price from ProductFrame
            double price = productFrame.getPriceByName(productName);

            if (price == -1) {
                JOptionPane.showMessageDialog(this, "Product price not found.", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            // Check product quantity
            if (!checkProductQuantity(productName, quantity)) {
                JOptionPane.showMessageDialog(this, "Not enough quantity of the product available.", "Error",
                        JOptionPane.ERROR_MESSAGE);
                return;
            }

            double totalPricePerProduct = price * quantity;
            totalPrice += totalPricePerProduct;

            // Build the sale record string
            saleRecord = productName + " - Price: " + price + " - Quantity: " + quantity + " - Total Price: "
                    + totalPricePerProduct + "\n";

            // Don't save to file, just display
            displayArea.append(saleRecord);
            updateProductQuantity(productName, quantity); // Update product quantity
            clearFields();
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Invalid input for quantity.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void addSaleRecord() {
        try {
            FileWriter writer = new FileWriter("SaleRecord.txt", true);
            writer.write(displayArea.getText()); // Write the content of the displayArea to the file
            writer.close();
        } catch (IOException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error writing to file.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private boolean checkProductQuantity(String productName, int quantityRequested) {
        try {
            File inputFile = new File("Product.txt");
            Scanner scanner = new Scanner(inputFile);

            while (scanner.hasNextLine()) {
                String line = scanner.nextLine();
                String[] parts = line.split(", ");
                if (parts.length >= 3 && parts[0].trim().equalsIgnoreCase(productName)) {
                    int currentQuantity = Integer.parseInt(parts[2].trim());
                    if (currentQuantity >= quantityRequested) {
                        scanner.close();
                        return true; // Enough quantity available
                    } else {
                        scanner.close();
                        return false; // Not enough quantity available
                    }
                }
            }
            scanner.close();
        } catch (IOException e) {
            e.printStackTrace();
        }
        return false; // Product not found or error occurred
    }

    private void updateProductQuantity(String productName, int soldQuantity) {
        try {
            File inputFile = new File("Product.txt");
            Scanner scanner = new Scanner(inputFile);
            StringBuilder newData = new StringBuilder();

            while (scanner.hasNextLine()) {
                String line = scanner.nextLine();
                String[] parts = line.split(", ");
                if (parts.length >= 3 && parts[0].trim().equalsIgnoreCase(productName)) {
                    int currentQuantity = Integer.parseInt(parts[2].trim());
                    int updatedQuantity = currentQuantity - soldQuantity;
                    parts[2] = String.valueOf(updatedQuantity);
                    line = String.join(", ", parts);
                }
                newData.append(line).append("\n");
            }
            scanner.close();

            // Write updated data back to the file
            FileWriter writer = new FileWriter("Product.txt");
            writer.write(newData.toString());
            writer.close();
        } catch (IOException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error updating product quantity.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void showCustomerInputDialog() {
        String customerId = JOptionPane.showInputDialog(this, "Enter Customer ID:");
        if (customerId != null && !customerId.isEmpty()) {
            Customer customer = Customer.getCustomerById(customerId);
            if (customer != null) {
                generateReceipt(customer);
            } else {
                JOptionPane.showMessageDialog(this, "Customer not found. Please enter a valid Customer ID.", "Error",
                        JOptionPane.ERROR_MESSAGE);
                // Open CustomerFrame when the user closes the error message dialog
                CustomerFrame customerFrame = new CustomerFrame();
                customerFrame.setVisible(true);
                return;
            }
        } else { // If cancel button is pressed
            // Prompt user to enter name and last name
            String name = JOptionPane.showInputDialog(this, "Enter your name:");
            String lastName = JOptionPane.showInputDialog(this, "Enter your last name:");

            // Display the name entered by the user
            displayArea.append("\nCustomer Name: " + name + " " + lastName);
        }
    }

    private void showEmployeeInputDialog() {
        String employeeId = JOptionPane.showInputDialog(this, "Enter Employee ID:");
        if (employeeId != null && !employeeId.isEmpty()) {
            Employee employee = Employee.getEmployeeById(employeeId);
            if (employee != null) {
                generateReceipt(employee);
            } else {
                JOptionPane.showMessageDialog(this, "Employee not found. Please enter a valid Employee ID.", "Error",
                        JOptionPane.ERROR_MESSAGE);
                // Recursively call the method again to prompt for a valid Employee ID
                showEmployeeInputDialog();
            }
        }
    }

    private void generateReceipt(Customer customer) {
        displayArea.append("\nCustomer Name : " + customer.getName());
    }

    private void generateReceipt(Employee employee) {
        displayArea.append("\nEmployee Name : " + employee.getName()
                + "\n\nTotal Price: " + totalPrice + "\n\n");
    }

    private void clearFields() {
        productNameField.setText("");
        quantityField.setText("");
    }

    private void clear(){
        displayArea.setText("");
        saleRecord = "";
    }

    private class BackButtonClickListener implements ActionListener {
        public void actionPerformed(ActionEvent e) {
            dispose(); // Close ProductFrame
        }
    }
    

    public static void main(String[] args) {
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                new Cashier().setVisible(true);
            }
        });
    }
}