package hospitalmanagementsystem;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class Doctor {

    private Connection connection;

    // ✅ Proper constructor
    public Doctor(Connection connection) {
        this.connection = connection;
    }

    // ✅ View all doctors
    public void viewDoctors() {
        String query = "SELECT * FROM doctor"; // Make sure your table name is 'doctor'

        try (PreparedStatement ps = connection.prepareStatement(query);
             ResultSet rs = ps.executeQuery()) {

            System.out.println("Doctors:");
            System.out.println("+------------+--------------------+------------------+");
            System.out.println("| Doctor Id  | Name               | Specialization   |");
            System.out.println("+------------+--------------------+------------------+");

            boolean hasData = false;

            while (rs.next()) {
                hasData = true;
                int id = rs.getInt("id");
                String name = rs.getString("name");
                String specialization = rs.getString("specialization");

                System.out.printf("| %-10d | %-18s | %-16s |\n", id, name, specialization);
                System.out.println("+------------+--------------------+------------------+");
            }

            if (!hasData) {
                System.out.println("No doctors found in the system.");
                System.out.println("+------------+--------------------+------------------+");
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // ✅ Check if doctor exists by ID
    public boolean getDoctorById(int id) {
        String query = "SELECT * FROM doctor WHERE id = ?";

        try (PreparedStatement ps = connection.prepareStatement(query)) {
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            return rs.next(); // true if doctor exists
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }
}
