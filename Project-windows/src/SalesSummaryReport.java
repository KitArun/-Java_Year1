import javax.swing.*;
import java.awt.*;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileWriter;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.Scanner;
import java.text.DecimalFormat;

public class SalesSummaryReport extends JFrame {

    private JTextArea summaryArea;

    public SalesSummaryReport() {
        setTitle("Sales Summary Report");
        setSize(500, 450);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        summaryArea = new JTextArea();
        summaryArea.setFont(new Font("Arial", Font.BOLD, 16));
        summaryArea.setEditable(false);
        JScrollPane scrollPane = new JScrollPane(summaryArea);

        JButton saveButton = new JButton("Save as Text File");
        saveButton.addActionListener(e -> saveReport());

        JButton backButton = new JButton("Back");
        backButton.addActionListener(e -> {
            dispose(); // Close the current frame
        });

        JPanel buttonPanel = new JPanel();
        buttonPanel.add(saveButton);
        buttonPanel.add(backButton);

        add(buttonPanel, BorderLayout.SOUTH);
        add(scrollPane, BorderLayout.CENTER);
    }

    public void generateReport() {
        Map<String, Double> productSales = new HashMap<>();
        Map<String, Integer> productQuantities = new HashMap<>();

        double totalRevenue = 0.0;

        try (Scanner scanner = new Scanner(new File("SaleRecord.txt"))) {
            while (scanner.hasNextLine()) {
                String line = scanner.nextLine();
                String[] parts = line.split(" - ");
                if (parts.length >= 4) {
                    String productName = parts[0];
                    int quantity = Integer.parseInt(parts[2].split(": ")[1]);
                    double totalPrice = Double.parseDouble(parts[3].split(": ")[1]);

                    double currentTotalPrice = productSales.getOrDefault(productName, 0.0);
                    productSales.put(productName, currentTotalPrice + totalPrice);
                    totalRevenue += totalPrice;

                    productQuantities.put(productName, productQuantities.getOrDefault(productName, 0) + quantity);
                }
            }
        } catch (FileNotFoundException e) {
            e.printStackTrace();
        }

        StringBuilder reportBuilder = new StringBuilder();
        reportBuilder.append("Sales Summary Report:\n");
        // เรียงลำดับตามชื่อสินค้า
        for (Map.Entry<String, Double> entry : productSales.entrySet()) {
            reportBuilder.append("Product: ").append(entry.getKey())
                    .append("\n  Quantity Sold: ").append(productQuantities.get(entry.getKey()))
                    .append(" = Total Revenue: ").append(formatCurrency(entry.getValue()))
                    .append("\n");
        }

        reportBuilder.append("\nTotal Revenue: ").append(formatCurrency(totalRevenue)).append("\n");

        summaryArea.setText(reportBuilder.toString());
    }

    private String formatCurrency(double value) {
        DecimalFormat decimalFormat = new DecimalFormat("#,##0.00");
        return decimalFormat.format(value);
    }

    private void saveReport() {
        // Generate file name based on current date
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
        String fileName = dateFormat.format(new Date()) + ".txt";

        // Get the report content from the JTextArea
        String reportContent = summaryArea.getText();

        try {
            // Write report content to the file
            FileWriter writer = new FileWriter(fileName);
            writer.write(reportContent);
            writer.close();
            JOptionPane.showMessageDialog(this, "Report saved as: " + fileName, "Save Successful",
                    JOptionPane.INFORMATION_MESSAGE);
            dispose();
            new SalesSummaryReport().setVisible(true);

            // Clear content of SaleRecord.txt after saving report
            clearSaleRecordFile();
        } catch (IOException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error saving report.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void clearSaleRecordFile() {
        try {
            FileWriter writer = new FileWriter("SaleRecord.txt", false); // Set append to false to overwrite existing
            writer.close();
        } catch (IOException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error clearing SaleRecord.txt.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            SalesSummaryReport reportFrame = new SalesSummaryReport();
            reportFrame.generateReport(); // Generate report when the frame is shown
            reportFrame.setVisible(true);
        });
    }
}