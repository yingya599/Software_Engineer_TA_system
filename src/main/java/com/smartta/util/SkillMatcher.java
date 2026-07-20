package com.smartta.util;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/**
 * Explainable skill-matching service used by the MO applicant-review screen
 * and by the Admin workspace.
 *
 * <p><b>Input format.</b> Skills are encoded as a single string with
 * skills separated by {@code ;} (semicolon) — the same convention the
 * project's seed CSVs use. Whitespace around tokens is trimmed and
 * comparisons are case-insensitive.
 *
 * <p><b>Output.</b> {@link #match(String, String)} returns a
 * {@link MatchResult} carrying:
 * <ul>
 *   <li>{@code score} ∈ [0, 1] = matched / required (or {@code 1.0} if no
 *       skill is required, or {@code 0.0} if the candidate has none);</li>
 *   <li>{@code matched} — the required skills the candidate possesses;</li>
 *   <li>{@code missing} — the required skills the candidate is missing;</li>
 *   <li>{@code requiredCount} — total number of required skills.</li>
 * </ul>
 *
 * <p>{@link #explain(MatchResult)} renders the result as e.g.
 * {@code "Matched: Java, OOP. Missing: Servlet. Score: 2/3 = 0.67"}.
 */
public final class SkillMatcher {

    /** Default token separator used in CSV skill cells. */
    public static final String SEPARATOR = ";";

    private SkillMatcher() {
    }

    /**
     * Compares the {@code possessed} skills of a candidate against the
     * {@code required} skills of a job.
     *
     * @param required  semicolon-separated list of required skills (may be
     *                  {@code null} or blank)
     * @param possessed semicolon-separated list of skills the candidate
     *                  has (may be {@code null} or blank)
     * @return immutable match result, never {@code null}
     */
    public static MatchResult match(String required, String possessed) {
        List<String> req = tokenize(required);
        Set<String> have = new LinkedHashSet<>();
        for (String s : tokenize(possessed)) {
            have.add(s.toLowerCase(Locale.ROOT));
        }

        // Empty requirement → trivially full match
        if (req.isEmpty()) {
            return new MatchResult(1.0, new ArrayList<>(), new ArrayList<>(), 0);
        }

        List<String> matched = new ArrayList<>();
        List<String> missing = new ArrayList<>();
        for (String r : req) {
            if (have.contains(r.toLowerCase(Locale.ROOT))) {
                matched.add(r);
            } else {
                missing.add(r);
            }
        }

        double score = req.isEmpty() ? 1.0 : (double) matched.size() / req.size();
        return new MatchResult(score, matched, missing, req.size());
    }

    /**
     * Convenience wrapper returning the integer percentage (0–100) used by
     * legacy callers from {@code v2.3.x}.
     */
    public static int computeMatchScore(String possessed, String required) {
        return (int) Math.round(match(required, possessed).getScore() * 100.0);
    }

    /**
     * Renders a {@link MatchResult} as the explanation string demanded by
     * the SystemPrompt:
     * {@code "Matched: Java, OOP. Missing: Servlet. Score: 2/3 = 0.67"}.
     *
     * <p>Empty matched / missing sections are rendered as {@code (none)}.
     */
    public static String explain(MatchResult result) {
        if (result == null) return "";
        String matched = result.getMatched().isEmpty() ? "(none)"
                : String.join(", ", result.getMatched());
        String missing = result.getMissing().isEmpty() ? "(none)"
                : String.join(", ", result.getMissing());
        int matchedCount = result.getMatched().size();
        int total = result.getRequiredCount();
        return String.format(Locale.ROOT,
                "Matched: %s. Missing: %s. Score: %d/%d = %.2f",
                matched, missing, matchedCount, total, result.getScore());
    }

    // ---------------------------------------------------------------------

    private static List<String> tokenize(String raw) {
        List<String> out = new ArrayList<>();
        if (raw == null) return out;
        for (String s : raw.split(SEPARATOR)) {
            String t = s.trim();
            if (!t.isEmpty()) out.add(t);
        }
        return out;
    }

    /**
     * Immutable value object describing the outcome of a skill match.
     */
    public static final class MatchResult {
        private final double score;
        private final List<String> matched;
        private final List<String> missing;
        private final int requiredCount;

        public MatchResult(double score, List<String> matched,
                           List<String> missing, int requiredCount) {
            this.score = score;
            this.matched = List.copyOf(matched);
            this.missing = List.copyOf(missing);
            this.requiredCount = requiredCount;
        }

        public double getScore() { return score; }
        public List<String> getMatched() { return matched; }
        public List<String> getMissing() { return missing; }
        public int getRequiredCount() { return requiredCount; }

        @Override
        public String toString() {
            return SkillMatcher.explain(this);
        }
    }
}
