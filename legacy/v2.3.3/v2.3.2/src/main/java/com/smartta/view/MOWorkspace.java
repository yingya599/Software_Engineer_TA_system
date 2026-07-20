package com.smartta.view;

import com.smartta.controller.MOController;
import com.smartta.model.Job;
import com.smartta.model.Application;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.geom.RoundRectangle2D;
import java.util.List;

/**
 * MO workspace with job posting, editing, deletion and application management.
 */
public class MOWorkspace extends JFrame {
    private String moID;
    private MOController controller;
    private String currentJobID;
    private JTextField moduleNameField;
    private JTextField requiredSkillsField;
    private JTextField estimatedHoursField;
    private JButton postJobButton;
    private JTable jobsTable;
    private JButton viewApplicationsButton;
    private JTable applicationsTable;
    private JButton updateStatusButton;
    private JTabbedPane tabbedPane;

    public MOWorkspace(String moID) {
        this.moID = moID;
        this.controller = new MOController(moID);

        setTitle("MO Workspace - " + moID);
        setSize(1100, 780);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel mainPanel = new JPanel(new BorderLayout(0, 0));
        mainPanel.setBackground(UITheme.BG_MAIN);

        // -- Header bar with gradient --
        JButton logoutButton = UITheme.createDangerButton("Logout");
        logoutButton.setPreferredSize(new Dimension(90, 32));
        JPanel headerBar = UITheme.createHeaderBar("MO Workspace  |  " + moID, logoutButton);
        mainPanel.add(headerBar, BorderLayout.NORTH);

        tabbedPane = UITheme.createTabbedPane();
        tabbedPane.addTab("  \u25CF  Dashboard  ", createDashboardPanel());
        tabbedPane.addTab("  \u270E  Post Job  ", createPostJobPanel());
        tabbedPane.addTab("  \u2630  Manage Jobs  ", createManageJobsPanel());
        tabbedPane.addTab("  \u2709  Applications  ", createApplicationsPanel());

        mainPanel.add(tabbedPane, BorderLayout.CENTER);
        setContentPane(mainPanel);
        setVisible(true);

        logoutButton.addActionListener(e -> {
            dispose();
            new LoginFrame();
        });

        loadJobs();
        loadAllApplications();
    }

