package com.lifeflow.services;

import com.lifeflow.models.*;
import java.sql.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.UUID;


public class DatabaseService {

    private static final String DB_URL = "jdbc:mysql://localhost:3306/lifeflow_db";
    private static final String DB_USER = "lifeflow_user";
    private static final String DB_PASSWORD = "passwordofjdbcconnection";

    
    static {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            throw new IllegalStateException("MySQL JDBC Driver not found. Ensure the connector JAR is in the classpath.", e);
        }
    }
    

    private static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
    }

    
    public static User getUserByEmail(String email) {
        String sql = "SELECT * FROM users WHERE email = ?";
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, email);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return new User(
                        UUID.fromString(rs.getString("id")),
                        rs.getString("name"),
                        rs.getString("email"),
                        rs.getString("password"),
                        BloodType.valueOf(rs.getString("blood_type")),
                        Role.valueOf(rs.getString("role")),
                        rs.getString("contact_info")
                    );
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public static Collection<User> getAllUsers() {
        List<User> users = new ArrayList<>();
        String sql = "SELECT * FROM users";
        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                users.add(new User(
                    UUID.fromString(rs.getString("id")),
                    rs.getString("name"),
                    rs.getString("email"),
                    rs.getString("password"),
                    BloodType.valueOf(rs.getString("blood_type")),
                    Role.valueOf(rs.getString("role")),
                    rs.getString("contact_info")
                ));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return users;
    }

    public static void addUser(User user) {
        String sql = "INSERT INTO users(id, name, email, password, blood_type, role, contact_info) VALUES(?,?,?,?,?,?,?)";
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, user.id().toString());
            pstmt.setString(2, user.name());
            pstmt.setString(3, user.email());
            pstmt.setString(4, user.password());
            pstmt.setString(5, user.bloodType().name());
            pstmt.setString(6, user.role().name());
            pstmt.setString(7, user.contactInfo());
            pstmt.executeUpdate();

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public static void updateUser(User user) {
        String sql = "UPDATE users SET name = ?, contact_info = ? WHERE id = ?";
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, user.name());
            pstmt.setString(2, user.contactInfo());
            pstmt.setString(3, user.id().toString());
            pstmt.executeUpdate();
            
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    
    
    public static List<Donation> getDonations() {
        List<Donation> donations = new ArrayList<>();
        String sql = "SELECT * FROM donations ORDER BY donation_date DESC";
        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                donations.add(new Donation(
                    UUID.fromString(rs.getString("id")),
                    rs.getString("user_id") != null ? UUID.fromString(rs.getString("user_id")) : null,
                    rs.getString("hospital_name"),
                    BloodType.valueOf(rs.getString("blood_type")),
                    rs.getDate("donation_date").toLocalDate(),
                    DonationStatus.valueOf(rs.getString("status"))
                ));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return donations;
    }
    
    public static void addDonation(Donation donation) {
        String sql = "INSERT INTO donations(id, user_id, hospital_name, blood_type, donation_date, status) VALUES(?,?,?,?,?,?)";
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, donation.id().toString());
            pstmt.setString(2, donation.userId().toString());
            pstmt.setString(3, donation.hospitalName());
            pstmt.setString(4, donation.bloodType().name());
            pstmt.setDate(5, Date.valueOf(donation.date()));
            pstmt.setString(6, donation.status().name());
            pstmt.executeUpdate();

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    
    public static List<Appointment> getAppointments() {
        List<Appointment> appointments = new ArrayList<>();
        String sql = "SELECT * FROM appointments ORDER BY appointment_date DESC";
         try (Connection conn = getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                appointments.add(new Appointment(
                    UUID.fromString(rs.getString("id")),
                    rs.getString("user_id") != null ? UUID.fromString(rs.getString("user_id")) : null,
                    rs.getTimestamp("appointment_date").toLocalDateTime(),
                    rs.getString("location"),
                    rs.getString("status")
                ));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return appointments;
    }

    public static void addAppointment(Appointment appointment) {
        String sql = "INSERT INTO appointments(id, user_id, appointment_date, location, status) VALUES(?,?,?,?,?)";
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, appointment.id().toString());
            pstmt.setString(2, appointment.userId().toString());
            pstmt.setTimestamp(3, Timestamp.valueOf(appointment.appointmentDate()));
            pstmt.setString(4, appointment.location());
            pstmt.setString(5, appointment.status());
            pstmt.executeUpdate();

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public static void removeAppointment(UUID appointmentId) {
        String sql = "DELETE FROM appointments WHERE id = ?";
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, appointmentId.toString());
            pstmt.executeUpdate();
            
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    
     public static List<Notification> getNotifications() {
        List<Notification> notifications = new ArrayList<>();
        String sql = "SELECT * FROM notifications ORDER BY timestamp DESC";
        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                notifications.add(new Notification(
                    UUID.fromString(rs.getString("id")),
                    rs.getString("user_id") != null ? UUID.fromString(rs.getString("user_id")) : null,
                    rs.getString("message"),
                    rs.getBoolean("read_status"),
                    rs.getTimestamp("timestamp").toLocalDateTime()
                ));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return notifications;
    }

    public static void addNotification(Notification notification) {
        String sql = "INSERT INTO notifications(id, user_id, message, read_status, timestamp) VALUES(?,?,?,?,?)";
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, notification.id().toString());
            pstmt.setString(2, notification.userId().toString());
            pstmt.setString(3, notification.message());
            pstmt.setBoolean(4, notification.readStatus());
            pstmt.setTimestamp(5, Timestamp.valueOf(notification.timestamp()));
            pstmt.executeUpdate();

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}

