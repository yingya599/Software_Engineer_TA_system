package com.smartta.controller;

import com.smartta.controller.LoginController.AuthResult;
import com.smartta.controller.LoginController.AuthResult.Status;
import com.smartta.dao.AdminProfileDao;
import com.smartta.dao.MOProfileDao;
import com.smartta.dao.TAProfileDao;
import com.smartta.model.AdminProfile;
import com.smartta.model.MOProfile;
import com.smartta.model.TAProfile;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for {@link LoginController}.
 *
 * Each test wires real DAO instances backed by temporary CSV files so no
 * production data is read or written.
 */
class LoginControllerTest {

    @TempDir
    Path tempDir;

    private TAProfileDao taDao;
    private MOProfileDao moDao;
    private AdminProfileDao adminDao;
    private LoginController controller;

    @BeforeEach
    void setUp() throws IOException {
        String taFile = tempDir.resolve("ta_profiles.csv").toString();
        String moFile = tempDir.resolve("mo_profiles.csv").toString();
        String adminFile = tempDir.resolve("admin_profiles.csv").toString();

        taDao = new TAProfileDao(taFile);
        moDao = new MOProfileDao(moFile);
        adminDao = new AdminProfileDao(adminFile);

        controller = new LoginController(taDao, moDao, adminDao);

        taDao.save(new TAProfile("TA001", "Alice", "pass123", "Java", "cv.pdf"));
        moDao.save(new MOProfile("MO001", "Bob", "mo_pass"));
        adminDao.save(new AdminProfile("AD001", "Carol", "admin_pass"));
    }

    // ── TA authentication ──────────────────────────────────────────────────

    @Test
    void authenticate_ta_success() {
        AuthResult r = controller.authenticate("TA001", "pass123", "TA");
        assertTrue(r.isSuccess());
        assertEquals(Status.SUCCESS, r.getStatus());
        assertEquals("Alice", r.getUserName());
    }

    @Test
    void authenticate_ta_wrongPassword() {
        AuthResult r = controller.authenticate("TA001", "WRONG", "TA");
        assertEquals(Status.WRONG_PASSWORD, r.getStatus());
        assertFalse(r.isSuccess());
    }

    @Test
    void authenticate_ta_unknownUser() {
        AuthResult r = controller.authenticate("TA999", "pass123", "TA");
        assertEquals(Status.USER_NOT_FOUND, r.getStatus());
    }

    // ── MO authentication ──────────────────────────────────────────────────

    @Test
    void authenticate_mo_success() {
        AuthResult r = controller.authenticate("MO001", "mo_pass", "MO");
        assertTrue(r.isSuccess());
        assertEquals("Bob", r.getUserName());
    }

    @Test
    void authenticate_mo_wrongPassword() {
        AuthResult r = controller.authenticate("MO001", "bad", "MO");
        assertEquals(Status.WRONG_PASSWORD, r.getStatus());
    }

    // ── Admin authentication ───────────────────────────────────────────────

    @Test
    void authenticate_admin_success() {
        AuthResult r = controller.authenticate("AD001", "admin_pass", "Admin");
        assertTrue(r.isSuccess());
        assertEquals("Carol", r.getUserName());
    }

    @Test
    void authenticate_admin_unknownUser() {
        AuthResult r = controller.authenticate("AD999", "x", "Admin");
        assertEquals(Status.USER_NOT_FOUND, r.getStatus());
    }

    // ── Input validation ───────────────────────────────────────────────────

    @Test
    void authenticate_emptyIdReturnsError() {
        AuthResult r = controller.authenticate("", "pass", "TA");
        assertEquals(Status.ERROR, r.getStatus());
        assertNotNull(r.getErrorMessage());
    }

    @Test
    void authenticate_emptyPasswordReturnsError() {
        AuthResult r = controller.authenticate("TA001", "", "TA");
        assertEquals(Status.ERROR, r.getStatus());
    }

    @Test
    void authenticate_unknownRoleReturnsError() {
        AuthResult r = controller.authenticate("TA001", "pass123", "INVALID");
        assertEquals(Status.ERROR, r.getStatus());
    }

    // ── TA registration ────────────────────────────────────────────────────

    @Test
    void registerTA_success() throws IOException {
        String err = controller.registerTA("TA002", "Dave", "newpass");
        assertNull(err, "No error expected on successful registration");
        assertNotNull(taDao.getByStudentID("TA002"));
    }

    @Test
    void registerTA_invalidPrefix() {
        String err = controller.registerTA("ST001", "Dave", "pass");
        assertNotNull(err);
        assertTrue(err.contains("'TA'"));
    }

    @Test
    void registerTA_duplicateId() throws IOException {
        String err = controller.registerTA("TA001", "Alice2", "pass");
        assertNotNull(err, "Duplicate TA ID must return an error");
    }

    // ── MO registration ───────────────────────────────────────────────────

    @Test
    void registerMO_success() throws IOException {
        String err = controller.registerMO("MO002", "Eve", "mopass", "000000");
        assertNull(err);
        assertNotNull(moDao.getByMoID("MO002"));
    }

    @Test
    void registerMO_wrongVerificationCode() {
        String err = controller.registerMO("MO003", "Frank", "pass", "wrongcode");
        assertNotNull(err);
        assertTrue(err.toLowerCase().contains("verification"));
    }

    @Test
    void registerMO_invalidPrefix() {
        String err = controller.registerMO("XX001", "Grace", "pass", "000000");
        assertNotNull(err);
        assertTrue(err.contains("'MO'"));
    }

    @Test
    void generateNextTAID_returnsNextAvailableTaId() {
        assertEquals("TA002", controller.generateNextTAID());
    }

    @Test
    void generateNextMOID_returnsNextAvailableMoId() {
        assertEquals("MO002", controller.generateNextMOID());
    }

    // ── Admin registration ─────────────────────────────────────────────────

    @Test
    void registerAdmin_disabled() throws IOException {
        String err = controller.registerAdmin("AD002", "Heidi", "adpass", "123456");
        assertNotNull(err);
        assertTrue(err.toLowerCase().contains("disabled"));
        assertNull(adminDao.getByAdminID("AD002"));
    }

    @Test
    void registerAdmin_wrongVerificationCode() {
        String err = controller.registerAdmin("AD003", "Ivan", "pass", "bad");
        assertNotNull(err);
        assertTrue(err.toLowerCase().contains("disabled"));
    }

    @Test
    void registerAdmin_invalidPrefix() {
        String err = controller.registerAdmin("XADMIN001", "Judy", "pass", "123456");
        assertNotNull(err);
        assertTrue(err.toLowerCase().contains("disabled"));
    }

    // ── Password verify integration (hashed passwords stored) ─────────────

    @Test
    void authenticate_verifyWorksWithHashedStoredPassword() throws IOException {
        String hashed = com.smartta.util.PasswordUtil.hash("hashme");
        taDao.save(new TAProfile("TA099", "Hashed User", hashed, "", ""));
        AuthResult r = controller.authenticate("TA099", "hashme", "TA");
        assertTrue(r.isSuccess(), "verify() must handle SHA-256 hashed stored passwords");
    }
}
