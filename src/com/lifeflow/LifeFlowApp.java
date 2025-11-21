package com.lifeflow;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.event.ActionEvent;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

import com.lifeflow.models.Appointment;
import com.lifeflow.models.BloodType;
import com.lifeflow.models.Donation;
import com.lifeflow.models.DonationStatus;
import com.lifeflow.models.Notification;
import com.lifeflow.models.Role;
import com.lifeflow.models.User;
import com.lifeflow.services.DataService;
import com.lifeflow.ui.Theme;
import com.lifeflow.ui.components.ActionButtonEditor;
import com.lifeflow.ui.components.ActionButtonRenderer;
import com.lifeflow.ui.components.AvatarPanel;
import com.lifeflow.ui.components.StatusCellRenderer;


public class LifeFlowApp extends JFrame {

    private User currentUser;
    private final CardLayout cardLayout = new CardLayout();
    private final JPanel mainPanel = new JPanel(cardLayout);
    private final Map<String, JButton> sidebarButtons = new ConcurrentHashMap<>();

    
    private JPanel dashboardPanel;
    private JPanel appointmentsPanel;
    private JPanel requestsPanel;
    private JPanel profilePanel;
    private JPanel notificationsPanel;

    
    public static void main(String[] args) {
        DataService.seedInitialData();
        
        SwingUtilities.invokeLater(() -> {
            try {
                
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception e) {
                e.printStackTrace();
            }
            new LifeFlowApp().setVisible(true);
        });
    }

    public LifeFlowApp() {
        setTitle("LifeFlow - Blood Donation Management");
        setSize(1200, 800);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        mainPanel.add(createLoginPanel(), "LOGIN");
        mainPanel.add(createRegisterPanel(), "REGISTER");

        add(mainPanel);
    }

