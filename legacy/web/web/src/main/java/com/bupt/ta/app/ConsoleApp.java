package com.bupt.ta.app;

import com.bupt.ta.model.Applicant;
import com.bupt.ta.model.ApplicationRecord;
import com.bupt.ta.model.Job;
import com.bupt.ta.service.StorageService;

import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Paths;

public class ConsoleApp extends JFrame {
    private final StorageService storageService;
    private final JTextField jobModuleField = new JTextField();
    private final JTextArea jobDutiesArea = new JTextArea(4, 20);
    private final JTextArea jobRequirementsArea = new JTextArea(4, 20);
    private final JTextField jobHoursField = new JTextField();
    private final JTextField jobPostedByField = new JTextField();
    private final DefaultTableModel jobsTableModel = new DefaultTableModel(new String[]{"Job ID", "Module", "Duties", "Requirements", "Hours", "Posted By", "Status"}, 0);
    private final JTable jobsTable = new JTable(jobsTableModel);
    private final JComboBox<String> moApplicationCombo = new JComboBox<>();
    private final JComboBox<String> moStatusCombo = new JComboBox<>(new String[]{"Pending", "Shortlisted", "Rejected", "Accepted"});
    private final DefaultTableModel moTableModel = new DefaultTableModel(new String[]{"Application ID", "Job", "Applicant", "Skills", "Match Score", "Missing Skills", "Status"}, 0);
    private final JTable moTable = new JTable(moTableModel);

