package com.lifeflow.services;

import com.lifeflow.models.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;
import java.util.UUID;


public class DataService {

   
    public static User getUserByEmail(String email) {
        return DatabaseService.getUserByEmail(email);
    }

    public static Collection<User> getAllUsers() {
        return DatabaseService.getAllUsers();
    }

    public static void addUser(User user) {
        DatabaseService.addUser(user);
    }

    public static void updateUser(User user) {
        DatabaseService.updateUser(user);
    }

    
    public static List<Donation> getDonations() {
        return DatabaseService.getDonations();
    }
    
    public static void addDonation(Donation donation) {
        DatabaseService.addDonation(donation);
    }

    
    public static List<Appointment> getAppointments() {
        return DatabaseService.getAppointments();
    }
    
    public static void addAppointment(Appointment appointment) {
        DatabaseService.addAppointment(appointment);
    }

    public static void removeAppointment(UUID appointmentId) {
        DatabaseService.removeAppointment(appointmentId);
    }

    
    public static List<Notification> getNotifications() {
        return DatabaseService.getNotifications();
    }
    
    public static void addNotification(Notification notification) {
        DatabaseService.addNotification(notification);
    }

    
    public static void seedInitialData() {
        
        if (getUserByEmail("admin@lifeflow.com") != null) {
            System.out.println("Database already contains data. Skipping initial seed.");
            return;
        }
        
        System.out.println("Seeding initial data into the database...");

       
        User donor = new User(UUID.randomUUID(), "Jane Donor", "donor@lifeflow.com", "password123", BloodType.O_POSITIVE, Role.DONOR, "555-111-2222");
        User admin = new User(UUID.randomUUID(), "Dr. Admin", "admin@lifeflow.com", "adminpass", BloodType.A_NEGATIVE, Role.HOSPITAL_ADMIN, "555-333-4444");
        addUser(donor);
        addUser(admin);

        
        addDonation(new Donation(UUID.randomUUID(), admin.id(), "City General Hospital", BloodType.AB_NEGATIVE, LocalDate.now().plusDays(3), DonationStatus.URGENT));
        addDonation(new Donation(UUID.randomUUID(), donor.id(), "Community Clinic", BloodType.O_POSITIVE, LocalDate.now().minusDays(20), DonationStatus.FULFILLED));
        addDonation(new Donation(UUID.randomUUID(), admin.id(), "Downtown Medical", BloodType.A_POSITIVE, LocalDate.now().plusDays(15), DonationStatus.PENDING));

        
        addAppointment(new Appointment(UUID.randomUUID(), donor.id(), LocalDateTime.now().plusDays(10), "Main Donation Center", "Confirmed"));
        addAppointment(new Appointment(UUID.randomUUID(), donor.id(), LocalDateTime.now().minusDays(30), "Red Cross Van", "Completed"));

        
        addNotification(new Notification(UUID.randomUUID(), donor.id(), "Your upcoming appointment is confirmed for " + LocalDateTime.now().plusDays(10).format(java.time.format.DateTimeFormatter.ofPattern("MMM dd")), false, LocalDateTime.now()));
        addNotification(new Notification(UUID.randomUUID(), donor.id(), "Thank you for your past donation!", true, LocalDateTime.now().minusDays(5)));
        addNotification(new Notification(UUID.randomUUID(), admin.id(), "Welcome to your administrator dashboard.", false, LocalDateTime.now()));

        System.out.println("Initial data seeding complete.");
    }
}

