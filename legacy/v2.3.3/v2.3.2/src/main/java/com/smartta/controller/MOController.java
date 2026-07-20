package com.smartta.controller;

import com.smartta.dao.JobDao;
import com.smartta.dao.ApplicationDao;
import com.smartta.model.Job;
import com.smartta.model.Application;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Controller for Module Organiser-related operations.
 *
 * The controller is scoped to a single MO: every read and write is restricted
 * to jobs posted by that MO and applications targeting those jobs. This keeps
 * MOs from seeing or mutating one another's course data.
 */
public class MOController {
    private final JobDao jobDao;
    private final ApplicationDao applicationDao;
    private final String moID;

    /**
     * Legacy no-arg constructor. Produces a controller with no owning MO; the
     * ownership checks fall back to returning empty lists so the object cannot
     * be misused to read across MOs.
     */
    public MOController() {
        this(null);
    }

    public MOController(String moID) {
        this.jobDao = new JobDao();
        this.applicationDao = new ApplicationDao();
        this.moID = moID;
    }

    public String getMoID() {
        return moID;
    }

    /**
     * Posts a new job with input validation.
     */
    public void postJob(String moduleName, String requiredSkills, int estimatedHours, String postedBy) throws IOException {
        if (moduleName == null || moduleName.trim().isEmpty()) {
            throw new IllegalArgumentException("Module name cannot be empty.");
        }
        if (requiredSkills == null || requiredSkills.trim().isEmpty()) {
            throw new IllegalArgumentException("Required skills cannot be empty.");
        }
        if (estimatedHours <= 0) {
            throw new IllegalArgumentException("Estimated hours must be a positive number.");
        }
        if (moduleName.length() > 100) {
            throw new IllegalArgumentException("Module name must be 100 characters or less.");
        }
        if (requiredSkills.length() > 200) {
            throw new IllegalArgumentException("Required skills must be 200 characters or less.");
        }
        if (moID != null && !moID.equals(postedBy)) {
            throw new SecurityException("You can only post jobs under your own MO account.");
        }

        String jobID = "JOB" + System.currentTimeMillis();
        String status = "Open";
        Job job = new Job(jobID, moduleName, requiredSkills, estimatedHours, postedBy, status);
        jobDao.save(job);
    }

    /**
     * Returns only jobs belonging to the current MO.
     */
    public List<Job> getAllJobs() throws IOException {
        if (moID == null) {
            return new ArrayList<>();
        }
        return jobDao.getJobsByPoster(moID);
    }

    /**
     * Gets jobs posted by a specific module organiser. Restricted to the
     * current MO – callers cannot peek at another MO's jobs.
     */
    public List<Job> getJobsByPoster(String postedBy) throws IOException {
        if (moID != null && !moID.equals(postedBy)) {
            return new ArrayList<>();
        }
        return jobDao.getJobsByPoster(postedBy);
    }

    /**
     * Gets applications for a specific job, provided the current MO owns it.
     */
    public List<Application> getApplicationsForJob(String jobID) throws IOException {
        if (!ownsJob(jobID)) {
            return new ArrayList<>();
        }
        return applicationDao.getApplicationsByJobID(jobID);
    }

    /**
     * Gets applications for every job owned by the current MO.
     */
    public List<Application> getAllApplications() throws IOException {
        Set<String> ownedJobIds = ownedJobIds();
        List<Application> filtered = new ArrayList<>();
        for (Application app : applicationDao.getAll()) {
            if (ownedJobIds.contains(app.getJobID())) {
                filtered.add(app);
            }
        }
        return filtered;
    }

    /**
     * Updates the status of an application, but only if it belongs to a job
     * owned by the current MO.
     */
    public void updateApplicationStatus(String applicationID, String status) throws IOException {
        Application application = applicationDao.getByApplicationID(applicationID);
        if (application == null) {
            return;
        }
        if (!ownsJob(application.getJobID())) {
            throw new SecurityException("You cannot update applications for jobs you do not own.");
        }
        application.setStatus(status);
        applicationDao.save(application);
    }

    /**
     * Closes a job if owned by the current MO.
     */
    public void closeJob(String jobID) throws IOException {
        Job job = jobDao.getByJobID(jobID);
        if (job == null) {
            return;
        }
        if (!ownsJob(jobID)) {
            throw new SecurityException("You cannot close a job you do not own.");
        }
        job.setStatus("Closed");
        jobDao.save(job);
    }

    /**
     * Updates an existing job's details, if owned by the current MO.
     */
    public void updateJob(String jobID, String moduleName, String requiredSkills, int estimatedHours) throws IOException {
        if (moduleName == null || moduleName.trim().isEmpty()) {
            throw new IllegalArgumentException("Module name cannot be empty.");
        }
        if (requiredSkills == null || requiredSkills.trim().isEmpty()) {
            throw new IllegalArgumentException("Required skills cannot be empty.");
        }
        if (estimatedHours <= 0) {
            throw new IllegalArgumentException("Estimated hours must be a positive number.");
        }

        Job job = jobDao.getByJobID(jobID);
        if (job == null) {
            return;
        }
        if (!ownsJob(jobID)) {
            throw new SecurityException("You cannot edit a job you do not own.");
        }
        job.setModuleName(moduleName);
        job.setRequiredSkills(requiredSkills);
        job.setEstimatedHours(estimatedHours);
        jobDao.save(job);
    }

    /**
     * Deletes a job by job ID, if owned by the current MO.
     */
    public void deleteJob(String jobID) throws IOException {
        if (!ownsJob(jobID)) {
            throw new SecurityException("You cannot delete a job you do not own.");
        }
        jobDao.delete(jobID);
    }

    private boolean ownsJob(String jobID) throws IOException {
        if (moID == null || jobID == null) {
            return false;
        }
        Job job = jobDao.getByJobID(jobID);
        return job != null && moID.equals(job.getPostedBy());
    }

    private Set<String> ownedJobIds() throws IOException {
        Set<String> ids = new HashSet<>();
        if (moID == null) {
            return ids;
        }
        for (Job job : jobDao.getJobsByPoster(moID)) {
            ids.add(job.getJobID());
        }
        return ids;
    }
}
