package com.smartta.view;

import com.smartta.controller.MOController;
import com.smartta.model.Application;
import com.smartta.model.Job;
import com.smartta.model.MatchResult;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.event.TableModelEvent;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import java.awt.*;
import java.io.File;
import java.util.List;

/**
 * MO workspace with job posting and application management functionality.
 */
public class MOWorkspace extends JFrame {
    private String moID;
    private MOController controller;
    private String currentJobID;
    private JTextField moduleNameField;
    private JTextField requiredSkillsField;
    private JTextField estimatedHoursField;
    private JTextField deadlineField;
    private JButton postJobButton;
    private JTable jobsTable;
    private JButton viewApplicationsButton;
    private JTable applicationsTable;
    private DefaultTableModel applicationsModel;
    private JTabbedPane tabbedPane;
    /** Wrapper panel that hosts the Dashboard tab so it can be rebuilt on demand. */
    private JPanel dashboardContainer;
    private volatile boolean updatingModel = false;
    private static final int STATUS_COL = 4;
    @SuppressWarnings("unused")
    private static final int MATCH_COL = 5;

    /**
     * Constructs a new MOWorkspace.
     * 
     * @param moID The MO's ID
     */
    public MOWorkspace(String moID) {
        this.moID = moID;
        this.controller = new MOController();

        setTitle("MO Workspace - " + moID);
        setSize(960, 680);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        // Create main panel with BorderLayout
        JPanel mainPanel = new JPanel(new BorderLayout(0, 0));
        mainPanel.setBackground(UITheme.BG_MAIN);

        // ── Header bar with gradient ──
        JButton logoutButton = UITheme.createDangerButton("Logout");
        logoutButton.setPreferredSize(new Dimension(90, 32));
        JPanel headerBar = UITheme.createHeaderBar("MO Workspace  |  " + moID, logoutButton);
        mainPanel.add(headerBar, BorderLayout.NORTH);

        // Create tabbed pane
        tabbedPane = UITheme.createTabbedPane();

        // Dashboard tab — wrapped in a container so it can be rebuilt
        // whenever the user switches back to it, keeping the stat cards
        // in sync with changes made on other tabs.
        dashboardContainer = new JPanel(new BorderLayout());
        dashboardContainer.setBackground(UITheme.BG_MAIN);
        dashboardContainer.add(createDashboardPanel(), BorderLayout.CENTER);
        tabbedPane.addTab("  Dashboard  ", dashboardContainer);

        // Post Job tab
        JPanel postJobPanel = createPostJobPanel();
        tabbedPane.addTab("  Post Job  ", postJobPanel);

        // Manage Jobs tab
        JPanel manageJobsPanel = createManageJobsPanel();
        tabbedPane.addTab("  Manage Jobs  ", manageJobsPanel);

        // Applications tab
        JPanel applicationsPanel = createApplicationsPanel();
        tabbedPane.addTab("  Applications  ", applicationsPanel);

        mainPanel.add(tabbedPane, BorderLayout.CENTER);
        setContentPane(mainPanel);

        // Rebuild the Dashboard each time the user switches to it, so the
        // stat cards reflect job/application changes made on other tabs.
        tabbedPane.addChangeListener(e -> {
            if (tabbedPane.getSelectedIndex() == 0) {
                refreshDashboard();
            }
        });

        setVisible(true);

        // Add logout button action listener
        logoutButton.addActionListener(e -> {
            dispose();
            new LoginFrame();
        });

        // Load initial data
        loadJobs();
        loadAllApplications();
    }

    /**
     * Creates the post job panel.
     * 
     * @return The post job panel
     */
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

        // Title
        JLabel formTitle = UITheme.createHeadingLabel("Post a New Job");
        formTitle.setForeground(UITheme.PRIMARY);
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        gbc.insets = new Insets(0, 0, 16, 0);
        card.add(formTitle, gbc);

        gbc.gridwidth = 1;
        gbc.insets = new Insets(6, 0, 6, 0);

        JLabel moduleNameLabel = UITheme.createLabel("Module Name:");
        moduleNameField = UITheme.createTextField(20);
        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.weightx = 0.3;
        card.add(moduleNameLabel, gbc);
        gbc.gridx = 1;
        gbc.weightx = 0.7;
        card.add(moduleNameField, gbc);

