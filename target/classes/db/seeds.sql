-- Basic seed data for SAMS (MySQL)
-- Run after schema: mysql -u user -p sams < seeds.sql

USE sams;

-- Courses
INSERT INTO courses (name, description)
  SELECT 'Computer Science', 'BSc Computer Science' FROM DUAL
  WHERE NOT EXISTS (SELECT 1 FROM courses WHERE name = 'Computer Science');

INSERT INTO courses (name, description)
  SELECT 'Business Administration', 'BBA' FROM DUAL
  WHERE NOT EXISTS (SELECT 1 FROM courses WHERE name = 'Business Administration');

-- Subjects
INSERT INTO subjects (name, course_id)
  SELECT 'Data Structures', (SELECT id FROM courses WHERE name='Computer Science') FROM DUAL
  WHERE NOT EXISTS (SELECT 1 FROM subjects WHERE name='Data Structures' AND course_id=(SELECT id FROM courses WHERE name='Computer Science'));

INSERT INTO subjects (name, course_id)
  SELECT 'Algorithms', (SELECT id FROM courses WHERE name='Computer Science') FROM DUAL
  WHERE NOT EXISTS (SELECT 1 FROM subjects WHERE name='Algorithms' AND course_id=(SELECT id FROM courses WHERE name='Computer Science'));

INSERT INTO subjects (name, course_id)
  SELECT 'Principles of Management', (SELECT id FROM courses WHERE name='Business Administration') FROM DUAL
  WHERE NOT EXISTS (SELECT 1 FROM subjects WHERE name='Principles of Management' AND course_id=(SELECT id FROM courses WHERE name='Business Administration'));

-- Students
INSERT INTO students (name, reg_number, course_id, email, phone)
  SELECT 'Alice Johnson','CS2026001',(SELECT id FROM courses WHERE name='Computer Science'),'alice@example.com','+1234567890' FROM DUAL
  WHERE NOT EXISTS (SELECT 1 FROM students WHERE reg_number='CS2026001');

INSERT INTO students (name, reg_number, course_id, email, phone)
  SELECT 'Bob Smith','BA2026001',(SELECT id FROM courses WHERE name='Business Administration'),'bob@example.com','+1234567891' FROM DUAL
  WHERE NOT EXISTS (SELECT 1 FROM students WHERE reg_number='BA2026001');

-- Lecturers
INSERT INTO lecturers (name, email, phone)
  SELECT 'Dr. Emily Carter','emily.carter@example.com','+1987654321' FROM DUAL
  WHERE NOT EXISTS (SELECT 1 FROM lecturers WHERE email='emily.carter@example.com');

INSERT INTO lecturers (name, email, phone)
  SELECT 'Prof. Mark Lee','mark.lee@example.com','+1987654322' FROM DUAL
  WHERE NOT EXISTS (SELECT 1 FROM lecturers WHERE email='mark.lee@example.com');

-- Lecturer <> Subject assignments
INSERT INTO lecturer_subjects (lecturer_id, subject_id)
  SELECT (SELECT id FROM lecturers WHERE email='emily.carter@example.com'), (SELECT id FROM subjects WHERE name='Data Structures') FROM DUAL
  WHERE NOT EXISTS (SELECT 1 FROM lecturer_subjects WHERE lecturer_id=(SELECT id FROM lecturers WHERE email='emily.carter@example.com') AND subject_id=(SELECT id FROM subjects WHERE name='Data Structures'));

INSERT INTO lecturer_subjects (lecturer_id, subject_id)
  SELECT (SELECT id FROM lecturers WHERE email='mark.lee@example.com'), (SELECT id FROM subjects WHERE name='Principles of Management') FROM DUAL
  WHERE NOT EXISTS (SELECT 1 FROM lecturer_subjects WHERE lecturer_id=(SELECT id FROM lecturers WHERE email='mark.lee@example.com') AND subject_id=(SELECT id FROM subjects WHERE name='Principles of Management'));

-- Class sessions
INSERT INTO class_sessions (subject_id, lecturer_id, date, time_slot)
  SELECT (SELECT id FROM subjects WHERE name='Data Structures'), (SELECT id FROM lecturers WHERE email='emily.carter@example.com'), '2026-06-01', '09:00-10:30' FROM DUAL
  WHERE NOT EXISTS (SELECT 1 FROM class_sessions WHERE subject_id=(SELECT id FROM subjects WHERE name='Data Structures') AND date='2026-06-01');

INSERT INTO class_sessions (subject_id, lecturer_id, date, time_slot)
  SELECT (SELECT id FROM subjects WHERE name='Principles of Management'), (SELECT id FROM lecturers WHERE email='mark.lee@example.com'), '2026-06-02', '11:00-12:30' FROM DUAL
  WHERE NOT EXISTS (SELECT 1 FROM class_sessions WHERE subject_id=(SELECT id FROM subjects WHERE name='Principles of Management') AND date='2026-06-02');

-- Attendance (mark Alice present for Data Structures session)
INSERT INTO attendance (class_session_id, student_id, status)
  SELECT (SELECT id FROM class_sessions WHERE subject_id=(SELECT id FROM subjects WHERE name='Data Structures') AND date='2026-06-01'), (SELECT id FROM students WHERE reg_number='CS2026001'), 'PRESENT' FROM DUAL
  WHERE NOT EXISTS (SELECT 1 FROM attendance WHERE class_session_id=(SELECT id FROM class_sessions WHERE subject_id=(SELECT id FROM subjects WHERE name='Data Structures') AND date='2026-06-01') AND student_id=(SELECT id FROM students WHERE reg_number='CS2026001'));

-- Users (default admin and lecturer)
INSERT INTO users (username, password, role)
  SELECT 'admin', 'admin', 'ADMIN' FROM DUAL
  WHERE NOT EXISTS (SELECT 1 FROM users WHERE username='admin');

INSERT INTO users (username, password, role)
  SELECT 'lecturer1', 'lecturer123', 'LECTURER' FROM DUAL
  WHERE NOT EXISTS (SELECT 1 FROM users WHERE username='lecturer1');
