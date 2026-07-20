package com.smartta.model;

/**
 * Represents a job posting for Teaching Assistants.
 */
public class Job {
    private String jobID;
    private String moduleName;
    private String requiredSkills;
    private int estimatedHours;
    private String postedBy;
    private String status; // Open/Closed

    /**
     * Constructs a new Job with the specified details.
     * @param jobID The job's ID
     * @param moduleName The name of the module
     * @param requiredSkills The skills required for the job
     * @param estimatedHours The estimated hours for the job
     * @param postedBy Who posted the job
     * @param status The status of the job (Open/Closed)
     */
    public Job(String jobID, String moduleName, String requiredSkills, int estimatedHours, String postedBy, String status) {
        this.jobID = jobID;
        this.moduleName = moduleName;
        this.requiredSkills = requiredSkills;
        this.estimatedHours = estimatedHours;
        this.postedBy = postedBy;
        this.status = status;
    }

    /**
     * Gets the job's ID.
     * @return The job ID
     */
    public String getJobID() {
        return jobID;
    }

    /**
     * Sets the job's ID.
     * @param jobID The job ID to set
     */
    public void setJobID(String jobID) {
        this.jobID = jobID;
    }

    /**
     * Gets the module name.
     * @return The module name
     */
    public String getModuleName() {
        return moduleName;
    }

    /**
     * Sets the module name.
     * @param moduleName The module name to set
     */
    public void setModuleName(String moduleName) {
        this.moduleName = moduleName;
    }

    /**
     * Gets the required skills for the job.
     * @return The required skills
     */
    public String getRequiredSkills() {
        return requiredSkills;
    }

    /**
     * Sets the required skills for the job.
     * @param requiredSkills The required skills to set
     */
    public void setRequiredSkills(String requiredSkills) {
        this.requiredSkills = requiredSkills;
    }

    /**
     * Gets the estimated hours for the job.
     * @return The estimated hours
     */
    public int getEstimatedHours() {
        return estimatedHours;
    }

    /**
     * Sets the estimated hours for the job.
     * @param estimatedHours The estimated hours to set
     */
    public void setEstimatedHours(int estimatedHours) {
        this.estimatedHours = estimatedHours;
    }

    /**
     * Gets who posted the job.
     * @return Who posted the job
     */
    public String getPostedBy() {
        return postedBy;
    }

    /**
     * Sets who posted the job.
     * @param postedBy Who posted the job
     */
    public void setPostedBy(String postedBy) {
        this.postedBy = postedBy;
    }

    /**
     * Gets the status of the job.
     * @return The job status
     */
    public String getStatus() {
        return status;
    }

    /**
     * Sets the status of the job.
     * @param status The job status to set
     */
    public void setStatus(String status) {
        this.status = status;
    }

    /**
     * Converts the Job to a CSV string.
     * @return A CSV string representation of the Job
     */
    public String toCSV() {
        return jobID + "," + moduleName + "," + requiredSkills + "," + estimatedHours + "," + postedBy + "," + status;
    }

    /**
     * Creates a Job from a CSV string.
     * @param csv The CSV string to parse
     * @return A new Job object
     */
    public static Job fromCSV(String csv) {
        String[] parts = csv.split(",", 6);
        return new Job(parts[0], parts[1], parts[2], Integer.parseInt(parts[3]), parts[4], parts[5]);
    }
}