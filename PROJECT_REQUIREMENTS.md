# SmartTA Recruitment System - Autonomous Development Prompt

## 1. Role & Project Overview
You are an Expert Java Software Architect. Your task is to autonomously develop the "SmartTA Recruitment System" for BUPT International School. 
[cite_start]The system must be a Stand-alone Java GUI application[cite: 80, 81]. 

## 2. Strict Technical Constraints (CRITICAL)
- **NO DATABASES ALLOWED**: You must NOT use MySQL, PostgreSQL, SQLite, H2, or any database. [cite_start]All input and output data MUST be stored in simple text file formats (CSV or JSON)[cite: 83, 84].
- **UI Framework**: Use pure Java Swing. To make it beautiful, integrate the `FlatLaf` (Flat Look and Feel) library for a modern UI.
- **Architecture**: Strictly implement the MVC (Model-View-Controller) design pattern.
- **Concurrency**: File reading/writing MUST be thread-safe. Use a Singleton FileManager with `synchronized` methods.

## 3. Data Models (Entities)
Please design the following Models and their corresponding `.csv` data structures:
1. `TAProfile`: StudentID, Name, Skills, CV_FilePath. (Stored in `ta_profiles.csv`)
2. `Job`: JobID, ModuleName, RequiredSkills, EstimatedHours, PostedBy, Status (Open/Closed). (Stored in `jobs.csv`)
3. `Application`: ApplicationID, StudentID, JobID, Status (Pending, Shortlisted, Accepted, Rejected), SubmissionTime. (Stored in `applications.csv`)

## 4. Core Features to Implement (Version 2.0 Scope)
You must implement the following Agile User Stories:
- **ST01 (Create Profile)**: A GUI form for TAs to enter their Student ID, Name, and Skills. [cite_start]Save to CSV[cite: 233].
- **ST03 (Upload CV)**: Add a file chooser in the TA Profile GUI to select a local `.pdf` or `.txt` file. [cite_start]Save the file path as a string in the TA's profile data[cite: 233].
- **ST02 (Post Jobs)**: A GUI form for Module Organisers (MO) to input Module Name, Duties, and Hours. [cite_start]Save to CSV[cite: 233].
- **ST04 (Apply for Jobs)**: A GUI where TAs can view Open Jobs and apply. [cite_start]Clicking 'Apply' creates a new record in `applications.csv` with status "Pending"[cite: 233].
- **ST05 (Select Applicants)**: A GUI dashboard for MOs to view all applications for their jobs. [cite_start]Include dropdowns to change application status to "Shortlisted", "Accepted", or "Rejected" and update the CSV immediately[cite: 233].

## 5. Directory Structure Requirement
Generate the project with the following package structure:
- `com.smartta.main` (Contains `Main.java` with FlatLaf initialization)
- `com.smartta.model` (Entities)
- `com.smartta.dao` (Data Access Objects, e.g., `CsvFileManager`, `JobDao`)
- `com.smartta.controller` (Business logic)
- `com.smartta.view` (Swing JFrames/JPanels)

## 6. Execution Steps for the AI
Please execute the development autonomously in the following strict order:
1. **Step 1**: Create the Data Models (Entities).
2. **Step 2**: Create the Singleton `CsvFileManager` with synchronized read/write methods to ensure file integrity.
3. **Step 3**: Create the DAO layer (e.g., `JobDao`, `ApplicationDao`).
4. **Step 4**: Create the Controllers to bridge DAOs and Views.
5. **Step 5**: Create the Swing Views (Login/Role Selection, TA Workspace, MO Workspace) using modern layouts.
6. **Step 6**: Create `Main.java` to tie everything together.

Do not ask for permission to proceed to the next step, just write the complete code for all packages and ensure they are connected and runnable. Add JavaDocs for core methods.