    private JPanel createPostJobPanel() {
        JPanel outer = new JPanel(new GridBagLayout());
        outer.setBackground(UITheme.BG_MAIN);

        JPanel card = UITheme.createCardPanel();
        card.setLayout(new GridBagLayout());
        card.setPreferredSize(new Dimension(500, 340));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        gbc.insets = new Insets(6, 0, 6, 0);

        JLabel formTitle = UITheme.createHeadingLabel("Post a New Job");
        formTitle.setForeground(UITheme.PRIMARY);
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2;
        gbc.insets = new Insets(0, 0, 16, 0);
        card.add(formTitle, gbc);

        gbc.gridwidth = 1;
        gbc.insets = new Insets(6, 0, 6, 0);

        gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 0.3;
        card.add(UITheme.createLabel("Module Name:"), gbc);
        moduleNameField = UITheme.createTextField(20);
        gbc.gridx = 1; gbc.weightx = 0.7;
        card.add(moduleNameField, gbc);

        gbc.gridx = 0; gbc.gridy = 2; gbc.weightx = 0.3;
        card.add(UITheme.createLabel("Required Skills (comma-separated):"), gbc);
        requiredSkillsField = UITheme.createTextField(20);
        gbc.gridx = 1; gbc.weightx = 0.7;
        card.add(requiredSkillsField, gbc);

        gbc.gridx = 0; gbc.gridy = 3; gbc.weightx = 0.3;
        card.add(UITheme.createLabel("Estimated Hours:"), gbc);
        estimatedHoursField = UITheme.createTextField(20);
        gbc.gridx = 1; gbc.weightx = 0.7;
        card.add(estimatedHoursField, gbc);

        postJobButton = UITheme.createPrimaryButton("Post Job");
        gbc.gridx = 1; gbc.gridy = 4;
        gbc.insets = new Insets(18, 0, 0, 0);
        gbc.anchor = GridBagConstraints.EAST;
        gbc.fill = GridBagConstraints.NONE;
        card.add(postJobButton, gbc);

        postJobButton.addActionListener(e -> {
            String moduleName = moduleNameField.getText().trim();
            String requiredSkills = requiredSkillsField.getText().trim();
            String hoursText = estimatedHoursField.getText().trim();

            // Input validation
            if (moduleName.isEmpty() || requiredSkills.isEmpty() || hoursText.isEmpty()) {
                JOptionPane.showMessageDialog(MOWorkspace.this, "Please fill in all fields", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            if (moduleName.length() > 100) {
                JOptionPane.showMessageDialog(MOWorkspace.this, "Module name must be 100 characters or less", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            if (requiredSkills.length() > 200) {
                JOptionPane.showMessageDialog(MOWorkspace.this, "Required skills must be 200 characters or less", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            try {
                int estimatedHours = Integer.parseInt(hoursText);
                if (estimatedHours <= 0) {
                    JOptionPane.showMessageDialog(MOWorkspace.this, "Estimated hours must be a positive number", "Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }
                if (estimatedHours > 1000) {
                    JOptionPane.showMessageDialog(MOWorkspace.this, "Estimated hours must be 1000 or less", "Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }
                controller.postJob(moduleName, requiredSkills, estimatedHours, moID);
                JOptionPane.showMessageDialog(MOWorkspace.this, "Job posted successfully!");
                moduleNameField.setText("");
                requiredSkillsField.setText("");
                estimatedHoursField.setText("");
                loadJobs();
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(MOWorkspace.this, "Please enter a valid number for hours", "Error", JOptionPane.ERROR_MESSAGE);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(MOWorkspace.this, "Error posting job: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        outer.add(card);
        return outer;
    }

    private JPanel createManageJobsPanel() {
        JPanel panel = new JPanel(new BorderLayout(0, 12));
        panel.setBackground(UITheme.BG_MAIN);
        panel.setBorder(new EmptyBorder(20, 24, 20, 24));

        String[] columnNames = {"Job ID", "Module Name", "Required Skills", "Estimated Hours", "Status", "Posted By"};
        DefaultTableModel model = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        jobsTable = new JTable(model);
        JScrollPane scrollPane = UITheme.createStyledScrollPane(jobsTable);
        jobsTable.getColumnModel().getColumn(4).setCellRenderer(UITheme.createStatusBadgeRenderer());

        // Button panel with View Applications, Edit, Close, Delete
        viewApplicationsButton = UITheme.createPrimaryButton("View Applications");
        JButton editJobButton = UITheme.createSecondaryButton("Edit Job");
        JButton closeJobButton = UITheme.createSecondaryButton("Close Job");
        JButton deleteJobButton = UITheme.createDangerButton("Delete Job");

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        btnPanel.setOpaque(false);
        btnPanel.add(viewApplicationsButton);
        btnPanel.add(editJobButton);
        btnPanel.add(closeJobButton);
        btnPanel.add(deleteJobButton);

        panel.add(scrollPane, BorderLayout.CENTER);
        panel.add(btnPanel, BorderLayout.SOUTH);

        viewApplicationsButton.addActionListener(e -> {
            int selectedRow = jobsTable.getSelectedRow();
            if (selectedRow != -1) {
                String jobID = (String) jobsTable.getValueAt(selectedRow, 0);
                loadApplicationsForJob(jobID);
                tabbedPane.setSelectedIndex(3);
            } else {
                JOptionPane.showMessageDialog(MOWorkspace.this, "Please select a job to view applications");
            }
        });

        editJobButton.addActionListener(e -> {
            int selectedRow = jobsTable.getSelectedRow();
            if (selectedRow == -1) {
                JOptionPane.showMessageDialog(MOWorkspace.this, "Please select a job to edit");
                return;
            }
            String jobID = (String) jobsTable.getValueAt(selectedRow, 0);
            String currentModule = (String) jobsTable.getValueAt(selectedRow, 1);
            String currentSkills = (String) jobsTable.getValueAt(selectedRow, 2);
            int currentHours = (Integer) jobsTable.getValueAt(selectedRow, 3);
            String status = (String) jobsTable.getValueAt(selectedRow, 4);

            if ("Closed".equals(status)) {
                JOptionPane.showMessageDialog(MOWorkspace.this, "Cannot edit a closed job", "Error", JOptionPane.WARNING_MESSAGE);
                return;
            }

            showEditJobDialog(jobID, currentModule, currentSkills, currentHours);
        });

        closeJobButton.addActionListener(e -> {
            int selectedRow = jobsTable.getSelectedRow();
            if (selectedRow == -1) {
                JOptionPane.showMessageDialog(MOWorkspace.this, "Please select a job to close");
                return;
            }
            String jobID = (String) jobsTable.getValueAt(selectedRow, 0);
            String status = (String) jobsTable.getValueAt(selectedRow, 4);
            if ("Closed".equals(status)) {
                JOptionPane.showMessageDialog(MOWorkspace.this, "This job is already closed");
                return;
            }

            int confirm = JOptionPane.showConfirmDialog(MOWorkspace.this,
                "Are you sure you want to close this job?", "Confirm Close", JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) {
                try {
                    controller.closeJob(jobID);
                    JOptionPane.showMessageDialog(MOWorkspace.this, "Job closed successfully!");
                    loadJobs();
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(MOWorkspace.this, "Error closing job: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        });

        deleteJobButton.addActionListener(e -> {
            int selectedRow = jobsTable.getSelectedRow();
            if (selectedRow == -1) {
                JOptionPane.showMessageDialog(MOWorkspace.this, "Please select a job to delete");
                return;
            }
            String jobID = (String) jobsTable.getValueAt(selectedRow, 0);

            int confirm = JOptionPane.showConfirmDialog(MOWorkspace.this,
                "Are you sure you want to delete this job?\nThis action cannot be undone.",
                "Confirm Delete", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
            if (confirm == JOptionPane.YES_OPTION) {
                try {
                    controller.deleteJob(jobID);
                    JOptionPane.showMessageDialog(MOWorkspace.this, "Job deleted successfully!");
                    loadJobs();
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(MOWorkspace.this, "Error deleting job: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        });

        return panel;
    }

    private void showEditJobDialog(String jobID, String currentModule, String currentSkills, int currentHours) {
        JDialog dialog = new JDialog(this, "Edit Job - " + jobID, true);
        dialog.setSize(450, 320);
        dialog.setLocationRelativeTo(this);
        dialog.setResizable(false);

        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(UITheme.BG_CARD);
        panel.setBorder(new EmptyBorder(24, 30, 24, 30));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(6, 0, 6, 0);
        gbc.weightx = 1.0;

        JLabel title = UITheme.createHeadingLabel("Edit Job Details");
        title.setForeground(UITheme.PRIMARY);
        gbc.gridx = 0; gbc.gridy = 0;
        gbc.insets = new Insets(0, 0, 16, 0);
        panel.add(title, gbc);

        gbc.insets = new Insets(6, 0, 6, 0);

        gbc.gridy = 1;
        panel.add(UITheme.createLabel("Module Name:"), gbc);
        JTextField editModuleField = UITheme.createTextField(20);
        editModuleField.setText(currentModule);
        gbc.gridy = 2;
        panel.add(editModuleField, gbc);

        gbc.gridy = 3;
        panel.add(UITheme.createLabel("Required Skills:"), gbc);
        JTextField editSkillsField = UITheme.createTextField(20);
        editSkillsField.setText(currentSkills);
        gbc.gridy = 4;
        panel.add(editSkillsField, gbc);

        gbc.gridy = 5;
        panel.add(UITheme.createLabel("Estimated Hours:"), gbc);
        JTextField editHoursField = UITheme.createTextField(20);
        editHoursField.setText(String.valueOf(currentHours));
        gbc.gridy = 6;
        panel.add(editHoursField, gbc);

        JButton saveBtn = UITheme.createPrimaryButton("Save Changes");
        gbc.gridy = 7;
        gbc.insets = new Insets(18, 0, 0, 0);
        panel.add(saveBtn, gbc);

        saveBtn.addActionListener(ev -> {
            try {
                String newModule = editModuleField.getText().trim();
                String newSkills = editSkillsField.getText().trim();
                String hoursText = editHoursField.getText().trim();

                if (newModule.isEmpty() || newSkills.isEmpty() || hoursText.isEmpty()) {
                    JOptionPane.showMessageDialog(dialog, "Please fill in all fields", "Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }

                int newHours = Integer.parseInt(hoursText);
                if (newHours <= 0) {
                    JOptionPane.showMessageDialog(dialog, "Hours must be a positive number", "Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }

                controller.updateJob(jobID, newModule, newSkills, newHours);
                JOptionPane.showMessageDialog(dialog, "Job updated successfully!");
                dialog.dispose();
                loadJobs();
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(dialog, "Please enter a valid number for hours", "Error", JOptionPane.ERROR_MESSAGE);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(dialog, "Error updating job: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        dialog.setContentPane(panel);
        dialog.setVisible(true);
    }

    private JPanel createApplicationsPanel() {
        JPanel panel = new JPanel(new BorderLayout(0, 12));
        panel.setBackground(UITheme.BG_MAIN);
        panel.setBorder(new EmptyBorder(20, 24, 20, 24));

        String[] columnNames = {"Application ID", "Student ID", "Job ID", "Module Name", "Status", "Submission Time"};
        DefaultTableModel model = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        applicationsTable = new JTable(model);
        JScrollPane scrollPane = UITheme.createStyledScrollPane(applicationsTable);
        applicationsTable.getColumnModel().getColumn(4).setCellRenderer(UITheme.createStatusBadgeRenderer());

        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 6));
        bottomPanel.setOpaque(false);

        JButton refreshAllButton = UITheme.createSecondaryButton("Show All Applications");
        JLabel statusLabel = UITheme.createLabel("Status:");
        String[] statusOptions = {"Pending", "Shortlisted", "Accepted", "Rejected"};
        JComboBox<String> statusComboBox = UITheme.createComboBox(statusOptions);
        statusComboBox.setPreferredSize(new Dimension(140, 36));
        updateStatusButton = UITheme.createPrimaryButton("Update Status");

        bottomPanel.add(refreshAllButton);
        bottomPanel.add(Box.createHorizontalStrut(20));
        bottomPanel.add(statusLabel);
        bottomPanel.add(statusComboBox);
        bottomPanel.add(updateStatusButton);

        panel.add(scrollPane, BorderLayout.CENTER);
        panel.add(bottomPanel, BorderLayout.SOUTH);

        refreshAllButton.addActionListener(e -> loadAllApplications());

        updateStatusButton.addActionListener(e -> {
            try {
                int selectedRow = applicationsTable.getSelectedRow();
                if (selectedRow != -1) {
                    String applicationID = (String) applicationsTable.getValueAt(selectedRow, 0);
                    String newStatus = (String) statusComboBox.getSelectedItem();

                    int confirm = JOptionPane.showConfirmDialog(MOWorkspace.this,
                        "Update status to '" + newStatus + "'?", "Confirm", JOptionPane.YES_NO_OPTION);
                    if (confirm == JOptionPane.YES_OPTION) {
                        controller.updateApplicationStatus(applicationID, newStatus);
                        JOptionPane.showMessageDialog(MOWorkspace.this, "Status updated successfully!");

                        if (currentJobID != null) {
                            loadApplicationsForJob(currentJobID);
                        } else {
                            loadAllApplications();
                        }
                    }
                } else {
                    JOptionPane.showMessageDialog(MOWorkspace.this, "Please select an application to update");
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(MOWorkspace.this, "Error updating status: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        return panel;
    }

    private void loadJobs() {
        try {
            List<Job> jobs = controller.getAllJobs();
            DefaultTableModel model = (DefaultTableModel) jobsTable.getModel();
            model.setRowCount(0);

            for (Job job : jobs) {
                Object[] row = {job.getJobID(), job.getModuleName(), job.getRequiredSkills(), job.getEstimatedHours(), job.getStatus(), job.getPostedBy()};
                model.addRow(row);
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error loading jobs: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void loadApplicationsForJob(String jobID) {
        try {
            this.currentJobID = jobID;
            List<Application> applications = controller.getApplicationsForJob(jobID);
            DefaultTableModel model = (DefaultTableModel) applicationsTable.getModel();
            model.setRowCount(0);

            for (Application application : applications) {
                Object[] row = {application.getApplicationID(), application.getStudentID(), application.getJobID(), application.getModuleName(), application.getStatus(), application.getSubmissionTime()};
                model.addRow(row);
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error loading applications: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private JPanel createDashboardPanel() {
        JPanel panel = new JPanel(new BorderLayout(0, 16));
        panel.setBackground(UITheme.BG_MAIN);
        panel.setBorder(new EmptyBorder(24, 24, 24, 24));

        // ── Welcome banner ──
        JPanel banner = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                GradientPaint gp = new GradientPaint(0, 0, UITheme.PRIMARY_DARK, getWidth(), getHeight(), UITheme.ACCENT);
                g2.setPaint(gp);
                g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 16, 16));
                g2.dispose();
            }
        };
        banner.setOpaque(false);
        banner.setBorder(new EmptyBorder(22, 30, 22, 30));
        JLabel welcomeLabel = new JLabel("Welcome, " + moID);
        welcomeLabel.setFont(UITheme.FONT_TITLE);
        welcomeLabel.setForeground(UITheme.TEXT_WHITE);
        JLabel welcomeSub = new JLabel("Module Organiser Dashboard");
        welcomeSub.setFont(UITheme.FONT_BODY);
        welcomeSub.setForeground(new Color(187, 222, 251));
        JPanel welcomeText = new JPanel(new GridLayout(2, 1, 0, 2));
        welcomeText.setOpaque(false);
        welcomeText.add(welcomeLabel);
        welcomeText.add(welcomeSub);
        banner.add(welcomeText, BorderLayout.WEST);

        // ── Stat cards row ──
        int openJobs = getOpenJobsCount();
        int closedJobs = getClosedJobsCount();
        int pendingApps = getPendingApplicationsCount();
        int acceptedApps = getAcceptedApplicationsCount();
        int rejectedApps = getRejectedApplicationsCount();
        int shortlistedApps = getShortlistedApplicationsCount();

        JPanel statsRow = new JPanel(new GridLayout(1, 4, 14, 0));
        statsRow.setOpaque(false);
        statsRow.setPreferredSize(new Dimension(0, 130));
        statsRow.add(UITheme.createStatCard("Open Jobs", String.valueOf(openJobs), UITheme.PRIMARY));
        statsRow.add(UITheme.createStatCard("Closed Jobs", String.valueOf(closedJobs), new Color(136, 14, 79)));
        statsRow.add(UITheme.createStatCard("Pending Apps", String.valueOf(pendingApps), UITheme.WARNING));
        statsRow.add(UITheme.createStatCard("Accepted Apps", String.valueOf(acceptedApps), UITheme.SUCCESS));

        // ── Charts row ──
        JPanel chartsRow = new JPanel(new GridLayout(1, 2, 14, 0));
        chartsRow.setOpaque(false);
        chartsRow.add(UITheme.createStackedBarChart("Job Status Distribution",
                new String[]{"Open", "Closed"},
                new int[]{openJobs, closedJobs},
                new Color[]{UITheme.PRIMARY, new Color(136, 14, 79)}));
        chartsRow.add(UITheme.createStackedBarChart("Application Overview",
                new String[]{"Pending", "Shortlisted", "Accepted", "Rejected"},
                new int[]{pendingApps, shortlistedApps, acceptedApps, rejectedApps},
                new Color[]{UITheme.WARNING, UITheme.ACCENT, UITheme.SUCCESS, UITheme.ERROR}));

        // ── Assemble ──
        JPanel topSection = new JPanel(new BorderLayout(0, 14));
        topSection.setOpaque(false);
        topSection.add(banner, BorderLayout.NORTH);
        topSection.add(statsRow, BorderLayout.CENTER);

        panel.add(topSection, BorderLayout.NORTH);
        panel.add(chartsRow, BorderLayout.CENTER);

        return panel;
    }

    private int getOpenJobsCount() {
        try {
            int count = 0;
            for (Job job : controller.getAllJobs()) {
                if ("Open".equals(job.getStatus())) count++;
            }
            return count;
        } catch (Exception ex) { return 0; }
    }

    private int getPendingApplicationsCount() {
        try {
            int count = 0;
            for (Application app : controller.getAllApplications()) {
                if ("Pending".equals(app.getStatus())) count++;
            }
            return count;
        } catch (Exception ex) { return 0; }
    }

    private int getAcceptedApplicationsCount() {
        try {
            int count = 0;
            for (Application app : controller.getAllApplications()) {
                if ("Accepted".equals(app.getStatus())) count++;
            }
            return count;
        } catch (Exception ex) { return 0; }
    }

    private int getClosedJobsCount() {
        try {
            int count = 0;
            for (Job job : controller.getAllJobs()) {
                if ("Closed".equals(job.getStatus())) count++;
            }
            return count;
        } catch (Exception ex) { return 0; }
    }

    private int getRejectedApplicationsCount() {
        try {
            int count = 0;
            for (Application app : controller.getAllApplications()) {
                if ("Rejected".equals(app.getStatus())) count++;
            }
            return count;
        } catch (Exception ex) { return 0; }
    }

    private int getShortlistedApplicationsCount() {
        try {
            int count = 0;
            for (Application app : controller.getAllApplications()) {
                if ("Shortlisted".equals(app.getStatus())) count++;
            }
            return count;
        } catch (Exception ex) { return 0; }
    }

    private void loadAllApplications() {
        try {
            this.currentJobID = null;
            List<Application> applications = controller.getAllApplications();
            DefaultTableModel model = (DefaultTableModel) applicationsTable.getModel();
            model.setRowCount(0);

            for (Application application : applications) {
                Object[] row = {application.getApplicationID(), application.getStudentID(), application.getJobID(), application.getModuleName(), application.getStatus(), application.getSubmissionTime()};
                model.addRow(row);
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error loading applications: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
