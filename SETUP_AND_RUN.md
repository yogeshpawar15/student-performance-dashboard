# Run SPD on Windows

## 1. Open the project

Extract the ZIP under C:\MCA. In VS Code open C:\MCA\student-performance-dashboard. Check that pom.xml appears at the top level. Use a separate folder from your Git project and a clean Tomcat instance. Keep any older deployment intact.

Install JDK 25, Maven 3.9.9 or compatible, MySQL Server 8.0 with Workbench and Tomcat 10.1.x. In VS Code open Terminal > New Terminal > PowerShell. Adjust the three installation paths to match your computer. JAVA_HOME points to the folder above bin.

~~~powershell
$env:JAVA_HOME = "C:\Program Files\Java\jdk-25"
$env:MAVEN_HOME = "C:\Tools\apache-maven-3.9.9"
$env:CATALINA_HOME = "C:\Tools\tomcat-10.1"
$env:CATALINA_BASE = $env:CATALINA_HOME
$env:Path = "$env:JAVA_HOME\bin;$env:MAVEN_HOME\bin;$env:Path"
java -version
javac -version
mvn -version
Get-Service *mysql*
~~~

For permanent settings, save JAVA_HOME and MAVEN_HOME in Windows Environment Variables and add their bin folders to Path. Restart VS Code. Git Bash can then run java -version and mvn clean package. Use PowerShell for the scripts below. No Git commands are needed.

## 2. Build

~~~powershell
mvn clean package
Get-Item .\target\student-performance-dashboard.war
~~~

Expect BUILD SUCCESS. Maven uses Java 21 compilation compatibility. The first build needs Maven Central access. You can also use distribution\student-performance-dashboard.war without rebuilding. To use the console utilities without Maven, unpack the supplied WAR in the new project folder.

~~~powershell
New-Item -ItemType Directory -Force target\student-performance-dashboard | Out-Null
Push-Location target\student-performance-dashboard
jar xf ..\..\distribution\student-performance-dashboard.war
Pop-Location
~~~

## 3A. Existing database

Back up the database in Workbench under Server > Data Export. Test on a restored copy. Open the intended connection and run the following.

~~~sql
USE student_performance_dashboard;
SELECT DATABASE(), VERSION();
SHOW TABLES;
~~~

Compare definitions with database/schema.sql. If all 15 tables match, no SQL installation is required. If only attendance_sessions or attendance_records is missing, select this database as default and run database/migrations/001_missing_attendance.sql. Confirm both tables exist. If existing columns or constraints differ, reconcile those differences before deployment. Keep existing authorized accounts. Skip sections 3B and 5. Never seed an existing database.

## 3B. Fresh database

Use a new MySQL instance with no SPD database. In Workbench connect as a database administrator. Use File > Open SQL Script and run database/schema.sql. Confirm 15 tables. Open database/CREATE_APP_USER_TEMPLATE.sql and replace the password placeholder in the editor with a unique random password. Run it without saving secrets in the project. This grants spd_app@localhost SELECT, INSERT and UPDATE. An existing user retains its old password.

## 4. Configure MySQL access

~~~powershell
$env:SPD_DB_CONFIG = Join-Path $env:CATALINA_BASE "conf\student-performance-dashboard-db.properties"
if (!(Test-Path $env:SPD_DB_CONFIG)) {
  Copy-Item .\config\student-performance-dashboard-db.properties.example $env:SPD_DB_CONFIG
}
notepad $env:SPD_DB_CONFIG
~~~

Set db.username and db.password to the application account credentials. Keep the file private. Check the host, port and database in db.url. For local MySQL with TLS enabled use the following URL.

~~~properties
db.url=jdbc:mysql://localhost:3306/student_performance_dashboard?sslMode=REQUIRED&serverTimezone=UTC
~~~

For remote MySQL use a trusted CA and sslMode=VERIFY_IDENTITY. DB_URL, DB_USERNAME and DB_PASSWORD override individual properties. The Java property spd.db.config takes priority over SPD_DB_CONFIG. Run Tomcat from the same terminal and restart after configuration changes.

## 5. Fresh installations only

Choose one account setup method.

### Empty institute

~~~powershell
$cp = "target\student-performance-dashboard\WEB-INF\classes;target\student-performance-dashboard\WEB-INF\lib\*"
java -cp $cp com.mca.dashboard.util.AdminSetup
~~~

Enter a username, full name, optional email and strong password. Sign in as Admin. Create classes, subjects, terms, students and teachers. Then create enrollments, class-subject mappings and teacher assignments.

### Synthetic demonstration

Use only an empty demo schema before creating other accounts. Run this command three times. Choose separate strong passwords for the administrator, teacher and student. Keep each resulting BCrypt hash temporarily.

~~~powershell
java -cp "target\student-performance-dashboard\WEB-INF\lib\*" GenerateBcryptHash.java
~~~

In one Workbench tab place the following statements above the contents of database/seed-demo-data.sql. Replace each placeholder with the corresponding 60-character hash. Execute in the same connection with stop on error enabled. On error run ROLLBACK immediately. Keep passwords and hashes out of the project.

~~~sql
USE student_performance_dashboard;
SET @admin_hash = 'ADMIN_BCRYPT_HASH';
SET @teacher_hash = 'TEACHER_BCRYPT_HASH';
SET @student_hash = 'STUDENT_BCRYPT_HASH';
~~~

Use demo.admin, demo.teacher or demo.student with the matching role and the original password you chose. Demo records belong to Semester 1 from July 2026 to January 2027. The older seed.sql only checks counts.

## 6. Deploy

Use a stopped, clean Tomcat instance on port 8080. Keep the WAR filename unchanged.

~~~powershell
$war = ".\target\student-performance-dashboard.war"
if (!(Test-Path $war)) { $war = ".\distribution\student-performance-dashboard.war" }
Copy-Item $war "$env:CATALINA_BASE\webapps\"
& "$env:CATALINA_HOME\bin\catalina.bat" run
~~~

Open http://localhost:8080/student-performance-dashboard/login and select your role. Stop Tomcat with Ctrl+C. A Windows service would need its own environment configuration.

## 7. Troubleshooting

| Symptom | Check |
|---|---|
| mvn or javac unrecognized | Verify bin paths with Get-Command java,javac,mvn. |
| Release 21 unsupported | Check mvn -version for JDK 25 and remove stale JRE entries ahead of the JDK. |
| Cannot resolve dependencies | Check the Maven Central connection, proxy and trusted certificates. Use the supplied WAR while resolving connectivity. |
| Address already in use | Use another HTTP Connector port in conf\server.xml and adjust the URL. |
| HTTP 404 | Check the WAR filename, context and /login suffix. Read CATALINA_BASE\logs. |
| Database failure | Check MySQL service, port, account privileges, properties extension, TLS and environment overrides. Test the account in Workbench and restart Tomcat. |
| Login rejected | Confirm role, username and active status. Demo accounts require demo setup. |
| HTTP 403 | Check permissions and sign in again for a new session token. |
| HTTP 409 | Check unique values, time conflicts, linked records or previous review decisions. |
| Empty pages | Check the term, enrollment, class-subject mapping, teacher assignment and result publication. |
