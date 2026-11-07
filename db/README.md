# Local database setup

The database runs locally on every computer. It is created from the scripts in this folder and should be reset when a computer is set up for the first time, and whenever `schema.sql` or `testdata.sql` has changed.

> **Warning:** `reset-db.ps1` drops the database completely. All data that is not part of
> `testdata.sql` is lost.

| File | Purpose |
|---|---|
| `schema.sql` | Tables and constraints |
| `testdata.sql` | Test data (password of all test users: `test1234`) |
| `reset-db.ps1` | Drops the database and rebuilds it from both scripts |

## PostgreSQL setup (once per workspace)

1. Install PostgreSQL (version 18 or later). Remember the password of the `postgres` user.
2. Add the PostgreSQL `bin` folder to the Windows `Path`:
   Start menu → "Edit the system environment variables" → "Environment Variables…"
   → User variables → `Path` → Edit → New, e.g. `C:\Program Files\PostgreSQL\18\bin`.
   Then restart VS Code **completely**.
   Test in the terminal: `psql --version`
3. Install the JDK (Java 25).
4. Clone the repository: `git clone REPOSITORY_URL`
5. Copy `src/main/resources/application-local.properties.example`, rename it to
   `application-local.properties` and enter your own values (database user and password,
   `documents.root`). This file is never committed.

Placeholders are written in CAPITALS and are replaced completely. Do not use angle brackets:
in the Windows command prompt, `<` means "read input from a file".

## Build or rebuild the database

In the project root folder:

```
powershell -ExecutionPolicy Bypass -File .\db\reset-db.ps1
```

The script reads the database name, user and password from `application-local.properties`.
It stops at the first error and says which step failed.

**Check** (optional, in psql connected to the database):

```sql
SELECT 'app_user' AS table_name, count(*) FROM app_user
UNION ALL SELECT 'project',  count(*) FROM project
UNION ALL SELECT 'task',     count(*) FROM task
UNION ALL SELECT 'document', count(*) FROM document;
```

Expected: 8 users, 6 projects, 19 tasks, 15 documents.

## Moving to another computer (e.g. PC → laptop)

1. On the old computer: commit and push all changes.
2. On the new computer: `git pull`
3. Rebuild the database with `reset-db.ps1` (see above).
