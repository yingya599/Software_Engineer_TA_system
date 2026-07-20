package com.smartta.main;

import com.smartta.dao.AdminProfileDao;
import com.smartta.dao.DataPaths;
import com.smartta.dao.JobDao;
import com.smartta.model.AdminProfile;
import com.smartta.model.Job;
import com.smartta.view.LoginFrame;
import com.smartta.view.UITheme;

import javax.swing.*;
import java.io.IOException;
import java.nio.file.Files;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;

/**
 * Main class for the SmartTA Recruitment System.
 *
 * <p>
 * Startup sequence:
 * <ol>
 * <li>Apply FlatLaf look &amp; feel via {@link UITheme}.</li>
 * <li>Ensure {@code data/} directory exists so DAOs can read/write CSVs.</li>
 * <li>Seed a default administrator account if no admin is registered.</li>
 * <li>Show the {@link LoginFrame} on the EDT.</li>
 * </ol>
 */
public class Main {
    /** Default admin credentials seeded on first launch. */
    private static final String DEFAULT_ADMIN_ID = "AD001";
    private static final String DEFAULT_ADMIN_NAME = "System Administrator";
    private static final String DEFAULT_ADMIN_PWD = "admin123";

    /**
     * Main method to start the application.
     * 
     * @param args Command line arguments (unused).
     */
    public static void main(String[] args) {
        UITheme.applyGlobalLAF();
        ensureDataDirectory();
        seedDefaultAdminIfMissing();
        closeExpiredJobs();

        SwingUtilities.invokeLater(LoginFrame::new);
    }

    /**
     * Ensures the {@code data/} directory exists; the application stores
     * every CSV file under it.
     */
    private static void ensureDataDirectory() {
        try {
            Files.createDirectories(DataPaths.dataDirectory());
        } catch (IOException e) {
            System.err.println("Warning: could not create data directory: " + e.getMessage());
        }
    }

    /**
     * Scans all Open jobs and closes any whose deadline is in the past.
     * Runs once at startup so stale jobs are automatically cleaned up.
     */
    private static void closeExpiredJobs() {
        try {
            JobDao jobDao = new JobDao();
            List<Job> jobs = jobDao.getAll();
            LocalDate today = LocalDate.now();
            int closed = 0;
            for (Job job : jobs) {
                if (!"Open".equalsIgnoreCase(job.getStatus()))
                    continue;
                String dl = job.getDeadline();
                if (dl == null || dl.trim().isEmpty())
                    continue;
                try {
                    LocalDate deadline = LocalDate.parse(dl.trim());
                    if (deadline.isBefore(today)) {
                        job.setStatus("Closed");
                        jobDao.save(job);
                        closed++;
                        System.out.println("Auto-closed expired job: " + job.getJobID()
                                + " (" + job.getModuleName() + ", deadline " + dl + ")");
                    }
                } catch (DateTimeParseException ignored) {
                    // non-date deadline string — skip silently
                }
            }
            if (closed > 0) {
                System.out.println("Deadline auto-close: " + closed + " job(s) closed.");
            }
        } catch (IOException e) {
            System.err.println("Warning: could not run deadline auto-close: " + e.getMessage());
        }
    }

    /**
     * Seeds a default administrator if the admin CSV is empty, so the
     * Admin login flow works out-of-the-box for the demo.
     */
    private static void seedDefaultAdminIfMissing() {
        try {
            AdminProfileDao dao = new AdminProfileDao();
            if (dao.getAll().isEmpty()) {
                dao.save(new AdminProfile(DEFAULT_ADMIN_ID, DEFAULT_ADMIN_NAME, DEFAULT_ADMIN_PWD));
                System.out.println("Seeded default admin: " + DEFAULT_ADMIN_ID + " / " + DEFAULT_ADMIN_PWD);
            }
        } catch (IOException e) {
            System.err.println("Warning: could not seed default admin: " + e.getMessage());
        }
    }
}