CREATE DATABASE IF NOT EXISTS smart_attendance;
USE smart_attendance;

-- Users (admin / teacher login accounts)
CREATE TABLE users (
    id          INT AUTO_INCREMENT PRIMARY KEY,
    username    VARCHAR(50)  NOT NULL UNIQUE,
    password    VARCHAR(255) NOT NULL,          -- BCrypt hash
    full_name   VARCHAR(100) NOT NULL,
    email       VARCHAR(100),
    role        ENUM('ADMIN','TEACHER') NOT NULL DEFAULT 'TEACHER',
    created_at  TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- School Level 
CREATE TABLE school_levels (
    id      INT AUTO_INCREMENT PRIMARY KEY,
    name    ENUM('PRIMARY','SECONDARY','UNIVERSITY') NOT NULL UNIQUE
);

INSERT INTO school_levels (name) VALUES ('PRIMARY'), ('SECONDARY'), ('UNIVERSITY');

-- Classes
CREATE TABLE classes (
    id              INT AUTO_INCREMENT PRIMARY KEY,
    name            VARCHAR(50)  NOT NULL,
    school_level_id INT NOT NULL,
    teacher_id      INT,
    FOREIGN KEY (school_level_id) REFERENCES school_levels(id),
    FOREIGN KEY (teacher_id)      REFERENCES users(id) ON DELETE SET NULL
);

-- Students
CREATE TABLE students (
    id              INT AUTO_INCREMENT PRIMARY KEY,
    full_name       VARCHAR(100) NOT NULL,
    matricule       VARCHAR(30)  NOT NULL UNIQUE,
    class_id        INT,
    parent_phone    VARCHAR(20)  NOT NULL,
    parent_name     VARCHAR(100),
    date_of_birth   DATE,
    gender          ENUM('M','F') DEFAULT 'M',
    registered_at   TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (class_id) REFERENCES classes(id) ON DELETE SET NULL
);

-- Subjects / Courses
CREATE TABLE subjects (
    id          INT AUTO_INCREMENT PRIMARY KEY,
    name        VARCHAR(100) NOT NULL,
    code        VARCHAR(20),
    class_id    INT,
    teacher_id  INT NOT NULL,
    FOREIGN KEY (class_id)   REFERENCES classes(id) ON DELETE SET NULL,
    FOREIGN KEY (teacher_id) REFERENCES users(id)
);

-- Enrollments
CREATE TABLE enrollments (
    id          INT AUTO_INCREMENT PRIMARY KEY,
    student_id  INT NOT NULL,
    subject_id  INT NOT NULL,
    enrolled_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (student_id) REFERENCES students(id) ON DELETE CASCADE,
    FOREIGN KEY (subject_id) REFERENCES subjects(id) ON DELETE CASCADE,
    UNIQUE KEY uq_enrollment (student_id, subject_id)
);

-- Timetable Sessions
CREATE TABLE timetable_sessions (
    id              INT AUTO_INCREMENT PRIMARY KEY,
    subject_id      INT NOT NULL,
    day_of_week     ENUM('MON','TUE','WED','THU','FRI','SAT','SUN') NOT NULL,
    start_time      TIME NOT NULL,
    end_time        TIME NOT NULL,
    venue           VARCHAR(50),
    FOREIGN KEY (subject_id) REFERENCES subjects(id) ON DELETE CASCADE
);

-- Attendance Records
CREATE TABLE attendance (
    id              INT AUTO_INCREMENT PRIMARY KEY,
    student_id      INT NOT NULL,
    session_id      INT NOT NULL,
    attendance_date DATE NOT NULL,
    status          ENUM('PRESENT','ABSENT','LATE') NOT NULL,
    marked_by       INT,
    marked_at       TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (student_id) REFERENCES students(id)          ON DELETE CASCADE,
    FOREIGN KEY (session_id) REFERENCES timetable_sessions(id) ON DELETE CASCADE,
    FOREIGN KEY (marked_by)  REFERENCES users(id)             ON DELETE SET NULL,
    UNIQUE KEY uq_attendance (student_id, session_id, attendance_date)
);

-- SMS Notification Log
CREATE TABLE sms_log (
    id              INT AUTO_INCREMENT PRIMARY KEY,
    student_id      INT NOT NULL,
    attendance_id   INT,
    parent_phone    VARCHAR(20) NOT NULL,
    message         TEXT NOT NULL,
    status          ENUM('SENT','FAILED','PENDING') DEFAULT 'PENDING',
    sent_at         TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (student_id)    REFERENCES students(id)   ON DELETE CASCADE,
    FOREIGN KEY (attendance_id) REFERENCES attendance(id) ON DELETE SET NULL
);

-- USSD Sessions
CREATE TABLE ussd_sessions (
    id              INT AUTO_INCREMENT PRIMARY KEY,
    session_id      VARCHAR(100) NOT NULL UNIQUE,
    phone_number    VARCHAR(20)  NOT NULL,
    step            INT DEFAULT 0,
    input_trail     TEXT,
    created_at      TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at      TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

-- Parent USSD Replies
CREATE TABLE parent_replies (
    id              INT AUTO_INCREMENT PRIMARY KEY,
    attendance_id   INT NOT NULL,
    phone_number    VARCHAR(20) NOT NULL,
    reply_type      ENUM('ACKNOWLEDGED','REASON_PROVIDED','INFO_REQUEST') NOT NULL,
    reason_text     TEXT,
    replied_at      TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (attendance_id) REFERENCES attendance(id) ON DELETE CASCADE
);

-- Academic Updates
CREATE TABLE academic_updates (
    id              INT AUTO_INCREMENT PRIMARY KEY,
    student_id      INT NOT NULL,
    update_type     ENUM('GRADE','BEHAVIOR','GENERAL') DEFAULT 'GENERAL',
    message         TEXT NOT NULL,
    created_by      INT,
    created_at      TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (student_id) REFERENCES students(id) ON DELETE CASCADE,
    FOREIGN KEY (created_by) REFERENCES users(id)    ON DELETE SET NULL
);

-- SEED DATA — one believable scenario per school level

-- password for ALL seed accounts: admin123  (BCrypt hash below)
INSERT INTO users (username, password, full_name, email, role) VALUES
('admin',     '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lh7y', 'System Administrator', 'admin@school.cm',  'ADMIN'),
('mrs_ayuk',  '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lh7y', 'Mrs. Ayuk Grace',      'ayuk@school.cm',   'TEACHER'),
('mr_tabe',   '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lh7y', 'Mr. Tabe Samuel',      'tabe@school.cm',   'TEACHER'),
('dr_fonkou', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lh7y', 'Dr. Fonkou Eric',      'fonkou@uni.cm',    'TEACHER');

INSERT INTO classes (name, school_level_id, teacher_id) VALUES
('Primary 6',        1, 2),
('Form 4A',          2, 3),
('CS Year 2 Cohort', 3, 4);

INSERT INTO students (full_name, matricule, class_id, parent_phone, parent_name, gender) VALUES
('MBAH John',     'PRY24001', 1, '+237670000001', 'MBAH Peter',     'M'),
('FOUDA Marie',   'PRY24002', 1, '+237670000002', 'FOUDA Cecile',   'F');

INSERT INTO students (full_name, matricule, class_id, parent_phone, parent_name, gender) VALUES
('NKENG Paul',    'SEC24001', 2, '+237670000003', 'NKENG Joseph',   'M'),
('ETONDE Sarah',  'SEC24002', 2, '+237670000004', 'ETONDE Grace',   'F');

INSERT INTO students (full_name, matricule, class_id, parent_phone, parent_name, gender) VALUES
('AKO Brian',     'UNI24001', 3, '+237670000005', 'AKO Daniel',     'M'),
('NJOYA Aisha',   'UNI24002', 3, '+237670000006', 'NJOYA Fatima',   'F');

INSERT INTO subjects (name, code, class_id, teacher_id) VALUES
('General Studies', 'PRY-GEN', 1, 2);

INSERT INTO subjects (name, code, class_id, teacher_id) VALUES
('Chemistry',  'CHM401', 2, 3),
('Mathematics','MAT401', 2, 3),
('Further Maths (Elective)', 'MAT402', 2, 3);

INSERT INTO subjects (name, code, class_id, teacher_id) VALUES
('CEF 612: Intelligent Networks', 'CEF612', NULL, 4);

INSERT INTO enrollments (student_id, subject_id) VALUES
(1, 1), (2, 1);

INSERT INTO enrollments (student_id, subject_id) VALUES
(3, 2), (3, 3),
(4, 2), (4, 4);

INSERT INTO enrollments (student_id, subject_id) VALUES
(5, 5), (6, 5);

INSERT INTO timetable_sessions (subject_id, day_of_week, start_time, end_time, venue) VALUES
(1, 'MON', '08:00:00', '12:00:00', 'Primary 6 Room'),
(2, 'MON', '10:00:00', '11:00:00', 'Lab 2'),
(3, 'MON', '14:00:00', '15:00:00', 'Room 12'),
(4, 'TUE', '09:00:00', '10:00:00', 'Room 12'),
(5, 'WED', '15:00:00', '17:00:00', 'CS Lecture Hall');
