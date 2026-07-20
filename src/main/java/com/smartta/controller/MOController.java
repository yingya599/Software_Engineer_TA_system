package com.smartta.controller;

import com.smartta.dao.ApplicationDao;
import com.smartta.dao.JobDao;
import com.smartta.dao.TAProfileDao;
import com.smartta.model.Application;
import com.smartta.model.ApplicationStatus;
import com.smartta.model.Job;
import com.smartta.model.MatchResult;
import com.smartta.model.TAProfile;
import com.smartta.service.LLMService;
import com.smartta.service.WorkloadService;
import com.smartta.util.SkillMatcher;

import java.io.File;
import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/**
 * Controller for Module Organiser (MO) operations.
 *
 * <p>
 * Responsibilities:
 * <ul>
 * <li>Job posting with input validation and optional deadline.</li>
 * <li>Job lifecycle: {@code Open → Closed} state machine.</li>
 * <li>Application status management for owned jobs.</li>
 * <li>Skill-match explanation via {@link SkillMatcher}.</li>
 * <li>Workload pre-check before Accepting a TA via
 * {@link WorkloadService}.</li>
 * </ul>
 */
public class MOController {

    private final JobDao jobDao;
    private final ApplicationDao applicationDao;
    private final TAProfileDao taProfileDao;
    private final WorkloadService workloadService;

    /** Production constructor — uses canonical CSV files. */
    public MOController() {
        this.jobDao = new JobDao();
        this.applicationDao = new ApplicationDao();
        this.taProfileDao = new TAProfileDao();
        this.workloadService = new WorkloadService(applicationDao, jobDao);
    }

    /**
     * Dependency-injection constructor for unit tests.
     *
     * @param jobDao         DAO for jobs
     * @param applicationDao DAO for applications
     * @param taProfileDao   DAO for TA profiles
     */
    public MOController(JobDao jobDao, ApplicationDao applicationDao, TAProfileDao taProfileDao) {
        this.jobDao = jobDao;
        this.applicationDao = applicationDao;
        this.taProfileDao = taProfileDao;
        this.workloadService = new WorkloadService(applicationDao, jobDao);
    }

    // ── Input validation ──────────────────────────────────────────────────────

    /**
     * Validates MO job-posting inputs.
     *
     * @param moduleName     module name entered by the MO
     * @param requiredSkills skills string entered by the MO
     * @param hoursStr       raw text from the estimated-hours field
     * @return {@code null} if all inputs are valid, or a human-readable error
     *         message suitable for a dialog
     */
    public String validateJobInput(String moduleName, String requiredSkills, String hoursStr) {
        if (moduleName == null || moduleName.trim().isEmpty())
            return "Module name must not be empty.";
        if (requiredSkills == null || requiredSkills.trim().isEmpty())
            return "Required skills must not be empty.";
        if (hoursStr == null || hoursStr.trim().isEmpty())
            return "Estimated hours must not be empty.";
        try {
            int h = Integer.parseInt(hoursStr.trim());
            if (h <= 0)
                return "Estimated hours must be a positive number.";
        } catch (NumberFormatException e) {
            return "Estimated hours must be a whole number.";
        }
        return null;
    }

    // ── Job posting ───────────────────────────────────────────────────────────

    /**
     * Posts a new job with an optional application deadline.
     *
     * @param moduleName     module name
     * @param requiredSkills semicolon-separated required skills
     * @param estimatedHours weekly hours estimate (positive)
     * @param postedBy       MO identifier
     * @param deadline       deadline in {@code yyyy-MM-dd} format, or {@code ""} if
     *                       none
     * @throws IOException if the CSV file cannot be written
     */
    public void postJob(String moduleName, String requiredSkills, int estimatedHours,
            String postedBy, String deadline) throws IOException {
        String jobID = "JOB" + System.currentTimeMillis();
        Job job = new Job(jobID, moduleName, requiredSkills, estimatedHours, postedBy, "Open", deadline);
        jobDao.save(job);
    }

    /**
     * Legacy overload without deadline (defaults to {@code ""}).
     *
     * @param moduleName     module name
     * @param requiredSkills semicolon-separated required skills
     * @param estimatedHours weekly hours estimate
     * @param postedBy       MO identifier
     * @throws IOException if the CSV file cannot be written
     */
    public void postJob(String moduleName, String requiredSkills, int estimatedHours, String postedBy)
            throws IOException {
        postJob(moduleName, requiredSkills, estimatedHours, postedBy, "");
    }

