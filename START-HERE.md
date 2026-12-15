# Campus edition | Correction history

## Existing Windows installation

1. Extract SPD-Review.zip to D:\SPD-Review. Keep your previous project. Open the student-performance-dashboard folder.
2. Stop Tomcat and back up the existing MySQL database. Keep MySQL running.
3. In MySQL Workbench, connect as a user with ALTER permission. Choose File > Open SQL Script and open database\migrations\002_correction_history.sql. Check that the USE line names the same database as your existing configuration. If your database has another name, edit that line first. Execute the entire script with the lightning button. It adds one nullable column, previous_value. Running it twice is safe. Do not reimport schema or seed files.
4. Verify with SHOW COLUMNS FROM correction_requests LIKE 'previous_value'; Expect one row. If the script failed, fix the database step before deploying.
5. Copy distribution\spd-review.war into your Tomcat webapps folder. Keep the previous WAR. Restart Tomcat with the existing external database configuration.
6. Visit http://localhost:8081/spd-review/login and use your current account. Use the new URL for all decisions. The previous application shares your data but cannot save the new history field.
7. Open Correction Review. Check the status filter and count. Use a demo account and test records for any approvals. Student history shows the same request ID.

## How the history works

Pending academic requests display the current record in review. The new server saves attendance or marks immediately before approval or rejection in the same transaction as the decision. Older decisions without a saved value display “Not recorded”. Profile requests are free text and have no single prior value. The display ID does not change the database key.

For fresh installations use the updated database/schema.sql and the original setup guide with the new WAR name. Rebuilding with mvn clean package produces target/student-performance-dashboard.war. Deploy that file as spd-review.war for the same URL.

See verification/review for this release. Tests use a disposable database on Linux and port 8080. Never run test scripts against live data. Previous root reports describe the baseline.