    public ConsoleApp(StorageService storageService) {
        this.storageService = storageService;
        setTitle("BUPT TA Recruitment System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(1200, 760));
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
        add(buildMainTabs(), BorderLayout.CENTER);
        refreshAllData();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ignored) {
            }
            try {
                Path root = Paths.get("data");
                Path csvDirectory = root.resolve("csv");
                Path uploadsDirectory = root.resolve("uploads");
                StorageService storageService = new StorageService(csvDirectory, uploadsDirectory);
                new ConsoleApp(storageService).setVisible(true);
            } catch (Exception e) {
                JOptionPane.showMessageDialog(null, "Failed to start application: " + e.getMessage(), "Startup Error", JOptionPane.ERROR_MESSAGE);
            }
        });
    }

    private JTabbedPane buildMainTabs() {
        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Jobs", buildJobsPanel());
        tabs.addTab("MO Dashboard", buildMoPanel());
        return tabs;
    }

    private JPanel buildJobsPanel() {
        JPanel leftPanel = new JPanel();
        leftPanel.setLayout(new BoxLayout(leftPanel, BoxLayout.Y_AXIS));
        leftPanel.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        leftPanel.add(labeledField("Module / Activity Name", jobModuleField));
        leftPanel.add(labeledArea("Duties", jobDutiesArea));
        leftPanel.add(labeledArea("Requirements", jobRequirementsArea));
        leftPanel.add(labeledField("Estimated Weekly Hours", jobHoursField));
        leftPanel.add(labeledField("Posted By", jobPostedByField));
        JButton postJobButton = new JButton("Post Job Opening");
        postJobButton.addActionListener(e -> postJobOpening());
        leftPanel.add(postJobButton);
        JPanel rightPanel = new JPanel(new BorderLayout(8, 8));
        rightPanel.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        JButton refreshButton = new JButton("Refresh Job List");
        refreshButton.addActionListener(e -> refreshJobsTable());
        rightPanel.add(refreshButton, BorderLayout.NORTH);
        jobsTable.setRowHeight(24);
        rightPanel.add(new JScrollPane(jobsTable), BorderLayout.CENTER);
        return buildSplitPanel(leftPanel, rightPanel);
    }

    private JPanel buildMoPanel() {
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 8));
        topPanel.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        topPanel.add(new JLabel("Application"));
        topPanel.add(moApplicationCombo);
        topPanel.add(new JLabel("New Status"));
        topPanel.add(moStatusCombo);
        JButton updateButton = new JButton("Update Status");
        updateButton.addActionListener(e -> updateApplicationStatus());
        JButton refreshButton = new JButton("Refresh Applications");
        refreshButton.addActionListener(e -> refreshMoTable());
        topPanel.add(updateButton);
        topPanel.add(refreshButton);
        moTable.setRowHeight(24);
        JPanel panel = new JPanel(new BorderLayout());
        panel.add(topPanel, BorderLayout.NORTH);
        panel.add(new JScrollPane(moTable), BorderLayout.CENTER);
        return panel;
    }

    private JPanel buildSplitPanel(java.awt.Component left, java.awt.Component right) {
        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, left, right);
        splitPane.setResizeWeight(0.38);
        JPanel panel = new JPanel(new BorderLayout());
        panel.add(splitPane, BorderLayout.CENTER);
        return panel;
    }

    private JPanel labeledField(String label, JTextField field) {
        JPanel panel = new JPanel(new BorderLayout(0, 4));
        panel.add(new JLabel(label), BorderLayout.NORTH);
        panel.add(field, BorderLayout.CENTER);
        return panel;
    }

    private JPanel labeledArea(String label, JTextArea area) {
        JPanel panel = new JPanel(new BorderLayout(0, 4));
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        panel.add(new JLabel(label), BorderLayout.NORTH);
        panel.add(new JScrollPane(area), BorderLayout.CENTER);
        return panel;
    }

    private void postJobOpening() {
        try {
            String moduleName = jobModuleField.getText().trim();
            String duties = jobDutiesArea.getText().trim();
            String requirements = jobRequirementsArea.getText().trim();
            String hours = jobHoursField.getText().trim();
            String postedBy = jobPostedByField.getText().trim();
            validateRequired(moduleName, "Module / Activity Name");
            validateRequired(duties, "Duties");
            validateRequired(requirements, "Requirements");
            validateRequired(hours, "Estimated Weekly Hours");
            validateRequired(postedBy, "Posted By");
            Job job = storageService.saveJob(moduleName, duties, requirements, hours, postedBy);
            jobModuleField.setText("");
            jobDutiesArea.setText("");
            jobRequirementsArea.setText("");
            jobHoursField.setText("");
            jobPostedByField.setText("");
            refreshAllData();
            showInfo("Job posted successfully. ID: " + job.getId());
        } catch (Exception e) {
            showError(e.getMessage());
        }
    }

    private void updateApplicationStatus() {
        try {
            String applicationId = extractId((String) moApplicationCombo.getSelectedItem());
            String status = (String) moStatusCombo.getSelectedItem();
            validateRequired(applicationId, "Application");
            validateRequired(status, "Status");
            storageService.updateApplicationStatus(applicationId, status);
            refreshAllData();
            showInfo("Application status updated.");
        } catch (Exception e) {
            showError(e.getMessage());
        }
    }

    private void refreshAllData() {
        refreshJobsTable();
        refreshMoTable();
    }

    private void refreshJobsTable() {
        try {
            jobsTableModel.setRowCount(0);
            for (Job job : storageService.listJobs()) {
                jobsTableModel.addRow(new Object[]{job.getId(), job.getModuleName(), job.getDuties(), job.getRequirements(), job.getHours(), job.getPostedBy(), job.getStatus()});
            }
        } catch (IOException e) {
            showError(e.getMessage());
        }
    }

    private void refreshMoTable() {
        try {
            String selected = (String) moApplicationCombo.getSelectedItem();
            moApplicationCombo.removeAllItems();
            moTableModel.setRowCount(0);
            for (ApplicationRecord record : storageService.listApplications()) {
                Applicant applicant = storageService.findApplicantById(record.getApplicantId());
                Job job = storageService.findJobById(record.getJobId());
                moApplicationCombo.addItem(record.getId() + " | " + (job == null ? record.getJobId() : job.getModuleName()));
                moTableModel.addRow(new Object[]{record.getId(), job == null ? record.getJobId() : job.getModuleName(), applicant == null ? record.getApplicantId() : applicant.getName(), applicant == null ? "" : applicant.getSkills(), record.getMatchScore() + "%", record.getMissingSkills(), record.getStatus()});
            }
            restoreComboSelection(moApplicationCombo, selected);
        } catch (IOException e) {
            showError(e.getMessage());
        }
    }

    private void restoreComboSelection(JComboBox<String> comboBox, String previousSelection) {
        if (previousSelection == null) {
            return;
        }
        for (int i = 0; i < comboBox.getItemCount(); i++) {
            String item = comboBox.getItemAt(i);
            if (previousSelection.equals(item)) {
                comboBox.setSelectedIndex(i);
                return;
            }
        }
    }

    private String extractId(String text) {
        if (text == null || text.isBlank()) {
            return "";
        }
        int separatorIndex = text.indexOf(" | ");
        if (separatorIndex < 0) {
            return text.trim();
        }
        return text.substring(0, separatorIndex).trim();
    }

    private void validateRequired(String value, String fieldName) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(fieldName + " is required.");
        }
    }

    private void showInfo(String message) {
        JOptionPane.showMessageDialog(this, message, "Success", JOptionPane.INFORMATION_MESSAGE);
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Error", JOptionPane.ERROR_MESSAGE);
    }
}
