package com.smartta.model;

/**
 * Represents a Module Organiser profile.
 */
public class MOProfile {
    private String moID;
    private String name;
    private String password;

    public MOProfile(String moID, String name, String password) {
        this.moID = moID;
        this.name = name;
        this.password = password;
    }

    public String getMoID() { return moID; }
    public void setMoID(String moID) { this.moID = moID; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public String toCSV() {
        return moID + "," + name + "," + password;
    }

    public static MOProfile fromCSV(String csv) {
        String[] parts = csv.split(",", 3);
        if (parts.length < 3) return null;
        return new MOProfile(parts[0], parts[1], parts[2]);
    }
}
