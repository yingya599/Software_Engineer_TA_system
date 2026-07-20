package com.smartta.view;

import com.smartta.controller.TAController;
import com.smartta.model.Application;
import com.smartta.model.Job;
import com.smartta.model.MatchResult;
import com.smartta.model.TAProfile;

import javax.swing.*;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * TA workspace with profile management and job application functionality.
 */
public class TAWorkspace extends JFrame {
    private String studentID;
    private TAController controller;
    private JTextField nameField;
    private JTextField skillsField;
    private JTextField cvPathField;
    private JTextField availabilityField;
    private JList<String> preferredModulesList;
    private JButton saveProfileButton;
    private JButton uploadCVButton;
    private JTable jobsTable;
    private JButton applyButton;
    private JTable applicationsTable;
    private DefaultTableModel applicationsModel;
    private DefaultTableModel jobsModel;
    private Map<String, MatchResult> matchResultMap = new HashMap<>();
    private JTextArea jobDetailArea;

    /**
     * Constructs a new TAWorkspace.
     * 
     * @param studentID The TA's student ID
     */
    public TAWorkspace(String studentID) {
        this.studentID = studentID;
        this.controller = new TAController();

        setTitle("TA Workspace - " + studentID);
        setSize(960, 680);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        // Create main panel with BorderLayout
        JPanel mainPanel = new JPanel(new BorderLayout(0, 0));
        mainPanel.setBackground(UITheme.BG_MAIN);

        // ── Header bar with gradient ──
        JButton logoutButton = UITheme.createDangerButton("Logout");
        logoutButton.setPreferredSize(new Dimension(90, 32));
        JPanel headerBar = UITheme.createHeaderBar("TA Workspace  |  " + studentID, logoutButton);
        mainPanel.add(headerBar, BorderLayout.NORTH);

        // Create tabbed pane
        JTabbedPane tabbedPane = UITheme.createTabbedPane();

        // Profile tab
        JPanel profilePanel = createProfilePanel();
        tabbedPane.addTab("  Profile  ", profilePanel);

        // Jobs tab
        JPanel jobsPanel = createJobsPanel();
        tabbedPane.addTab("  Available Jobs  ", jobsPanel);

        // Application History tab
        JPanel applicationsPanel = createApplicationsPanel();
        tabbedPane.addTab("  Application History  ", applicationsPanel);

        mainPanel.add(tabbedPane, BorderLayout.CENTER);
        setContentPane(mainPanel);
        setVisible(true);

        // Add logout button action listener
        logoutButton.addActionListener(e -> {
            dispose();
            new LoginFrame();
        });

        // Load existing profile if it exists
        loadProfile();
        loadSavedMatchResults();
        // Load jobs
        loadJobs();
        // Load applications
        loadApplications();
    }

