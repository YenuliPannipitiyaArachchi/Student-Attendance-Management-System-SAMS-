# SAMS - Student Attendance Management System

## Project Overview

SAMS is a desktop Student Attendance Management System built with JavaFX and MySQL. It provides role-based access control with separate admin and lecturer dashboards.

Admins can manage courses, subjects, students, lecturers, user accounts, class sessions, and attendance records. Lecturers can schedule classes and mark attendance for their assigned sessions.

## Technologies Used

- Java 17
- JavaFX 17
- Maven
- MySQL
- JDBC
- FXML
- Maven JavaFX Plugin

## Setup Instructions

### 1. Prerequisites

- Install **Java 17** or higher
- Install **Maven 3.6+**
- Install **MySQL 5.7+**

### 2. Clone the Repository

```bash
git clone <repository-url>
cd SAMS
```

### 3. Configure the Database

Create the `sams` database and apply the schema and seed data:

```bash
mysql -u root -p < src/main/resources/db/schema.sql
mysql -u root -p < src/main/resources/db/seeds.sql
```

If your database user is not `root`, replace `-u root` with your MySQL user.

### 4. Configure Application Database Connection

Open `src/main/java/com/sams/util/DBConnection.java` and update the connection settings if needed:

```java
private static final String URL = System.getProperty("sams.db.url", "jdbc:mysql://localhost:3306/sams");
private static final String USERNAME = System.getProperty("sams.db.user", "root");
private static final String PASSWORD = System.getProperty("sams.db.password", "");
```

Or run Maven with system properties:

```bash
mvn clean compile -Dsams.db.url=jdbc:mysql://localhost:3306/sams -Dsams.db.user=root -Dsams.db.password=yourPassword
```

### 5. Build the Project

```bash
mvn clean compile
```

### 6. Run the Application

#### Via Maven

```bash
mvn javafx:run
```

#### Via IDE

- Open the project in IntelliJ IDEA, Eclipse, or VS Code
- Run `com.sams.ui.MainApplication`

#### Via JAR

```bash
mvn package
java --module-path <path-to-javafx-lib> --add-modules javafx.controls,javafx.fxml -jar target/sams-1.0.0.jar
```

## Login Credentials

The seed data creates default users:

- **Admin**
  - **Username:** `admin`
  - **Password:** `admin`
  - **Role:** `ADMIN`

- **Lecturer**
  - **Username:** `lecturer1`
  - **Password:** `lecturer123`
  - **Role:** `LECTURER`

> Note: Passwords are stored in plaintext in the current seed data for development only. Replace this with password hashing before production use.

## Current Feature Set

- Role-based login and dashboard navigation
- Admin dashboard with modules for:
  - Users
  - Courses
  - Subjects
  - Students
  - Lecturers
  - Lecturer-to-subject assignments
  - Class scheduling
  - Attendance marking
  - Attendance reports
- Lecturer dashboard with access to:
  - Class scheduling
  - Attendance marking
- Full CRUD operations for:
  - Users
  - Courses
  - Subjects
  - Students
  - Lecturers
  - Class sessions
  - Attendance records
- Attendance statuses: `PRESENT`, `ABSENT`, `LATE`
- Attendance reporting support for:
  - Student
  - Subject
  - Course
  - Date range
  - Student + date range

## Architecture

- `com.sams.model` – data models
- `com.sams.dao` – DAO interfaces and JDBC implementations
- `com.sams.service` – business logic and validation
- `com.sams.ui` – JavaFX controllers and session management
- `com.sams.util` – shared utilities such as database connection

## Notes

- The project uses a DAO + Service layered architecture
- Database access uses prepared statements only
- `CurrentUserSession` provides in-memory role tracking for the current login
- Passwords are stored plaintext in the initial seed data; replace this with hashing before production use

## Troubleshooting

### Common Issues

- If JavaFX imports are unresolved, run:

```bash
mvn clean compile
```

- If the MySQL connection fails, verify your credentials and database URL in `DBConnection.java`.

- If FXML fails to load, ensure the resource paths match the files under `src/main/resources/fxml/`.

---

Happy developing with SAMS!
