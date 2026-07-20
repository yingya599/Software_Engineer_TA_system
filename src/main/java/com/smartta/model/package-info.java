/**
 * Domain model classes (MVC-M) representing the core entities of the system.
 *
 * <p>Entities are plain Java objects with no framework dependencies:
 * <ul>
 *   <li>{@link com.smartta.model.TAProfile} — Teaching Assistant account and skills.</li>
 *   <li>{@link com.smartta.model.MOProfile} — Module Organiser account.</li>
 *   <li>{@link com.smartta.model.AdminProfile} — Administrator account.</li>
 *   <li>{@link com.smartta.model.Job} — A TA vacancy posted by an MO.</li>
 *   <li>{@link com.smartta.model.Application} — A TA's application for a Job.</li>
 *   <li>{@link com.smartta.model.ApplicationStatus} — Lifecycle states of an application
 *       (PENDING, SHORTLISTED, ACCEPTED, REJECTED).</li>
 *   <li>{@link com.smartta.model.MatchResult} — AI-generated match score and explanation
 *       for a TA–Job pair.</li>
 * </ul>
 */
package com.smartta.model;
