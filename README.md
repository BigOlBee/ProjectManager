# Project Manager

> **Hinweis für Prüfende:** Dieses Repository ist Teil meiner Abschlussprüfung (Umschulung zur Fachinformatikerin, Projektarbeit mit 80 Stunden Umfang). Die Projektdokumentation mit allen Details liegt der Prüfung separat bei. Code, Datenbank und Oberfläche sind auf Englisch, da der Auftraggeber intern Englisch spricht.

A web application for managing projects in heavy transport for the wind energy sector. It replaces an unstructured file share with a database-backed project structure: projects, participants, tasks and documents in one place, with access rights per user and per project.

This is a **partial implementation** (prototype). The scope was defined in the project application. Features that were planned but not built are listed under [Out of scope](#out-of-scope).

---

## Features

- **Login** with a custom login page (Spring Security, BCrypt). Inactive accounts cannot log in.
- **Permission system**
  - Global user roles (admin, internal, external) plus project roles (`lead`, `contributor`, `guest`)
  - Buttons the user is not allowed to use are hidden. Every page and action is also checked on the server.
- **Home page:** the user's projects plus tasks assigned to them or under their responsibility. Overdue tasks are highlighted.
- **Project page:** details, members, contacts, tasks and documents of one project
- **Task page** and **customer page** (read-only views)
- **Create project:** form with server-side validation. The project folder and its document subfolders are created in the same step. If anything fails, nothing is saved.
- **Edit project:** change description and status. In archived projects, only the status can be changed.
- **Upload document:** choose a category, file is stored in the project folder. Upload limit: 500 MB.
- Custom error pages (403, 413, other 4xx)

## Tech stack

| | |
|---|---|
| Language | Java 25 |
| Framework | Spring Boot 4.1 (Web MVC, Data JPA, Security, Validation) |
| Templates | Thymeleaf, plain CSS (no framework, no JavaScript) |
| Database | PostgreSQL 18 |
| Build | Maven |

## Project structure

```
db/                         SQL scripts and database setup (see db/README.md)
src/main/java/...           Java code (entities, services, controllers, permission checks)
src/main/resources/
  templates/                Thymeleaf pages, fragments and error pages
  static/                   CSS, font, logo
  application.properties    shared settings
  application-local.properties.example   template for local settings
src/test/java/...           JUnit tests
```

---

## Getting started

### Requirements

- JDK 25
- PostgreSQL 18, with its `bin` folder in the system `PATH` (check with `psql --version`)
- Windows (the database script is a PowerShell script)

### Setup

1. **Clone the repository**
   ```
   git clone REPOSITORY_URL
   ```

2. **Create the local configuration.** Copy `src/main/resources/application-local.properties.example`, rename the copy to `application-local.properties` and fill in:
   - database user and password
   - `documents.root`: a folder for uploaded documents. It must be **outside** the project folder. Always use `/` in the path.

   This file contains credentials and is excluded from Git.

3. **Build the database** (run in the project root folder, where `pom.xml` is):
   ```
   powershell -ExecutionPolicy Bypass -File .\db\reset-db.ps1
   ```
   The script reads its credentials from `application-local.properties`, recreates the database `project_manager_db` and loads `db/schema.sql` and `db/testdata.sql`. Details and troubleshooting: [`db/README.md`](db/README.md).

4. **Create the documents folder** set in `documents.root`.

5. **Start the application**
   ```
   mvnw.cmd spring-boot:run
   ```
   Then open http://localhost:8080.

### Test users

All test users have the password `test1234`. Some examples:

| User | Purpose |
|---|---|
| `admin` | administrator |
| `anna.schmidt` | internal user, project lead |
| `ext.auditor` | external user (limited access) |
| `clara.wolf` | inactive account, login must fail |

The full list with roles is in the header of `db/testdata.sql`.

> Documents from the test data exist only as database entries. Folders and files are created when projects are created or files are uploaded through the application.

### Tests

```
mvnw.cmd test
```

Unit tests cover the business rules in the entities (file type, overdue tasks, inactive users). Pages and permissions were checked with manual acceptance tests for each role.

---

## Out of scope

Planned or useful, but not part of this partial implementation:

- Creating tasks and changing task status (the "New task" button is a placeholder)
- Comments as an additional, task-related feature
- Project search, customer list, forms for adding new customers, contacts and for linking project members
- Replacing documents with a newer version; very large uploads (chunked upload)
- Download-functionality for documents (counterpart to upload)
- Layout-optimization for small screens
- Automated tests for controllers and permissions

