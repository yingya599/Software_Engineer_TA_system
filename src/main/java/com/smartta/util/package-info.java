/**
 * Stateless utility classes providing reusable algorithms.
 *
 * <p>{@link com.smartta.util.SkillMatcher} performs deterministic, explainable
 * skill matching: given a required-skill list and a candidate skill list it
 * returns a score in [0, 1] together with the sets of matched and missing
 * skills, and can render these as a human-readable explanation string
 * (e.g. {@code "Matched: Java, OOP. Missing: Servlet. Score: 2/3 = 0.67"}).
 *
 * <p>{@link com.smartta.util.PasswordUtil} provides one-way SHA-256 password
 * hashing and constant-time verification, used by the authentication layer.
 */
package com.smartta.util;
