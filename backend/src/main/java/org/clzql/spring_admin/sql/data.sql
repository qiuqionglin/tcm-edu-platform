-- 1. 插入 Majors 表数据
INSERT INTO clzql.majors (major_name)
VALUES
    ('Computer Science'),
    ('Electrical Engineering'),
    ('Mechanical Engineering');

-- 2. 插入 Academic Staff 表数据
INSERT INTO clzql.academic_staff (account, password, avatar_path)
VALUES
    ('staff001', 'demo_password', '/images/default-avatar.png'),
    ('staff002', 'demo_password', '/images/default-avatar.png'),
    ('staff003', 'demo_password', '/images/default-avatar.png');

-- 3. 插入 Question Types 表数据
INSERT INTO clzql.question_types (question_type_name, question_count, is_enabled)
VALUES
    ('Multiple Choice', 10, 1),
    ('True/False', 5, 1),
    ('Short Answer', 8, 1);

-- 4. 插入 Question Bank 表数据 (依赖 Question Types)
INSERT INTO clzql.question_bank (question_type_id, question_id, stem, diagnosis_answer, prescription_answer, diagnosis_score, prescription_score, score, is_enabled)
VALUES
    (1, 1, 'What is 2+2?', '4', '4', 5, 5, 10, 1),
    (2, 2, 'Is the earth flat?', 'No', 'No', 5, 5, 10, 1),
    (3, 3, 'What is the capital of France?', 'Paris', 'Paris', 5, 5, 10, 1);

-- 5. 插入 Students 表数据 (依赖 Majors)
INSERT INTO clzql.students (student_id, name, birth_date, gender, password, major_id, enrollment_year, avatar_path, contact)
VALUES
    ('S1001', '张三', '2001-04-01', 1, 'demo_password', 1, '2019', '/images/default-avatar.png', '10000000000'),
    ('S1002', '李四', '2000-05-20', 1, 'demo_password', 2, '2018', '/images/default-avatar.png', '10000000000'),
    ('S1003', '王五', '2002-06-10', 1, 'demo_password', 3, '2020', '/images/default-avatar.png', '10000000000');

-- 6. 插入 Teachers 表数据 (依赖 Majors)
INSERT INTO clzql.teachers (teacher_id, name, contact, password, gender, birth_date, major_id, avatar_path)
VALUES
    ('T1001', '赵老师', 'demo_password', 'demo_password', 1, '1980-03-15', 1, '/images/default-avatar.png'),
    ('T1002', '钱老师', '10000000000', 'demo_password', 1, '1985-07-10', 2, '/images/default-avatar.png'),
    ('T1003', '孙老师', '10000000000', 'demo_password', 1, '1990-08-25', 3, '/images/default-avatar.png');

-- 7. 插入 Classes 表数据 (依赖 Teachers)
INSERT INTO clzql.classes (class_id, class_name, teacher_id, semester, subject)
VALUES
    (1, 'CS101', 'T1001', '2024 Spring', 'Computer Science'),
    (2, 'EE102', 'T1002', '2024 Spring', 'Electrical Engineering'),
    (3, 'ME103', 'T1003', '2024 Spring', 'Mechanical Engineering');

-- 8. 插入 Student Compositions 表数据 (依赖 Students 和 Classes)
INSERT INTO clzql.student_compositions (class_id, student_id)
VALUES
    (1, 'S1001'),
    (2, 'S1002'),
    (3, 'S1003');

-- 9. 插入 Dialogues 表数据 (依赖 Students 和 Teachers)
INSERT INTO clzql.dialogues (student_id, teacher_id, create_time, account_type)
VALUES
    ('S1001', 'T1001', '2024-04-01 10:00:00', 0),
    ('S1002', 'T1002', '2024-04-02 11:00:00', 1),
    ('S1003', 'T1003', '2024-04-03 12:00:00', 0);

-- 10. 插入 Historical Questions 表数据 (依赖 Dialogues, Students, Teachers)
INSERT INTO clzql.historical_questions (dialogue_id, question_id, student_id, teacher_id, account_type, time, question_content, question_answer)
VALUES
    (1, 1, 'S1001', 'T1001', 0, '2024-04-01 10:15:00', 'What is the capital of France?', 'Paris'),
    (2, 2, 'S1002', 'T1002', 1, '2024-04-02 11:30:00', 'What is 2+2?', '4'),
    (3, 3, 'S1003', 'T1003', 0, '2024-04-03 12:45:00', 'What is the boiling point of water?', '100°C');

-- 11. 插入 Papers 表数据 (依赖 Teachers)
INSERT INTO clzql.papers (paper_name, total_score, creation_time, creator_id)
VALUES
    ('CS101 Midterm', 100, '2024-04-01 09:00:00', 'T1001'),
    ('EE102 Midterm', 100, '2024-04-02 09:00:00', 'T1002'),
    ('ME103 Midterm', 100, '2024-04-03 09:00:00', 'T1003');

-- 12. 插入 Exams 表数据 (依赖 Papers 和 Teachers)
INSERT INTO clzql.exams (paper_id, exam_name, creator_teacher_id, creation_date, start_time, end_time, status)
VALUES
    (1, 'CS101 Midterm Exam', 'T1001', '2024-04-01 09:00:00', '2024-04-01 10:00:00', '2024-04-01 12:00:00', 1),
    (2, 'EE102 Midterm Exam', 'T1002', '2024-04-02 09:00:00', '2024-04-02 10:00:00', '2024-04-02 12:00:00', 1),
    (3, 'ME103 Midterm Exam', 'T1003', '2024-04-03 09:00:00', '2024-04-03 10:00:00', '2024-04-03 12:00:00', 1);

-- 13. 插入 Exam Student Association 表数据 (依赖 Exams 和 Students)
INSERT INTO clzql.exam_student_association (exam_id, student_id, start_time, end_time, is_exam)
VALUES
    (1, 'S1001', '2024-04-01 10:00:00', '2024-04-01 12:00:00', 1),
    (2, 'S1002', '2024-04-02 10:00:00', '2024-04-02 12:00:00', 1),
    (3, 'S1003', '2024-04-03 10:00:00', '2024-04-03 12:00:00', 1);

-- 14. 插入 Questions 表数据 (依赖 Papers 和 Question Bank)
INSERT INTO clzql.questions (paper_id, question_type_id, question_id)
VALUES
    (1, 1, 1),
    (2, 2, 2),
    (3, 3, 3);

-- 15. 插入 Student Answer Details 表数据 (依赖 Students, Exams, Question Bank)
INSERT INTO clzql.student_answer_details (student_id, exam_id, question_type_id, question_id, diagnosis_answer, prescription_answer, teacher_comment, diagnosis_score, prescription_score)
VALUES
    ('S1001', 1, 1, 1, '4', '4', 'Good answer', 5, 5),
    ('S1002', 2, 2, 2, 'No', 'No', 'Correct', 5, 5),
    ('S1003', 3, 3, 3, 'Paris', 'Paris', 'Excellent', 5, 5);

-- 16. 插入 Student Training Status 表数据 (依赖 Students 和 Question Bank)
INSERT INTO clzql.student_training_status (student_id, question_type_id, question_id, diagnosis_answer, prescription_answer, is_included_in_wrong_set, diagnosis_score, prescription_score)
VALUES
    ('S1001', 1, 1, '4', '4', 0, 5, 5),
    ('S1002', 2, 2, 'No', 'No', 0, 5, 5),
    ('S1003', 3, 3, 'Paris', 'Paris', 0, 5, 5);
