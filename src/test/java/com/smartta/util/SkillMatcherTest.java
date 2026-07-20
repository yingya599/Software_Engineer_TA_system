package com.smartta.util;

import org.junit.jupiter.api.Test;

import com.smartta.util.SkillMatcher.MatchResult;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Owner: Member 5. Covers boundary conditions called out in the
 * SystemPrompt: empty required skills, all matched, none matched, and
 * case-insensitive matching.
 */
class SkillMatcherTest {

    @Test
    void emptyRequiredYieldsFullScore() {
        MatchResult r = SkillMatcher.match("", "Java;OOP");
        assertEquals(1.0, r.getScore(), 1e-9);
        assertEquals(0, r.getRequiredCount());
        assertTrue(r.getMatched().isEmpty());
        assertTrue(r.getMissing().isEmpty());
    }

    @Test
    void nullRequiredYieldsFullScore() {
        MatchResult r = SkillMatcher.match(null, "Java");
        assertEquals(1.0, r.getScore(), 1e-9);
    }

    @Test
    void allMatchedYields100Percent() {
        MatchResult r = SkillMatcher.match("Java;OOP", "Java;OOP;Testing");
        assertEquals(1.0, r.getScore(), 1e-9);
        assertEquals(2, r.getMatched().size());
        assertTrue(r.getMissing().isEmpty());
    }

    @Test
    void noneMatchedYieldsZero() {
        MatchResult r = SkillMatcher.match("Servlet;ML", "Python;HTML");
        assertEquals(0.0, r.getScore(), 1e-9);
        assertTrue(r.getMatched().isEmpty());
        assertEquals(2, r.getMissing().size());
    }

    @Test
    void emptyPossessedAgainstNonEmptyRequiredYieldsZero() {
        MatchResult r = SkillMatcher.match("Java;OOP", "");
        assertEquals(0.0, r.getScore(), 1e-9);
        assertEquals(2, r.getMissing().size());
    }

    @Test
    void caseInsensitiveMatching() {
        MatchResult r = SkillMatcher.match("Java;OOP;Servlet", "java;oop;testing");
        assertEquals(2, r.getMatched().size());
        assertEquals(1, r.getMissing().size());
        assertEquals("Servlet", r.getMissing().get(0));
    }

    @Test
    void whitespaceAroundTokensIgnored() {
        MatchResult r = SkillMatcher.match("Java ; OOP", "  java; oop ");
        assertEquals(1.0, r.getScore(), 1e-9);
    }

    @Test
    void partialMatchScoreIsRatio() {
        MatchResult r = SkillMatcher.match("Java;OOP;Servlet", "Java;OOP");
        assertEquals(2.0 / 3.0, r.getScore(), 1e-9);
    }

    @Test
    void explainProducesContractedFormat() {
        MatchResult r = SkillMatcher.match("Java;OOP;Servlet", "Java;OOP");
        String explanation = SkillMatcher.explain(r);
        assertEquals("Matched: Java, OOP. Missing: Servlet. Score: 2/3 = 0.67", explanation);
    }

    @Test
    void explainHandlesEmptyMatchedAndMissing() {
        MatchResult r = SkillMatcher.match("", "");
        String explanation = SkillMatcher.explain(r);
        assertTrue(explanation.contains("(none)"));
    }

    @Test
    void legacyPercentMethodReturnsRoundedScore() {
        // 2 of 3 required → ~67
        int score = SkillMatcher.computeMatchScore("Java;OOP", "Java;OOP;Servlet");
        assertEquals(67, score);
    }
}
