/**
 * Controllers that mediate between the View and the DAO/Service layers (MVC-C).
 *
 * <p>Each controller class corresponds to one user role:
 * {@link com.smartta.controller.LoginController} handles authentication and
 * role-based routing; {@link com.smartta.controller.TAController} owns the
 * TA profile, CV, application, and AI match workflows;
 * {@link com.smartta.controller.MOController} owns job posting and applicant
 * selection; {@link com.smartta.controller.AdminController} provides read-only
 * dashboards and workload reporting.
 *
 * <p>Controllers contain all business validation logic; View classes must never
 * perform validation directly.
 */
package com.smartta.controller;
