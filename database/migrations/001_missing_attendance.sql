-- Select the existing SPD database first. Back up before running.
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
