import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.util.Scanner;

public class ProductFrame extends JFrame {
    private JTextArea productTextArea;
    private JTextField nameField;
    private JTextField priceField;
    private JTextField quantityField;

    public ProductFrame() {
        super("Product");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(500, 450);
        setLayout(new BorderLayout());

        JPanel inputPanel = new JPanel(new GridLayout(4, 2));
        JLabel nameLabel = new JLabel("Name:");
        JLabel priceLabel = new JLabel("Price:");
        JLabel quantityLabel = new JLabel("Quantity:");
        nameField = new JTextField();
        priceField = new JTextField();
        quantityField = new JTextField();
        inputPanel.add(nameLabel);
        inputPanel.add(nameField);
        inputPanel.add(priceLabel);
        inputPanel.add(priceField);
        inputPanel.add(quantityLabel);
        inputPanel.add(quantityField);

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

        productTextArea = new JTextArea();
        productTextArea.setFont(new Font("Arial", Font.BOLD, 18));
        JScrollPane scrollPane = new JScrollPane(productTextArea);
        add(inputPanel, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);

        displayProductData();
    }

    private void displayProductData() {
        try {
            File file = new File("Product.txt");
            Scanner scanner = new Scanner(file);

            StringBuilder productText = new StringBuilder();
            while (scanner.hasNextLine()) {
                String line = scanner.nextLine();
                productText.append(line).append("\n");
            }
            productTextArea.setText(productText.toString());

            scanner.close();
        } catch (IOException e) {
            productTextArea.setText("Product file not found.");
        }
    }

    public double getPriceByName(String productName) {
        Scanner scanner = null;
        try {
            File file = new File("Product.txt");
            scanner = new Scanner(file);

            while (scanner.hasNextLine()) {
                String line = scanner.nextLine();
                String[] parts = line.split(", ");
                if (parts.length >= 3 && parts[0].trim().equalsIgnoreCase(productName)) {
                    return Double.parseDouble(parts[1].trim()); // Assume price is in position 2
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        } finally {
            if (scanner != null) {
                scanner.close();
            }
        }
        return 0.0; // Return 0.0 if product not found or error occurs
    }

    private class AddButtonClickListener implements ActionListener {
        // Inside AddButtonClickListener class
        public void actionPerformed(ActionEvent e) {
            String name = nameField.getText().trim().toUpperCase(); // Convert to uppercase
            String priceStr = priceField.getText().trim().toUpperCase(); // Convert to uppercase
            String quantityStr = quantityField.getText().trim().toUpperCase(); // Convert to uppercase

            if (name.isEmpty() || priceStr.isEmpty() || quantityStr.isEmpty()) {
                JOptionPane.showMessageDialog(ProductFrame.this, "Please enter name, price, and quantity.",
                        "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            try {
                int quantity = Integer.parseInt(quantityStr);

                // Extract data from text area
                String[][] dataArray = extractDataFromTextArea();
                boolean found = false;
                for (int i = 0; i < dataArray.length; i++) {
                    if (dataArray[i][0].equalsIgnoreCase(name)) {
                        // If product with same name found
                        double newPrice = Double.parseDouble(priceStr);
                        int newQuantity = Integer.parseInt(dataArray[i][2]) + quantity;
                        dataArray[i][1] = String.valueOf(newPrice); // Update new price
                        dataArray[i][2] = String.valueOf(newQuantity); // Update new quantity
                        found = true;
                        break;
                    }
                }
                if (!found) {
                    // If product not found, add new product
                    String[] newProduct = { name, priceStr, quantityStr };
                    String[][] newDataArray = new String[dataArray.length + 1][3];
                    System.arraycopy(dataArray, 0, newDataArray, 0, dataArray.length);
                    newDataArray[dataArray.length] = newProduct;
                    dataArray = newDataArray;
                }

                // Save updated product data
                saveProductData(dataArray);
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(ProductFrame.this, "Invalid price or quantity format.",
                        "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private String[][] extractDataFromTextArea() {
        String data = productTextArea.getText();
        String[] lines = data.split("\n");
        String[][] dataArray = new String[lines.length][];

        for (int i = 0; i < lines.length; i++) {
            String[] columns = lines[i].split(", ");
            dataArray[i] = columns;
        }

        return dataArray;
    }

    private void saveProductData(String[][] dataArray) {
        try {
            FileWriter writer = new FileWriter("Product.txt");
            for (String[] row : dataArray) {
                StringBuilder line = new StringBuilder();
                for (int i = 0; i < row.length; i++) {
                    line.append(row[i]);
                    if (i < row.length - 1) {
                        line.append(", ");
                    }
                }
                writer.write(line.toString() + "\n");
            }
            writer.close();
            JOptionPane.showMessageDialog(ProductFrame.this, "Product data saved successfully.");
            displayProductData(); // Update product data in JTextArea
        } catch (IOException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(ProductFrame.this, "Error saving product data.", "Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private class SaveButtonClickListener implements ActionListener {
        public void actionPerformed(ActionEvent e) {
            try {
                String content = productTextArea.getText();
                FileWriter writer = new FileWriter("Product.txt");
                writer.write(content);
                writer.close();
                JOptionPane.showMessageDialog(ProductFrame.this, "Product data saved successfully.");
            } catch (IOException ex) {
                ex.printStackTrace();
                JOptionPane.showMessageDialog(ProductFrame.this, "Error saving product data.", "Error",
                        JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private class BackButtonClickListener implements ActionListener {
        public void actionPerformed(ActionEvent e) {
            dispose(); // Close ProductFrame
        }
    }

    public boolean checkProductExists(String productName) {
        try {
            File file = new File("Product.txt");
            Scanner scanner = new Scanner(file);

            while (scanner.hasNextLine()) {
                String line = scanner.nextLine();
                String[] parts = line.split(", ");
                if (parts[0].trim().equalsIgnoreCase(productName)) {
                    scanner.close();
                    return true;
                }
            }
            scanner.close();
        } catch (IOException e) {
            e.printStackTrace();
        }
        return false;
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(new Runnable() {
            public void run() {
                new ProductFrame().setVisible(true);
            }
        });
    }
}
