/**
 * Service classes encapsulating business logic and external integrations.
 *
 * <p>{@link com.smartta.service.LLMService} is a stateless wrapper around the
 * DeepSeek Chat Completions API. It assembles a structured prompt from a TA
 * profile and a job posting, sends an HTTPS request, and parses the JSON
 * response into a {@link com.smartta.model.MatchResult}.
 *
 * <p>{@link com.smartta.service.WorkloadService} computes the total accepted
 * working hours for a given TA by aggregating accepted applications, and checks
 * whether assigning an additional job would exceed the configurable threshold
 * defined in {@code config.properties}.
 */
package com.smartta.service;
