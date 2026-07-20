package com.smartta.model;

/**
 * Represents an Administrator profile for the SmartTA system.
 * Admins have read-only oversight on all users, jobs, applications,
 * plus the workload dashboard.
 */
public class AdminProfile {
    private String adminID;
    private String name;
    private String password;

    /**
     * Constructs a new AdminProfile.
     * @param adminID The admin's unique ID (conventionally starts with "AD").
     * @param name The admin's display name.
     * @param password The admin's password (plain text for now, hash later).
     */
    public AdminProfile(String adminID, String name, String password) {
        this.adminID = adminID;
        this.name = name;
        this.password = password;
    }

    public String getAdminID() { return adminID; }
    public void setAdminID(String adminID) { this.adminID = adminID; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    /**
     * Serialises this admin to a CSV row: {@code adminID,name,password}.
     * @return CSV row string (no trailing newline).
     */
    public String toCSV() {
        return adminID + "," + name + "," + password;
    }

    /**
     * Parses a CSV row into an AdminProfile.
     * @param csv CSV row produced by {@link #toCSV()}.
     * @return Parsed AdminProfile, or {@code null} if the row is malformed.
     */
    public static AdminProfile fromCSV(String csv) {
        if (csv == null) return null;
        String[] parts = csv.split(",", 3);
        if (parts.length < 3) return null;
        return new AdminProfile(parts[0], parts[1], parts[2]);
    }
}
