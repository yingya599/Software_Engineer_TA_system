package com.smartta.model;

/**
 * Represents a Teaching Assistant profile with personal, skill and login information.
 */
public class TAProfile {
    private String studentID;
    private String name;
    private String skills;
    private String cvFilePath;
    private String password;

    /**
     * Constructs a new TAProfile with the specified details.
     * @param studentID The student's ID
     * @param name The student's name
     * @param password The student's password
     * @param skills The student's skills
     * @param cvFilePath The path to the student's CV file
     */
    public TAProfile(String studentID, String name, String password, String skills, String cvFilePath) {
        this.studentID = studentID;
        this.name = name;
        this.password = password;
        this.skills = skills;
        this.cvFilePath = cvFilePath;
    }

    public String getStudentID() { return studentID; }
    public void setStudentID(String studentID) { this.studentID = studentID; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public String getSkills() { return skills; }
    public void setSkills(String skills) { this.skills = skills; }

    public String getCvFilePath() { return cvFilePath; }
    public void setCvFilePath(String cvFilePath) { this.cvFilePath = cvFilePath; }

    /**
     * Converts the TAProfile to a CSV string.
     * @return A CSV string representation of the TAProfile
     */
    public String toCSV() {
        return studentID + "," + name + "," + password + "," + (skills == null ? "" : skills) + "," + (cvFilePath == null ? "" : cvFilePath);
    }

    /**
     * Creates a TAProfile from a CSV string.
     * @param csv The CSV string to parse
     * @return A new TAProfile object
     */
    public static TAProfile fromCSV(String csv) {
        String[] parts = csv.split(",", 5);
        if (parts.length < 5) {
            // Support legacy format if necessary or handle incomplete data
            return new TAProfile(parts[0], parts[1], "", parts.length > 2 ? parts[2] : "", parts.length > 3 ? parts[3] : "");
        }
        return new TAProfile(parts[0], parts[1], parts[2], parts[3], parts[4]);
    }
}
