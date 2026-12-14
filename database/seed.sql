USE student_performance_dashboard;

-- Verify that the database is selected
SELECT DATABASE();

-- Check existing records before inserting sample data
SELECT COUNT(*) AS total_users FROM users;
SELECT COUNT(*) AS total_students FROM students;
SELECT COUNT(*) AS total_teachers FROM teachers;