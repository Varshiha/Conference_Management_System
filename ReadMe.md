# Conference Management System

A JavaFX desktop application backed by SQLite for managing conferences, users, registrations, waitlists, reports, and bilingual localization.

## Setup Steps
1. **Clone / Open the Project:** Open the `Conference_Management_System` folder in VS Code with the Java Extension Pack and Java Test Runner installed.
2. **Verify Dependencies:** Ensure `pom.xml` has resolved JavaFX, `sqlite-jdbc`, `slf4j-simple`, and JUnit 5 (`junit-jupiter`) dependencies.
3. **Run the Application:** Open `src/main/java/com/conferences/Launcher.java` and press **F5** or click **Run** above `main`
4. **Run Tests:** Open any test class under `src/test/java/com/conferences/``UserDAOTest`, `UserSessionTest`, `ConferencesDAOTest`, `RegistrationsDAOTest`, `LocalizationTes` and press the play button next to the methods or next to the class declaration to run them all at the same time to view results in the **Test Results** tab[cite: 4].

## Administrator Login
- **Email / Username:** `admin@conference.com`
- **Password:** `AdminPassword123!`


## How to Reset the Database
The project uses a local SQLite database file (`Conferences.db`) at the root of the repository alongside `schema.sql` and `seed.sql`
1. Close the running JavaFX application so `Conferences.db` is not locked.
2. Delete or back up `Conferences.db` from the project root directory.
3. Re-initialize/re-seed the database using `schema.sql` and `seed.sql` (via your SQLite client/CLI or by running the app/initialization routine) so tables and sample data are restored cleanly.

## Supported Languages
- **English (`en`)** — `src/main/resources/com/conferences/messages_en.properties` (and fallback `messages.properties`)
- **French (`fr`)** — `src/main/resources/com/conferences/messages_fr.properties`
- Users can switch languages at runtime via `LocalizationManager` across UI labels, buttons, alerts, reports, and validation messages without losing entered form data.