    /**
     * Gets all jobs.
     * 
     * @return A list of all jobs
     * @throws IOException If an I/O error occurs
     */
    public List<Job> getAllJobs() throws IOException {
        return jobDao.getAll();
    }

    /**
     * Gets jobs posted by a specific module organiser.
     * 
     * @param postedBy Who posted the jobs
     * @return A list of jobs
     * @throws IOException If an I/O error occurs
     */
    public List<Job> getJobsByPoster(String postedBy) throws IOException {
        return jobDao.getJobsByPoster(postedBy);
    }

    /**
     * Gets applications for a specific job.
     * 
     * @param jobID The job's ID
     * @return A list of applications
     * @throws IOException If an I/O error occurs
     */
    public List<Application> getApplicationsForJob(String jobID) throws IOException {
        return applicationDao.getApplicationsByJobID(jobID);
    }

    /**
     * Gets applications for a specific job owned by the current MO.
     * 
     * @param moID  The MO's ID
     * @param jobID The job's ID
     * @return A list of applications for the job
     * @throws IOException If an I/O error occurs
     */
    public List<Application> getApplicationsForJob(String moID, String jobID) throws IOException {
        Job job = jobDao.getByJobID(jobID);
        if (job == null || !job.getPostedBy().equals(moID)) {
            return new ArrayList<>();
        }
        return applicationDao.getApplicationsByJobID(jobID);
    }

    /**
     * Gets all applications.
     * 
     * @return A list of all applications
     * @throws IOException If an I/O error occurs
     */
    public List<Application> getAllApplications() throws IOException {
        return applicationDao.getAll();
    }

    /**
     * Gets all jobs posted by a specific MO.
     * 
     * @param moID The MO's ID
     * @return A list of jobs owned by the MO
     * @throws IOException If an I/O error occurs
     */
    public List<Job> getJobsForMO(String moID) throws IOException {
        return jobDao.getJobsByPoster(moID);
    }

    /**
     * Gets all applications for jobs owned by a specific MO.
     * 
     * @param moID The MO's ID
     * @return A list of applications visible to the MO
     * @throws IOException If an I/O error occurs
     */
    public List<Application> getApplicationsForMO(String moID) throws IOException {
        List<Application> applications = new ArrayList<>();
        for (Job job : getJobsForMO(moID)) {
            applications.addAll(applicationDao.getApplicationsByJobID(job.getJobID()));
        }
        return applications;
    }

    /**
     * Updates the status of an application.
     * 
     * @param applicationID The application's ID
     * @param status        The new status
     * @throws IOException If an I/O error occurs
     */
    public void updateApplicationStatus(String moID, String applicationID, String status) throws IOException {
        Application application = applicationDao.getByApplicationID(applicationID);
        if (application == null) {
            return;
        }

        Job job = jobDao.getByJobID(application.getJobID());
        if (job == null || !job.getPostedBy().equals(moID)) {
            throw new IOException("You can only update applications for your own jobs.");
        }

        application.transitionTo(ApplicationStatus.fromString(status));
        applicationDao.save(application);
    }

    /**
     * Closes a job owned by the given MO (state machine: Open → Closed only).
     *
     * @param moID  the MO who owns the job
     * @param jobID the job to close
     * @throws IOException           if the CSV file cannot be read or written
     * @throws IllegalStateException if the job is already Closed
     * @throws SecurityException     if the MO does not own the job
     */
    public void closeJob(String moID, String jobID) throws IOException {
        Job job = jobDao.getByJobID(jobID);
        if (job == null)
            throw new IOException("Job not found: " + jobID);
        if (!job.getPostedBy().equals(moID))
            throw new SecurityException("You do not own job: " + jobID);
        if ("Closed".equalsIgnoreCase(job.getStatus()))
            throw new IllegalStateException("Job \"" + job.getModuleName() + "\" is already Closed.");
        job.setStatus("Closed");
        jobDao.save(job);
    }

