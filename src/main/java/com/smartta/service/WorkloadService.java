package com.smartta.service;

import com.smartta.dao.ApplicationDao;
import com.smartta.dao.DataPaths;
import com.smartta.dao.JobDao;
import com.smartta.model.Application;
import com.smartta.model.ApplicationStatus;
import com.smartta.model.Job;

import java.io.IOException;
import java.util.List;

/**
 * Workload-checking service used by the MO workspace before accepting a TA.
 *
 * <p>A TA's <em>assigned hours</em> is the sum of {@code estimatedHours} for
 * every job whose application by that TA is in status {@link ApplicationStatus#ACCEPTED}.
 * {@link #wouldExceed(String, String)} returns {@code true} when adding the
 * candidate job would push the total above
 * {@link DataPaths#workloadThresholdHours()}.
 */
public final class WorkloadService {

    private final ApplicationDao applicationDao;
    private final JobDao jobDao;

    /** Production constructor — uses canonical CSV files. */
    public WorkloadService() {
        this(new ApplicationDao(), new JobDao());
    }

    /**
     * Dependency-injection constructor for unit tests.
     *
     * @param applicationDao DAO for applications
     * @param jobDao         DAO for jobs
     */
    public WorkloadService(ApplicationDao applicationDao, JobDao jobDao) {
        this.applicationDao = applicationDao;
        this.jobDao = jobDao;
    }

    /**
     * Returns {@code true} if accepting the application for {@code jobID}
     * by {@code studentID} would push that TA's total assigned hours above
     * the configured threshold.
     *
     * <p>Fails <em>open</em>: returns {@code false} on any I/O error so that
     * an infrastructure failure never silently blocks an Accept action.
     *
     * @param studentID the TA's student identifier
     * @param jobID     the job being accepted
     * @return {@code true} if the threshold would be exceeded
     */
    public boolean wouldExceed(String studentID, String jobID) {
        try {
            int currentHours = 0;
            List<Application> apps = applicationDao.getApplicationsByStudentID(studentID);
            for (Application app : apps) {
                if (app.getStatus() == ApplicationStatus.ACCEPTED) {
                    Job job = jobDao.getByJobID(app.getJobID());
                    if (job != null) currentHours += job.getEstimatedHours();
                }
            }
            Job target = jobDao.getByJobID(jobID);
            int extra = (target != null) ? target.getEstimatedHours() : 0;
            return (currentHours + extra) > DataPaths.workloadThresholdHours();
        } catch (IOException e) {
            return false;
        }
    }

    /**
     * Returns the current total assigned hours for a TA (sum of accepted jobs).
     *
     * @param studentID the TA's student identifier
     * @return assigned hours, or {@code 0} on error
     */
    public int currentHours(String studentID) {
        try {
            int total = 0;
            for (Application app : applicationDao.getApplicationsByStudentID(studentID)) {
                if (app.getStatus() == ApplicationStatus.ACCEPTED) {
                    Job job = jobDao.getByJobID(app.getJobID());
                    if (job != null) total += job.getEstimatedHours();
                }
            }
            return total;
        } catch (IOException e) {
            return 0;
        }
    }
}
