package com.smartta.model;

/**
 * Represents an application for a TA job.
 */
public class Application {
    private String applicationID;
    private String studentID;
    private String jobID;
    private String moduleName; // Added Module Name
    private String status; // Pending, Shortlisted, Accepted, Rejected
    private String submissionTime;

    /**
     * Constructs a new Application with the specified details.
     * @param applicationID The application's ID
     * @param studentID The student's ID
     * @param jobID The job's ID
     * @param moduleName The name of the module
     * @param status The status of the application
     * @param submissionTime The time the application was submitted
     */
    public Application(String applicationID, String studentID, String jobID, String moduleName, String status, String submissionTime) {
        this.applicationID = applicationID;
        this.studentID = studentID;
        this.jobID = jobID;
        this.moduleName = moduleName;
        this.status = status;
        this.submissionTime = submissionTime;
    }

    public String getApplicationID() { return applicationID; }
    public void setApplicationID(String applicationID) { this.applicationID = applicationID; }

    public String getStudentID() { return studentID; }
    public void setStudentID(String studentID) { this.studentID = studentID; }

    public String getJobID() { return jobID; }
    public void setJobID(String jobID) { this.jobID = jobID; }

    public String getModuleName() { return moduleName; }
    public void setModuleName(String moduleName) { this.moduleName = moduleName; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getSubmissionTime() { return submissionTime; }
    public void setSubmissionTime(String submissionTime) { this.submissionTime = submissionTime; }

    /**
     * Converts the Application to a CSV string.
     * @return A CSV string representation of the Application
     */
    public String toCSV() {
        return applicationID + "," + studentID + "," + jobID + "," + moduleName + "," + status + "," + submissionTime;
    }

    /**
     * Creates an Application from a CSV string.
     * @param csv The CSV string to parse
     * @return A new Application object
     */
    public static Application fromCSV(String csv) {
        String[] parts = csv.split(",", 6);
        if (parts.length < 6) {
            // Support legacy format by providing a placeholder for moduleName
            return new Application(parts[0], parts[1], parts[2], "Unknown", parts[3], parts[4]);
        }
        return new Application(parts[0], parts[1], parts[2], parts[3], parts[4], parts[5]);
    }
}
