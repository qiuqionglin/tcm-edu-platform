-- 创建 majors 表
CREATE TABLE majors (
                        major_id   INT  AUTO_INCREMENT PRIMARY KEY,
                        major_name VARCHAR(100) NOT NULL
);

-- 创建 question_types 表
CREATE TABLE question_types (
                                question_type_id INT AUTO_INCREMENT PRIMARY KEY,
                                question_type_name VARCHAR(100) NOT NULL,
                                question_count    INT          NOT NULL,
                                is_enabled        TINYINT(1)   NOT NULL
);

-- 创建 students 表
CREATE TABLE students (
                          student_id      VARCHAR(20)             NOT NULL PRIMARY KEY,
                          name            VARCHAR(50)             NOT NULL,
                          birth_date      DATE                    NOT NULL,
                          gender          TINYINT(1)              NOT NULL,  -- 0 for Male, 1 for Female
                          password        VARCHAR(255)            NULL DEFAULT 'demo_password',
                          major_id        INT                     NOT NULL,
                          enrollment_year YEAR                    NOT NULL,
                          avatar_path     VARCHAR(255)            NULL DEFAULT 'path/default_avatar.png',
                          contact         VARCHAR(20)             NULL,
                          FOREIGN KEY (major_id) REFERENCES majors(major_id) ON DELETE CASCADE ON UPDATE CASCADE -- 外键
);

-- 创建 teachers 表
CREATE TABLE teachers (
                          teacher_id    VARCHAR(20)             NOT NULL PRIMARY KEY,
                          name          VARCHAR(50)             NOT NULL,
                          contact       VARCHAR(15)             NULL,
                          password      VARCHAR(255)            NULL DEFAULT 'demo_password',  -- Default password
                          gender        TINYINT(1)              NOT NULL,  -- 0 for Male, 1 for Female
                          birth_date    DATE                    NULL,
                          major_id      INT             NOT NULL,
                          avatar_path   VARCHAR(255)            NULL DEFAULT 'path/default_avatar.png',
                          FOREIGN KEY (major_id) REFERENCES majors(major_id) ON DELETE CASCADE ON UPDATE CASCADE -- 外键
);

-- 创建 classes 表
CREATE TABLE classes (
                         class_id   INT  NOT NULL PRIMARY KEY,
                         class_name VARCHAR(100) NOT NULL,
                         teacher_id VARCHAR(20)  NOT NULL,
                         semester   VARCHAR(100) NOT NULL,
                         subject    VARCHAR(255)  NOT NULL,
                         FOREIGN KEY (teacher_id) REFERENCES teachers(teacher_id) ON DELETE CASCADE ON UPDATE CASCADE -- 外键
);

-- 创建 papers 表
CREATE TABLE papers (
                        paper_id     INT AUTO_INCREMENT PRIMARY KEY,
                        paper_name   VARCHAR(100)   NOT NULL,
                        total_score  INT             NOT NULL,
                        creation_time DATETIME DEFAULT CURRENT_TIMESTAMP NULL,
                        creator_id   VARCHAR(20)    NOT NULL,
                        FOREIGN KEY (creator_id) REFERENCES teachers(teacher_id) ON DELETE CASCADE ON UPDATE CASCADE -- 外键
);

-- 创建 exams 表
CREATE TABLE exams (
                       exam_id       INT AUTO_INCREMENT PRIMARY KEY,
                       paper_id      INT          NOT NULL,
                       exam_name     VARCHAR(100) NOT NULL,
                       creator_teacher_id VARCHAR(20) NOT NULL,
                       creation_date DATETIME NULL,
                       start_time    DATETIME NOT NULL,
                       end_time      DATETIME NOT NULL,
                       status        TINYINT(1) NOT NULL,
                       FOREIGN KEY (paper_id) REFERENCES papers(paper_id) ON DELETE CASCADE ON UPDATE CASCADE, -- 外键
                       FOREIGN KEY (creator_teacher_id) REFERENCES teachers(teacher_id) ON DELETE CASCADE ON UPDATE CASCADE
);

-- 创建 exam_student_association 表
CREATE TABLE exam_student_association (
                                          exam_id    INT         NOT NULL,
                                          student_id VARCHAR(20) NOT NULL,
                                            start_time DATETIME NULL,
    end_time DATETIME NULL,
    is_exam TINYINT(1) NOT NULL default 0,
                                          PRIMARY KEY (exam_id, student_id),
                                          FOREIGN KEY (exam_id) REFERENCES exams(exam_id) ON DELETE CASCADE ON UPDATE CASCADE, -- 外键
                                          FOREIGN KEY (student_id) REFERENCES students(student_id) ON DELETE CASCADE ON UPDATE CASCADE -- 外键
);

