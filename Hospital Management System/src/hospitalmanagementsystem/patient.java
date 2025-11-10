package hospitalmanagementsystem;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Scanner;

public class patient {

    private Connection connection;
    private Scanner sc;

    public patient(Connection connection, Scanner sc) {
        this.connection = connection;
        this.sc = sc;
    }

    // ✅ Add new patient
    public void addPatient() {
        System.out.println("Enter patient name:");
        String name = sc.next();
        System.out.println("Enter patient age:");
        int age = sc.nextInt();
        System.out.println("Enter patient gender:");
        String gender = sc.next();

        String sql = "INSERT INTO patients(name, age, gender) VALUES (?, ?, ?)"; // ✅ table name fixed

        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, name);
            ps.setInt(2, age);
            ps.setString(3, gender);

            int rowsInserted = ps.executeUpdate();
            if (rowsInserted > 0) {
                System.out.println("✅ Patient added successfully!");
            } else {
                System.out.println("⚠️ Failed to add patient.");
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // ✅ View all patients
    public void viewPatients() {
        String query = "SELECT * FROM patients"; // ✅ table name fixed

        try (PreparedStatement ps = connection.prepareStatement(query);
             ResultSet rs = ps.executeQuery()) {

            System.out.println("Patients:");
            System.out.println("+------------+--------------------+----------+------------+");
            System.out.println("| Patient Id | Name               | Age      | Gender     |");
            System.out.println("+------------+--------------------+----------+------------+");

            boolean hasData = false;

            while (rs.next()) {
                hasData = true;
                int id = rs.getInt("id");
                String name = rs.getString("name");
                int age = rs.getInt("age");
                String gender = rs.getString("gender");

                System.out.printf("| %-10d | %-18s | %-8d | %-10s |\n", id, name, age, gender);
                System.out.println("+------------+--------------------+----------+------------+");
            }

            if (!hasData) {
                System.out.println("No patients found in the system.");
                System.out.println("+------------+--------------------+----------+------------+");
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // ✅ Check if a patient exists by ID
    public boolean getPatientById(int id) {
        String query = "SELECT * FROM patients WHERE id = ?"; // ✅ table name fixed

        try (PreparedStatement ps = connection.prepareStatement(query)) {
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();

            return rs.next(); // returns true if patient found
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return false;
    }
}