    /**
     * Creates the profile panel.
     * 
     * @return The profile panel
     */
    private JPanel createProfilePanel() {
        JPanel outer = new JPanel(new GridBagLayout());
        outer.setBackground(UITheme.BG_MAIN);

        JPanel card = UITheme.createCardPanel();
        card.setLayout(new GridBagLayout());
        card.setPreferredSize(new Dimension(560, 520));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        gbc.insets = new Insets(6, 0, 6, 0);

        // Title
        JLabel formTitle = UITheme.createHeadingLabel("My Profile");
        formTitle.setForeground(UITheme.PRIMARY);
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        gbc.insets = new Insets(0, 0, 16, 0);
        card.add(formTitle, gbc);

        gbc.gridwidth = 1;
        gbc.insets = new Insets(6, 0, 6, 8);

        // Student ID (read-only)
        JLabel studentIDLabel = UITheme.createLabel("Student ID:");
        JTextField studentIDField = UITheme.createTextField(20);
        studentIDField.setText(studentID);
        studentIDField.setEditable(false);
        studentIDField.setBackground(new Color(240, 244, 248));
        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.weightx = 0.3;
        card.add(studentIDLabel, gbc);
        gbc.gridx = 1;
        gbc.weightx = 0.7;
        card.add(studentIDField, gbc);

        // Name
        JLabel nameLabel = UITheme.createLabel("Name:");
        nameField = UITheme.createTextField(20);
        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.weightx = 0.3;
        card.add(nameLabel, gbc);
        gbc.gridx = 1;
        gbc.weightx = 0.7;
        card.add(nameField, gbc);

        // Skills
        JLabel skillsLabel = UITheme.createLabel("Skills (semicolon-separated):");
        skillsField = UITheme.createTextField(20);
        gbc.gridx = 0;
        gbc.gridy = 3;
        gbc.weightx = 0.3;
        card.add(skillsLabel, gbc);
        gbc.gridx = 1;
        gbc.weightx = 0.7;
        card.add(skillsField, gbc);

        // CV File
        JLabel cvLabel = UITheme.createLabel("CV File:");
        cvPathField = UITheme.createTextField(20);
        cvPathField.setEditable(false);
        cvPathField.setBackground(new Color(240, 244, 248));
        gbc.gridx = 0;
        gbc.gridy = 4;
        gbc.weightx = 0.3;
        card.add(cvLabel, gbc);
        gbc.gridx = 1;
        gbc.weightx = 0.7;
        card.add(cvPathField, gbc);

        // Availability
        JLabel availLabel = UITheme.createLabel("Availability (hrs/week, 0-40):");
        availabilityField = UITheme.createTextField(20);
        availabilityField.setText("0");
        gbc.gridx = 0;
        gbc.gridy = 5;
        gbc.weightx = 0.3;
        gbc.gridwidth = 1;
        gbc.insets = new Insets(6, 0, 6, 8);
        card.add(availLabel, gbc);
        gbc.gridx = 1;
        gbc.weightx = 0.7;
        card.add(availabilityField, gbc);

        // Preferred Modules — dynamic list from open jobs
        JLabel prefLabel = UITheme.createLabel("Preferred Modules:");
        JLabel prefHint = new JLabel("(Ctrl+click to select multiple)");
        prefHint.setFont(UITheme.FONT_SMALL);
        prefHint.setForeground(UITheme.TEXT_SECONDARY);
        JPanel prefLabelPanel = new JPanel(new BorderLayout(0, 2));
        prefLabelPanel.setOpaque(false);
        prefLabelPanel.add(prefLabel, BorderLayout.NORTH);
        prefLabelPanel.add(prefHint, BorderLayout.SOUTH);

        DefaultListModel<String> listModel = new DefaultListModel<>();
        try {
            List<Job> openJobs = controller.getOpenJobs();
            Set<String> seen = new HashSet<>();
            for (Job j : openJobs) {
                String mod = j.getModuleName().trim();
                if (!mod.isEmpty() && seen.add(mod))
                    listModel.addElement(mod);
            }
        } catch (Exception ignored) {
        }

        preferredModulesList = new JList<>(listModel);
        preferredModulesList.setSelectionMode(ListSelectionModel.MULTIPLE_INTERVAL_SELECTION);
        preferredModulesList.setFont(UITheme.FONT_BODY);
        preferredModulesList.setBackground(UITheme.BG_CARD);
        preferredModulesList.setForeground(UITheme.TEXT_PRIMARY);
        JScrollPane listScroll = new JScrollPane(preferredModulesList);
        listScroll.setPreferredSize(new Dimension(0, 100));
        listScroll.setBorder(new CompoundBorder(
                new LineBorder(UITheme.BORDER, 1, true),
                new EmptyBorder(4, 6, 4, 6)));

        gbc.gridx = 0;
        gbc.gridy = 6;
        gbc.weightx = 0.3;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        card.add(prefLabelPanel, gbc);
        gbc.gridx = 1;
        gbc.weightx = 0.7;
        card.add(listScroll, gbc);

        // Buttons
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        btnPanel.setOpaque(false);
        JButton downloadTemplateButton = UITheme.createSecondaryButton("Download Template");
        uploadCVButton = UITheme.createSecondaryButton("Upload CV");
        saveProfileButton = UITheme.createPrimaryButton("Save Profile");
        btnPanel.add(downloadTemplateButton);
        btnPanel.add(uploadCVButton);
        btnPanel.add(saveProfileButton);

        gbc.gridx = 0;
        gbc.gridy = 7;
        gbc.gridwidth = 2;
        gbc.insets = new Insets(18, 0, 0, 0);
        card.add(btnPanel, gbc);

        // Add action listeners
        downloadTemplateButton.addActionListener(e -> {
            JFileChooser fc = new JFileChooser();
            fc.setSelectedFile(new File("SmartTA_CV_Template.txt"));
            fc.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter(
                    "Text files (.txt)", "txt"));
            if (fc.showSaveDialog(TAWorkspace.this) == JFileChooser.APPROVE_OPTION) {
                File dest = fc.getSelectedFile();
                if (!dest.getName().toLowerCase().endsWith(".txt"))
                    dest = new File(dest.getAbsolutePath() + ".txt");
                try {
                    controller.saveCvTemplateToFile(dest);
                    JOptionPane.showMessageDialog(TAWorkspace.this,
                            "Template saved to:\n" + dest.getAbsolutePath());
                } catch (IOException ex) {
                    JOptionPane.showMessageDialog(TAWorkspace.this,
                            "Could not save template: " + ex.getMessage(),
                            "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        });

        uploadCVButton.addActionListener(e -> {
            JFileChooser fc = new JFileChooser();
            fc.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter(
                    "PDF / Text files (.pdf, .txt)", "pdf", "txt"));
            if (fc.showOpenDialog(TAWorkspace.this) == JFileChooser.APPROVE_OPTION) {
                File selected = fc.getSelectedFile();
                try {
                    String warning = controller.validateCvTemplate(selected);
                    if (warning != null) {
                        int choice = JOptionPane.showConfirmDialog(TAWorkspace.this,
                                warning + "\n\nUpload anyway?",
                                "Template Mismatch", JOptionPane.YES_NO_OPTION,
                                JOptionPane.WARNING_MESSAGE);
                        if (choice != JOptionPane.YES_OPTION)
                            return;
                    }
                    String relativePath = controller.uploadCv(studentID, selected);
                    cvPathField.setText(relativePath);
                    JOptionPane.showMessageDialog(TAWorkspace.this,
                            "CV uploaded: " + relativePath);
                } catch (IllegalArgumentException ex) {
                    JOptionPane.showMessageDialog(TAWorkspace.this, ex.getMessage(),
                            "Invalid File", JOptionPane.WARNING_MESSAGE);
                } catch (IOException ex) {
                    JOptionPane.showMessageDialog(TAWorkspace.this,
                            "Upload failed: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        });

        saveProfileButton.addActionListener(e -> {
            String name = nameField.getText().trim();
            String skills = skillsField.getText().trim();
            String cvPath = cvPathField.getText().trim();
            String availStr = availabilityField.getText().trim();
            List<String> selectedMods = preferredModulesList.getSelectedValuesList();
            String prefMods = String.join(";", selectedMods);

            String error = controller.validateProfileInput(name, skills, availStr);
            if (error != null) {
                JOptionPane.showMessageDialog(TAWorkspace.this, error,
                        "Validation Error", JOptionPane.WARNING_MESSAGE);
                return;
            }
            try {
                int avail = Integer.parseInt(availStr);
                controller.createOrUpdateProfile(studentID, name, skills, cvPath, avail, prefMods);
                runAIJobMatchAnalysis(true);
            } catch (IOException ex) {
                JOptionPane.showMessageDialog(TAWorkspace.this,
                        "Error saving profile: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        outer.add(card);
        return outer;
    }

    /**
     * Creates the jobs panel with search, AI match analysis, and detail pane.
     * 
     * @return The jobs panel
     */
    private JPanel createJobsPanel() {
        JPanel panel = new JPanel(new BorderLayout(0, 12));
        panel.setBackground(UITheme.BG_MAIN);
        panel.setBorder(new EmptyBorder(20, 24, 20, 24));

        // ── Top bar: search row + AI row ──
        JPanel topBar = new JPanel(new BorderLayout(0, 4));
        topBar.setOpaque(false);

        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 6));
        searchPanel.setOpaque(false);
        JLabel searchLabel = UITheme.createLabel("Search by:");
        String[] searchTypes = { "Module Name", "Required Skills" };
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

        JPanel aiBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 4));
        aiBar.setOpaque(false);
        JButton aiMatchBtn = UITheme.createSecondaryButton("AI Match Analysis");
        JLabel aiHint = UITheme
                .createLabel("Scores refresh automatically after Save Profile, or you can refresh them here");
        aiHint.setForeground(UITheme.TEXT_SECONDARY);
        aiBar.add(aiMatchBtn);
        aiBar.add(aiHint);

        topBar.add(searchPanel, BorderLayout.NORTH);
        topBar.add(aiBar, BorderLayout.SOUTH);

        // ── Jobs table (with Match column) ──
        String[] columnNames = { "Job ID", "Module Name", "Required Skills", "Est. Hrs", "MO ID", "MO Name", "Match" };
        jobsModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };
        jobsTable = new JTable(jobsModel);
        jobsTable.getColumnModel().getColumn(6).setCellRenderer(new MatchScoreRenderer());
        jobsTable.getColumnModel().getColumn(6).setPreferredWidth(130);
        JScrollPane tableScroll = UITheme.createStyledScrollPane(jobsTable);

        // ── Detail pane (AI strengths / concerns) ──
        jobDetailArea = new JTextArea(5, 40);
        jobDetailArea.setEditable(false);
        jobDetailArea.setFont(UITheme.FONT_BODY);
        jobDetailArea.setLineWrap(true);
        jobDetailArea.setWrapStyleWord(true);
        jobDetailArea.setText(
                "Save your profile to refresh AI match scores, then select a job row to view AI strengths and concerns.");
        JScrollPane detailScroll = new JScrollPane(jobDetailArea);
        detailScroll.setBorder(BorderFactory.createTitledBorder("AI Analysis Detail"));

        JSplitPane split = new JSplitPane(JSplitPane.VERTICAL_SPLIT, tableScroll, detailScroll);
        split.setResizeWeight(0.72);
        split.setDividerSize(6);

        // ── Apply button ──
        applyButton = UITheme.createPrimaryButton("Apply for Selected Job");
        JPanel applyBtnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        applyBtnPanel.setOpaque(false);
        applyBtnPanel.add(applyButton);

        panel.add(topBar, BorderLayout.NORTH);
        panel.add(split, BorderLayout.CENTER);
        panel.add(applyBtnPanel, BorderLayout.SOUTH);

        // ── Action listeners ──
        applyButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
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
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(TAWorkspace.this, "Error submitting application: " + ex.getMessage(),
                            "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        });

        searchButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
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
            }
        });

        resetButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                searchField.setText("");
                loadJobs();
            }
        });

        aiMatchBtn.addActionListener(e -> runAIJobMatchAnalysis());

        jobsTable.getSelectionModel().addListSelectionListener(e -> {
            if (e.getValueIsAdjusting())
                return;
            int row = jobsTable.getSelectedRow();
            if (row < 0)
                return;
            String jobID = (String) jobsTable.getValueAt(row, 0);
            MatchResult r = matchResultMap.get(jobID);
            if (r == null) {
                jobDetailArea.setText("No AI analysis for this job yet. Click \"AI Match Analysis\" to run.");
            } else {
                StringBuilder sb = new StringBuilder();
                sb.append(r.getModuleName()).append("  |  Score: ").append(r.getScore())
                        .append("  |  Level: ").append(r.getLevel()).append("\n\n");
                sb.append("Strengths:\n");
                r.getStrengths().forEach(s -> sb.append("  \u2022 ").append(s).append("\n"));
                sb.append("\nConcerns:\n");
                r.getConcerns().forEach(c -> sb.append("  \u2022 ").append(c).append("\n"));
                sb.append("\nSummary: ").append(r.getSummary());
                jobDetailArea.setText(sb.toString());
                jobDetailArea.setCaretPosition(0);
            }
        });

        return panel;
    }

    /**
     * Creates the applications panel.
     * 
     * @return The applications panel
     */
    private JPanel createApplicationsPanel() {
        JPanel panel = new JPanel(new BorderLayout(0, 12));
        panel.setBackground(UITheme.BG_MAIN);
        panel.setBorder(new EmptyBorder(20, 24, 20, 24));

        // Filter bar
        JPanel filterBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 6));
        filterBar.setOpaque(false);
        filterBar.add(UITheme.createLabel("Filter by status:"));
        String[] statuses = { "All", "Pending", "Shortlisted", "Accepted", "Rejected" };
        JComboBox<String> statusFilter = UITheme.createComboBox(statuses);
        statusFilter.setPreferredSize(new Dimension(150, 36));
        JButton refreshBtn = UITheme.createSecondaryButton("Refresh");
        filterBar.add(statusFilter);
        filterBar.add(refreshBtn);

        String[] columnNames = { "Application ID", "Job ID", "Module Name", "Status", "Applied At" };
        applicationsModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };
        applicationsTable = new JTable(applicationsModel);
        JScrollPane scrollPane = UITheme.createStyledScrollPane(applicationsTable);

