package com.smartta.view;

import com.smartta.controller.TAController;
import com.smartta.model.TAProfile;
import com.smartta.model.Job;
import com.smartta.model.Application;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.File;
import java.util.List;

/**
 * TA workspace with profile management, skill matching, and job application functionality.
 */
public class TAWorkspace extends JFrame {
    private String studentID;
    private TAController controller;
    private JTextField nameField;
    private JTextField skillsField;
    private JTextField cvPathField;
    private JLabel cvKeywordsLabel;
    private JButton saveProfileButton;
    private JButton uploadCVButton;
    private JTable jobsTable;
    private JButton applyButton;
    private JTable applicationsTable;
    private JButton withdrawButton;

    public TAWorkspace(String studentID) {
        this.studentID = studentID;
        this.controller = new TAController();

        setTitle("TA Workspace - " + studentID);
        setSize(960, 680);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel mainPanel = new JPanel(new BorderLayout(0, 0));
        mainPanel.setBackground(UITheme.BG_MAIN);

        // -- Header bar with gradient --
        JButton logoutButton = UITheme.createDangerButton("Logout");
        logoutButton.setPreferredSize(new Dimension(90, 32));
        JPanel headerBar = UITheme.createHeaderBar("TA Workspace  |  " + studentID, logoutButton);
        mainPanel.add(headerBar, BorderLayout.NORTH);

        JTabbedPane tabbedPane = UITheme.createTabbedPane();

        tabbedPane.addTab("  Profile  ", createProfilePanel());
        tabbedPane.addTab("  Available Jobs  ", createJobsPanel());
        tabbedPane.addTab("  My Applications  ", createApplicationsPanel());

        mainPanel.add(tabbedPane, BorderLayout.CENTER);
        setContentPane(mainPanel);
        setVisible(true);

        logoutButton.addActionListener(e -> {
            dispose();
            new LoginFrame();
        });

        loadProfile();
        loadJobs();
        loadApplications();
    }

    private JPanel createProfilePanel() {
        JPanel outer = new JPanel(new GridBagLayout());
        outer.setBackground(UITheme.BG_MAIN);

        JPanel card = UITheme.createCardPanel();
        card.setLayout(new GridBagLayout());
        card.setPreferredSize(new Dimension(520, 420));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        gbc.insets = new Insets(6, 0, 6, 0);

        JLabel formTitle = UITheme.createHeadingLabel("My Profile");
        formTitle.setForeground(UITheme.PRIMARY);
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2;
        gbc.insets = new Insets(0, 0, 16, 0);
        card.add(formTitle, gbc);

        gbc.gridwidth = 1;
        gbc.insets = new Insets(6, 0, 6, 8);

        // Student ID (read-only)
        gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 0.3;
        card.add(UITheme.createLabel("Student ID:"), gbc);
        JTextField studentIDField = UITheme.createTextField(20);
        studentIDField.setText(studentID);
        studentIDField.setEditable(false);
        studentIDField.setBackground(new Color(240, 244, 248));
        gbc.gridx = 1; gbc.weightx = 0.7;
        card.add(studentIDField, gbc);

        // Name
        gbc.gridx = 0; gbc.gridy = 2; gbc.weightx = 0.3;
        card.add(UITheme.createLabel("Name:"), gbc);
        nameField = UITheme.createTextField(20);
        gbc.gridx = 1; gbc.weightx = 0.7;
        card.add(nameField, gbc);

        // Skills
        gbc.gridx = 0; gbc.gridy = 3; gbc.weightx = 0.3;
        card.add(UITheme.createLabel("Skills (comma-separated):"), gbc);
        skillsField = UITheme.createTextField(20);
        gbc.gridx = 1; gbc.weightx = 0.7;
        card.add(skillsField, gbc);

        // CV File
        gbc.gridx = 0; gbc.gridy = 4; gbc.weightx = 0.3;
        card.add(UITheme.createLabel("CV File:"), gbc);
        cvPathField = UITheme.createTextField(20);
        cvPathField.setEditable(false);
        cvPathField.setBackground(new Color(240, 244, 248));
        gbc.gridx = 1; gbc.weightx = 0.7;
        card.add(cvPathField, gbc);

        // CV Keywords (extracted from CV)
        gbc.gridx = 0; gbc.gridy = 5; gbc.weightx = 0.3;
        card.add(UITheme.createLabel("CV Keywords:"), gbc);
        cvKeywordsLabel = new JLabel("(Upload a TXT CV to extract keywords)");
        cvKeywordsLabel.setFont(UITheme.FONT_SMALL);
        cvKeywordsLabel.setForeground(UITheme.TEXT_SECONDARY);
        gbc.gridx = 1; gbc.weightx = 0.7;
        card.add(cvKeywordsLabel, gbc);

        // Buttons
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        btnPanel.setOpaque(false);
        uploadCVButton = UITheme.createSecondaryButton("Upload CV");
        saveProfileButton = UITheme.createPrimaryButton("Save Profile");
        btnPanel.add(uploadCVButton);
        btnPanel.add(saveProfileButton);

        gbc.gridx = 0; gbc.gridy = 6; gbc.gridwidth = 2;
        gbc.insets = new Insets(18, 0, 0, 0);
        card.add(btnPanel, gbc);

        uploadCVButton.addActionListener(e -> {
            JFileChooser fileChooser = new JFileChooser();
            fileChooser.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter("PDF and Text Files", "pdf", "txt"));
            int result = fileChooser.showOpenDialog(TAWorkspace.this);
            if (result == JFileChooser.APPROVE_OPTION) {
                File selectedFile = fileChooser.getSelectedFile();
                cvPathField.setText(selectedFile.getAbsolutePath());
                updateCvKeywords();
            }
        });

