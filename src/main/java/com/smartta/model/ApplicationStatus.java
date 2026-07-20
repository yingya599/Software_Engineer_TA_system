package com.smartta.model;

/**
 * Enumeration of valid application status values, together with the allowed
 * state-machine transitions.
 *
 * <p>Transition rules (enforced by {@link #validateTransitionTo}):
 * <pre>
 *   PENDING  → SHORTLISTED | REJECTED
 *   SHORTLISTED → ACCEPTED | REJECTED
 *   ACCEPTED  → (terminal)
 *   REJECTED  → (terminal)
 * </pre>
 *
 * <p>{@link #fromString(String)} accepts the display name (e.g. {@code "Pending"})
 * or the enum constant name (e.g. {@code "PENDING"}), case-insensitively, so
 * existing CSV rows with title-case strings are parsed without data migration.
 */
public enum ApplicationStatus {

    PENDING("Pending"),
    SHORTLISTED("Shortlisted"),
    ACCEPTED("Accepted"),
    REJECTED("Rejected");

    private final String displayName;

    ApplicationStatus(String displayName) {
        this.displayName = displayName;
    }

    /**
     * @return the human-readable label written to / read from CSV files
     *         (e.g. {@code "Pending"}).
     */
    public String getDisplayName() {
        return displayName;
    }

    /**
     * Returns the display name so that placing an {@code ApplicationStatus} in a
     * Swing table cell or a concatenated string produces the expected label.
     */
    @Override
    public String toString() {
        return displayName;
    }

    /**
     * Parses a status string tolerantly. Accepts both display name and enum
     * constant name, case-insensitively.
     *
     * @param s the string to parse (e.g. {@code "Pending"} or {@code "PENDING"})
     * @return the matching enum constant
     * @throws IllegalArgumentException if no constant matches
     */
    public static ApplicationStatus fromString(String s) {
        if (s == null) throw new IllegalArgumentException("Status string is null");
        String trimmed = s.trim();
        for (ApplicationStatus v : values()) {
            if (v.displayName.equalsIgnoreCase(trimmed) || v.name().equalsIgnoreCase(trimmed)) {
                return v;
            }
        }
        throw new IllegalArgumentException("Unknown application status: '" + s + "'");
    }

    /**
     * Returns {@code true} iff the transition from this status to {@code next}
     * is permitted by the state machine.
     */
    public boolean canTransitionTo(ApplicationStatus next) {
        switch (this) {
            case PENDING:
                return next == SHORTLISTED || next == REJECTED;
            case SHORTLISTED:
                return next == ACCEPTED || next == REJECTED;
            case ACCEPTED:
            case REJECTED:
            default:
                return false;
        }
    }

    /**
     * Validates that transitioning to {@code next} is permitted.
     *
     * @throws IllegalStateException if the transition is not allowed
     */
    public void validateTransitionTo(ApplicationStatus next) {
        if (!canTransitionTo(next)) {
            throw new IllegalStateException(
                    String.format("Invalid status transition: %s → %s", this, next));
        }
    }
}
