/**
 * Swing-based user interface (MVC-V) built with the FlatLaf look-and-feel.
 *
 * <p>Each class in this package corresponds to one role or shared concern:
 * <ul>
 *   <li>{@link com.smartta.view.LoginFrame} — role-selection and login screen.</li>
 *   <li>{@link com.smartta.view.TAWorkspace} — TA dashboard: profile, CV upload,
 *       job browsing, application history, and AI match analysis.</li>
 *   <li>{@link com.smartta.view.MOWorkspace} — MO dashboard: job posting and
 *       applicant review with skill-match scores.</li>
 *   <li>{@link com.smartta.view.AdminWorkspace} — Admin dashboard: read-only views
 *       of all users, jobs, applications, and workload reporting.</li>
 *   <li>{@link com.smartta.view.UITheme} — shared FlatLaf configuration, font
 *       constants, and reusable component styling helpers.</li>
 * </ul>
 *
 * <p>View classes contain no business logic; all validation and data operations
 * are delegated to the corresponding controller.
 */
package com.smartta.view;
