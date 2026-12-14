-- ONLY on a fresh empty demonstration schema in a single connection.
-- Supply @admin_hash, @teacher_hash, @student_hash using GenerateBcryptHash.java.
-- Stop on the first error and ROLLBACK. Never run this against an existing institute.
START TRANSACTION;
INSERT INTO users(user_id,username,full_name,password_hash,role) VALUES
 (1,'demo.admin','Demo Administrator',@admin_hash,'ADMIN'),
 (2,'demo.teacher','Demo Lecturer',@teacher_hash,'TEACHER'),
 (3,'demo.student','Demo Learner',@student_hash,'STUDENT');
INSERT INTO teachers(teacher_id,user_id,employee_number,designation) VALUES(1,2,'EMP-DEMO','Lecturer');
INSERT INTO students(student_id,user_id,admission_number,date_of_birth) VALUES(1,3,'ADM-DEMO','2005-01-01');
INSERT INTO classes(class_id,class_code,class_name,program_name,year_level) VALUES(1,'MCA1','MCA Year 1','MCA',1);
INSERT INTO subjects(subject_id,subject_code,subject_name,credits) VALUES(1,'DB01','Database Systems',4);
INSERT INTO academic_terms(academic_term_id,term_name,academic_year,start_date,end_date,status) VALUES(1,'Semester 1','2026-27','2026-07-01','2027-01-31','ACTIVE');
INSERT INTO enrollments(enrollment_id,student_id,class_id,academic_term_id,enrollment_date,roll_number) VALUES(1,1,1,1,'2026-07-01','001');
INSERT INTO class_subjects(class_subject_id,class_id,subject_id,academic_term_id) VALUES(1,1,1,1);
INSERT INTO teacher_assignments(teacher_assignment_id,teacher_id,class_subject_id) VALUES(1,1,1);
INSERT INTO attendance_sessions(attendance_session_id,class_subject_id,session_date,recorded_by) VALUES(1,1,'2026-09-14',2);
INSERT INTO attendance_records(attendance_record_id,attendance_session_id,enrollment_id,attendance_status) VALUES(1,1,1,'PRESENT');
INSERT INTO assessments(assessment_id,class_subject_id,assessment_name,max_marks,assessment_date,created_by,status) VALUES(1,1,'SQL practical',25,'2026-09-14',2,'PUBLISHED');
INSERT INTO assessment_marks(assessment_mark_id,assessment_id,enrollment_id,marks_obtained,updated_by) VALUES(1,1,1,20,2);
INSERT INTO timetable_entries(class_subject_id,teacher_assignment_id,day_of_week,start_time,end_time,room,effective_from,effective_to) VALUES(1,1,'MONDAY','09:00','10:00','Lab 1','2026-07-01','2027-01-31');
COMMIT;