        JLabel requiredSkillsLabel = UITheme.createLabel("Required Skills (semicolon-separated):");
        requiredSkillsField = UITheme.createTextField(20);
        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.weightx = 0.3;
        card.add(requiredSkillsLabel, gbc);
        gbc.gridx = 1;
        gbc.weightx = 0.7;
        card.add(requiredSkillsField, gbc);

        JLabel estimatedHoursLabel = UITheme.createLabel("Estimated Hours:");
        estimatedHoursField = UITheme.createTextField(20);
        gbc.gridx = 0;
        gbc.gridy = 3;
        gbc.weightx = 0.3;
        card.add(estimatedHoursLabel, gbc);
        gbc.gridx = 1;
        gbc.weightx = 0.7;
        card.add(estimatedHoursField, gbc);

        JLabel deadlineLabel = UITheme.createLabel("Deadline (yyyy-MM-dd, optional):");
        deadlineField = UITheme.createTextField(20);
        gbc.gridx = 0;
        gbc.gridy = 4;
        gbc.weightx = 0.3;
        card.add(deadlineLabel, gbc);
        gbc.gridx = 1;
        gbc.weightx = 0.7;
        card.add(deadlineField, gbc);

        postJobButton = UITheme.createPrimaryButton("Post Job");
        gbc.gridx = 1;
        gbc.gridy = 5;
        gbc.insets = new Insets(18, 0, 0, 0);
        gbc.anchor = GridBagConstraints.EAST;
        gbc.fill = GridBagConstraints.NONE;
        card.add(postJobButton, gbc);

        postJobButton.addActionListener(e -> {
            String mod = moduleNameField.getText().trim();
            String skills = requiredSkillsField.getText().trim();
            String hrs = estimatedHoursField.getText().trim();
            String dl = deadlineField.getText().trim();
            String err = controller.validateJobInput(mod, skills, hrs);
            if (err != null) {
                JOptionPane.showMessageDialog(MOWorkspace.this, err, "Validation Error", JOptionPane.WARNING_MESSAGE);
                return;
            }
            try {
                controller.postJob(mod, skills, Integer.parseInt(hrs), moID, dl);
                JOptionPane.showMessageDialog(MOWorkspace.this, "Job posted successfully!");
                moduleNameField.setText("");
                requiredSkillsField.setText("");
                estimatedHoursField.setText("");
                deadlineField.setText("");
                loadJobs();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(MOWorkspace.this, "Error: " + ex.getMessage(), "Error",
                        JOptionPane.ERROR_MESSAGE);
            }
        });