    /**
     * Closes a job without ownership check (legacy / admin usage).
     *
     * @param jobID the job to close
     * @throws IOException           if the CSV file cannot be read or written
     * @throws IllegalStateException if the job is already Closed
     */
    public void closeJob(String jobID) throws IOException {
        Job job = jobDao.getByJobID(jobID);
        if (job == null)
            throw new IOException("Job not found: " + jobID);
        if ("Closed".equalsIgnoreCase(job.getStatus()))
            throw new IllegalStateException("Job \"" + job.getModuleName() + "\" is already Closed.");
        job.setStatus("Closed");
        jobDao.save(job);
    }

    // ── SkillMatcher integration ──────────────────────────────────────────────

    /**
     * Returns the {@link SkillMatcher#explain explain} string for a TA/job pair.
     *
     * <p>
     * Used to populate the "Match Score" column in the applicant table.
     *
     * @param studentID applicant's student identifier
     * @param jobID     target job identifier
     * @return explanation string, e.g.
     *         {@code "Matched: Java. Missing: OOP. Score: 1/2 = 0.50"}
     * @throws IOException if profiles cannot be read
     */
    public String computeMatchExplanation(String studentID, String jobID) throws IOException {
        TAProfile ta = taProfileDao.getByStudentID(studentID);
        String possessed = (ta != null) ? ta.getSkills() : "";
        Job job = jobDao.getByJobID(jobID);
        String required = (job != null) ? job.getRequiredSkills() : "";
        return SkillMatcher.explain(SkillMatcher.match(required, possessed));
    }

    // ── CV viewer helper ──────────────────────────────────────────────────────

    /**
     * Returns the resolved {@link File} for a TA's uploaded CV, or {@code null}
     * if the TA has no CV on file.
     *
     * @param studentID the applicant's student identifier
     * @return absolute {@link File} pointing to the CV, or {@code null}
     */
    // ── LLM integration ───────────────────────────────────────────────────

    public boolean isLLMConfigured() {
        return LLMService.isConfigured();
    }

    public void saveLLMApiKey(String key) throws IOException {
        LLMService.saveKey(key);
    }

    /**
     * Uses the LLM to rank every TA who applied for the given job.
     * Each applicant is evaluated individually; results are sorted by score
     * descending.
     *
     * @param jobID the job to rank applicants for
     * @return ranked list of match results (may be empty)
     * @throws IOException          on I/O or API key error
     * @throws InterruptedException if interrupted during HTTP call
     */
    public List<MatchResult> rankApplicantsWithLLM(String jobID)
            throws IOException, InterruptedException {
        Job job = jobDao.getByJobID(jobID);
        if (job == null)
            throw new IOException("Job not found: " + jobID);

        List<Application> apps = applicationDao.getApplicationsByJobID(jobID);
        if (apps.isEmpty())
            return new ArrayList<>();

        String apiKey = LLMService.loadKey();
        LLMService llm = new LLMService(apiKey);

        List<MatchResult> results = new ArrayList<>();
        for (Application app : apps) {
            TAProfile ta = taProfileDao.getByStudentID(app.getStudentID());
            if (ta == null)
                continue;
            MatchResult mr = llm.evaluateTAJobMatch(ta, job);
            mr.setStudentId(ta.getStudentID());
            mr.setStudentName(ta.getName());
            results.add(mr);
        }
        results.sort((a, b) -> b.getScore() - a.getScore());
        return results;
    }

    public File getTACvFile(String studentID) {
        try {
            TAProfile ta = taProfileDao.getByStudentID(studentID);
            if (ta == null || ta.getCvFilePath() == null || ta.getCvFilePath().isEmpty())
                return null;
            Path resolved = com.smartta.dao.DataPaths.dataDirectory().resolve(ta.getCvFilePath());
            File f = resolved.toFile();
            return f.exists() ? f : null;
        } catch (IOException e) {
            return null;
        }
    }

    // ── Workload pre-check ────────────────────────────────────────────────────

    /**
     * Returns {@code true} if accepting the application for {@code jobID} by
     * {@code studentID} would exceed the configured workload threshold.
     *
     * @param studentID applicant's student identifier
     * @param jobID     target job identifier
     * @return {@code true} if the threshold would be exceeded
     */
    public boolean wouldExceedWorkload(String studentID, String jobID) {
        return workloadService.wouldExceed(studentID, jobID);
    }
}
