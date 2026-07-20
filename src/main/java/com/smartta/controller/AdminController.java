package com.smartta.controller;

import com.smartta.dao.AdminProfileDao;
import com.smartta.dao.ApplicationDao;
import com.smartta.dao.DataPaths;
import com.smartta.dao.JobDao;
import com.smartta.dao.MOProfileDao;
import com.smartta.dao.TAProfileDao;
import com.smartta.model.AdminProfile;
import com.smartta.model.Application;
import com.smartta.model.ApplicationStatus;
import com.smartta.model.Job;
import com.smartta.model.MOProfile;
import com.smartta.model.TAProfile;

import java.io.File;
import java.io.IOException;
import java.io.PrintWriter;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Read-mostly controller used by the Admin workspace. Aggregates data
 * from every DAO so the Swing layer never touches DAOs directly.
 */
public class AdminController {
    private final AdminProfileDao adminDao = new AdminProfileDao();
    private final TAProfileDao taDao = new TAProfileDao();
    private final MOProfileDao moDao = new MOProfileDao();
    private final JobDao jobDao = new JobDao();
    private final ApplicationDao appDao = new ApplicationDao();

    public static class TAApplicationView {
        private final String studentID;
        private final String taName;
        private final String applicationID;
        private final String jobID;
        private final String moduleName;
        private final String moID;
        private final String moName;
        private final String jobStatus;
        private final String applicationStatus;
        private final String submittedAt;

        public TAApplicationView(String studentID, String taName, String applicationID, String jobID,
                String moduleName, String moID, String moName, String jobStatus,
                String applicationStatus, String submittedAt) {
            this.studentID = studentID;
            this.taName = taName;
            this.applicationID = applicationID;
            this.jobID = jobID;
            this.moduleName = moduleName;
            this.moID = moID;
            this.moName = moName;
            this.jobStatus = jobStatus;
            this.applicationStatus = applicationStatus;
            this.submittedAt = submittedAt;
        }

        public String getStudentID() {
            return studentID;
        }

        public String getTaName() {
            return taName;
        }

        public String getApplicationID() {
            return applicationID;
        }

        public String getJobID() {
            return jobID;
        }

        public String getModuleName() {
            return moduleName;
        }

        public String getMoID() {
            return moID;
        }

        public String getMoName() {
            return moName;
        }

        public String getJobStatus() {
            return jobStatus;
        }

        public String getApplicationStatus() {
            return applicationStatus;
        }

        public String getSubmittedAt() {
            return submittedAt;
        }
    }

    public static class MOJobReceivingView {
        private final String moID;
        private final String moName;
        private final String jobID;
        private final String moduleName;
        private final String jobStatus;
        private final int totalApplications;
        private final int pendingCount;
        private final int shortlistedCount;
        private final int acceptedCount;
        private final int rejectedCount;

        public MOJobReceivingView(String moID, String moName, String jobID, String moduleName, String jobStatus,
                int totalApplications, int pendingCount, int shortlistedCount, int acceptedCount, int rejectedCount) {
            this.moID = moID;
            this.moName = moName;
            this.jobID = jobID;
            this.moduleName = moduleName;
            this.jobStatus = jobStatus;
            this.totalApplications = totalApplications;
            this.pendingCount = pendingCount;
            this.shortlistedCount = shortlistedCount;
            this.acceptedCount = acceptedCount;
            this.rejectedCount = rejectedCount;
        }

        public String getMoID() {
            return moID;
        }

        public String getMoName() {
            return moName;
        }

        public String getJobID() {
            return jobID;
        }

        public String getModuleName() {
            return moduleName;
        }

        public String getJobStatus() {
            return jobStatus;
        }

        public int getTotalApplications() {
            return totalApplications;
        }

        public int getPendingCount() {
            return pendingCount;
        }

        public int getShortlistedCount() {
            return shortlistedCount;
        }

        public int getAcceptedCount() {
            return acceptedCount;
        }

        public int getRejectedCount() {
            return rejectedCount;
        }
    }