        saveProfileButton.addActionListener(e -> {
            try {
                String name = nameField.getText().trim();
                String skills = skillsField.getText().trim();
                String cvPath = cvPathField.getText();

                if (name.isEmpty()) {
                    JOptionPane.showMessageDialog(TAWorkspace.this, "Name cannot be empty", "Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }

                controller.createOrUpdateProfile(studentID, name, skills, cvPath);
                JOptionPane.showMessageDialog(TAWorkspace.this, "Profile saved successfully!");
                loadJobs(); // Refresh to update match scores
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(TAWorkspace.this, "Error saving profile: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        outer.add(card);
        return outer;
    }

    private JPanel createJobsPanel() {
        JPanel panel = new JPanel(new BorderLayout(0, 12));
        panel.setBackground(UITheme.BG_MAIN);
        panel.setBorder(new EmptyBorder(20, 24, 20, 24));

        // Search panel
        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 6));
        searchPanel.setOpaque(false);

        JLabel searchLabel = UITheme.createLabel("Search by:");
        String[] searchTypes = {"Module Name", "Required Skills"};
        JComboBox<String> searchTypeCombo = UITheme.createComboBox(searchTypes);
        searchTypeCombo.setPreferredSize(new Dimension(160, 36));
        JTextField searchField = UITheme.createTextField(18);
        JButton searchButton = UITheme.createPrimaryButton("Search");
        JButton resetButton = UITheme.createSecondaryButton("Reset");

        searchPanel.add(searchLabel);
        searchPanel.add(searchTypeCombo);
        searchPanel.add(searchField);
        searchPanel.add(searchButton);
        searchPanel.add(resetButton);

        // Added "Match %" column for skill matching
        String[] columnNames = {"Job ID", "Module Name", "Required Skills", "Estimated Hours", "Match %"};
        DefaultTableModel model = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        jobsTable = new JTable(model);
        JScrollPane scrollPane = UITheme.createStyledScrollPane(jobsTable);

        // Custom renderer for Match % column - color coded
        jobsTable.getColumnModel().getColumn(4).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                                                           boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                if (value instanceof Integer) {
                    int score = (Integer) value;
                    if (!isSelected) {
                        if (score >= 70) {
                            c.setForeground(UITheme.SUCCESS);
                        } else if (score >= 40) {
                            c.setForeground(UITheme.WARNING);
                        } else {
                            c.setForeground(UITheme.ERROR);
                        }
                    }
                    ((JLabel) c).setText(score + "%");
                    ((JLabel) c).setFont(UITheme.FONT_HEADING);
                }
                setHorizontalAlignment(SwingConstants.CENTER);
                return c;
            }
        });

        applyButton = UITheme.createPrimaryButton("Apply for Selected Job");
        JPanel applyBtnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        applyBtnPanel.setOpaque(false);
        applyBtnPanel.add(applyButton);

        panel.add(searchPanel, BorderLayout.NORTH);
        panel.add(scrollPane, BorderLayout.CENTER);
        panel.add(applyBtnPanel, BorderLayout.SOUTH);

        applyButton.addActionListener(e -> {
            try {
                int selectedRow = jobsTable.getSelectedRow();
                if (selectedRow != -1) {
                    String jobID = (String) jobsTable.getValueAt(selectedRow, 0);
                    controller.applyForJob(studentID, jobID);
                    JOptionPane.showMessageDialog(TAWorkspace.this, "Application submitted successfully!");
                    loadApplications();
                } else {
                    JOptionPane.showMessageDialog(TAWorkspace.this, "Please select a job to apply for");
                }
            } catch (IllegalStateException ex) {
                JOptionPane.showMessageDialog(TAWorkspace.this, ex.getMessage(), "Duplicate Application", JOptionPane.WARNING_MESSAGE);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(TAWorkspace.this, "Error submitting application: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        searchButton.addActionListener(e -> {
            String searchTerm = searchField.getText().trim();
            if (!searchTerm.isEmpty()) {
                String searchType = (String) searchTypeCombo.getSelectedItem();
                if (searchType.equals("Module Name")) {
                    loadJobsByModuleName(searchTerm);
                } else {
                    loadJobsBySkills(searchTerm);
                }
            } else {
                loadJobs();
            }
        });

        resetButton.addActionListener(e -> {
            searchField.setText("");
            loadJobs();
        });

        return panel;
    }

    private JPanel createApplicationsPanel() {
        JPanel panel = new JPanel(new BorderLayout(0, 12));
        panel.setBackground(UITheme.BG_MAIN);
        panel.setBorder(new EmptyBorder(20, 24, 20, 24));

        String[] columnNames = {"Application ID", "Job ID", "Module Name", "Status", "Submission Time"};
        DefaultTableModel model = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        applicationsTable = new JTable(model);
        JScrollPane scrollPane = UITheme.createStyledScrollPane(applicationsTable);

        // Withdraw button for pending applications
        withdrawButton = UITheme.createDangerButton("Withdraw Selected");
        JButton refreshButton = UITheme.createSecondaryButton("Refresh");
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        btnPanel.setOpaque(false);
        btnPanel.add(refreshButton);
        btnPanel.add(withdrawButton);

        panel.add(scrollPane, BorderLayout.CENTER);
        panel.add(btnPanel, BorderLayout.SOUTH);

        withdrawButton.addActionListener(e -> {
            try {
                int selectedRow = applicationsTable.getSelectedRow();
                if (selectedRow == -1) {
                    JOptionPane.showMessageDialog(TAWorkspace.this, "Please select an application to withdraw");
                    return;
                }
                String appID = (String) applicationsTable.getValueAt(selectedRow, 0);
                String status = (String) applicationsTable.getValueAt(selectedRow, 3);

                if (!"Pending".equals(status)) {
                    JOptionPane.showMessageDialog(TAWorkspace.this,
                        "Only pending applications can be withdrawn.", "Cannot Withdraw", JOptionPane.WARNING_MESSAGE);
                    return;
                }

                int confirm = JOptionPane.showConfirmDialog(TAWorkspace.this,
                    "Are you sure you want to withdraw this application?",
                    "Confirm Withdrawal", JOptionPane.YES_NO_OPTION);
                if (confirm == JOptionPane.YES_OPTION) {
                    controller.withdrawApplication(appID);
                    JOptionPane.showMessageDialog(TAWorkspace.this, "Application withdrawn successfully!");
                    loadApplications();
                }
            } catch (IllegalStateException ex) {
                JOptionPane.showMessageDialog(TAWorkspace.this, ex.getMessage(), "Error", JOptionPane.WARNING_MESSAGE);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(TAWorkspace.this, "Error withdrawing application: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        refreshButton.addActionListener(e -> loadApplications());

        return panel;
    }

    private void updateCvKeywords() {
        try {
            String keywords = controller.extractCvKeywords(studentID);
            if (keywords != null && !keywords.isEmpty()) {
                cvKeywordsLabel.setText(keywords);
                cvKeywordsLabel.setForeground(UITheme.SUCCESS);
            } else {
                String path = cvPathField.getText();
                if (path != null && !path.isEmpty() && !path.toLowerCase().endsWith(".txt")) {
                    cvKeywordsLabel.setText("(Only TXT files are supported for keyword extraction)");
                } else {
                    cvKeywordsLabel.setText("(No keywords extracted)");
                }
                cvKeywordsLabel.setForeground(UITheme.TEXT_SECONDARY);
            }
        } catch (Exception ex) {
            cvKeywordsLabel.setText("(Error reading CV)");
            cvKeywordsLabel.setForeground(UITheme.ERROR);
        }
    }

    private void loadProfile() {
        try {
            TAProfile profile = controller.getProfile(studentID);
            if (profile != null) {
                nameField.setText(profile.getName());
                skillsField.setText(profile.getSkills());
                cvPathField.setText(profile.getCvFilePath());
                updateCvKeywords();
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error loading profile: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void loadJobs() {
        try {
            List<Job> jobs = controller.getOpenJobs();
            DefaultTableModel model = (DefaultTableModel) jobsTable.getModel();
            model.setRowCount(0);

            for (Job job : jobs) {
                int matchScore = controller.getMatchScore(studentID, job);
                Object[] row = {job.getJobID(), job.getModuleName(), job.getRequiredSkills(), job.getEstimatedHours(), matchScore};
                model.addRow(row);
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error loading jobs: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void loadJobsByModuleName(String moduleName) {
        try {
            List<Job> jobs = controller.getOpenJobs();
            DefaultTableModel model = (DefaultTableModel) jobsTable.getModel();
            model.setRowCount(0);

            for (Job job : jobs) {
                if (job.getModuleName().toLowerCase().contains(moduleName.toLowerCase())) {
                    int matchScore = controller.getMatchScore(studentID, job);
                    Object[] row = {job.getJobID(), job.getModuleName(), job.getRequiredSkills(), job.getEstimatedHours(), matchScore};
                    model.addRow(row);
                }
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error searching jobs: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void loadJobsBySkills(String skills) {
        try {
            List<Job> jobs = controller.getOpenJobs();
            DefaultTableModel model = (DefaultTableModel) jobsTable.getModel();
            model.setRowCount(0);

            for (Job job : jobs) {
                if (job.getRequiredSkills().toLowerCase().contains(skills.toLowerCase())) {
                    int matchScore = controller.getMatchScore(studentID, job);
                    Object[] row = {job.getJobID(), job.getModuleName(), job.getRequiredSkills(), job.getEstimatedHours(), matchScore};
                    model.addRow(row);
                }
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error searching jobs: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void loadApplications() {
        try {
            List<Application> applications = controller.getStudentApplications(studentID);
            DefaultTableModel model = (DefaultTableModel) applicationsTable.getModel();
            model.setRowCount(0);

            for (Application application : applications) {
                Object[] row = {application.getApplicationID(), application.getJobID(), application.getModuleName(), application.getStatus(), application.getSubmissionTime()};
                model.addRow(row);
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error loading applications: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
