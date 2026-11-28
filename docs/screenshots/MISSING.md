# Manual Screenshots Required

The automated browser run captured screenshots `01` through `12` (using the H2 in-memory profile for the database console view in `12-h2-console-rows.png`, because the local `MySQL80` Windows service required administrator privileges to start and Docker Desktop was not running).

If your lab evaluator specifically requires a **MySQL terminal** screenshot or a **terminal window** screenshot of `./mvnw test`, capture these two manually:

## 1. `13-mvn-test-output.png` — `./mvnw test` Success Output

1. Open a terminal in the project root (`sb_student_mark_management_new`).
2. Run:
   ```powershell
   .\mvnw.cmd test
   ```
   *(Or `./mvnw test` in Git Bash / macOS / Linux.)*
3. Once `Tests run: 34, Failures: 0, Errors: 0, Skipped: 0` and `BUILD SUCCESS` appear, take a screenshot of the terminal window and save it as `docs/screenshots/13-mvn-test-output.png`.

## 2. Optional MySQL CLI Screenshot (if MySQL 8 is required instead of H2 Console)

`12-h2-console-rows.png` already shows `SELECT * FROM StudentMarks;` in the H2 console with the exact table/column names. To capture the same query from **MySQL 8**:

1. Start MySQL 8 (`Start-Service MySQL80` in an elevated PowerShell, or `docker compose up -d db`).
2. Start the application with the default MySQL profile:
   ```powershell
   .\mvnw.cmd spring-boot:run
   ```
3. In another terminal, connect to MySQL and query the table:
   ```bash
   mysql -u root -p -e "USE student_marks_db; SELECT * FROM StudentMarks;"
   ```
4. Save a screenshot of the terminal output as `docs/screenshots/12-mysql-rows.png`.