    /**
     * Authenticates an admin against the persisted CSV.
     * 
     * @return the matched profile or {@code null} if credentials are invalid.
     */
    public AdminProfile login(String adminID, String password) {
        if (adminID == null || password == null)
            return null;
        try {
            AdminProfile profile = adminDao.getByAdminID(adminID);
            if (profile != null && profile.getPassword().equals(password)) {
                return profile;
            }
        } catch (IOException ignored) {
        }
        return null;
    }

    /** @return all TAs, never {@code null}. */
    public List<TAProfile> listAllTAs() {
        try {
            return taDao.getAll();
        } catch (IOException e) {
            return Collections.emptyList();
        }
    }

    /** @return all jobs, never {@code null}. */
    public List<Job> listAllJobs() {
        try {
            return jobDao.getAll();
        } catch (IOException e) {
            return Collections.emptyList();
        }
    }

    /** @return all applications, never {@code null}. */
    public List<Application> listAllApplications() {
        try {
            return appDao.getAll();
        } catch (IOException e) {
            return Collections.emptyList();
        }
    }

    /**
     * Computes the assigned hours per TA, summing {@code estimatedHours} of
     * jobs whose application is in status {@code Accepted}. The returned map
     * key is the studentID; missing TAs are not added.
     */
    public Map<String, Integer> computeWorkload() {
        Map<String, Integer> workload = new HashMap<>();
        try {
            Map<String, Integer> jobHours = new HashMap<>();
            for (Job job : jobDao.getAll()) {
                jobHours.put(job.getJobID(), job.getEstimatedHours());
            }
            for (Application app : appDao.getAll()) {
                if (app.getStatus() == ApplicationStatus.ACCEPTED) {
                    int hours = jobHours.getOrDefault(app.getJobID(), 0);
                    workload.merge(app.getStudentID(), hours, Integer::sum);
                }
            }
        } catch (IOException ignored) {
        }
        return workload;
    }

    /** @return all MOs, never {@code null}. */
    public List<MOProfile> listAllMOs() {
        try {
            return moDao.getAll();
        } catch (IOException e) {
            return Collections.emptyList();
        }
    }

    public List<TAApplicationView> listTAApplicationViews() {
        try {
            List<TAApplicationView> rows = new ArrayList<>();
            Map<String, String> taNames = new HashMap<>();
            for (TAProfile ta : taDao.getAll()) {
                taNames.put(ta.getStudentID(), ta.getName());
            }
            Map<String, Job> jobsById = new HashMap<>();
            for (Job job : jobDao.getAll()) {
                jobsById.put(job.getJobID(), job);
            }
            Map<String, String> moNames = new HashMap<>();
            for (MOProfile mo : moDao.getAll()) {
                moNames.put(mo.getMoID(), mo.getName());
            }

            for (Application app : appDao.getAll()) {
                Job job = jobsById.get(app.getJobID());
                String moID = job != null ? job.getPostedBy() : "";
                rows.add(new TAApplicationView(
                        app.getStudentID(),
                        taNames.getOrDefault(app.getStudentID(), "(unknown)"),
                        app.getApplicationID(),
                        app.getJobID(),
                        app.getModuleName(),
                        moID,
                        moNames.getOrDefault(moID, moID),
                        job != null ? job.getStatus() : "Unknown",
                        app.getStatus().getDisplayName(),
                        app.getSubmissionTime()));
            }
            return rows;
        } catch (IOException e) {
            return Collections.emptyList();
        }
    }

