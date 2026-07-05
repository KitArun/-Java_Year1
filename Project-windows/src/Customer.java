import java.io.File;
import java.io.FileNotFoundException;
import java.util.Scanner;

public class Customer extends PersonFrame {
    private String id;
    private String firstName;
    private String lastName;

    public Customer(String[] customerData) {
        super("Customer");
        if (customerData.length >= 3) {
            this.id = customerData[0];
            this.firstName = customerData[1];
            this.lastName = customerData[2];
        } else {
            throw new IllegalArgumentException("Customer data array must contain at least 3 elements: ID, first name, last name");
        }
        displayPersonData();
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return firstName + " " + lastName;
    }

    @Override
    protected void displayPersonData() {
        personTextArea.setText("ID: " + id + "\nName: " + getName());
    }

    @Override
    protected String getFileName() {
        return "Customer.txt";
    }

    public static Customer getCustomerById(String customerId) {
        try (Scanner scanner = new Scanner(new File("Customer.txt"))) {
            while (scanner.hasNextLine()) {
                String line = scanner.nextLine();
                String[] parts = line.split(", ");
                if (parts.length >= 3 && parts[0].equals(customerId)) {
                    return new Customer(parts);
                }
            }
        } catch (FileNotFoundException e) {
            e.printStackTrace();
        }
        return null;
    }
}
