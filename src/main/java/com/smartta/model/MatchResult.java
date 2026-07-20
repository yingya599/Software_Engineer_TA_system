package com.smartta.model;

import java.util.ArrayList;
import java.util.List;

/**
 * Holds the AI-generated match evaluation between a TA and a Job.
 * Used by both the TA job-match view and the MO applicant-ranking view.
 */
public class MatchResult {

    // ── Shared ────────────────────────────────────────────────────────────────
    private int score;           // 0–100
    private String level;        // Low / Medium / High / Excellent
    private List<String> strengths = new ArrayList<>();
    private List<String> concerns  = new ArrayList<>();
    private String summary;

    // ── TA view (one result per open job) ─────────────────────────────────────
    private String jobId;
    private String moduleName;
    private int estimatedHours;

    // ── MO view (one result per applicant) ────────────────────────────────────
    private String studentId;
    private String studentName;

    public int getScore() { return score; }
    public void setScore(int score) { this.score = score; }

    public String getLevel() { return level; }
    public void setLevel(String level) { this.level = level; }

    public List<String> getStrengths() { return strengths; }
    public void setStrengths(List<String> strengths) { this.strengths = strengths; }

    public List<String> getConcerns() { return concerns; }
    public void setConcerns(List<String> concerns) { this.concerns = concerns; }

    public String getSummary() { return summary; }
    public void setSummary(String summary) { this.summary = summary; }

    public String getJobId() { return jobId; }
    public void setJobId(String jobId) { this.jobId = jobId; }

    public String getModuleName() { return moduleName; }
    public void setModuleName(String moduleName) { this.moduleName = moduleName; }

    public int getEstimatedHours() { return estimatedHours; }
    public void setEstimatedHours(int estimatedHours) { this.estimatedHours = estimatedHours; }

    public String getStudentId() { return studentId; }
    public void setStudentId(String studentId) { this.studentId = studentId; }

    public String getStudentName() { return studentName; }
    public void setStudentName(String studentName) { this.studentName = studentName; }
}
