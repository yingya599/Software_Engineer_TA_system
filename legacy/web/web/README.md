# BUPT TA Recruitment System

A stand-alone Java GUI application for BUPT International School TA recruitment.

## Core Functions

- Applicant creates profile
- Applicant uploads CV through a file chooser
- MO posts job openings
- Applicants browse available jobs
- Applicants apply for jobs
- Applicants check application status
- MO reviews and selects applicants
- Admin checks overall workload
- Skill match and missing skill hints

## Technical Constraints

- Stand-alone Java application
- No database
- Data persisted in CSV files under `data/csv`
- Uploaded CV files copied to `data/uploads`

## Main Class

- `com.bupt.ta.app.ConsoleApp`

## How to Run in IDE

1. Open the project in your IDE.
2. Make sure JDK 11 or above is configured.
3. Run the `main` method in `src/main/java/com/bupt/ta/app/ConsoleApp.java`.
4. The desktop window will open and all operations can be completed in the GUI.

## How to Run with Maven

1. Install Maven and make sure `mvn -v` works.
2. In the project root, run `mvn clean package`.
3. Run `java -jar target/ta-recruitment-system.jar`.

## Data Output

- Applicant, job, and application data are stored in `data/csv`
- Uploaded CV files are copied to `data/uploads`

## User Story Coverage

- Create Applicant Profile
  - enter name, student ID, contact, skills
  - upload CV in the GUI
  - save and display applicant data in the GUI table
- Post Job Openings
  - MO enters module name, duties, requirements, hours
  - jobs are persisted to text files
  - users can view all open jobs

## Notes

This is a course prototype focused on core workflow demonstration rather than enterprise security or database-backed deployment.