        refreshBtn.addActionListener(e -> loadApplications((String) statusFilter.getSelectedItem()));
        statusFilter.addActionListener(e -> loadApplications((String) statusFilter.getSelectedItem()));

        panel.add(filterBar, BorderLayout.NORTH);
        panel.add(scrollPane, BorderLayout.CENTER);
        return panel;
    }

    /**
     * Loads the TA's profile.
     */
    private void loadProfile() {
        try {
            TAProfile profile = controller.getProfile(studentID);
            if (profile != null) {
                nameField.setText(profile.getName());
                skillsField.setText(profile.getSkills());
                cvPathField.setText(profile.getCvFilePath());
                availabilityField.setText(String.valueOf(profile.getAvailability()));
                String saved = profile.getPreferredModules();
                if (saved != null && !saved.isEmpty()) {
                    Set<String> savedSet = new HashSet<>(Arrays.asList(saved.split(";")));
                    DefaultListModel<String> model = (DefaultListModel<String>) preferredModulesList.getModel();
                    List<Integer> indices = new ArrayList<>();
                    for (int i = 0; i < model.size(); i++) {
                        if (savedSet.contains(model.get(i)))
                            indices.add(i);
                    }
                    if (!indices.isEmpty()) {
                        int[] arr = indices.stream().mapToInt(Integer::intValue).toArray();
                        preferredModulesList.setSelectedIndices(arr);
                    }
                }
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error loading profile: " + ex.getMessage(), "Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private void loadSavedMatchResults() {
        try {
            applyAIMatchScores(controller.getSavedJobMatches(studentID));
        } catch (Exception ex) {
            matchResultMap.clear();
        }
    }

    /**
     * Loads open jobs into the table.
     */
    private void loadJobs() {
        try {
            List<Job> jobs = controller.getOpenJobs();
            jobsModel.setRowCount(0);
            for (Job job : jobs) {
                MatchResult r = matchResultMap.get(job.getJobID());
                Object[] row = { job.getJobID(), job.getModuleName(), job.getRequiredSkills(),
                        job.getEstimatedHours(), job.getPostedBy(), controller.getMoName(job.getPostedBy()),
                        r != null ? r.getScore() : null };
                jobsModel.addRow(row);
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error loading jobs: " + ex.getMessage(), "Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    /**
     * Loads jobs by module name into the table.
     * 
     * @param moduleName The module name to search for
     */
    private void loadJobsByModuleName(String moduleName) {
        try {
            List<Job> jobs = controller.getOpenJobs();
            jobsModel.setRowCount(0);
            for (Job job : jobs) {
                if (job.getModuleName().toLowerCase().contains(moduleName.toLowerCase())) {
                    MatchResult r = matchResultMap.get(job.getJobID());
                    Object[] row = { job.getJobID(), job.getModuleName(), job.getRequiredSkills(),
                            job.getEstimatedHours(), job.getPostedBy(), controller.getMoName(job.getPostedBy()),
                            r != null ? r.getScore() : null };
                    jobsModel.addRow(row);
                }
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error searching jobs: " + ex.getMessage(), "Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    /**
     * Loads jobs by required skills into the table.
     * 
     * @param skills The skills to search for
     */
    private void loadJobsBySkills(String skills) {
        try {
            List<Job> jobs = controller.getOpenJobs();
            jobsModel.setRowCount(0);
            for (Job job : jobs) {
                if (job.getRequiredSkills().toLowerCase().contains(skills.toLowerCase())) {
                    MatchResult r = matchResultMap.get(job.getJobID());
                    Object[] row = { job.getJobID(), job.getModuleName(), job.getRequiredSkills(),
                            job.getEstimatedHours(), job.getPostedBy(), controller.getMoName(job.getPostedBy()),
                            r != null ? r.getScore() : null };
                    jobsModel.addRow(row);
                }
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error searching jobs: " + ex.getMessage(), "Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    /**
     * Loads all of the TA's applications into the history table.
     */
    private void loadApplications() {
        loadApplications("All");
    }

    /**
     * Loads applications filtered by the given status display name.
     *
     * @param statusFilter {@code "All"} to show every application, or a
     *                     status display name (e.g. {@code "Pending"})
     */
    private void loadApplications(String statusFilter) {
        try {
            List<Application> applications = controller.getStudentApplications(studentID);
            applicationsModel.setRowCount(0);
            for (Application app : applications) {
                String status = app.getStatus().getDisplayName();
                if (!"All".equals(statusFilter) && !status.equalsIgnoreCase(statusFilter))
                    continue;
                applicationsModel.addRow(new Object[] {
                        app.getApplicationID(), app.getJobID(), app.getModuleName(),
                        status, app.getSubmissionTime()
                });
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error loading applications: " + ex.getMessage(), "Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    // ── AI job match ──────────────────────────────────────────────────────────

    private void runAIJobMatchAnalysis() {
        runAIJobMatchAnalysis(false);
    }

    private void runAIJobMatchAnalysis(boolean triggeredByProfileSave) {
        if (!controller.isLLMConfigured()) {
            String key = JOptionPane.showInputDialog(this,
                    "Enter your DeepSeek API Key to enable AI matching:",
                    "AI Configuration", JOptionPane.QUESTION_MESSAGE);
            if (key == null || key.trim().isEmpty()) {
                if (triggeredByProfileSave) {
                    JOptionPane.showMessageDialog(this,
                            "Profile saved successfully. AI match refresh was skipped.",
                            "Profile Saved", JOptionPane.INFORMATION_MESSAGE);
                }
                return;
            }
            try {
                controller.saveLLMApiKey(key.trim());
            } catch (IOException ex) {
                JOptionPane.showMessageDialog(this,
                        "Failed to save API key: " + ex.getMessage(),
                        "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
        }

        // Skip LLM call if every current open job is already scored
        if (!triggeredByProfileSave && !matchResultMap.isEmpty()) {
            try {
                Set<String> currentIds = new HashSet<>();
                for (Job job : controller.getOpenJobs())
                    currentIds.add(job.getJobID());
                if (!currentIds.isEmpty() && matchResultMap.keySet().containsAll(currentIds)) {
                    JOptionPane.showMessageDialog(this,
                            "All open jobs are already scored \u2014 no new jobs have been posted since your last analysis.\n"
                                    + "The existing scores in the table are still valid.",
                            "Already Up to Date", JOptionPane.INFORMATION_MESSAGE);
                    return;
                }
            } catch (Exception ignored) {
                // If the check itself fails, fall through and run the full analysis
            }
        }

        JDialog progressDlg = new JDialog(this, "AI Analysis", false);
        JLabel lbl = new JLabel(
                triggeredByProfileSave ? "Saving profile and refreshing AI matches — please wait..."
                        : "Analyzing job matches — please wait...",
                SwingConstants.CENTER);
        lbl.setBorder(new EmptyBorder(24, 40, 24, 40));
        progressDlg.add(lbl);
        progressDlg.pack();
        progressDlg.setLocationRelativeTo(this);
        progressDlg.setVisible(true);

        SwingWorker<List<MatchResult>, Void> worker = new SwingWorker<List<MatchResult>, Void>() {
            @Override
            protected List<MatchResult> doInBackground() throws Exception {
                return controller.evaluateAllJobMatches(studentID);
            }

            @Override
            protected void done() {
                progressDlg.dispose();
                try {
                    List<MatchResult> results = get();
                    if (results.isEmpty()) {
                        JOptionPane.showMessageDialog(TAWorkspace.this,
                                triggeredByProfileSave
                                        ? "Profile saved successfully. No open jobs found to analyze."
                                        : "No open jobs found to analyze.");
                    } else {
                        applyAIMatchScores(results);
                        JOptionPane.showMessageDialog(TAWorkspace.this,
                                (triggeredByProfileSave
                                        ? "Profile saved and AI analysis complete — "
                                        : "AI analysis complete — ")
                                        + results.size() + " jobs scored.\n"
                                        + "Select any row in the Available Jobs table to see details.",
                                "AI Match Analysis", JOptionPane.INFORMATION_MESSAGE);
                    }
                } catch (Exception ex) {
                    Throwable cause = ex.getCause() != null ? ex.getCause() : ex;
                    JOptionPane.showMessageDialog(TAWorkspace.this,
                            (triggeredByProfileSave
                                    ? "Profile saved, but AI analysis failed:\n"
                                    : "AI analysis failed:\n") + cause.getMessage(),
                            "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        };
        worker.execute();
    }

    private void applyAIMatchScores(List<MatchResult> results) {
        matchResultMap.clear();
        for (MatchResult r : results)
            matchResultMap.put(r.getJobId(), r);
        for (int i = 0; i < jobsModel.getRowCount(); i++) {
            String jobID = (String) jobsModel.getValueAt(i, 0);
            MatchResult r = matchResultMap.get(jobID);
            jobsModel.setValueAt(r != null ? r.getScore() : null, i, 6);
        }
    }

    private static class MatchScoreRenderer extends DefaultTableCellRenderer {
        private static final Color BG_LOW = new Color(255, 110, 110);
        private static final Color BG_MEDIUM = new Color(255, 178, 80);
        private static final Color BG_HIGH = new Color(130, 210, 130);
        private static final Color BG_EXCELLENT = new Color(50, 185, 70);

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                boolean isSelected, boolean hasFocus, int row, int column) {
            super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
            setHorizontalAlignment(CENTER);
            if (value == null) {
                setText("\u2014");
                if (!isSelected) {
                    setBackground(table.getBackground());
                    setForeground(Color.GRAY);
                }
            } else {
                int score = (Integer) value;
                Color bg;
                String level;
                if (score >= 81) {
                    bg = BG_EXCELLENT;
                    level = "Excellent";
                } else if (score >= 61) {
                    bg = BG_HIGH;
                    level = "High";
                } else if (score >= 31) {
                    bg = BG_MEDIUM;
                    level = "Medium";
                } else {
                    bg = BG_LOW;
                    level = "Low";
                }
                setText(score + "  " + level);
                if (!isSelected) {
                    setBackground(bg);
                    setForeground(Color.BLACK);
                }
            }
            return this;
        }
    }
}