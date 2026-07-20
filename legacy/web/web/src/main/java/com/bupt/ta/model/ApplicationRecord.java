package com.bupt.ta.model;

public class ApplicationRecord {
    private final String id;
    private final String jobId;
    private final String applicantId;
    private final String status;
    private final String matchScore;
    private final String missingSkills;
    private final String createdAt;

    public ApplicationRecord(String id, String jobId, String applicantId, String status, String matchScore, String missingSkills, String createdAt) {
        this.id = id;
        this.jobId = jobId;
        this.applicantId = applicantId;
        this.status = status;
        this.matchScore = matchScore;
        this.missingSkills = missingSkills;
        this.createdAt = createdAt;
    }

    public String getId() {
        return id;
    }

    public String getJobId() {
        return jobId;
    }

    public String getApplicantId() {
        return applicantId;
    }

    public String getStatus() {
        return status;
    }

    public String getMatchScore() {
        return matchScore;
    }

    public String getMissingSkills() {
        return missingSkills;
    }

    public String getCreatedAt() {
        return createdAt;
    }
}
