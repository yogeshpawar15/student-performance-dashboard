
CREATE DATABASE IF NOT EXISTS student_performance_dashboard;
USE student_performance_dashboard;

-- =========================================
-- 1. USERS
-- Login accounts for Admin, Teacher, Student
-- =========================================

CREATE TABLE IF NOT EXISTS users (
    user_id BIGINT PRIMARY KEY AUTO_INCREMENT,
    username VARCHAR(50) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    email VARCHAR(100) UNIQUE,
    full_name VARCHAR(100) NOT NULL,

    role ENUM('ADMIN', 'TEACHER', 'STUDENT') NOT NULL,
    account_status ENUM('ACTIVE', 'INACTIVE', 'LOCKED')
        NOT NULL DEFAULT 'ACTIVE',

    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
        ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB;


-- =========================================
-- 2. STUDENTS
-- Student profile information
-- =========================================

CREATE TABLE IF NOT EXISTS students (
    student_id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL UNIQUE,
    admission_number VARCHAR(30) NOT NULL UNIQUE,
    date_of_birth DATE,
    phone VARCHAR(15),

    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_students_user
        FOREIGN KEY (user_id)
        REFERENCES users(user_id)
        ON DELETE RESTRICT
        ON UPDATE CASCADE
) ENGINE=InnoDB;


-- =========================================
-- 3. TEACHERS
-- Teacher profile information
-- =========================================

CREATE TABLE IF NOT EXISTS teachers (
    teacher_id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL UNIQUE,
    employee_number VARCHAR(30) NOT NULL UNIQUE,
    phone VARCHAR(15),
    designation VARCHAR(100),

    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_teachers_user
        FOREIGN KEY (user_id)
        REFERENCES users(user_id)
        ON DELETE RESTRICT
        ON UPDATE CASCADE
) ENGINE=InnoDB;


-- =========================================
-- 4. ACADEMIC TERMS
-- Academic years / semesters
-- =========================================

CREATE TABLE IF NOT EXISTS academic_terms (
    academic_term_id BIGINT PRIMARY KEY AUTO_INCREMENT,
    term_name VARCHAR(50) NOT NULL,
    academic_year VARCHAR(20) NOT NULL,
    start_date DATE NOT NULL,
    end_date DATE NOT NULL,

    status ENUM('UPCOMING', 'ACTIVE', 'COMPLETED')
        NOT NULL DEFAULT 'UPCOMING',

    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT uq_academic_term
        UNIQUE (term_name, academic_year),

    CONSTRAINT chk_term_dates
        CHECK (end_date > start_date)
) ENGINE=InnoDB;


-- =========================================
-- 5. CLASSES
-- Class / division information
-- =========================================

CREATE TABLE IF NOT EXISTS classes (
    class_id BIGINT PRIMARY KEY AUTO_INCREMENT,
    class_code VARCHAR(30) NOT NULL UNIQUE,
    class_name VARCHAR(100) NOT NULL,
    program_name VARCHAR(100) NOT NULL,
    year_level TINYINT NOT NULL,
    section VARCHAR(20),

    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT chk_year_level
        CHECK (year_level > 0)
) ENGINE=InnoDB;


-- =========================================
-- 6. SUBJECTS
-- Subject master information
-- =========================================

CREATE TABLE IF NOT EXISTS subjects (
    subject_id BIGINT PRIMARY KEY AUTO_INCREMENT,
    subject_code VARCHAR(30) NOT NULL UNIQUE,
    subject_name VARCHAR(100) NOT NULL,
    credits DECIMAL(4,1) DEFAULT 0.0,

    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB;


-- =========================================
-- 7. ENROLLMENTS
-- Student-class-term relationship
-- =========================================

CREATE TABLE IF NOT EXISTS enrollments (
    enrollment_id BIGINT PRIMARY KEY AUTO_INCREMENT,
    student_id BIGINT NOT NULL,
    class_id BIGINT NOT NULL,
    academic_term_id BIGINT NOT NULL,

    roll_number VARCHAR(30),
    enrollment_date DATE NOT NULL,

    status ENUM('ACTIVE', 'COMPLETED', 'CANCELLED')
        NOT NULL DEFAULT 'ACTIVE',

    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    KEY idx_enrollment_class_term (class_id, academic_term_id, status),

    CONSTRAINT uq_student_term
        UNIQUE (student_id, academic_term_id),

    CONSTRAINT uq_class_roll
        UNIQUE (class_id, academic_term_id, roll_number),

    CONSTRAINT fk_enrollment_student
        FOREIGN KEY (student_id)
        REFERENCES students(student_id)
        ON DELETE RESTRICT
        ON UPDATE CASCADE,

    CONSTRAINT fk_enrollment_class
        FOREIGN KEY (class_id)
        REFERENCES classes(class_id)
        ON DELETE RESTRICT
        ON UPDATE CASCADE,

    CONSTRAINT fk_enrollment_term
        FOREIGN KEY (academic_term_id)
        REFERENCES academic_terms(academic_term_id)
        ON DELETE RESTRICT
        ON UPDATE CASCADE
) ENGINE=InnoDB;


-- =========================================
-- 8. CLASS SUBJECTS
-- Subjects offered to a class in a term
-- =========================================

CREATE TABLE IF NOT EXISTS class_subjects (
    class_subject_id BIGINT PRIMARY KEY AUTO_INCREMENT,
    class_id BIGINT NOT NULL,
    subject_id BIGINT NOT NULL,
    academic_term_id BIGINT NOT NULL,

    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT uq_class_subject_term
        UNIQUE (class_id, subject_id, academic_term_id),

    CONSTRAINT fk_class_subject_class
        FOREIGN KEY (class_id)
        REFERENCES classes(class_id)
        ON DELETE RESTRICT
        ON UPDATE CASCADE,

    CONSTRAINT fk_class_subject_subject
        FOREIGN KEY (subject_id)
        REFERENCES subjects(subject_id)
        ON DELETE RESTRICT
        ON UPDATE CASCADE,

    CONSTRAINT fk_class_subject_term
        FOREIGN KEY (academic_term_id)
        REFERENCES academic_terms(academic_term_id)
        ON DELETE RESTRICT
        ON UPDATE CASCADE
) ENGINE=InnoDB;


-- =========================================
-- 9. TEACHER ASSIGNMENTS
-- Teacher assigned to a class subject
-- =========================================

CREATE TABLE IF NOT EXISTS teacher_assignments (
    teacher_assignment_id BIGINT PRIMARY KEY AUTO_INCREMENT,
    teacher_id BIGINT NOT NULL,
    class_subject_id BIGINT NOT NULL,

    assigned_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT uq_teacher_class_subject
        UNIQUE (teacher_id, class_subject_id),

    CONSTRAINT fk_assignment_teacher
        FOREIGN KEY (teacher_id)
        REFERENCES teachers(teacher_id)
        ON DELETE RESTRICT
        ON UPDATE CASCADE,

    CONSTRAINT fk_assignment_class_subject
        FOREIGN KEY (class_subject_id)
        REFERENCES class_subjects(class_subject_id)
        ON DELETE RESTRICT
        ON UPDATE CASCADE
) ENGINE=InnoDB;

-- =========================================
-- 10. ATTENDANCE SESSIONS AND STUDENT ATTENDANCE
-- =========================================
CREATE TABLE IF NOT EXISTS attendance_sessions (
    attendance_session_id BIGINT PRIMARY KEY AUTO_INCREMENT,
    class_subject_id BIGINT NOT NULL,
    session_date DATE NOT NULL,
    session_number TINYINT NOT NULL DEFAULT 1,
    topic VARCHAR(200),
    recorded_by BIGINT NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    KEY idx_attendance_date (session_date, class_subject_id),
    CONSTRAINT uq_attendance_session UNIQUE (class_subject_id, session_date, session_number),
    CONSTRAINT fk_attendance_session_subject FOREIGN KEY (class_subject_id)
        REFERENCES class_subjects(class_subject_id) ON DELETE RESTRICT ON UPDATE CASCADE,
    CONSTRAINT fk_attendance_session_user FOREIGN KEY (recorded_by)
        REFERENCES users(user_id) ON DELETE RESTRICT ON UPDATE CASCADE
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS attendance_records (
    attendance_record_id BIGINT PRIMARY KEY AUTO_INCREMENT,
    attendance_session_id BIGINT NOT NULL,
    enrollment_id BIGINT NOT NULL,
    attendance_status ENUM('PRESENT','ABSENT','LATE','EXCUSED') NOT NULL,
    remarks VARCHAR(255),
    marked_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT uq_attendance_student_session UNIQUE (attendance_session_id, enrollment_id),
    CONSTRAINT fk_attendance_record_session FOREIGN KEY (attendance_session_id)
        REFERENCES attendance_sessions(attendance_session_id) ON DELETE CASCADE ON UPDATE CASCADE,
    CONSTRAINT fk_attendance_record_enrollment FOREIGN KEY (enrollment_id)
        REFERENCES enrollments(enrollment_id) ON DELETE RESTRICT ON UPDATE CASCADE
) ENGINE=InnoDB;

-- =========================================
-- 11. ASSESSMENTS AND MARKS
-- =========================================
CREATE TABLE IF NOT EXISTS assessments (
    assessment_id BIGINT PRIMARY KEY AUTO_INCREMENT,
    class_subject_id BIGINT NOT NULL,
    assessment_name VARCHAR(100) NOT NULL,
    assessment_type ENUM('INTERNAL','ASSIGNMENT','PRACTICAL','MIDTERM','FINAL','OTHER') NOT NULL DEFAULT 'INTERNAL',
    max_marks DECIMAL(7,2) NOT NULL,
    assessment_date DATE,
    created_by BIGINT NOT NULL,
    status ENUM('DRAFT','PUBLISHED') NOT NULL DEFAULT 'DRAFT',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    KEY idx_assessment_class_subject (class_subject_id, assessment_date),
    CONSTRAINT chk_assessment_max_marks CHECK (max_marks > 0),
    CONSTRAINT fk_assessment_class_subject FOREIGN KEY (class_subject_id)
        REFERENCES class_subjects(class_subject_id) ON DELETE RESTRICT ON UPDATE CASCADE,
    CONSTRAINT fk_assessment_creator FOREIGN KEY (created_by)
        REFERENCES users(user_id) ON DELETE RESTRICT ON UPDATE CASCADE
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS assessment_marks (
    assessment_mark_id BIGINT PRIMARY KEY AUTO_INCREMENT,
    assessment_id BIGINT NOT NULL,
    enrollment_id BIGINT NOT NULL,
    marks_obtained DECIMAL(7,2),
    remarks VARCHAR(255),
    updated_by BIGINT NOT NULL,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT uq_assessment_enrollment UNIQUE (assessment_id, enrollment_id),
    CONSTRAINT chk_marks_nonnegative CHECK (marks_obtained IS NULL OR marks_obtained >= 0),
    CONSTRAINT fk_mark_assessment FOREIGN KEY (assessment_id)
        REFERENCES assessments(assessment_id) ON DELETE CASCADE ON UPDATE CASCADE,
    CONSTRAINT fk_mark_enrollment FOREIGN KEY (enrollment_id)
        REFERENCES enrollments(enrollment_id) ON DELETE RESTRICT ON UPDATE CASCADE,
    CONSTRAINT fk_mark_editor FOREIGN KEY (updated_by)
        REFERENCES users(user_id) ON DELETE RESTRICT ON UPDATE CASCADE
) ENGINE=InnoDB;

-- =========================================
-- 12. TIMETABLE
-- =========================================
CREATE TABLE IF NOT EXISTS timetable_entries (
    timetable_entry_id BIGINT PRIMARY KEY AUTO_INCREMENT,
    class_subject_id BIGINT NOT NULL,
    teacher_assignment_id BIGINT NOT NULL,
    day_of_week ENUM('MONDAY','TUESDAY','WEDNESDAY','THURSDAY','FRIDAY','SATURDAY','SUNDAY') NOT NULL,
    start_time TIME NOT NULL,
    end_time TIME NOT NULL,
    room VARCHAR(50),
    effective_from DATE NOT NULL,
    effective_to DATE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT chk_timetable_time CHECK (end_time > start_time),
    CONSTRAINT chk_timetable_dates CHECK (effective_to IS NULL OR effective_to >= effective_from),
    CONSTRAINT fk_timetable_class_subject FOREIGN KEY (class_subject_id)
        REFERENCES class_subjects(class_subject_id) ON DELETE RESTRICT ON UPDATE CASCADE,
    CONSTRAINT fk_timetable_assignment FOREIGN KEY (teacher_assignment_id)
        REFERENCES teacher_assignments(teacher_assignment_id) ON DELETE RESTRICT ON UPDATE CASCADE
) ENGINE=InnoDB;

-- =========================================
-- 13. MARK / ATTENDANCE CORRECTION REQUESTS
-- =========================================
CREATE TABLE IF NOT EXISTS correction_requests (
    correction_request_id BIGINT PRIMARY KEY AUTO_INCREMENT,
    enrollment_id BIGINT NOT NULL,
    request_type ENUM('ATTENDANCE','MARKS','PROFILE') NOT NULL,
    related_record_id BIGINT,
    requested_value VARCHAR(500),
    previous_value VARCHAR(64) NULL,
    reason VARCHAR(1000) NOT NULL,
    status ENUM('PENDING','APPROVED','REJECTED') NOT NULL DEFAULT 'PENDING',
    submitted_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    reviewed_by BIGINT,
    reviewed_at TIMESTAMP NULL,
    reviewer_comment VARCHAR(1000),
    KEY idx_correction_status (status, submitted_at),
    CONSTRAINT fk_correction_enrollment FOREIGN KEY (enrollment_id)
        REFERENCES enrollments(enrollment_id) ON DELETE RESTRICT ON UPDATE CASCADE,
    CONSTRAINT fk_correction_reviewer FOREIGN KEY (reviewed_by)
        REFERENCES users(user_id) ON DELETE RESTRICT ON UPDATE CASCADE
) ENGINE=InnoDB;

