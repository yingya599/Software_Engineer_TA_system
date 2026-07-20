package com.smartta.util;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.util.*;

/**
 * Utility class for intelligent skill matching between TA profiles and job requirements.
 * Uses keyword-based matching with TF similarity scoring.
 */
public class SkillMatcher {

    /**
     * Computes a match score (0-100) between a TA's skills and a job's required skills.
     * @param taSkills Comma-separated TA skills string
     * @param jobRequiredSkills Comma-separated job required skills string
     * @return Match percentage (0-100)
     */
    public static int computeMatchScore(String taSkills, String jobRequiredSkills) {
        if (jobRequiredSkills == null || jobRequiredSkills.trim().isEmpty()) {
            return 100; // No requirements means everyone matches
        }
        if (taSkills == null || taSkills.trim().isEmpty()) {
            return 0;
        }

        Set<String> taSkillSet = normalizeSkills(taSkills);
        Set<String> jobSkillSet = normalizeSkills(jobRequiredSkills);

        if (jobSkillSet.isEmpty()) return 100;
        if (taSkillSet.isEmpty()) return 0;

        int matched = 0;
        for (String required : jobSkillSet) {
            for (String has : taSkillSet) {
                if (has.contains(required) || required.contains(has)) {
                    matched++;
                    break;
                }
            }
        }

        return (int) Math.round((double) matched / jobSkillSet.size() * 100);
    }

    /**
     * Extracts keywords from a TXT CV file and returns them as a comma-separated string.
     * @param cvFilePath Path to the CV file
     * @return Extracted keywords as comma-separated string, or empty string if extraction fails
     */
    public static String extractCvKeywords(String cvFilePath) {
        if (cvFilePath == null || cvFilePath.trim().isEmpty()) {
            return "";
        }

        File file = new File(cvFilePath);
        if (!file.exists() || !file.getName().toLowerCase().endsWith(".txt")) {
            return "";
        }

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            StringBuilder content = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) {
                content.append(line).append(" ");
            }
            return extractKeywordsFromText(content.toString());
        } catch (IOException e) {
            return "";
        }
    }

    /**
     * Extracts skill-related keywords from raw text.
     */
    private static String extractKeywordsFromText(String text) {
        // Common technical skill keywords to look for
        String[] knownSkills = {
            "java", "python", "c++", "c#", "javascript", "html", "css", "sql",
            "react", "angular", "vue", "node", "spring", "django", "flask",
            "machine learning", "deep learning", "ai", "data science", "nlp",
            "statistics", "matlab", "r", "excel", "spss",
            "linux", "git", "docker", "kubernetes", "aws", "azure",
            "database", "mongodb", "mysql", "postgresql", "redis",
            "networking", "security", "encryption", "cloud computing",
            "agile", "scrum", "project management", "teamwork", "leadership",
            "communication", "problem solving", "critical thinking",
            "rfid", "iot", "embedded", "fpga", "verilog", "vhdl",
            "teaching", "tutoring", "mentoring", "grading", "assessment"
        };

        String lowerText = text.toLowerCase();
        Set<String> found = new LinkedHashSet<>();

        for (String skill : knownSkills) {
            if (lowerText.contains(skill)) {
                found.add(skill);
            }
        }

        return String.join(", ", found);
    }

    /**
     * Computes a combined match score using both profile skills and CV keywords.
     * @param taSkills TA's declared skills
     * @param cvFilePath Path to TA's CV file
     * @param jobRequiredSkills Job's required skills
     * @return Combined match percentage (0-100)
     */
    public static int computeCombinedMatchScore(String taSkills, String cvFilePath, String jobRequiredSkills) {
        String cvKeywords = extractCvKeywords(cvFilePath);

        // Merge TA skills and CV keywords
        Set<String> allSkills = normalizeSkills(taSkills);
        if (!cvKeywords.isEmpty()) {
            allSkills.addAll(normalizeSkills(cvKeywords));
        }

        String mergedSkills = String.join(",", allSkills);
        return computeMatchScore(mergedSkills, jobRequiredSkills);
    }

    /**
     * Normalizes a comma-separated skill string into a set of lowercase trimmed tokens.
     */
    private static Set<String> normalizeSkills(String skills) {
        Set<String> result = new LinkedHashSet<>();
        if (skills == null || skills.trim().isEmpty()) return result;

        for (String s : skills.split("[,;|]")) {
            String trimmed = s.trim().toLowerCase();
            if (!trimmed.isEmpty()) {
                result.add(trimmed);
            }
        }
        return result;
    }
}
