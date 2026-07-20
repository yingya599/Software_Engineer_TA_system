package com.smartta.controller;

import com.smartta.dao.JobDao;
import com.smartta.dao.ApplicationDao;
import com.smartta.model.Job;
import com.smartta.model.Application;

import java.io.IOException;
import java.util.List;

/**
 * Controller for Module Organiser-related operations.
 */
public class MOController {
    private JobDao jobDao;
    private ApplicationDao applicationDao;

    public MOController() {
        this.jobDao = new JobDao();
        this.applicationDao = new ApplicationDao();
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

        String jobID = "JOB" + System.currentTimeMillis();
        String status = "Open";
        Job job = new Job(jobID, moduleName, requiredSkills, estimatedHours, postedBy, status);
        jobDao.save(job);
    }

    /**
     * Gets all jobs.
     */
    public List<Job> getAllJobs() throws IOException {
        return jobDao.getAll();
    }

    /**
     * Gets jobs posted by a specific module organiser.
     */
    public List<Job> getJobsByPoster(String postedBy) throws IOException {
        return jobDao.getJobsByPoster(postedBy);
    }

    /**
     * Gets applications for a specific job.
     */
    public List<Application> getApplicationsForJob(String jobID) throws IOException {
        return applicationDao.getApplicationsByJobID(jobID);
    }

    /**
     * Gets all applications.
     */
    public List<Application> getAllApplications() throws IOException {
        return applicationDao.getAll();
    }

    /**
     * Updates the status of an application.
     */
    public void updateApplicationStatus(String applicationID, String status) throws IOException {
        Application application = applicationDao.getByApplicationID(applicationID);
        if (application != null) {
            application.setStatus(status);
            applicationDao.save(application);
        }
    }

    /**
     * Closes a job.
     */
    public void closeJob(String jobID) throws IOException {
        Job job = jobDao.getByJobID(jobID);
        if (job != null) {
            job.setStatus("Closed");
            jobDao.save(job);
        }
    }

    /**
     * Updates an existing job's details.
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
        if (job != null) {
            job.setModuleName(moduleName);
            job.setRequiredSkills(requiredSkills);
            job.setEstimatedHours(estimatedHours);
            jobDao.save(job);
        }
    }

    /**
     * Deletes a job by job ID.
     */
    public void deleteJob(String jobID) throws IOException {
        jobDao.delete(jobID);
    }
}
