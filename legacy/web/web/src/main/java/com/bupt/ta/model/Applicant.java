package com.bupt.ta.model;

public class Applicant {
    private final String id;
    private final String name;
    private final String studentId;
    private final String contact;
    private final String skills;
    private final String cvFileName;

    public Applicant(String id, String name, String studentId, String contact, String skills, String cvFileName) {
        this.id = id;
        this.name = name;
        this.studentId = studentId;
        this.contact = contact;
        this.skills = skills;
        this.cvFileName = cvFileName;
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getStudentId() {
        return studentId;
    }

    public String getContact() {
        return contact;
    }

    public String getSkills() {
        return skills;
    }

    public String getCvFileName() {
        return cvFileName;
    }
}
