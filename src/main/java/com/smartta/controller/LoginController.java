package com.smartta.controller;

import com.smartta.dao.AdminProfileDao;
import com.smartta.dao.MOProfileDao;
import com.smartta.dao.TAProfileDao;
import com.smartta.model.AdminProfile;
import com.smartta.model.MOProfile;
import com.smartta.model.TAProfile;
import com.smartta.util.PasswordUtil;

import java.io.IOException;
import java.util.List;

/**
 * Swing-independent controller that encapsulates all login and registration
 * logic. Keeping this logic here rather than inside {@code LoginFrame} makes it
 * unit-testable without starting a Swing event-dispatch thread.
 *
 * <h2>Password handling</h2>
 * Authentication calls {@link PasswordUtil#verify(String, String)}, which
 * transparently handles both plaintext (debug mode) and SHA-256-hashed stored
 * passwords. DAO writes intentionally do <em>not</em> hash passwords, so stored
 * values remain readable during debugging.
 *
 * <h2>Roles</h2>
 * <ul>
 * <li>{@code "TA"} — looked up by studentID via {@link TAProfileDao}</li>
 * <li>{@code "MO"} — looked up by moID via {@link MOProfileDao}</li>
 * <li>{@code "Admin"} — looked up by adminID via {@link AdminProfileDao}</li>
 * </ul>
 */
public class LoginController {

    /**
     * Structured result returned by {@link LoginController#authenticate}.
     */
    public static class AuthResult {

        /** Possible authentication outcomes. */
        public enum Status {
            SUCCESS,
            USER_NOT_FOUND,
            WRONG_PASSWORD,
            ERROR
        }

        private final Status status;
        private final String userName;
        private final String errorMessage;

        private AuthResult(Status status, String userName, String errorMessage) {
            this.status = status;
            this.userName = userName;
            this.errorMessage = errorMessage;
        }

        /** @return the outcome of the authentication attempt. */
        public Status getStatus() {
            return status;
        }

        /**
         * @return the authenticated user's display name on {@link Status#SUCCESS},
         *         {@code null} otherwise.
         */
        public String getUserName() {
            return userName;
        }

        /** @return a human-readable error message when not {@link Status#SUCCESS}. */
        public String getErrorMessage() {
            return errorMessage;
        }

        /** @return {@code true} iff authentication succeeded. */
        public boolean isSuccess() {
            return status == Status.SUCCESS;
        }

        static AuthResult success(String name) {
            return new AuthResult(Status.SUCCESS, name, null);
        }

        static AuthResult notFound() {
            return new AuthResult(Status.USER_NOT_FOUND, null, "User not found.");
        }

        static AuthResult wrongPassword() {
            return new AuthResult(Status.WRONG_PASSWORD, null, "Incorrect password.");
        }

        static AuthResult error(String msg) {
            return new AuthResult(Status.ERROR, null, msg);
        }
    }

    private final TAProfileDao taDao;
    private final MOProfileDao moDao;
    private final AdminProfileDao adminDao;

    /**
     * Production constructor that wires the real DAOs.
     */
    public LoginController() {
        this(new TAProfileDao(), new MOProfileDao(), new AdminProfileDao());
    }

    /**
     * Dependency-injection constructor for unit tests.
     *
     * @param taDao    TA profile data source
     * @param moDao    MO profile data source
     * @param adminDao Admin profile data source
     */
    public LoginController(TAProfileDao taDao, MOProfileDao moDao, AdminProfileDao adminDao) {
        this.taDao = taDao;
        this.moDao = moDao;
        this.adminDao = adminDao;
    }

    public String generateNextTAID() {
        try {
            List<String> ids = new java.util.ArrayList<>();
            for (TAProfile profile : taDao.getAll()) {
                ids.add(profile.getStudentID());
            }
            return nextId("TA", ids);
        } catch (IOException e) {
            return "TA001";
        }
    }

    public String generateNextMOID() {
        try {
            List<String> ids = new java.util.ArrayList<>();
            for (MOProfile profile : moDao.getAll()) {
                ids.add(profile.getMoID());
            }
            return nextId("MO", ids);
        } catch (IOException e) {
            return "MO001";
        }
    }

