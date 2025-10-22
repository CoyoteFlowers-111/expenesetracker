```markdown
# ExpenseTrackerJavaDesktop

Simple desktop application for Windows (and other platforms) to track personal expenses and income using an embedded SQLite database.

Features (v1 MVP)
- Add/Edit/Delete transactions (Expense / Income)
- Store transactions in a local SQLite DB file
- List transactions sorted by date (descending)
- Dashboard showing total income and expenses for current month
- Simple Swing UI (JTable, dialogs)
- Database stored in user's home folder: `~/.expensetracker/transactions.db`

Project structure
- src/main/java/com/example/expensetracker
  - Main.java
  - model/Transaction.java
  - dao/TransactionDao.java
  - ui/MainDashboard.java
  - ui/TransactionListWindow.java
  - ui/TransactionFormWindow.java
- pom.xml
- README.md
- LICENSE (MIT)

Requirements
- Java 17+ (JDK)
- Maven (for build)
- No external application dependencies; SQLite is embedded via JDBC driver

How to build (Windows)
1. Install JDK 17+ and Maven and add them to PATH.
2. Open Command Prompt in the project root.
3. Build a runnable (fat) JAR:
   mvn clean package
4. The shaded JAR will be in `target/expensetracker-1.0-SNAPSHOT-shaded.jar`.

How to run (Windows)
- From Command Prompt:
  java -jar target\expensetracker-1.0-SNAPSHOT-shaded.jar

Database file location
- The application stores the SQLite DB in the user's home directory under:
  - Windows: `C:\Users\<username>\.expensetracker\transactions.db`
  - Linux/macOS: `/home/<username>/.expensetracker/transactions.db`
- On first run the application will create the directory and database and the `transactions` table.

Packaging notes (runnable JAR)
- The POM uses the maven-shade-plugin to include the SQLite JDBC driver in the final JAR.
- After `mvn package`, distribute the `target\expensetracker-1.0-SNAPSHOT-shaded.jar` to Windows users and instruct them to run the `java -jar` command above.

How to upload / fork on GitHub
1. Initialize a new git repository (if not already):
   git init
   git add .
   git commit -m "Initial commit - ExpenseTracker Java desktop"
2. Create a repository on GitHub (via website) or use the GitHub CLI:
   gh repo create CoyoteFlowers-111/ExpenseTrackerJavaDesktop --public --source=. --remote=origin
3. Push:
   git push -u origin main

Next steps and ideas
- Add a categories management screen (create/edit/remove custom categories).
- Add CSV import/export and charts for spending.
- Add unit tests and input validation improvements.
- Consider migrating the UI to JavaFX if you want FXML controllers and a modern look.

License
- MIT. See LICENSE file.
```
