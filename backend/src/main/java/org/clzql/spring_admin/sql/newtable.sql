create table clzql.academic_staff
(
    account     varchar(50)                                                                              not null
        primary key,
    password    varchar(255)                                                                             not null,
    avatar_path varchar(255) default '/images/default-avatar.png' null
);

create table clzql.majors
(
    major_id   int auto_increment
        primary key,
    major_name varchar(100) not null
);

create table clzql.question_types
(
    question_type_id   int auto_increment
        primary key,
    question_type_name varchar(100) not null,
    question_count     int          not null,
    is_enabled         tinyint(1)   not null
);

create table clzql.question_bank
(
    question_type_id    int        not null,
    question_id         int        not null,
    stem                text       not null,
    diagnosis_answer    text       not null,
    prescription_answer text       not null,
    diagnosis_score     int        not null,
    prescription_score  int        not null,
    score               int        not null,
    is_enabled          tinyint(1) not null,
    primary key (question_type_id, question_id),
    constraint question_bank_ibfk_1
        foreign key (question_type_id) references clzql.question_types (question_type_id)
            on update cascade on delete cascade
);

create table clzql.students
(
    student_id      varchar(20)                                                                              not null
        primary key,
    name            varchar(50)                                                                              not null,
    birth_date      date                                                                                     not null,
    gender          tinyint(1)                                                                               not null,
    password        varchar(255) default 'demo_password'                                                            null,
    major_id        int                                                                                      not null,
    enrollment_year year                                                                                     not null,
    avatar_path     varchar(255) default '/images/default-avatar.png' null,
    contact         varchar(20)                                                                              null,
    constraint students_ibfk_1
        foreign key (major_id) references clzql.majors (major_id)
            on update cascade on delete cascade
);

create table clzql.student_training_status
(
    student_id               varchar(20) not null,
    question_type_id         int         not null,
    question_id              int         not null,
    diagnosis_answer         text        null,
    prescription_answer      text        null,
    is_included_in_wrong_set tinyint(1)  null,
    diagnosis_score          int         null,
    prescription_score       int         null,
    primary key (student_id, question_type_id, question_id),
    constraint student_training_status_ibfk_1
        foreign key (student_id) references clzql.students (student_id)
            on update cascade on delete cascade,
    constraint student_training_status_ibfk_2
        foreign key (question_type_id, question_id) references clzql.question_bank (question_type_id, question_id)
            on update cascade on delete cascade
);

create index question_type_id
    on clzql.student_training_status (question_type_id, question_id);

create index major_id
    on clzql.students (major_id);

create table clzql.teachers
(
    teacher_id  varchar(20)                                                                              not null
        primary key,
    name        varchar(50)                                                                              not null,
    contact     varchar(15)                                                                              null,
    password    varchar(255) default 'demo_password'                                                            null,
    gender      tinyint(1)                                                                               not null,
    birth_date  date                                                                                     null,
    major_id    int                                                                                      not null,
    avatar_path varchar(255) default '/images/default-avatar.png' null,
    constraint teachers_ibfk_1
        foreign key (major_id) references clzql.majors (major_id)
            on update cascade on delete cascade
);

create table clzql.classes
(
    class_id   int          not null
        primary key,
    class_name varchar(100) not null,
    teacher_id varchar(20)  not null,
    semester   varchar(100) not null,
    subject    varchar(20)  not null,
    constraint classes_ibfk_1
        foreign key (teacher_id) references clzql.teachers (teacher_id)
            on update cascade on delete cascade
);

create index teacher_id
    on clzql.classes (teacher_id);

create table clzql.dialogues
(
    dialogue_id  int auto_increment
        primary key,
    student_id   varchar(20) null,
    teacher_id   varchar(20) null,
    create_time  datetime    not null,
    account_type tinyint(1)  not null,
    constraint fk_student
        foreign key (student_id) references clzql.students (student_id)
            on update cascade on delete cascade,
    constraint fk_teacher
        foreign key (teacher_id) references clzql.teachers (teacher_id)
            on update cascade on delete cascade
);

