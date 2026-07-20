package com.smartta.model;

/**
 * Represents a TA job application.
 *
 * <p>
 * The {@code status} field is typed as {@link ApplicationStatus} to prevent
 * typo-prone raw-string comparisons. Use
 * {@link #transitionTo(ApplicationStatus)}
 * to enforce the state-machine rules; use {@link #setStatus(ApplicationStatus)}
 * only for direct assignment (e.g. reading from CSV).
 */
public class Application {
    private String applicationID;
    private String studentID;
    private String jobID;
    private String moduleName;
    private ApplicationStatus status;
    private String submissionTime;

    /**
     * Constructs a new Application.
     *
     * @param applicationID  unique application identifier
     * @param studentID      applying student's ID
     * @param jobID          target job's ID
     * @param moduleName     module the job belongs to
     * @param status         current {@link ApplicationStatus}
     * @param submissionTime ISO-style timestamp (yyyy-MM-dd HH:mm)
     */
    public Application(String applicationID, String studentID, String jobID,
            String moduleName, ApplicationStatus status, String submissionTime) {
        this.applicationID = applicationID;
        this.studentID = studentID;
        this.jobID = jobID;
        this.moduleName = moduleName;
        this.status = status;
        this.submissionTime = submissionTime;
    }

    public String getApplicationID() {
        return applicationID;
    }

    public void setApplicationID(String applicationID) {
        this.applicationID = applicationID;
    }

    public String getStudentID() {
        return studentID;
    }

    public void setStudentID(String studentID) {
        this.studentID = studentID;
    }

    public String getJobID() {
        return jobID;
    }

    public void setJobID(String jobID) {
        this.jobID = jobID;
    }

    public String getModuleName() {
        return moduleName;
    }

    public void setModuleName(String moduleName) {
        this.moduleName = moduleName;
    }

    /**
     * @return the current status enum value.
     */
    public ApplicationStatus getStatus() {
        return status;
    }

    /**
     * Directly sets the status without state-machine validation.
     * Prefer {@link #transitionTo(ApplicationStatus)} for normal updates.
     */
    public void setStatus(ApplicationStatus status) {
        this.status = status;
    }

    /**
     * Transitions this application to {@code next}, enforcing the state machine.
     *
     * @throws IllegalStateException if the transition is not permitted
     */
    public void transitionTo(ApplicationStatus next) {
        status.validateTransitionTo(next);
        this.status = next;
    }

    public String getSubmissionTime() {
        return submissionTime;
    }

    public void setSubmissionTime(String submissionTime) {
        this.submissionTime = submissionTime;
    }

    /**
     * Serialises to a comma-separated line. The status is written using its
     * display name (e.g. {@code "Pending"}) for human readability.
     *
     * @return CSV line suitable for {@link #fromCSV(String)}
     */
    public String toCSV() {
        return applicationID + "," + studentID + "," + jobID + ","
                + moduleName + "," + status.getDisplayName() + "," + submissionTime;
    }

    /**
     * Parses a CSV line produced by {@link #toCSV()}.
     * Tolerates legacy rows that omit the {@code moduleName} column (5 fields).
     *
     * @param csv raw CSV line
     * @return a new {@code Application} instance
     */
    public static Application fromCSV(String csv) {
        String[] parts = csv.split(",", 6);
        if (parts.length < 6) {
            return new Application(parts[0], parts[1], parts[2],
                    "Unknown",
                    ApplicationStatus.fromString(parts[3]),
                    parts[4]);
        }
        return new Application(parts[0], parts[1], parts[2], parts[3],
                ApplicationStatus.fromString(parts[4]), parts[5]);
    }
}
