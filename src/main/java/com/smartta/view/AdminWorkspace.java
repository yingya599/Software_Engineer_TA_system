package com.smartta.view;

import com.smartta.controller.AdminController;
import com.smartta.dao.DataPaths;
import com.smartta.model.Application;
import com.smartta.model.Job;
import com.smartta.model.MOProfile;
import com.smartta.model.TAProfile;

import javax.swing.*;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.File;
import java.util.List;
import java.util.Map;

/**
 * Admin workspace: read-only overview of users, jobs, applications and
 * a workload dashboard. Pure Swing, no business logic.
 */
public class AdminWorkspace extends JFrame {

    private static final int WORKLOAD_THRESHOLD = DataPaths.workloadThresholdHours();

    private final AdminController controller = new AdminController();
    private final String adminID;

    public AdminWorkspace(String adminID) {
        this.adminID = adminID;

        setTitle("SmartTA - Admin Workspace (" + adminID + ")");
        setSize(960, 640);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(UITheme.BG_MAIN);

        JButton logoutBtn = UITheme.createSecondaryButton("Logout");
        logoutBtn.addActionListener(e -> {
            dispose();
            new LoginFrame();
        });
        root.add(UITheme.createHeaderBar("Administrator Dashboard - " + this.adminID, logoutBtn), BorderLayout.NORTH);

        JTabbedPane tabs = UITheme.createTabbedPane();
        tabs.addTab("All TAs", buildTaTab());
        tabs.addTab("All MOs", buildMoTab());
        tabs.addTab("All Jobs", buildJobsTab());
        tabs.addTab("All Applications", buildApplicationsTab());
        tabs.addTab("TA Application Status", buildTaApplicationStatusTab());
        tabs.addTab("MO Job Intake", buildMoJobReceivingTab());
        tabs.addTab("Workload", buildWorkloadTab());
        tabs.addTab("User Management", buildUserManagementTab());
        root.add(UITheme.wrapWithPadding(tabs, 12, 16, 16, 16), BorderLayout.CENTER);

        setContentPane(root);
        setVisible(true);
    }

    private JComponent buildTaTab() {
        DefaultTableModel model = new DefaultTableModel(
                new Object[] { "Student ID", "Name", "Skills", "CV File" }, 0) {
            @Override
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };
        for (TAProfile t : controller.listAllTAs()) {
            model.addRow(new Object[] { t.getStudentID(), t.getName(), t.getSkills(), t.getCvFilePath() });
        }
        return UITheme.createStyledScrollPane(new JTable(model));
    }

    private JComponent buildMoTab() {
        DefaultTableModel model = new DefaultTableModel(
                new Object[] { "MO ID", "Name" }, 0) {
            @Override
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };
        for (MOProfile m : controller.listAllMOs()) {
            model.addRow(new Object[] { m.getMoID(), m.getName() });
        }
        return UITheme.createStyledScrollPane(new JTable(model));
    }

    private JComponent buildJobsTab() {
        DefaultTableModel model = new DefaultTableModel(
                new Object[] { "Job ID", "Module", "Required Skills", "Hours", "Posted By", "Status" }, 0) {
            @Override
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };
        for (Job j : controller.listAllJobs()) {
            model.addRow(new Object[] { j.getJobID(), j.getModuleName(), j.getRequiredSkills(),
                    j.getEstimatedHours(), j.getPostedBy(), j.getStatus() });
        }
        return UITheme.createStyledScrollPane(new JTable(model));
    }

    private JComponent buildApplicationsTab() {
        DefaultTableModel model = new DefaultTableModel(
                new Object[] { "App ID", "Student ID", "Job ID", "Module", "Status", "Submitted" }, 0) {
            @Override
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };
        for (Application a : controller.listAllApplications()) {
            model.addRow(new Object[] { a.getApplicationID(), a.getStudentID(), a.getJobID(),
                    a.getModuleName(), a.getStatus(), a.getSubmissionTime() });
        }
        return UITheme.createStyledScrollPane(new JTable(model));
    }

    private JComponent buildTaApplicationStatusTab() {
        DefaultTableModel model = new DefaultTableModel(
                new Object[] { "Student ID", "TA Name", "App ID", "Job ID", "Module", "MO ID", "MO Name",
                        "Job Status", "Application Status", "Submitted" },
                0) {
            @Override
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };
        for (AdminController.TAApplicationView row : controller.listTAApplicationViews()) {
            model.addRow(new Object[] {
                    row.getStudentID(), row.getTaName(), row.getApplicationID(), row.getJobID(),
                    row.getModuleName(), row.getMoID(), row.getMoName(), row.getJobStatus(),
                    row.getApplicationStatus(), row.getSubmittedAt()
            });
        }
        return UITheme.createStyledScrollPane(new JTable(model));
    }