create table clzql.historical_questions
(
    dialogue_id      int                                not null,
    question_id      int auto_increment,
    student_id       varchar(20)                        null,
    teacher_id       varchar(20)                        null,
    account_type     tinyint(1)                         not null,
    time             datetime default CURRENT_TIMESTAMP null,
    question_content text                               null,
    question_answer  text                               null,
    primary key (question_id, dialogue_id),
    constraint historical_questions_ibfk_1
        foreign key (dialogue_id) references clzql.dialogues (dialogue_id)
            on update cascade on delete cascade,
    constraint historical_questions_ibfk_2
        foreign key (student_id) references clzql.students (student_id)
            on update cascade on delete cascade,
    constraint historical_questions_ibfk_3
        foreign key (teacher_id) references clzql.teachers (teacher_id)
            on update cascade on delete cascade
);

create index dialogue_id
    on clzql.historical_questions (dialogue_id);

create index student_id
    on clzql.historical_questions (student_id);

create index teacher_id
    on clzql.historical_questions (teacher_id);

create table clzql.papers
(
    paper_id      int auto_increment
        primary key,
    paper_name    varchar(100)                       not null,
    total_score   int                                not null,
    creation_time datetime default CURRENT_TIMESTAMP null,
    creator_id    varchar(20)                        not null,
    constraint papers_ibfk_1
        foreign key (creator_id) references clzql.teachers (teacher_id)
            on update cascade on delete cascade
);

create table clzql.exams
(
    exam_id            int auto_increment
        primary key,
    paper_id           int          not null,
    exam_name          varchar(100) not null,
    creator_teacher_id varchar(20)  not null,
    creation_date      datetime     null,
    start_time         datetime     not null,
    end_time           datetime     not null,
    status             tinyint(1)   not null,
    constraint exams_ibfk_1
        foreign key (paper_id) references clzql.papers (paper_id)
            on update cascade on delete cascade,
    constraint exams_ibfk_2
        foreign key (creator_teacher_id) references clzql.teachers (teacher_id)
            on update cascade on delete cascade
);

create table clzql.exam_student_association
(
    exam_id    int               not null,
    student_id varchar(20)       not null,
    start_time datetime          null,
    end_time   datetime          null,
    is_exam    tinyint default 0 not null,
    primary key (exam_id, student_id),
    constraint exam_student_association_ibfk_1
        foreign key (exam_id) references clzql.exams (exam_id)
            on update cascade on delete cascade,
    constraint exam_student_association_ibfk_2
        foreign key (student_id) references clzql.students (student_id)
            on update cascade on delete cascade
);

create index student_id
    on clzql.exam_student_association (student_id);

create index creator_teacher_id
    on clzql.exams (creator_teacher_id);

create index paper_id
    on clzql.exams (paper_id);

create index creator_id
    on clzql.papers (creator_id);

create table clzql.questions
(
    paper_id         int not null,
    question_type_id int not null,
    question_id      int not null,
    primary key (paper_id, question_type_id, question_id),
    constraint questions_ibfk_1
        foreign key (paper_id) references clzql.papers (paper_id)
            on update cascade on delete cascade,
    constraint questions_ibfk_2
        foreign key (question_type_id, question_id) references clzql.question_bank (question_type_id, question_id)
            on update cascade on delete cascade
);

create index question_type_id
    on clzql.questions (question_type_id, question_id);

create table clzql.student_answer_details
(
    student_id          varchar(20) not null,
    exam_id             int         not null,
    question_type_id    int         not null,
    question_id         int         not null,
    diagnosis_answer    text        null,
    prescription_answer text        null,
    teacher_comment     text        null,
    diagnosis_score     int         null,
    prescription_score  int         null,
    primary key (student_id, exam_id, question_type_id, question_id),
    constraint student_answer_details_ibfk_1
        foreign key (student_id) references clzql.students (student_id)
            on update cascade on delete cascade,
    constraint student_answer_details_ibfk_2
        foreign key (exam_id) references clzql.exams (exam_id)
            on update cascade on delete cascade,
    constraint student_answer_details_ibfk_3
        foreign key (question_type_id, question_id) references clzql.question_bank (question_type_id, question_id)
            on update cascade on delete cascade
);

create index exam_id
    on clzql.student_answer_details (exam_id);

create index question_type_id
    on clzql.student_answer_details (question_type_id, question_id);

create table clzql.student_compositions
(
    class_id   int         not null,
    student_id varchar(20) not null,
    primary key (class_id, student_id),
    constraint student_compositions_ibfk_1
        foreign key (class_id) references clzql.classes (class_id)
            on update cascade on delete cascade,
    constraint student_compositions_ibfk_2
        foreign key (student_id) references clzql.students (student_id)
            on update cascade on delete cascade
);

create index student_id
    on clzql.student_compositions (student_id);

create index major_id
    on clzql.teachers (major_id);

