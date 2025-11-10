package hospitalmanagementsystem;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Scanner;

public class HospitalManagementSystem {

    public static void main(String[] args) {
        try {
            // Load MySQL Driver
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            e.printStackTrace();
        }

        Scanner scanner = new Scanner(System.in);

        try (Connection con = DriverManager.getConnection("jdbc:mysql://localhost:3306/hospital", "root", "root")) {

            patient patientObj = new patient(con, scanner);
            Doctor doctorObj = new Doctor(con);

            while (true) {
                System.out.println("\nHOSPITAL MANAGEMENT SYSTEM");
                System.out.println("1. Add Patient");
                System.out.println("2. View Patients");
                System.out.println("3. View Doctors");
                System.out.println("4. Book Appointment");
                System.out.println("5. Exit");
                System.out.print("Enter your choice: ");
                int choice = scanner.nextInt();

                switch (choice) {
                    case 1:
                        patientObj.addPatient();
                        break;
                    case 2:
                        patientObj.viewPatients();
                        break;
                    case 3:
                        doctorObj.viewDoctors();
                        break;
                    case 4:
                        bookAppointment(patientObj, doctorObj, con, scanner);
                        break;
                    case 5:
                        System.out.println("THANK YOU FOR USING HOSPITAL MANAGEMENT SYSTEM!");
                        scanner.close();
                        return;
                    default:
                        System.out.println("Enter a valid choice!");
                        break;
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // ✅ Book appointment method
    public static void bookAppointment(patient patientObj, Doctor doctorObj, Connection connection, Scanner scanner) {
        System.out.print("Enter Patient Id: ");
        int patientId = scanner.nextInt();

        System.out.print("Enter Doctor Id: ");
        int doctorId = scanner.nextInt();

        System.out.print("Enter appointment date (YYYY-MM-DD): ");
        String appointmentDate = scanner.next();

        if (patientObj.getPatientById(patientId) && doctorObj.getDoctorById(doctorId)) {
            if (checkDoctorAvailability(doctorId, appointmentDate, connection)) {
                String appointmentQuery = "INSERT INTO appointments(patient_id, doctor_id, appointment_date) VALUES(?, ?, ?)";
                try (PreparedStatement ps = connection.prepareStatement(appointmentQuery)) {
                    ps.setInt(1, patientId);
                    ps.setInt(2, doctorId);
                    ps.setString(3, appointmentDate);

                    int rowsAffected = ps.executeUpdate();
                    if (rowsAffected > 0) {
                        System.out.println("✅ Appointment booked successfully!");
                    } else {
                        System.out.println("⚠️ Failed to book appointment.");
                    }
                } catch (SQLException e) {
                    e.printStackTrace();
                }
            } else {
                System.out.println("⚠️ Doctor is not available on this date!");
            }
        } else {
            System.out.println("⚠️ Either doctor or patient does not exist!");
        }
    }

    // ✅ Check doctor availability
    public static boolean checkDoctorAvailability(int doctorId, String appointmentDate, Connection connection) {
        String query = "SELECT COUNT(*) FROM appointments WHERE doctor_id = ? AND appointment_date = ?";
        try (PreparedStatement ps = connection.prepareStatement(query)) {
            ps.setInt(1, doctorId);
            ps.setString(2, appointmentDate);

            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                int count = rs.getInt(1);
                return count == 0; // available if no existing appointments
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }
}