    public List<MOJobReceivingView> listMOJobReceivingViews() {
        try {
            List<MOJobReceivingView> rows = new ArrayList<>();
            Map<String, String> moNames = new HashMap<>();
            for (MOProfile mo : moDao.getAll()) {
                moNames.put(mo.getMoID(), mo.getName());
            }
            Map<String, List<Application>> appsByJob = new HashMap<>();
            for (Application app : appDao.getAll()) {
                appsByJob.computeIfAbsent(app.getJobID(), k -> new ArrayList<>()).add(app);
            }

            for (Job job : jobDao.getAll()) {
                int pending = 0;
                int shortlisted = 0;
                int accepted = 0;
                int rejected = 0;
                List<Application> apps = appsByJob.getOrDefault(job.getJobID(), Collections.emptyList());
                for (Application app : apps) {
                    switch (app.getStatus()) {
                        case PENDING:
                            pending++;
                            break;
                        case SHORTLISTED:
                            shortlisted++;
                            break;
                        case ACCEPTED:
                            accepted++;
                            break;
                        case REJECTED:
                            rejected++;
                            break;
                        default:
                            break;
                    }
                }
                rows.add(new MOJobReceivingView(
                        job.getPostedBy(),
                        moNames.getOrDefault(job.getPostedBy(), job.getPostedBy()),
                        job.getJobID(),
                        job.getModuleName(),
                        job.getStatus(),
                        apps.size(),
                        pending,
                        shortlisted,
                        accepted,
                        rejected));
            }
            return rows;
        } catch (IOException e) {
            return Collections.emptyList();
        }
    }

    // ── User management ──────────────────────────────────────────────────────

    /**
     * Resets a TA's password.
     *
     * @param studentID   the TA to update
     * @param newPassword the new plain-text password
     * @throws IOException if the CSV cannot be read or written
     */
    public void resetTAPassword(String studentID, String newPassword) throws IOException {
        TAProfile ta = taDao.getByStudentID(studentID);
        if (ta == null)
            throw new IOException("TA not found: " + studentID);
        ta.setPassword(newPassword);
        taDao.save(ta);
    }

    /**
     * Resets an MO's password.
     *
     * @param moID        the MO to update
     * @param newPassword the new plain-text password
     * @throws IOException if the CSV cannot be read or written
     */
    public void resetMOPassword(String moID, String newPassword) throws IOException {
        MOProfile mo = moDao.getByMoID(moID);
        if (mo == null)
            throw new IOException("MO not found: " + moID);
        mo.setPassword(newPassword);
        moDao.save(mo);
    }

    /**
     * Deletes a TA profile.
     *
     * @param studentID the TA to remove
     * @return {@code true} if deleted
     * @throws IOException on CSV error
     */
    public boolean deleteTA(String studentID) throws IOException {
        return taDao.delete(studentID);
    }

    /**
     * Deletes an MO profile.
     *
     * @param moID the MO to remove
     * @return {@code true} if deleted
     * @throws IOException on CSV error
     */
    public boolean deleteMO(String moID) throws IOException {
        return moDao.delete(moID);
    }

    // ── Workload export ──────────────────────────────────────────────────────

    /**
     * Exports the current workload data to a timestamped CSV file under the
     * data directory.
     *
     * @return the created {@link File}
     * @throws IOException if writing fails
     */
    public File exportWorkloadCsv() throws IOException {
        String ts = new SimpleDateFormat("yyyyMMdd_HHmmss").format(new Date());
        File out = DataPaths.dataDirectory().resolve("workload_report_" + ts + ".csv").toFile();
        return exportWorkloadCsv(out);
    }

    public File exportWorkloadCsv(File out) throws IOException {
        Map<String, Integer> workload = computeWorkload();
        List<TAProfile> tas = listAllTAs();
        int threshold = DataPaths.workloadThresholdHours();

        try (PrintWriter pw = new PrintWriter(out, "UTF-8")) {
            pw.println("Student ID,Name,Assigned Hours,Threshold,Status");
            for (TAProfile ta : tas) {
                int hours = workload.getOrDefault(ta.getStudentID(), 0);
                String status = hours > threshold ? "OVERLOADED" : "OK";
                pw.println(ta.getStudentID() + "," + ta.getName() + "," + hours + "," + threshold + "," + status);
            }
            for (Map.Entry<String, Integer> e : workload.entrySet()) {
                boolean known = tas.stream().anyMatch(t -> t.getStudentID().equals(e.getKey()));
                if (!known) {
                    String status = e.getValue() > threshold ? "OVERLOADED" : "OK";
                    pw.println(e.getKey() + ",(unknown)," + e.getValue() + "," + threshold + "," + status);
                }
            }
        }
        return out;
    }
}