    private JPanel createLoginPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(Theme.BACKGROUND_COLOR);
        panel.setBorder(new EmptyBorder(20, 20, 20, 20));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 5, 10, 5);
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;c
        gbc.anchor = GridBagConstraints.CENTER;

        JLabel titleLabel = new JLabel("Welcome to LifeFlow");
        titleLabel.setFont(Theme.TITLE_FONT);
        titleLabel.setForeground(Theme.FONT_COLOR);
        panel.add(titleLabel, gbc);

        gbc.gridy++;
        JLabel subtitleLabel = new JLabel("Sign in or create an account to continue.");
        subtitleLabel.setFont(Theme.MAIN_FONT);
        subtitleLabel.setForeground(Theme.FONT_COLOR_LIGHT);
        panel.add(subtitleLabel, gbc);

        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.gridwidth = 1;
        gbc.gridy++;
        gbc.anchor = GridBagConstraints.EAST;
        panel.add(new JLabel("Email:"), gbc);

        gbc.gridx = 1;
        gbc.anchor = GridBagConstraints.WEST;
        JTextField emailField = new JTextField(25);
        emailField.setFont(Theme.MAIN_FONT);
        panel.add(emailField, gbc);

        gbc.gridy++;
        gbc.gridx = 0;
        gbc.anchor = GridBagConstraints.EAST;
        panel.add(new JLabel("Password:"), gbc);

        gbc.gridx = 1;
        gbc.anchor = GridBagConstraints.WEST;
        JPasswordField passwordField = new JPasswordField(25);
        passwordField.setFont(Theme.MAIN_FONT);
        panel.add(passwordField, gbc);

        gbc.gridy++;
        gbc.gridx = 0;
        gbc.gridwidth = 2;
        gbc.anchor = GridBagConstraints.CENTER;
        gbc.insets = new Insets(20, 5, 5, 5);
        JButton loginButton = new JButton("Login");
        Theme.stylePrimaryButton(loginButton);
        panel.add(loginButton, gbc);

        gbc.gridy++;
        gbc.insets = new Insets(5, 5, 5, 5);
        JButton registerSwitchButton = new JButton("Don't have an account? Register");
        Theme.styleLinkButton(registerSwitchButton);
        panel.add(registerSwitchButton, gbc);

        loginButton.addActionListener((ActionEvent e) -> {
            String email = emailField.getText();
            String password = new String(passwordField.getPassword());
            User user = DataService.getUserByEmail(email);
            if (user != null && user.password().equals(password)) {
                currentUser = user;
                setupMainAppUI();
                handleNavigation(new ActionEvent(this, ActionEvent.ACTION_PERFORMED, "Dashboard"));
            } else {
                JOptionPane.showMessageDialog(this, "Invalid email or password.", "Login Failed", JOptionPane.ERROR_MESSAGE);
            }
        });

        registerSwitchButton.addActionListener(e -> cardLayout.show(mainPanel, "REGISTER"));

        
        JPanel wrapper = new JPanel(new GridBagLayout());
        wrapper.setBackground(Theme.BACKGROUND_COLOR);
        wrapper.add(panel);
        return wrapper;
    }

    private JPanel createRegisterPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(Theme.CARD_BACKGROUND);
        panel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(Color.LIGHT_GRAY, 1, true),
            new EmptyBorder(20,40,20,40)
        ));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.anchor = GridBagConstraints.WEST;

        
        JTextField nameField = new JTextField(20);
        JTextField emailField = new JTextField(20);
        JPasswordField passwordField = new JPasswordField(20);
        JTextField contactField = new JTextField(20);
        JComboBox<BloodType> bloodTypeBox = new JComboBox<>(BloodType.values());

        addField(panel, gbc, "Full Name:", nameField, 0);
        addField(panel, gbc, "Email:", emailField, 1);
        addField(panel, gbc, "Password:", passwordField, 2);
        addField(panel, gbc, "Contact Info:", contactField, 3);
        addField(panel, gbc, "Blood Type:", bloodTypeBox, 4);

        gbc.gridy = 5;
        gbc.gridx = 0;
        gbc.gridwidth = 2;
        gbc.anchor = GridBagConstraints.CENTER;
        gbc.insets = new Insets(20, 5, 5, 5);
        JButton registerButton = new JButton("Register");
        Theme.stylePrimaryButton(registerButton);
        panel.add(registerButton, gbc);

        gbc.gridy++;
        gbc.insets = new Insets(5, 5, 5, 5);
        JButton loginSwitchButton = new JButton("Already have an account? Login");
        Theme.styleLinkButton(loginSwitchButton);
        panel.add(loginSwitchButton, gbc);

        registerButton.addActionListener(e -> {
            String email = emailField.getText();
            if (DataService.getUserByEmail(email) != null) {
                JOptionPane.showMessageDialog(this, "Email already exists.", "Registration Failed", JOptionPane.ERROR_MESSAGE);
                return;
            }
            User newUser = new User(UUID.randomUUID(), nameField.getText(), email, new String(passwordField.getPassword()), (BloodType) bloodTypeBox.getSelectedItem(), Role.DONOR, contactField.getText());
            DataService.addUser(newUser);
            JOptionPane.showMessageDialog(this, "Registration successful! Please log in.");
            cardLayout.show(mainPanel, "LOGIN");
        });

        loginSwitchButton.addActionListener(e -> cardLayout.show(mainPanel, "LOGIN"));
        
        JPanel wrapper = new JPanel(new GridBagLayout());
        wrapper.setBackground(Theme.BACKGROUND_COLOR);
        wrapper.add(panel);
        return wrapper;
    }

    private void addField(JPanel panel, GridBagConstraints gbc, String labelText, JComponent component, int yPos) {
        gbc.gridx = 0;
        gbc.gridy = yPos;
        gbc.anchor = GridBagConstraints.EAST;
        JLabel label = new JLabel(labelText);
        label.setFont(Theme.MAIN_FONT);
        panel.add(label, gbc);
        gbc.gridx = 1;
        gbc.anchor = GridBagConstraints.WEST;
        component.setFont(Theme.MAIN_FONT);
        panel.add(component, gbc);
    }

    private void setupMainAppUI() {
        JPanel mainAppPanel = new JPanel(new BorderLayout());
        mainAppPanel.setBackground(Theme.BACKGROUND_COLOR);

        // Sidebar
        JPanel sidebar = new JPanel(new BorderLayout());
        sidebar.setBackground(Theme.SIDEBAR_COLOR);
        sidebar.setBorder(BorderFactory.createMatteBorder(0, 0, 0, 1, new Color(222, 226, 230)));
        sidebar.setPreferredSize(new Dimension(220, 0));

        JLabel logo = new JLabel("LifeFlow", SwingConstants.CENTER);
        logo.setFont(Theme.TITLE_FONT);
        logo.setForeground(Theme.PRIMARY_COLOR);
        logo.setBorder(new EmptyBorder(20,10,20,10));
        sidebar.add(logo, BorderLayout.NORTH);

        JPanel buttonPanel = new JPanel(new GridBagLayout());
        buttonPanel.setBackground(Theme.SIDEBAR_COLOR);
        buttonPanel.setBorder(new EmptyBorder(15, 10, 15, 10));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.weightx = 1.0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.NORTH;

        String[] buttons = {"Dashboard", "Appointments", "Requests", "Profile", "Notifications", "Logout"};
        for (String btnText : buttons) {
            JButton button = new JButton(btnText);
            Theme.styleSidebarButton(button);
            button.addActionListener(this::handleNavigation);
            sidebarButtons.put(btnText, button);
            buttonPanel.add(button, gbc);
            gbc.gridy++;
        }
        
        gbc.weighty = 1.0;
        buttonPanel.add(Box.createVerticalGlue(), gbc);

        sidebar.add(buttonPanel, BorderLayout.CENTER);


        mainAppPanel.add(sidebar, BorderLayout.WEST);

    
        mainPanel.removeAll();
        
        dashboardPanel = createDashboardPanel();
        appointmentsPanel = createAppointmentsPanel();
        requestsPanel = createRequestsPanel();
        profilePanel = createProfilePanel();
        notificationsPanel = createNotificationsPanel();


        mainPanel.add(dashboardPanel, "DASHBOARD");
        mainPanel.add(appointmentsPanel, "APPOINTMENTS");
        mainPanel.add(requestsPanel, "REQUESTS");
        mainPanel.add(profilePanel, "PROFILE");
        mainPanel.add(notificationsPanel, "NOTIFICATIONS");
        
        mainAppPanel.add(mainPanel, BorderLayout.CENTER);

        getContentPane().removeAll();
        add(mainAppPanel);
        revalidate();
        repaint();
    }

    private void handleNavigation(ActionEvent e) {
        String command = e.getActionCommand();
        if ("Logout".equals(command)) {
            currentUser = null;
            this.dispose();
            SwingUtilities.invokeLater(() -> new LifeFlowApp().setVisible(true));
            return;
        }
        
        sidebarButtons.forEach((text, button) -> {
            button.setBackground(text.equals(command) ? Theme.PRIMARY_COLOR : Theme.SIDEBAR_COLOR);
            button.setForeground(text.equals(command) ? Color.WHITE : Theme.FONT_COLOR);
        });

       
        if ("Dashboard".equals(command) || "Appointments".equals(command) || "Requests".equals(command) || "Profile".equals(command) || "Notifications".equals(command)) {
             refreshAllPanels();
        }
        
        cardLayout.show(mainPanel, command.toUpperCase());
    }

    private void refreshAllPanels() {
        mainPanel.remove(dashboardPanel);
        dashboardPanel = createDashboardPanel();
        mainPanel.add(dashboardPanel, "DASHBOARD");

        mainPanel.remove(appointmentsPanel);
        appointmentsPanel = createAppointmentsPanel();
        mainPanel.add(appointmentsPanel, "APPOINTMENTS");
        
        mainPanel.remove(requestsPanel);
        requestsPanel = createRequestsPanel();
        mainPanel.add(requestsPanel, "REQUESTS");

        mainPanel.remove(profilePanel);
        profilePanel = createProfilePanel();
        mainPanel.add(profilePanel, "PROFILE");

        mainPanel.remove(notificationsPanel);
        notificationsPanel = createNotificationsPanel();
        mainPanel.add(notificationsPanel, "NOTIFICATIONS");
        
        mainPanel.revalidate();
        mainPanel.repaint();
    }

    private JPanel createPage(String title, JComponent content) {
        JPanel panel = new JPanel(new BorderLayout(15, 15));
        panel.setBackground(Theme.BACKGROUND_COLOR);
        panel.setBorder(new EmptyBorder(20, 20, 20, 20));

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(Theme.TITLE_FONT);
        titleLabel.setForeground(Theme.FONT_COLOR);
        panel.add(titleLabel, BorderLayout.NORTH);
        panel.add(content, BorderLayout.CENTER);

        return panel;
    }

    private JPanel createDashboardPanel() {
        return currentUser.isAdmin() ? createAdminDashboard() : createDonorDashboard();
    }

    private JPanel createDonorDashboard() {
        JPanel content = new JPanel(new BorderLayout(15, 15));
        content.setBackground(Theme.BACKGROUND_COLOR);

        JPanel statsPanel = new JPanel(new GridLayout(1, 3, 15, 15));
        statsPanel.setBackground(Theme.BACKGROUND_COLOR);
        long donations = DataService.getDonations().stream().filter(d -> d.userId().equals(currentUser.id()) && d.status() == DonationStatus.FULFILLED).count();
        String nextAppt = DataService.getAppointments().stream().filter(a -> a.userId().equals(currentUser.id()) && a.appointmentDate().isAfter(LocalDateTime.now()))
                .min(Comparator.comparing(Appointment::appointmentDate)).map(a -> a.appointmentDate().format(DateTimeFormatter.ofPattern("MMM dd, yyyy"))).orElse("None Scheduled");

        statsPanel.add(Theme.createStatCard("Donations Made", "" + donations));
        statsPanel.add(Theme.createStatCard("Lives Saved", "" + (donations * 3)));
        statsPanel.add(Theme.createStatCard("Next Appointment", nextAppt));
        content.add(statsPanel, BorderLayout.NORTH);

        String[] columnNames = {"Hospital", "Blood Type", "Needed By", "Status"};
        DefaultTableModel tableModel = new DefaultTableModel(columnNames, 0) { @Override public boolean isCellEditable(int r, int c) { return false; }};
        JTable table = new JTable(tableModel);
        Theme.styleTable(table);
        table.getColumn("Status").setCellRenderer(new StatusCellRenderer());

        DataService.getDonations().stream().filter(d -> d.status() == DonationStatus.URGENT).limit(5).forEach(d -> tableModel.addRow(new Object[]{ d.hospitalName(), d.bloodType().name().replace('_', ' '), d.date().format(DateTimeFormatter.ofPattern("MMM dd, yyyy")), d.status().toString() }));

        JPanel tablePanel = Theme.createCardWithTable("Urgent Donation Requests", new JScrollPane(table));
        content.add(tablePanel, BorderLayout.CENTER);

        return createPage("Welcome back, " + currentUser.name() + "!", content);
    }

    private JPanel createAdminDashboard() {
        JPanel content = new JPanel(new BorderLayout(15, 15));
        content.setBackground(Theme.BACKGROUND_COLOR);

        JPanel statsPanel = new JPanel(new GridLayout(1, 3, 15, 15));
        statsPanel.setBackground(Theme.BACKGROUND_COLOR);
        long totalDonors = DataService.getAllUsers().stream().filter(u -> u.role() == Role.DONOR).count();
        long pendingRequests = DataService.getDonations().stream().filter(d -> d.status() != DonationStatus.FULFILLED).count();
        long scheduledAppointments = DataService.getAppointments().stream().filter(a -> a.appointmentDate().isAfter(LocalDateTime.now())).count();

        statsPanel.add(Theme.createStatCard("Total Donors", "" + totalDonors));
        statsPanel.add(Theme.createStatCard("Pending Requests", "" + pendingRequests));
        statsPanel.add(Theme.createStatCard("Scheduled Appointments", "" + scheduledAppointments));
        content.add(statsPanel, BorderLayout.NORTH);

        String[] columnNames = {"Hospital", "Blood Type", "Date", "Status"};
        DefaultTableModel tableModel = new DefaultTableModel(columnNames, 0) { @Override public boolean isCellEditable(int r, int c) { return false; }};
        JTable table = new JTable(tableModel);
        Theme.styleTable(table);
        table.getColumn("Status").setCellRenderer(new StatusCellRenderer());

        DataService.getDonations().stream().sorted(Comparator.comparing(Donation::date).reversed()).forEach(d -> tableModel.addRow(new Object[]{ d.hospitalName(), d.bloodType().name().replace('_', ' '), d.date().format(DateTimeFormatter.ofPattern("MMM dd, yyyy")), d.status().toString() }));
        
        JPanel tablePanel = Theme.createCardWithTable("All Donation Requests", new JScrollPane(table));
        content.add(tablePanel, BorderLayout.CENTER);
        
        return createPage("Administrator Dashboard", content);
    }

    private JPanel createAppointmentsPanel() {
        JPanel content = new JPanel(new GridLayout(2, 1, 15, 15));
        content.setOpaque(false);
        
        String[] columnNames = {"ID", "Location", "Date & Time", "Status", "Action"};
        DefaultTableModel tableModel = new DefaultTableModel(columnNames, 0){ @Override public boolean isCellEditable(int r, int c) { return c == 4; }};
        JTable table = new JTable(tableModel);
        Theme.styleTable(table);
        table.removeColumn(table.getColumnModel().getColumn(0)); // Hide ID column
        table.getColumn("Status").setCellRenderer(new StatusCellRenderer());


        DataService.getAppointments().stream().filter(a -> a.userId().equals(currentUser.id())).sorted(Comparator.comparing(Appointment::appointmentDate).reversed()).forEach(a -> tableModel.addRow(new Object[]{ a.id(), a.location(), a.appointmentDate().format(DateTimeFormatter.ofPattern("MMM dd, yyyy, hh:mm a")), a.status(), "Cancel" }));
        
        table.getColumn("Action").setCellRenderer(new ActionButtonRenderer());
        table.getColumn("Action").setCellEditor(new ActionButtonEditor(new JCheckBox(), table, "Cancel Appointment"));
        
        JPanel tablePanel = Theme.createCardWithTable("Your Appointments", new JScrollPane(table));
        content.add(tablePanel);

        JPanel formCard = new JPanel(new BorderLayout());
        formCard.setBackground(Theme.CARD_BACKGROUND);
        formCard.setBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY, 1, true));

        JLabel formTitle = new JLabel("Schedule New Appointment");
        formTitle.setFont(Theme.HEADING_FONT);
        formTitle.setBorder(new EmptyBorder(10,10,10,10));
        formCard.add(formTitle, BorderLayout.NORTH);

        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBackground(Theme.CARD_BACKGROUND);
        formPanel.setBorder(new EmptyBorder(10,10,10,10));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.anchor = GridBagConstraints.WEST;

        JTextField locationField = new JTextField("Main Donation Center", 20);
        JTextField dateField = new JTextField(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm").format(LocalDateTime.now().plusDays(1)), 20);
        
        gbc.gridwidth = 1;
        addField(formPanel, gbc, "Location:", locationField, 1);
        addField(formPanel, gbc, "Date (yyyy-MM-dd HH:mm):", dateField, 2);

        gbc.gridy = 3;
        gbc.gridx = 1;
        gbc.anchor = GridBagConstraints.WEST;
        JButton scheduleButton = new JButton("Schedule");
        Theme.stylePrimaryButton(scheduleButton);
        formPanel.add(scheduleButton, gbc);

        scheduleButton.addActionListener(e -> {
            try {
                LocalDateTime dateTime = LocalDateTime.parse(dateField.getText(), DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"));
                DataService.addAppointment(new Appointment(UUID.randomUUID(), currentUser.id(), dateTime, locationField.getText(), "Confirmed"));
                DataService.addNotification(new Notification(UUID.randomUUID(), currentUser.id(), "New appointment scheduled for " + dateTime.format(DateTimeFormatter.ofPattern("MMM dd, yyyy, hh:mm a")), false, LocalDateTime.now()));
                JOptionPane.showMessageDialog(this, "Appointment scheduled successfully!");
                refreshAllPanels();
                handleNavigation(new ActionEvent(this, ActionEvent.ACTION_PERFORMED, "Appointments"));
            } catch (DateTimeParseException ex) {
                JOptionPane.showMessageDialog(this, "Invalid date/time format. Please use yyyy-MM-dd HH:mm.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        });
        
        formCard.add(formPanel, BorderLayout.CENTER);
        content.add(formCard);

        return createPage("Manage Appointments", content);
    }

    private JPanel createRequestsPanel() {
        String[] columnNames = {"Hospital", "Blood Type", "Date", "Status"};
        DefaultTableModel tableModel = new DefaultTableModel(columnNames, 0) { @Override public boolean isCellEditable(int r, int c) { return false; }};
        JTable table = new JTable(tableModel);
        Theme.styleTable(table);
        table.getColumn("Status").setCellRenderer(new StatusCellRenderer());

        DataService.getDonations().stream().sorted(Comparator.comparing(Donation::date).reversed()).forEach(d -> tableModel.addRow(new Object[]{ d.hospitalName(), d.bloodType().name().replace('_', ' '), d.date().format(DateTimeFormatter.ofPattern("MMM dd, yyyy")), d.status().toString() }));

        JPanel tablePanel = Theme.createCardWithTable("All Current Requests", new JScrollPane(table));
        
        if (currentUser.isAdmin()) {
            JButton newRequestButton = new JButton("New Request");
            Theme.stylePrimaryButton(newRequestButton);
            newRequestButton.addActionListener(e -> showNewRequestDialog());
            JPanel buttonContainer = new JPanel(new FlowLayout(FlowLayout.RIGHT));
            buttonContainer.setOpaque(false);
            buttonContainer.add(newRequestButton);
            
            Component header = ((BorderLayout)tablePanel.getLayout()).getLayoutComponent(BorderLayout.NORTH);
            if (header instanceof JPanel) {
                 ((JPanel) header).add(buttonContainer, BorderLayout.EAST);
            }
        }

        return createPage("Donation Requests", tablePanel);
    }
    
    private void showNewRequestDialog() {
        JTextField hospitalField = new JTextField();
        JComboBox<BloodType> bloodTypeBox = new JComboBox<>(BloodType.values());
        JTextField dateField = new JTextField(LocalDate.now().plusDays(1).toString());

        final JComponent[] inputs = new JComponent[] { new JLabel("Hospital Name"), hospitalField, new JLabel("Blood Type"), bloodTypeBox, new JLabel("Date Needed (yyyy-MM-dd)"), dateField };
        int result = JOptionPane.showConfirmDialog(this, inputs, "Create New Donation Request", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (result == JOptionPane.OK_OPTION) {
            try {
                LocalDate date = LocalDate.parse(dateField.getText());
                Donation newRequest = new Donation(UUID.randomUUID(), currentUser.id(), hospitalField.getText(), (BloodType) bloodTypeBox.getSelectedItem(), date, DonationStatus.URGENT);
                DataService.addDonation(newRequest);
                
                // Notify all users of the new urgent request
                DataService.getAllUsers().forEach(u -> DataService.addNotification(new Notification(UUID.randomUUID(), u.id(), "New urgent request for " + newRequest.bloodType(), false, LocalDateTime.now())));
                
                JOptionPane.showMessageDialog(this, "Request posted successfully!");
                refreshAllPanels();
                handleNavigation(new ActionEvent(this, ActionEvent.ACTION_PERFORMED, "Requests"));
            } catch (DateTimeParseException ex) {
                JOptionPane.showMessageDialog(this, "Invalid date format.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private JPanel createNotificationsPanel() {
        JPanel container = new JPanel();
        container.setLayout(new BoxLayout(container, BoxLayout.Y_AXIS));
        container.setBackground(Theme.CARD_BACKGROUND);

        List<Notification> userNotifications = DataService.getNotifications().stream()
            .filter(n -> n.userId().equals(currentUser.id()))
            .sorted(Comparator.comparing(Notification::timestamp).reversed())
            .collect(Collectors.toList());

        if (userNotifications.isEmpty()) {
            JLabel emptyLabel = new JLabel("You have no new notifications.", SwingConstants.CENTER);
            emptyLabel.setFont(Theme.MAIN_FONT);
            emptyLabel.setForeground(Theme.FONT_COLOR_LIGHT);
            emptyLabel.setBorder(new EmptyBorder(50,0,50,0));
            container.add(emptyLabel);
        } else {
            for (Notification n : userNotifications) {
                JPanel notificationCard = new JPanel(new BorderLayout(10, 5));
                notificationCard.setBackground(Theme.CARD_BACKGROUND);
                notificationCard.setBorder(BorderFactory.createCompoundBorder( BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(230, 230, 230)), new EmptyBorder(15, 15, 15, 15) ));
                notificationCard.setAlignmentX(Component.LEFT_ALIGNMENT);
                notificationCard.setMaximumSize(new Dimension(Integer.MAX_VALUE, 80));

                JLabel messageLabel = new JLabel("<html><p style='width:500px'>" + n.message() + "</p></html>");
                messageLabel.setFont(n.readStatus() ? Theme.MAIN_FONT : Theme.BOLD_FONT);
                messageLabel.setForeground(n.readStatus() ? Theme.FONT_COLOR_LIGHT : Theme.FONT_COLOR);
                
                JLabel timeLabel = new JLabel(n.timestamp().format(DateTimeFormatter.ofPattern("MMM dd, hh:mm a")));
                timeLabel.setFont(Theme.MAIN_FONT);
                timeLabel.setForeground(Theme.FONT_COLOR_LIGHT);

                notificationCard.add(messageLabel, BorderLayout.CENTER);
                notificationCard.add(timeLabel, BorderLayout.EAST);
                container.add(notificationCard);
            }
        }
        
        JScrollPane scrollPane = new JScrollPane(container);
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(222, 226, 230)));
        return createPage("Notifications", scrollPane);
    }

    private JPanel createProfilePanel() {
        JPanel profileCard = new JPanel(new BorderLayout(10, 20));
        profileCard.setBackground(Theme.CARD_BACKGROUND);
        profileCard.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(222, 226, 230), 1, true),
            new EmptyBorder(30, 30, 30, 30)
        ));

        JPanel headerPanel = new JPanel();
        headerPanel.setLayout(new BoxLayout(headerPanel, BoxLayout.Y_AXIS));
        headerPanel.setBackground(Theme.CARD_BACKGROUND);
        headerPanel.setBorder(new EmptyBorder(20, 0, 20, 0));

        String initials = getInitials(currentUser.name());
        AvatarPanel avatar = new AvatarPanel(initials, Theme.PRIMARY_COLOR, 80);
        avatar.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        JLabel nameLabel = new JLabel(currentUser.name(), SwingConstants.CENTER);
        nameLabel.setFont(Theme.TITLE_FONT);
        nameLabel.setForeground(Theme.FONT_COLOR);
        nameLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        nameLabel.setBorder(new EmptyBorder(10, 0, 0, 0));

        JLabel roleLabel = new JLabel(currentUser.role().toString().replace('_', ' '), SwingConstants.CENTER);
        roleLabel.setFont(Theme.MAIN_FONT);
        roleLabel.setForeground(Theme.FONT_COLOR_LIGHT);
        roleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        headerPanel.add(avatar);
        headerPanel.add(nameLabel);
        headerPanel.add(roleLabel);
        profileCard.add(headerPanel, BorderLayout.NORTH);

        JPanel detailsPanel = new JPanel(new GridLayout(0, 2, 20, 10));
        detailsPanel.setBackground(Theme.CARD_BACKGROUND);
        detailsPanel.setBorder(BorderFactory.createCompoundBorder( BorderFactory.createMatteBorder(1, 0, 0, 0, new Color(222, 226, 230)), new EmptyBorder(20, 10, 10, 10)));

        addDetailRow(detailsPanel, "Email:", currentUser.email());
        addDetailRow(detailsPanel, "Blood Type:", currentUser.bloodType().name().replace('_', ' '));
        addDetailRow(detailsPanel, "Contact:", currentUser.contactInfo());
        if (3 % 2 != 0) { detailsPanel.add(new JLabel("")); } // To keep grid alignment

        profileCard.add(detailsPanel, BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttonPanel.setBackground(Theme.CARD_BACKGROUND);
        JButton editButton = new JButton("Edit Profile");
        Theme.stylePrimaryButton(editButton);
        editButton.addActionListener(e -> showEditProfileDialog());
        buttonPanel.add(editButton);

        profileCard.add(buttonPanel, BorderLayout.SOUTH);

        return createPage("My Profile", profileCard);
    }
    
    private void showEditProfileDialog() {
        JTextField nameField = new JTextField(currentUser.name());
        JTextField contactField = new JTextField(currentUser.contactInfo());

        final JComponent[] inputs = new JComponent[] { new JLabel("Full Name"), nameField, new JLabel("Contact Info"), contactField };
        int result = JOptionPane.showConfirmDialog(this, inputs, "Edit Profile", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (result == JOptionPane.OK_OPTION) {
            User updatedUser = new User( currentUser.id(), nameField.getText(), currentUser.email(), currentUser.password(), currentUser.bloodType(), currentUser.role(), contactField.getText());
            DataService.updateUser(updatedUser);
            currentUser = updatedUser;
            JOptionPane.showMessageDialog(this, "Profile updated successfully!");
            refreshAllPanels();
        }
    }

    private String getInitials(String name) {
        if (name == null || name.trim().isEmpty()) { return "?"; }
        String[] parts = name.trim().split("\\s+");
        if (parts.length > 1) {
            return ("" + parts[0].charAt(0) + parts[parts.length - 1].charAt(0)).toUpperCase();
        } else {
            return ("" + parts[0].charAt(0)).toUpperCase();
        }
    }

    private void addDetailRow(JPanel panel, String labelText, String valueText) {
        JLabel label = new JLabel(labelText, SwingConstants.RIGHT);
        label.setFont(Theme.BOLD_FONT);
        label.setForeground(Theme.FONT_COLOR_LIGHT);
        panel.add(label);

        JLabel value = new JLabel(valueText);
        value.setFont(Theme.MAIN_FONT);
        value.setForeground(Theme.FONT_COLOR);
        panel.add(value);
    }
}
