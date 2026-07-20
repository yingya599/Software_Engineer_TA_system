package com.smartta.controller;

import com.smartta.dao.TAProfileDao;
import com.smartta.dao.JobDao;
import com.smartta.dao.ApplicationDao;
import com.smartta.model.TAProfile;
import com.smartta.model.Job;
import com.smartta.model.Application;
import com.smartta.util.SkillMatcher;

import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

/**
 * Controller for TA-related operations.
 */
public class TAController {
    private TAProfileDao taProfileDao;
    private JobDao jobDao;
    private ApplicationDao applicationDao;

    public TAController() {
        this.taProfileDao = new TAProfileDao();
        this.jobDao = new JobDao();
        this.applicationDao = new ApplicationDao();
    }

    /**
     * Creates or updates a TA profile.
     */
    public void createOrUpdateProfile(String studentID, String name, String skills, String cvFilePath) throws IOException {
        TAProfile existing = taProfileDao.getByStudentID(studentID);
        String password = (existing != null) ? existing.getPassword() : "";
        TAProfile profile = new TAProfile(studentID, name, password, skills, cvFilePath);
        taProfileDao.save(profile);
    }

    /**
     * Gets a TA profile by student ID.
     */
    public TAProfile getProfile(String studentID) throws IOException {
        return taProfileDao.getByStudentID(studentID);
    }

    /**
     * Gets all open jobs.
     */
    public List<Job> getOpenJobs() throws IOException {
        return jobDao.getOpenJobs();
    }

    /**
     * Applies for a job with duplicate check.
     * @throws IllegalStateException if the student has already applied for this job
     */
    public void applyForJob(String studentID, String jobID) throws IOException {
        // Check for duplicate application
        if (applicationDao.hasDuplicateApplication(studentID, jobID)) {
            throw new IllegalStateException("You have already applied for this job.");
        }

        Job job = jobDao.getByJobID(jobID);
        String moduleName = (job != null) ? job.getModuleName() : "Unknown";

        String applicationID = "APP" + System.currentTimeMillis();
        String status = "Pending";
        String submissionTime = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date());
        Application application = new Application(applicationID, studentID, jobID, moduleName, status, submissionTime);
        applicationDao.save(application);
    }

    /**
     * Gets applications for a specific student.
     */
    public List<Application> getStudentApplications(String studentID) throws IOException {
        return applicationDao.getApplicationsByStudentID(studentID);
    }

    /**
     * Withdraws (deletes) a pending application.
     * @throws IllegalStateException if the application is not in Pending status
     */
    public void withdrawApplication(String applicationID) throws IOException {
        Application app = applicationDao.getByApplicationID(applicationID);
        if (app == null) {
            throw new IllegalStateException("Application not found.");
        }
        if (!"Pending".equals(app.getStatus())) {
            throw new IllegalStateException("Only pending applications can be withdrawn.");
        }
        applicationDao.delete(applicationID);
    }

    /**
     * Computes skill match score between a TA and a job.
     * Combines profile skills and CV keywords for matching.
     */
    public int getMatchScore(String studentID, Job job) throws IOException {
        TAProfile profile = taProfileDao.getByStudentID(studentID);
        if (profile == null) return 0;

        return SkillMatcher.computeCombinedMatchScore(
            profile.getSkills(),
            profile.getCvFilePath(),
            job.getRequiredSkills()
        );
    }

    /**
     * Extracts keywords from the TA's CV file.
     */
    public String extractCvKeywords(String studentID) throws IOException {
        TAProfile profile = taProfileDao.getByStudentID(studentID);
        if (profile == null || profile.getCvFilePath() == null) return "";
        return SkillMatcher.extractCvKeywords(profile.getCvFilePath());
    }
}
