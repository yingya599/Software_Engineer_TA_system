package com.smartta.model;

/**
 * Represents a job posting for Teaching Assistants.
 *
 * <h3>CSV column layout (7 columns)</h3>
 * 
 * <pre>
 * jobID, moduleName, requiredSkills, estimatedHours, postedBy, status, deadline
 * </pre>
 * 
 * Legacy rows with only 6 columns (no {@code deadline}) are accepted by
 * {@link #fromCSV(String)}; the missing column defaults to {@code ""}.
 */
public class Job {
    private String jobID;
    private String moduleName;
    private String requiredSkills;
    private int estimatedHours;
    private String postedBy;
    /** {@code "Open"} or {@code "Closed"}. */
    private String status;
    /**
     * Application deadline in {@code yyyy-MM-dd} format, or empty string if not
     * set.
     */
    private String deadline;

    /**
     * Full constructor including deadline.
     *
     * @param jobID          unique job identifier
     * @param moduleName     module name
     * @param requiredSkills semicolon-separated required skills
     * @param estimatedHours weekly hours estimate
     * @param postedBy       MO identifier who owns this posting
     * @param status         {@code "Open"} or {@code "Closed"}
     * @param deadline       application deadline ({@code yyyy-MM-dd}), or
     *                       {@code ""} if none
     */
    public Job(String jobID, String moduleName, String requiredSkills,
            int estimatedHours, String postedBy, String status, String deadline) {
        this.jobID = jobID;
        this.moduleName = moduleName;
        this.requiredSkills = requiredSkills;
        this.estimatedHours = estimatedHours;
        this.postedBy = postedBy;
        this.status = status;
        this.deadline = deadline;
    }

    /**
     * Legacy 6-argument constructor for backward compatibility.
     * Defaults {@code deadline} to {@code ""}.
     *
     * @param jobID          unique job identifier
     * @param moduleName     module name
     * @param requiredSkills semicolon-separated required skills
     * @param estimatedHours weekly hours estimate
     * @param postedBy       MO identifier
     * @param status         {@code "Open"} or {@code "Closed"}
     */
    public Job(String jobID, String moduleName, String requiredSkills,
            int estimatedHours, String postedBy, String status) {
        this(jobID, moduleName, requiredSkills, estimatedHours, postedBy, status, "");
    }

    /**
     * Gets the job's ID.
     * 
     * @return The job ID
     */
    public String getJobID() {
        return jobID;
    }

    /**
     * Sets the job's ID.
     * 
     * @param jobID The job ID to set
     */
    public void setJobID(String jobID) {
        this.jobID = jobID;
    }

    /**
     * Gets the module name.
     * 
     * @return The module name
     */
    public String getModuleName() {
        return moduleName;
    }

    /**
     * Sets the module name.
     * 
     * @param moduleName The module name to set
     */
    public void setModuleName(String moduleName) {
        this.moduleName = moduleName;
    }

    /**
     * Gets the required skills for the job.
     * 
     * @return The required skills
     */
    public String getRequiredSkills() {
        return requiredSkills;
    }

    /**
     * Sets the required skills for the job.
     * 
     * @param requiredSkills The required skills to set
     */
    public void setRequiredSkills(String requiredSkills) {
        this.requiredSkills = requiredSkills;
    }

    /**
     * Gets the estimated hours for the job.
     * 
     * @return The estimated hours
     */
    public int getEstimatedHours() {
        return estimatedHours;
    }

    /**
     * Sets the estimated hours for the job.
     * 
     * @param estimatedHours The estimated hours to set
     */
    public void setEstimatedHours(int estimatedHours) {
        this.estimatedHours = estimatedHours;
    }

    /**
     * Gets who posted the job.
     * 
     * @return Who posted the job
     */
    public String getPostedBy() {
        return postedBy;
    }

    /**
     * Sets who posted the job.
     * 
     * @param postedBy Who posted the job
     */
    public void setPostedBy(String postedBy) {
        this.postedBy = postedBy;
    }

    /**
     * Gets the status of the job.
     * 
     * @return The job status
     */
    public String getStatus() {
        return status;
    }

    /**
     * Sets the status of the job.
     * 
     * @param status The job status to set
     */
    public void setStatus(String status) {
        this.status = status;
    }

    /**
     * @return application deadline ({@code yyyy-MM-dd}), or {@code ""} if none
     */
    public String getDeadline() {
        return deadline == null ? "" : deadline;
    }

    /**
     * @param deadline deadline string in {@code yyyy-MM-dd} format, or {@code ""}
     */
    public void setDeadline(String deadline) {
        this.deadline = deadline;
    }

    /**
     * Serialises this job to a 7-column CSV row.
     * Columns:
     * {@code jobID, moduleName, requiredSkills, estimatedHours, postedBy, status, deadline}
     */
    public String toCSV() {
        return jobID + "," + moduleName + "," + requiredSkills + "," + estimatedHours + ","
                + postedBy + "," + status + "," + (deadline == null ? "" : deadline);
    }

    /**
     * Deserialises a {@link Job} from a CSV row.
     * Supports legacy 6-column rows (no deadline) — missing column defaults to
     * {@code ""}.
     */
    public static Job fromCSV(String csv) {
        String[] p = csv.split(",", 7);
        String dl = p.length > 6 ? p[6] : "";
        return new Job(p[0], p[1], p[2], Integer.parseInt(p[3].trim()), p[4], p[5], dl);
    }
}