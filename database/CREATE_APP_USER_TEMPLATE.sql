-- Run as a MySQL administrator after importing schema.sql.
-- Replace CHANGE_THIS_PASSWORD with a strong password, then use the same value
-- in CATALINA_BASE/conf/student-performance-dashboard-db.properties.
CREATE USER IF NOT EXISTS 'spd_app'@'localhost' IDENTIFIED BY 'CHANGE_THIS_PASSWORD';
GRANT SELECT, INSERT, UPDATE ON student_performance_dashboard.* TO 'spd_app'@'localhost';
FLUSH PRIVILEGES;