        outer.add(card);
        return outer;
    }

    /**
     * Creates the manage jobs panel (7-column table + Close Job / View Applications
     * buttons).
     *
     * @return The manage jobs panel
     */
    private JPanel createManageJobsPanel() {
        JPanel panel = new JPanel(new BorderLayout(0, 12));
        panel.setBackground(UITheme.BG_MAIN);
        panel.setBorder(new EmptyBorder(20, 24, 20, 24));

        String[] cols = { "Job ID", "Module Name", "Required Skills", "Est. Hours", "Status", "Deadline", "Posted By" };
        DefaultTableModel jobsModel = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };
        jobsTable = new JTable(jobsModel);
        JScrollPane scrollPane = UITheme.createStyledScrollPane(jobsTable);

        viewApplicationsButton = UITheme.createPrimaryButton("View Applications");
        JButton closeJobButton = UITheme.createDangerButton("Close Selected Job");

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        btnPanel.setOpaque(false);
        btnPanel.add(closeJobButton);
        btnPanel.add(viewApplicationsButton);

        panel.add(scrollPane, BorderLayout.CENTER);
        panel.add(btnPanel, BorderLayout.SOUTH);

        viewApplicationsButton.addActionListener(e -> {
            int row = jobsTable.getSelectedRow();
            if (row != -1) {
                loadApplicationsForJob((String) jobsTable.getValueAt(row, 0));
                tabbedPane.setSelectedIndex(3);
            } else {
                JOptionPane.showMessageDialog(MOWorkspace.this, "Please select a job.");
            }
        });

        closeJobButton.addActionListener(e -> {
            int row = jobsTable.getSelectedRow();
            if (row == -1) {
                JOptionPane.showMessageDialog(MOWorkspace.this, "Please select a job to close.");
                return;
            }
            String jobID = (String) jobsTable.getValueAt(row, 0);
            String status = (String) jobsTable.getValueAt(row, 4);
            if ("Closed".equalsIgnoreCase(status)) {
                JOptionPane.showMessageDialog(MOWorkspace.this, "Job is already Closed.");
                return;
            }
            int confirm = JOptionPane.showConfirmDialog(MOWorkspace.this,
                    "Close job " + jobID + "? New applications will be rejected.",
                    "Confirm Close", JOptionPane.YES_NO_OPTION);
            if (confirm != JOptionPane.YES_OPTION)
                return;
            try {
                controller.closeJob(moID, jobID);
                JOptionPane.showMessageDialog(MOWorkspace.this, "Job closed.");
                loadJobs();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(MOWorkspace.this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        return panel;
    }

    /**
     * Creates the applications panel.
     *
     * <p>
     * Column layout: App ID | Student ID | Job ID | Module | Status (editable) |
     * Match Score | Applied At.
     * Changing the Status cell auto-persists; accepting triggers a workload warning
     * if needed.
     *
     * @return The applications panel
     */
    private JPanel createApplicationsPanel() {
        JPanel panel = new JPanel(new BorderLayout(0, 12));
        panel.setBackground(UITheme.BG_MAIN);
        panel.setBorder(new EmptyBorder(20, 24, 20, 24));

        String[] colNames = { "Application ID", "Student ID", "Job ID", "Module Name",
                "Status", "Match Score", "Applied At" };
        applicationsModel = new DefaultTableModel(colNames, 0) {
            @Override
            public boolean isCellEditable(int r, int c) {
                return c == STATUS_COL;
            }
        };
        applicationsTable = new JTable(applicationsModel);

        String[] statusOptions = { "Pending", "Shortlisted", "Accepted", "Rejected" };
        JComboBox<String> cellCombo = UITheme.createComboBox(statusOptions);
        applicationsTable.getColumnModel().getColumn(STATUS_COL).setCellEditor(new DefaultCellEditor(cellCombo));

        applicationsModel.addTableModelListener(e -> {
            if (updatingModel)
                return;
            if (e.getType() != TableModelEvent.UPDATE || e.getColumn() != STATUS_COL)
                return;
            int row = e.getFirstRow();
            String appID = (String) applicationsModel.getValueAt(row, 0);
            String studentID = (String) applicationsModel.getValueAt(row, 1);
            String jobID = (String) applicationsModel.getValueAt(row, 2);
            String newStatus = (String) applicationsModel.getValueAt(row, STATUS_COL);
            if ("Accepted".equalsIgnoreCase(newStatus) && controller.wouldExceedWorkload(studentID, jobID)) {
                int ok = JOptionPane.showConfirmDialog(MOWorkspace.this,
                        "Accepting this TA would exceed " + studentID + "'s workload threshold. Continue?",
                        "Workload Warning", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
                if (ok != JOptionPane.YES_OPTION) {
                    reload();
                    return;
                }
            }
            try {
                controller.updateApplicationStatus(moID, appID, newStatus);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(MOWorkspace.this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                reload();
            }
        });

        // Enable sorting (P2-5: sort by Match Score column etc.)
        TableRowSorter<DefaultTableModel> sorter = new TableRowSorter<>(applicationsModel);
        applicationsTable.setRowSorter(sorter);

        JScrollPane scrollPane = UITheme.createStyledScrollPane(applicationsTable);
        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 6));
        bottomPanel.setOpaque(false);
        JButton refreshBtn = UITheme.createSecondaryButton("Show All Applications");
        refreshBtn.addActionListener(ev -> loadAllApplications());
        JButton viewCvBtn = UITheme.createPrimaryButton("View CV");
        viewCvBtn.addActionListener(ev -> viewSelectedCV());
        JButton aiRankBtn = UITheme.createSecondaryButton("AI Rank Applicants");
        aiRankBtn.addActionListener(ev -> runAIRanking());
        bottomPanel.add(refreshBtn);
        bottomPanel.add(viewCvBtn);
        bottomPanel.add(aiRankBtn);
        panel.add(scrollPane, BorderLayout.CENTER);
        panel.add(bottomPanel, BorderLayout.SOUTH);
        return panel;
    }

    /** Opens the CV file for the currently selected applicant row. */
    private void viewSelectedCV() {
        int viewRow = applicationsTable.getSelectedRow();
        if (viewRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select an applicant first.");
            return;
        }
        int modelRow = applicationsTable.convertRowIndexToModel(viewRow);
        String studentID = (String) applicationsModel.getValueAt(modelRow, 1);
        File cvFile = controller.getTACvFile(studentID);
        if (cvFile == null) {
            JOptionPane.showMessageDialog(this,
                    "No CV on file for " + studentID + ".",
                    "CV Not Found", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        try {
            Desktop.getDesktop().open(cvFile);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this,
                    "Cannot open CV: " + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    /** Reloads the current application view (respects {@link #currentJobID}). */
    private void reload() {
        if (currentJobID != null)
            loadApplicationsForJob(currentJobID);
        else
            loadAllApplications();
    }

    /**
     * Loads all jobs for this MO into the jobs table (7 columns including
     * deadline).
     */
    private void loadJobs() {
        try {
            List<Job> jobs = controller.getJobsForMO(moID);
            DefaultTableModel model = (DefaultTableModel) jobsTable.getModel();
            model.setRowCount(0);
            for (Job job : jobs) {
                model.addRow(new Object[] { job.getJobID(), job.getModuleName(), job.getRequiredSkills(),
                        job.getEstimatedHours(), job.getStatus(), job.getDeadline(), job.getPostedBy() });
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error loading jobs: " + ex.getMessage(), "Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    /**
     * Loads applications for a specific job, including SkillMatcher scores.
     *
     * @param jobID the job to filter by
     */
    private void loadApplicationsForJob(String jobID) {
        this.currentJobID = jobID;
        updatingModel = true;
        try {
            List<Application> apps = controller.getApplicationsForJob(moID, jobID);
            applicationsModel.setRowCount(0);
            for (Application app : apps) {
                String match = safeMatchExplanation(app.getStudentID(), app.getJobID());
                applicationsModel.addRow(new Object[] {
                        app.getApplicationID(), app.getStudentID(), app.getJobID(),
                        app.getModuleName(), app.getStatus().getDisplayName(),
                        match, app.getSubmissionTime() });
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error loading applications: " + ex.getMessage(), "Error",
                    JOptionPane.ERROR_MESSAGE);
        } finally {
            updatingModel = false;
        }
    }

    /**
     * Rebuilds the Dashboard tab's contents so the stat cards and the
     * "Recent Job Postings" table reflect the current data.
     *
     * <p>Called whenever the user switches to the Dashboard tab, which
     * keeps the figures in sync with job postings and application-status
     * changes made on the other tabs (previously the figures only
     * updated after a re-login).
     */
    private void refreshDashboard() {
        if (dashboardContainer == null) {
            return;
        }
        dashboardContainer.removeAll();
        dashboardContainer.add(createDashboardPanel(), BorderLayout.CENTER);
        dashboardContainer.revalidate();
        dashboardContainer.repaint();
    }

    /**
     * Creates the dashboard panel.
     *
     * <p>
     * Layout:
     * <ul>
     * <li>Top row — 6 stat cards (Open Jobs, Closed Jobs, Total Jobs,
     * Pending Apps, Shortlisted Apps, Accepted Apps).</li>
     * <li>Bottom section — "Recent Job Postings" table (up to 8 rows).</li>
     * </ul>
     *
     * @return The dashboard panel
     */
    private JPanel createDashboardPanel() {
        JPanel outer = new JPanel(new BorderLayout(0, 16));
        outer.setBackground(UITheme.BG_MAIN);
        outer.setBorder(new EmptyBorder(24, 28, 24, 28));

        // ── 6-card summary row ─────────────────────────────────────────────
        JPanel cardsRow = new JPanel(new GridLayout(2, 3, 16, 16));
        cardsRow.setOpaque(false);

        // Compute all counts once (single DAO round-trip each)
        List<Job> allJobs = safeGetJobs();
        List<Application> allApps = safeGetApplications();

        long openJobs = allJobs.stream().filter(j -> "Open".equalsIgnoreCase(j.getStatus())).count();
        long closedJobs = allJobs.stream().filter(j -> "Closed".equalsIgnoreCase(j.getStatus())).count();
        long totalJobs = allJobs.size();
        long pendingApps = allApps.stream()
                .filter(a -> a.getStatus() == com.smartta.model.ApplicationStatus.PENDING).count();
        long shortlisted = allApps.stream()
                .filter(a -> a.getStatus() == com.smartta.model.ApplicationStatus.SHORTLISTED).count();
        long acceptedApps = allApps.stream()
                .filter(a -> a.getStatus() == com.smartta.model.ApplicationStatus.ACCEPTED).count();

        cardsRow.add(UITheme.createStatCard("Open Jobs", String.valueOf(openJobs), UITheme.PRIMARY));
        cardsRow.add(UITheme.createStatCard("Closed Jobs", String.valueOf(closedJobs), UITheme.ERROR));
        cardsRow.add(UITheme.createStatCard("Total Jobs", String.valueOf(totalJobs), UITheme.TEXT_SECONDARY));
        cardsRow.add(UITheme.createStatCard("Pending", String.valueOf(pendingApps), UITheme.WARNING));
        cardsRow.add(UITheme.createStatCard("Shortlisted", String.valueOf(shortlisted), UITheme.ACCENT));
        cardsRow.add(UITheme.createStatCard("Accepted", String.valueOf(acceptedApps), UITheme.SUCCESS));

        // ── Recent Job Postings table ──────────────────────────────────────
        JPanel recentSection = new JPanel(new BorderLayout(0, 8));
        recentSection.setOpaque(false);

        JLabel sectionTitle = UITheme.createHeadingLabel("Recent Job Postings");
        sectionTitle.setForeground(UITheme.PRIMARY);
        recentSection.add(sectionTitle, BorderLayout.NORTH);

        String[] recCols = { "Job ID", "Module", "Required Skills", "Hours", "Status", "Deadline" };
        DefaultTableModel recModel = new DefaultTableModel(recCols, 0) {
            @Override
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };
        JTable recTable = new JTable(recModel);

        // Show last 8 jobs (most-recently saved are at end of list)
        List<Job> recent = allJobs;
        int start = Math.max(0, recent.size() - 8);
        for (int i = recent.size() - 1; i >= start; i--) {
            Job j = recent.get(i);
            recModel.addRow(new Object[] {
                    j.getJobID(), j.getModuleName(), j.getRequiredSkills(),
                    j.getEstimatedHours(), j.getStatus(), j.getDeadline() });
        }

        JScrollPane recScroll = UITheme.createStyledScrollPane(recTable);
        recScroll.setPreferredSize(new Dimension(0, 220));
        recentSection.add(recScroll, BorderLayout.CENTER);

        // ── Assemble ───────────────────────────────────────────────────────
        outer.add(cardsRow, BorderLayout.NORTH);
        outer.add(recentSection, BorderLayout.CENTER);
        return outer;
    }

    /** Returns all jobs for this MO, or empty list on error (no dialog). */
    private List<Job> safeGetJobs() {
        try {
            return controller.getJobsForMO(moID);
        } catch (Exception e) {
            return java.util.Collections.emptyList();
        }
    }

    /** Returns all applications for this MO's jobs, or empty list on error. */
    private List<Application> safeGetApplications() {
        try {
            return controller.getApplicationsForMO(moID);
        } catch (Exception e) {
            return java.util.Collections.emptyList();
        }
    }

    /**
     * Loads all applications for this MO, including SkillMatcher scores.
     */
    private void loadAllApplications() {
        this.currentJobID = null;
        updatingModel = true;
        try {
            List<Application> apps = controller.getApplicationsForMO(moID);
            applicationsModel.setRowCount(0);
            for (Application app : apps) {
                String match = safeMatchExplanation(app.getStudentID(), app.getJobID());
                applicationsModel.addRow(new Object[] {
                        app.getApplicationID(), app.getStudentID(), app.getJobID(),
                        app.getModuleName(), app.getStatus().getDisplayName(),
                        match, app.getSubmissionTime() });
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error loading applications: " + ex.getMessage(), "Error",
                    JOptionPane.ERROR_MESSAGE);
        } finally {
            updatingModel = false;
        }
    }

    /**
     * Returns SkillMatcher explain string for the given applicant/job pair, or
     * {@code "N/A"} on error.
     */
    private String safeMatchExplanation(String studentID, String jobID) {
        try {
            return controller.computeMatchExplanation(studentID, jobID);
        } catch (Exception e) {
            return "N/A";
        }
    }

    // ── AI applicant ranking ──────────────────────────────────────────────

    private void runAIRanking() {
        int viewRow = applicationsTable.getSelectedRow();
        if (viewRow == -1) {
            JOptionPane.showMessageDialog(this,
                    "Please select any application row for the target job first.",
                    "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int modelRow = applicationsTable.convertRowIndexToModel(viewRow);
        String jobID = (String) applicationsModel.getValueAt(modelRow, 2);

        if (!controller.isLLMConfigured()) {
            String key = JOptionPane.showInputDialog(this,
                    "Enter your DeepSeek API Key to enable AI ranking:",
                    "AI Configuration", JOptionPane.QUESTION_MESSAGE);
            if (key == null || key.trim().isEmpty())
                return;
            try {
                controller.saveLLMApiKey(key.trim());
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Failed to save key: " + ex.getMessage(),
                        "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
        }

        JDialog progressDlg = new JDialog(this, "AI Ranking", false);
        JLabel lbl = new JLabel("Ranking applicants with AI — please wait...", SwingConstants.CENTER);
        lbl.setBorder(new EmptyBorder(24, 40, 24, 40));
        progressDlg.add(lbl);
        progressDlg.pack();
        progressDlg.setLocationRelativeTo(this);
        progressDlg.setVisible(true);

        final String finalJobID = jobID;
        SwingWorker<List<MatchResult>, Void> worker = new SwingWorker<List<MatchResult>, Void>() {
            @Override
            protected List<MatchResult> doInBackground() throws Exception {
                return controller.rankApplicantsWithLLM(finalJobID);
            }

            @Override
            protected void done() {
                progressDlg.dispose();
                try {
                    List<MatchResult> results = get();
                    if (results.isEmpty()) {
                        JOptionPane.showMessageDialog(MOWorkspace.this,
                                "No applicants with profiles found for job " + finalJobID + ".");
                    } else {
                        showAIRankingDialog(finalJobID, results);
                    }
                } catch (Exception ex) {
                    Throwable cause = ex.getCause() != null ? ex.getCause() : ex;
                    JOptionPane.showMessageDialog(MOWorkspace.this,
                            "AI ranking failed:\n" + cause.getMessage(),
                            "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        };
        worker.execute();
    }

    private void showAIRankingDialog(String jobID, List<MatchResult> results) {
        String title = "AI Applicant Ranking — Job " + jobID;
        JDialog dlg = new JDialog(this, title, true);
        dlg.setSize(820, 520);
        dlg.setLocationRelativeTo(this);
        dlg.setLayout(new BorderLayout(0, 8));
        ((JPanel) dlg.getContentPane()).setBorder(new EmptyBorder(16, 16, 16, 16));

        JLabel heading = new JLabel(title);
        heading.setFont(UITheme.FONT_HEADING);
        heading.setForeground(UITheme.PRIMARY);
        dlg.add(heading, BorderLayout.NORTH);

        String[] cols = { "Rank", "Name", "Student ID", "AI Score", "Level" };
        DefaultTableModel tm = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };
        for (int i = 0; i < results.size(); i++) {
            MatchResult r = results.get(i);
            tm.addRow(new Object[] { i + 1, r.getStudentName(), r.getStudentId(),
                    r.getScore(), r.getLevel() });
        }
        JTable table = new JTable(tm);
        JScrollPane tableScroll = UITheme.createStyledScrollPane(table);

        JTextArea detail = new JTextArea(5, 60);
        detail.setEditable(false);
        detail.setFont(UITheme.FONT_BODY);
        detail.setLineWrap(true);
        detail.setWrapStyleWord(true);
        detail.setText("Select a row to see strengths and concerns.");
        JScrollPane detailScroll = new JScrollPane(detail);

        table.getSelectionModel().addListSelectionListener(e -> {
            if (e.getValueIsAdjusting())
                return;
            int row = table.getSelectedRow();
            if (row < 0)
                return;
            MatchResult r = results.get(row);
            StringBuilder sb = new StringBuilder();
            sb.append(r.getStudentName()).append(" (").append(r.getStudentId()).append(")\n\n");
            sb.append("Strengths:\n");
            r.getStrengths().forEach(s -> sb.append("  \u2022 ").append(s).append("\n"));
            sb.append("\nConcerns:\n");
            r.getConcerns().forEach(c -> sb.append("  \u2022 ").append(c).append("\n"));
            sb.append("\nSummary: ").append(r.getSummary());
            detail.setText(sb.toString());
            detail.setCaretPosition(0);
        });

        JSplitPane split = new JSplitPane(JSplitPane.VERTICAL_SPLIT, tableScroll, detailScroll);
        split.setDividerLocation(230);
        dlg.add(split, BorderLayout.CENTER);

        JButton close = UITheme.createPrimaryButton("Close");
        close.addActionListener(e -> dlg.dispose());
        JPanel south = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        south.setOpaque(false);
        south.add(close);
        dlg.add(south, BorderLayout.SOUTH);

        dlg.setVisible(true);
    }
}