-- 创建 question_bank 表
CREATE TABLE question_bank (
                               question_type_id INT     NOT NULL,
                               question_id      INT     NOT NULL,
                               stem             TEXT    NOT NULL,
                               diagnosis_answer TEXT    NOT NULL,
                               prescription_answer TEXT NOT NULL,
                               diagnosis_score  INT     NOT NULL,
                               prescription_score INT   NOT NULL,
                               score            INT     NOT NULL,
                               is_enabled       TINYINT(1) NOT NULL,
                               PRIMARY KEY (question_type_id, question_id),
                               FOREIGN KEY (question_type_id) REFERENCES question_types(question_type_id) ON DELETE CASCADE
                                   ON UPDATE CASCADE -- 外键
);-- 创建 questions 表
CREATE TABLE questions (
                           paper_id       INT NOT NULL,
                           question_type_id INT NOT NULL,
                           question_id    INT NOT NULL,
                           PRIMARY KEY (paper_id, question_type_id, question_id),
                           FOREIGN KEY (paper_id) REFERENCES papers(paper_id) ON DELETE CASCADE ON UPDATE CASCADE,  -- 外键
                           FOREIGN KEY (question_type_id,question_id) REFERENCES question_bank(question_type_id,question_id) ON DELETE CASCADE ON UPDATE CASCADE  -- 外键

);
-- 创建 student_answer_details 表
CREATE TABLE student_answer_details (
                                        student_id        VARCHAR(20) NOT NULL,
                                        exam_id           INT         NOT NULL,
                                        question_type_id  INT         NOT NULL,
                                        question_id       INT         NOT NULL,
                                        diagnosis_answer  TEXT        NULL,
                                        prescription_answer TEXT      NULL,
                                        teacher_comment   TEXT        NULL,
                                        duration          TIME        NULL,
                                        diagnosis_score   INT         NULL,
                                        prescription_score INT        NULL,
                                        PRIMARY KEY (student_id, exam_id, question_type_id, question_id),
                                        FOREIGN KEY (student_id) REFERENCES students(student_id)
                                            ON DELETE CASCADE ON UPDATE CASCADE, -- 外键
                                        FOREIGN KEY (exam_id) REFERENCES exams(exam_id)
                                            ON DELETE CASCADE ON UPDATE CASCADE, -- 外键

                                        FOREIGN KEY (question_type_id,question_id) REFERENCES question_bank(question_type_id,question_id)
                                            ON DELETE CASCADE ON UPDATE CASCADE -- 外键
);

-- 创建 student_training_status 表
CREATE TABLE student_training_status (
                                         student_id           VARCHAR(20) NOT NULL,
                                         question_type_id     INT         NOT NULL,
                                         question_id          INT         NOT NULL,
                                         diagnosis_answer     TEXT        NULL,
                                         prescription_answer  TEXT        NULL,
                                         is_included_in_wrong_set TINYINT(1) NULL,
                                         diagnosis_score      INT         NULL,
                                         prescription_score   INT         NULL,
                                         PRIMARY KEY (student_id, question_type_id, question_id),
                                         FOREIGN KEY (student_id) REFERENCES students(student_id) ON DELETE CASCADE ON UPDATE CASCADE , -- 外键
                                         FOREIGN KEY (question_type_id,question_id) REFERENCES question_bank(question_type_id,question_id) ON DELETE CASCADE ON UPDATE CASCADE -- 外键
);

-- 创建 academic_staff 表
CREATE TABLE academic_staff (
                                account       VARCHAR(50)  NOT NULL PRIMARY KEY,
                                password      VARCHAR(255) NOT NULL,
                                avatar_path   VARCHAR(255) NULL
);

-- 创建 dialogues 表
CREATE TABLE dialogues (
                           dialogue_id   INT         NOT NULL AUTO_INCREMENT,
                           student_id     VARCHAR(20)  NULL,    -- 存储学生 ID
                           teacher_id     VARCHAR(20)  NULL,    -- 存储教师 ID
                           create_time   DATETIME    NOT NULL,
                           account_type  TINYINT(1)  NOT NULL,  -- 0 for Student, 1 for Teacher
                           PRIMARY KEY (dialogue_id),
                           CONSTRAINT fk_student FOREIGN KEY (student_id)
                               REFERENCES students(student_id) ON DELETE CASCADE
                               ON UPDATE CASCADE,
                           CONSTRAINT fk_teacher FOREIGN KEY (teacher_id)
                               REFERENCES teachers(teacher_id) ON DELETE CASCADE
                               ON UPDATE CASCADE
);


-- 创建 historical_questions 表
CREATE TABLE historical_questions (
                                      dialogue_id    INT          NOT NULL,                        -- 对话 ID
                                      question_id    INT          NOT NULL AUTO_INCREMENT,         -- 问题 ID，自增
                                      student_id     VARCHAR(20)   NULL,                        -- 学生 ID
                                      teacher_id     VARCHAR(20)   NULL,                        -- 教师 ID
                                      account_type   TINYINT(1)   NOT NULL,                        -- 账户类型，0 为学生，1 为教师
                                      time           DATETIME     DEFAULT CURRENT_TIMESTAMP NULL,  -- 时间戳
                                      question_content TEXT      NULL,                              -- 问题内容
                                      question_answer  TEXT      NULL,                              -- 问题答案
                                      PRIMARY KEY (question_id,dialogue_id),                                    -- 主键是 question_id
                                      FOREIGN KEY (dialogue_id) REFERENCES dialogues(dialogue_id)
                                          ON DELETE CASCADE ON UPDATE CASCADE ,                   -- 外键关联 dialogue_id
                                      FOREIGN KEY (student_id)
                                          REFERENCES students(student_id) ON DELETE CASCADE
                                          ON UPDATE CASCADE,
                                       FOREIGN KEY (teacher_id)
                                          REFERENCES teachers(teacher_id) ON DELETE CASCADE
                                          ON UPDATE CASCADE
);

-- 创建 student_compositions 表
CREATE TABLE student_compositions (
                                      class_id   INT NOT NULL,
                                      student_id VARCHAR(20) NOT NULL,
                                      PRIMARY KEY (class_id, student_id),
                                      FOREIGN KEY (class_id) REFERENCES classes(class_id) ON DELETE CASCADE ON UPDATE CASCADE, -- 外键
                                      FOREIGN KEY (student_id) REFERENCES students(student_id) ON DELETE CASCADE ON UPDATE CASCADE -- 外键
);


