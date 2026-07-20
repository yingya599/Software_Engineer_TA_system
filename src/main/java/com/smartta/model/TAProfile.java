package com.smartta.model;

/**
 * Represents a Teaching Assistant (TA) profile stored in the CSV back-end.
 *
 * <h3>CSV column layout (7 columns)</h3>
 * 
 * <pre>
 * studentID, name, password, skills, cvFilePath, availability, preferredModules
 * </pre>
 * 
 * Rows produced by older versions of the application may contain only
 * 5 columns ({@code studentID, name, password, skills, cvFilePath}).
 * {@link #fromCSV(String)} supplies safe defaults for any missing columns:
 * {@code availability = 0} and {@code preferredModules = ""}.
 */
public class TAProfile {

    private String studentID;
    private String name;
    private String password;
    private String skills;
    /**
     * Relative path inside the data directory (e.g. {@code cv/TA001_resume.pdf}).
     */
    private String cvFilePath;
    /** Maximum hours the TA can work per week (0–40). */
    private int availability;
    /** Semicolon-separated list of preferred module names. */
    private String preferredModules;

    /**
     * Full constructor used by the DAO and the controller.
     *
     * @param studentID        unique student identifier (e.g. {@code "TA001"})
     * @param name             display name
     * @param password         stored password (plaintext for debugging)
     * @param skills           semicolon-separated skill tokens
     * @param cvFilePath       relative CV path within the data directory,
     *                         or empty string if no CV has been uploaded
     * @param availability     available hours per week (0–40)
     * @param preferredModules semicolon-separated preferred module names
     */
    public TAProfile(String studentID, String name, String password,
            String skills, String cvFilePath,
            int availability, String preferredModules) {
        this.studentID = studentID;
        this.name = name;
        this.password = password;
        this.skills = skills;
        this.cvFilePath = cvFilePath;
        this.availability = availability;
        this.preferredModules = preferredModules;
    }

    /**
     * Legacy 5-argument constructor retained for backward compatibility.
     * Defaults {@code availability} to {@code 0} and
     * {@code preferredModules} to {@code ""}.
     *
     * @param studentID  unique student identifier
     * @param name       display name
     * @param password   stored password
     * @param skills     semicolon-separated skill tokens
     * @param cvFilePath relative CV path, or empty string
     */
    public TAProfile(String studentID, String name, String password,
            String skills, String cvFilePath) {
        this(studentID, name, password, skills, cvFilePath, 0, "");
    }

    public String getStudentID() {
        return studentID;
    }

    public void setStudentID(String studentID) {
        this.studentID = studentID;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getSkills() {
        return skills;
    }

    public void setSkills(String skills) {
        this.skills = skills;
    }

    public String getCvFilePath() {
        return cvFilePath;
    }

    public void setCvFilePath(String cvFilePath) {
        this.cvFilePath = cvFilePath;
    }

    /**
     * @return available hours per week (0–40)
     */
    public int getAvailability() {
        return availability;
    }

    public void setAvailability(int availability) {
        this.availability = availability;
    }

    /**
     * @return semicolon-separated preferred module names, never {@code null}
     */
    public String getPreferredModules() {
        return preferredModules == null ? "" : preferredModules;
    }

    public void setPreferredModules(String preferredModules) {
        this.preferredModules = preferredModules;
    }

    /**
     * Serialises this profile to a 7-column CSV row.
     *
     * <p>
     * Column order:
     * {@code studentID, name, password, skills, cvFilePath, availability, preferredModules}
     *
     * @return comma-delimited CSV string
     */
    public String toCSV() {
        return studentID + "," + name + "," + password + ","
                + (skills == null ? "" : skills) + ","
                + (cvFilePath == null ? "" : cvFilePath) + ","
                + availability + ","
                + (preferredModules == null ? "" : preferredModules);
    }

    /**
     * Deserialises a {@link TAProfile} from a CSV row.
     *
     * <p>
     * Supports both the current 7-column format and the legacy 5-column
     * format; missing columns receive default values ({@code availability = 0},
     * {@code preferredModules = ""}).
     *
     * @param csv the raw CSV row to parse
     * @return the parsed {@link TAProfile}
     */
    public static TAProfile fromCSV(String csv) {
        String[] p = csv.split(",", 7);
        String studentID = p.length > 0 ? p[0] : "";
        String name = p.length > 1 ? p[1] : "";
        String password = p.length > 2 ? p[2] : "";
        String skills = p.length > 3 ? p[3] : "";
        String cvFilePath = p.length > 4 ? p[4] : "";
        int availability = 0;
        String preferredModules = "";
        if (p.length > 5) {
            try {
                availability = Integer.parseInt(p[5].trim());
            } catch (NumberFormatException ignored) {
            }
        }
        if (p.length > 6)
            preferredModules = p[6];
        return new TAProfile(studentID, name, password, skills, cvFilePath, availability, preferredModules);
    }
}