    private JComponent buildMoJobReceivingTab() {
        DefaultTableModel model = new DefaultTableModel(
                new Object[] { "MO ID", "MO Name", "Job ID", "Module", "Job Status", "Total Apps",
                        "Pending", "Shortlisted", "Accepted", "Rejected" },
                0) {
            @Override
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };
        for (AdminController.MOJobReceivingView row : controller.listMOJobReceivingViews()) {
            model.addRow(new Object[] {
                    row.getMoID(), row.getMoName(), row.getJobID(), row.getModuleName(), row.getJobStatus(),
                    row.getTotalApplications(), row.getPendingCount(), row.getShortlistedCount(),
                    row.getAcceptedCount(), row.getRejectedCount()
            });
        }
        return UITheme.createStyledScrollPane(new JTable(model));
    }

    private JComponent buildWorkloadTab() {
        DefaultTableModel model = new DefaultTableModel(
                new Object[] { "Student ID", "Name", "Assigned Hours", "Threshold", "Status" }, 0) {
            @Override
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };

        Map<String, Integer> workload = controller.computeWorkload();
        List<TAProfile> tas = controller.listAllTAs();
        for (TAProfile ta : tas) {
            int hours = workload.getOrDefault(ta.getStudentID(), 0);
            String status = hours > WORKLOAD_THRESHOLD ? "OVERLOADED" : "OK";
            model.addRow(new Object[] { ta.getStudentID(), ta.getName(), hours, WORKLOAD_THRESHOLD, status });
        }
        // Also list student IDs that have applications but no profile entry.
        for (Map.Entry<String, Integer> e : workload.entrySet()) {
            boolean known = tas.stream().anyMatch(t -> t.getStudentID().equals(e.getKey()));
            if (!known) {
                String status = e.getValue() > WORKLOAD_THRESHOLD ? "OVERLOADED" : "OK";
                model.addRow(new Object[] { e.getKey(), "(unknown)", e.getValue(), WORKLOAD_THRESHOLD, status });
            }
        }

        JPanel container = new JPanel(new BorderLayout(0, 8));
        container.setBackground(UITheme.BG_MAIN);

        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setOpaque(false);
        JLabel hint = new JLabel("Threshold = " + WORKLOAD_THRESHOLD
                + "h. Only Accepted applications count toward assigned hours.");
        hint.setFont(UITheme.FONT_SMALL);
        hint.setForeground(UITheme.TEXT_SECONDARY);
        JButton exportBtn = UITheme.createPrimaryButton("Export CSV");
        exportBtn.addActionListener(e -> {
            JFileChooser chooser = new JFileChooser();
            chooser.setDialogTitle("Save Workload Report");
            chooser.setFileFilter(new FileNameExtensionFilter("CSV files (*.csv)", "csv"));
            chooser.setSelectedFile(new File("workload_report.csv"));

            int choice = chooser.showSaveDialog(AdminWorkspace.this);
            if (choice != JFileChooser.APPROVE_OPTION) {
                return;
            }

            File csv = chooser.getSelectedFile();
            if (!csv.getName().toLowerCase().endsWith(".csv")) {
                csv = new File(csv.getParentFile(), csv.getName() + ".csv");
            }

            if (csv.exists()) {
                int overwrite = JOptionPane.showConfirmDialog(AdminWorkspace.this,
                        "File already exists:\n" + csv.getAbsolutePath() + "\n\nOverwrite it?",
                        "Confirm Overwrite", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
                if (overwrite != JOptionPane.YES_OPTION) {
                    return;
                }
            }

            try {
                controller.exportWorkloadCsv(csv);
                JOptionPane.showMessageDialog(AdminWorkspace.this,
                        "Exported to:\n" + csv.getAbsolutePath(),
                        "Export Complete", JOptionPane.INFORMATION_MESSAGE);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(AdminWorkspace.this,
                        "Export failed: " + ex.getMessage(),
                        "Error", JOptionPane.ERROR_MESSAGE);
            }
        });
        topBar.add(hint, BorderLayout.WEST);
        topBar.add(exportBtn, BorderLayout.EAST);

        container.add(topBar, BorderLayout.NORTH);
        container.add(UITheme.createStyledScrollPane(new JTable(model)), BorderLayout.CENTER);
        return container;
    }

    // ── User Management tab ─────────────────────────────────────────────────

    private JComponent buildUserManagementTab() {
        JPanel outer = new JPanel(new GridLayout(1, 2, 16, 0));
        outer.setBackground(UITheme.BG_MAIN);
        outer.setBorder(new javax.swing.border.EmptyBorder(12, 12, 12, 12));

        // ── TA management panel ──
        JPanel taPanel = new JPanel(new BorderLayout(0, 8));
        taPanel.setBackground(UITheme.BG_MAIN);
        taPanel.add(UITheme.createHeadingLabel("TA Accounts"), BorderLayout.NORTH);

        DefaultTableModel taModel = new DefaultTableModel(
                new Object[] { "Student ID", "Name", "Skills" }, 0) {
            @Override
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };
        JTable taTable = new JTable(taModel);
        refreshTATable(taModel);
        taPanel.add(UITheme.createStyledScrollPane(taTable), BorderLayout.CENTER);

        JPanel taBtnBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        taBtnBar.setOpaque(false);
        JButton taResetPw = UITheme.createSecondaryButton("Reset Password");
        JButton taDelete = UITheme.createDangerButton("Delete TA");
        taBtnBar.add(taResetPw);
        taBtnBar.add(taDelete);
        taPanel.add(taBtnBar, BorderLayout.SOUTH);

        taResetPw.addActionListener(e -> {
            int row = taTable.getSelectedRow();
            if (row == -1) {
                JOptionPane.showMessageDialog(this, "Select a TA first.");
                return;
            }
            String sid = (String) taModel.getValueAt(row, 0);
            String pw = JOptionPane.showInputDialog(this, "New password for " + sid + ":");
            if (pw == null || pw.trim().isEmpty())
                return;
            try {
                controller.resetTAPassword(sid, pw.trim());
                JOptionPane.showMessageDialog(this, "Password reset for " + sid);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        });
        taDelete.addActionListener(e -> {
            int row = taTable.getSelectedRow();
            if (row == -1) {
                JOptionPane.showMessageDialog(this, "Select a TA first.");
                return;
            }
            String sid = (String) taModel.getValueAt(row, 0);
            int ok = JOptionPane.showConfirmDialog(this, "Delete TA " + sid + "? This cannot be undone.",
                    "Confirm Delete", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
            if (ok != JOptionPane.YES_OPTION)
                return;
            try {
                controller.deleteTA(sid);
                refreshTATable(taModel);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        // ── MO management panel ──
        JPanel moPanel = new JPanel(new BorderLayout(0, 8));
        moPanel.setBackground(UITheme.BG_MAIN);
        moPanel.add(UITheme.createHeadingLabel("MO Accounts"), BorderLayout.NORTH);

        DefaultTableModel moModel = new DefaultTableModel(
                new Object[] { "MO ID", "Name" }, 0) {
            @Override
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };
        JTable moTable = new JTable(moModel);
        refreshMOTable(moModel);
        moPanel.add(UITheme.createStyledScrollPane(moTable), BorderLayout.CENTER);

        JPanel moBtnBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        moBtnBar.setOpaque(false);
        JButton moResetPw = UITheme.createSecondaryButton("Reset Password");
        JButton moDelete = UITheme.createDangerButton("Delete MO");
        moBtnBar.add(moResetPw);
        moBtnBar.add(moDelete);
        moPanel.add(moBtnBar, BorderLayout.SOUTH);

        moResetPw.addActionListener(e -> {
            int row = moTable.getSelectedRow();
            if (row == -1) {
                JOptionPane.showMessageDialog(this, "Select an MO first.");
                return;
            }
            String mid = (String) moModel.getValueAt(row, 0);
            String pw = JOptionPane.showInputDialog(this, "New password for " + mid + ":");
            if (pw == null || pw.trim().isEmpty())
                return;
            try {
                controller.resetMOPassword(mid, pw.trim());
                JOptionPane.showMessageDialog(this, "Password reset for " + mid);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        });
        moDelete.addActionListener(e -> {
            int row = moTable.getSelectedRow();
            if (row == -1) {
                JOptionPane.showMessageDialog(this, "Select an MO first.");
                return;
            }
            String mid = (String) moModel.getValueAt(row, 0);
            int ok = JOptionPane.showConfirmDialog(this, "Delete MO " + mid + "? This cannot be undone.",
                    "Confirm Delete", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
            if (ok != JOptionPane.YES_OPTION)
                return;
            try {
                controller.deleteMO(mid);
                refreshMOTable(moModel);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        outer.add(taPanel);
        outer.add(moPanel);
        return outer;
    }

    private void refreshTATable(DefaultTableModel model) {
        model.setRowCount(0);
        for (TAProfile t : controller.listAllTAs()) {
            model.addRow(new Object[] { t.getStudentID(), t.getName(), t.getSkills() });
        }
    }

    private void refreshMOTable(DefaultTableModel model) {
        model.setRowCount(0);
        for (MOProfile m : controller.listAllMOs()) {
            model.addRow(new Object[] { m.getMoID(), m.getName() });
        }
    }
}