    private String nextId(String prefix, List<String> ids) {
        int max = 0;
        for (String id : ids) {
            if (id == null || !id.startsWith(prefix))
                continue;
            try {
                max = Math.max(max, Integer.parseInt(id.substring(prefix.length())));
            } catch (NumberFormatException ignored) {
            }
        }
        return String.format("%s%03d", prefix, max + 1);
    }

    /**
     * Authenticates a user.
     *
     * @param id       the user-supplied identifier (studentID / moID / adminID)
     * @param password the user-supplied plaintext password
     * @param role     one of {@code "TA"}, {@code "MO"}, {@code "Admin"}
     *                 (case-sensitive)
     * @return an {@link AuthResult} describing the outcome; never {@code null}
     */
    public AuthResult authenticate(String id, String password, String role) {
        if (id == null || id.trim().isEmpty() || password == null || password.isEmpty()) {
            return AuthResult.error("ID and password must not be empty.");
        }
        try {
            switch (role) {
                case "TA": {
                    TAProfile profile = taDao.getByStudentID(id);
                    if (profile == null)
                        return AuthResult.notFound();
                    if (!PasswordUtil.verify(password, profile.getPassword()))
                        return AuthResult.wrongPassword();
                    return AuthResult.success(profile.getName());
                }
                case "MO": {
                    MOProfile profile = moDao.getByMoID(id);
                    if (profile == null)
                        return AuthResult.notFound();
                    if (!PasswordUtil.verify(password, profile.getPassword()))
                        return AuthResult.wrongPassword();
                    return AuthResult.success(profile.getName());
                }
                case "Admin": {
                    AdminProfile profile = adminDao.getByAdminID(id);
                    if (profile == null)
                        return AuthResult.notFound();
                    if (!PasswordUtil.verify(password, profile.getPassword()))
                        return AuthResult.wrongPassword();
                    return AuthResult.success(profile.getName());
                }
                default:
                    return AuthResult.error("Unknown role: " + role);
            }
        } catch (IOException e) {
            return AuthResult.error("I/O error during authentication: " + e.getMessage());
        }
    }

    /**
     * Registers a new TA account.
     *
     * @param studentID the proposed studentID (must start with {@code "TA"})
     * @param name      display name
     * @param password  plaintext password (stored as-is during debug phase)
     * @return {@code null} on success, or a human-readable error string
     */
    public String registerTA(String studentID, String name, String password) {
        if (!studentID.startsWith("TA")) {
            return "TA ID must start with 'TA'.";
        }
        try {
            if (taDao.getByStudentID(studentID) != null) {
                return "Student ID already registered.";
            }
            TAProfile profile = new TAProfile(studentID, name, password, "", "");
            taDao.save(profile);
            return null;
        } catch (IOException e) {
            return "Registration failed: " + e.getMessage();
        }
    }

    /**
     * Registers a new MO account.
     *
     * @param moID             the proposed moID (must start with {@code "MO"})
     * @param name             display name
     * @param password         plaintext password
     * @param verificationCode system verification code; must equal {@code "MO2024"}
     * @return {@code null} on success, or a human-readable error string
     */
    public String registerMO(String moID, String name, String password, String verificationCode) {
        if (!moID.startsWith("MO")) {
            return "MO ID must start with 'MO'.";
        }
        if (!"000000".equals(verificationCode)) {
            return "Invalid verification code for MO registration.";
        }
        try {
            if (moDao.getByMoID(moID) != null) {
                return "MO ID already registered.";
            }
            MOProfile profile = new MOProfile(moID, name, password);
            moDao.save(profile);
            return null;
        } catch (IOException e) {
            return "Registration failed: " + e.getMessage();
        }
    }

    /**
     * Registers a new Admin account.
     *
     * @param adminID          the proposed adminID (must start with {@code "AD"})
     * @param name             display name
     * @param password         plaintext password
     * @param verificationCode system verification code; must equal
     *                         {@code "ADMIN2024"}
     * @return {@code null} on success, or a human-readable error string
     */
    public String registerAdmin(String adminID, String name, String password, String verificationCode) {
        return "Admin registration is disabled. Please use a pre-created administrator account.";
    }
}
