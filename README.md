# Software_Engineering_Group57
这是用于57组软工大作业

🚀 Project Overview
SmartTA is an intelligent recruitment platform designed for the BUPT International School to streamline the Teaching Assistant (TA) application process. By leveraging AI-driven skill matching, it bridges the gap between Module Organizers (MOs) and student applicants, ensuring the most qualified candidates are selected efficiently.


🛠 Technical Constraints (Compliance)
This project is built strictly following the EBU6304 software engineering constraints:
·Language: Pure Java (JDK 17+)
·Architecture: Modular and Extensible OO Design
·Data Persistence: File-based storage (JSON/CSV) — No external databases used.
·Frameworks: No high-level frameworks like Spring Boot (as per requirements).

| GitHub Username | QMID      |
| --------------- | --------- |
| markhe888       | 231226037 |
| yangya599       | 231226853 |
| tyqXue5         | 231226266 |
| a3205067670     | 231226048 |
| 123jjking       | 231226118 |
| Neck-Li       | 231226060 |

## Setup, Configuration, and Running Instructions

### 1. Prerequisites

Before running SmartTA, make sure the computer has:

- **JDK 11 or above** installed. JDK 17 is recommended.
- **Windows OS** for the provided `run.bat` script.
- No separate Maven installation is required, because the project includes Maven Wrapper files: `mvnw` and `mvnw.cmd`.

To check the Java version, run:

```bash
java -version
```

If multiple Java versions are installed, ensure `JAVA_HOME` points to JDK 11+.

### 2. Project Setup

Download or clone the project, then open the project root folder:

```text
Software_Engineering_Group57/
```

The project should contain `pom.xml`, `mvnw.cmd`, `run.bat`, `src/`, `config.properties`, and the CSV data files under:

```text
src/main/java/com/smartta/data/
```

### 3. Configuration

Runtime configuration is stored in:

```text
config.properties
```

Important configuration values:

```properties
data.dir=src/main/java/com/smartta/data
workload.threshold.hours=15
```

- `data.dir` defines where CSV data files are stored.
- `workload.threshold.hours` defines the workload limit used by the Admin workload dashboard.

The system uses local CSV files instead of a database. The main CSV files include:

- `ta_profiles.csv`
- `mo_profiles.csv`
- `admin_profiles.csv`
- `jobs.csv`
- `applications.csv`
- `match_results.csv`

If AI match analysis is used, the DeepSeek API key should be entered through the application interface when required. Do not hard-code API keys into source code.

### 4. Build the Project

To compile, test, and package the application, run:

```bash
.\mvnw.cmd clean package
```

This generates a runnable fat jar at:

```text
target/smartta-recruitment-system-1.0-SNAPSHOT-jar-with-dependencies.jar
```

### 5. Run the Software

#### Option A: One-click Windows launch

Double-click:

```text
run.bat
```

The script builds the project with Maven Wrapper and then launches the generated jar file. It also prefers `JAVA_HOME\bin\java.exe` when available, which helps avoid accidentally running the program with an older Java version.

#### Option B: Run from command line

After packaging, run:

```bash
java -jar target/smartta-recruitment-system-1.0-SNAPSHOT-jar-with-dependencies.jar
```

#### Option C: Run through Maven

```bash
.\mvnw.cmd exec:java
```

### 6. Default Accounts

The seed CSV files provide default accounts for testing and demonstration:

| Role | Example ID | Password |
| ---- | ---------- | -------- |
| Admin | `AD001` | `admin123` |
| TA | `TA001` | `ta123` |
| MO | `MO001` | `mo123` |

MO registration requires the verification code:

```text
000000
```

Admin registration is disabled; use the pre-created administrator account.

### 7. Run Tests

To run the full JUnit 5 test suite:

```bash
.\mvnw.cmd test
```

The test suite covers controller logic, CSV data access, workload calculation, password utilities, skill matching, boundary cases, and error-handling cases. Tests use isolated temporary data folders so production CSV files are not polluted.

### 8. Generate and View Javadoc

To generate API documentation:

```bash
.\mvnw.cmd javadoc:javadoc
```

Then open:

```text
docs/javadoc/apidocs/index.html
```

in a web browser.

### 9. Common Running Issues

#### Java version error

If the program reports `UnsupportedClassVersionError`, the application is being run with an older Java Runtime. Install JDK 11+ or update `JAVA_HOME` to point to a newer JDK.

#### Missing Maven command

Use Maven Wrapper instead of global Maven:

```bash
.\mvnw.cmd clean package
```

#### Data file problems

Check that `config.properties` points to the correct `data.dir` and that the CSV files exist in the configured data directory.
