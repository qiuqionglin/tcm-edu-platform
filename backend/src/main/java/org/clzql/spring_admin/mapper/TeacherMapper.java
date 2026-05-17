package org.clzql.spring_admin.mapper;

import org.apache.ibatis.annotations.*;

import org.clzql.spring_admin.RequestDto.RequestChangeScore;
import org.clzql.spring_admin.dto.ReturnStatistics;
import org.clzql.spring_admin.dto.questionBankPk;
import org.clzql.spring_admin.entity.*;
import org.clzql.spring_admin.RequestDto.RequestExam;
import org.clzql.spring_admin.dto.PaperQuestion;


import java.util.List;
import java.util.Map;

@Mapper
public interface TeacherMapper {

//    List<Questionbank> getPaperList(int PaperId);

    /**
     * 获取表中的最大试卷Id
     *
     * @return 最大试卷Id如果表为空，则返回0
     */
    @Select("SELECT COALESCE(MAX(papers.paper_id), 0) FROM papers")
    Long getMaxPaperId();

    /**
     * 获取试卷试题列表
     *
     * @param PaperId 试卷Id
     * @return 试卷试题列表
     */
    List<PaperQuestion> getPaperQuestions(long PaperId);

    /**
     * 获取试卷试题列表
     *
     * @param PaperId 试卷Id
     * @return 试卷试题列表
     */
    @Select("SELECT question_id,question_type_id FROM questions WHERE paper_id = #{PaperId}")
    @Results(id="pkResultMap" , value={
            @Result(column="question_id", property="questionId"),
            @Result(column="question_type_id", property="questionTypeId")
    })
    List<questionBankPk>getQuestionsByPaperId(long PaperId);
    /**
     * 获取试卷列表
     *
     * @param CreatorId 教师Id
     * @return 试卷列表
     */
    @Select("SELECT * FROM papers WHERE creator_id = #{CreatorId}")
    @Results(id="PapersResultMap", value={
            @Result(column="paper_id", property="paperId", id=true),
            @Result(column="paper_name", property="paperName"),
            @Result(column="total_score", property="totalScore"),
            @Result(column="creation_time", property="creationTime"),
            @Result(column="creator_id", property="creatorId"),
    })
    List<Papers> getPaperList(String CreatorId);

    @Update({
            "<script>",
            "UPDATE papers p",
            "JOIN (",
            "    SELECT ",
            "        p.paper_id, ",
            "        SUM(qb.score) AS total_score",
            "    FROM ",
            "        papers p",
            "    JOIN ",
            "        questions q ON p.paper_id = q.paper_id",
            "    JOIN ",
            "        question_bank qb ON q.question_type_id = qb.question_type_id AND q.question_id = qb.question_id",
            "    WHERE ",
            "        p.creator_id = #{creatorId}",
            "    GROUP BY ",
            "        p.paper_id",
            ") subquery ON p.paper_id = subquery.paper_id",
            "SET p.total_score = subquery.total_score",
            "WHERE p.creator_id = #{creatorId}",
            "</script>"
    })
    void updateTotalScoreByCreator(@Param("creatorId") String creatorId);

    @Delete("<script>" +
            "DELETE FROM questions WHERE paper_id=#{paperId} AND question_id IN " +
            "<foreach item='question' collection='list' open='(' separator=',' close=')'>" +
            "#{question.questionId}" +
            "</foreach>" +
            "</script>")
    int deleteSpecificPaperQuestions(@Param("paperId") long paperId, @Param("list") List<questionBankPk> questions);

    /**
     * 创建试卷
     *
     * @param PaperId    试卷Id
     * @param PaperName  试卷名称
     * @param TotalScore 试卷总分
     * @param CreatorId  创建者Id
     * @return 创建成功返回1，创建失败返回0
     */
    @Insert("INSERT INTO papers (paper_id,paper_name,total_score,creator_id)"+
            "VALUES (#{PaperId},#{PaperName},#{TotalScore},#{CreatorId})")

    int createPaper(long PaperId,String PaperName,long TotalScore,String CreatorId);

    /**
     * 添加试卷试题
     *
     * @param paperId    试卷Id
     * @param questionId 试题Id
     * @param questionTypeId 试题类型Id
     * @return 添加成功返回1，添加失败返回0
     */
    @Insert("INSERT INTO questions (paper_id,question_id,question_type_id)"+
            "VALUES (#{paperId},#{questionId},#{questionTypeId})")
    int insertPaperQuestion(long paperId,long questionId,long questionTypeId);

    @Insert({
            "<script>",
            "INSERT INTO questions (paper_id, question_id, question_type_id) VALUES",
            "<foreach collection='list' item='question' separator=','>",
            "(#{paperId}, #{question.questionId}, #{question.questionTypeId})",
            "</foreach>",
            "</script>"
    })
    int batchInsertPaperQuestions(long paperId,@Param("list") List<questionBankPk> questions);

    /**
     * 删除试卷试题
     *
     * @param PaperId 试卷Id
     * @return 删除成功返回1，删除失败返回0
     */
    @Delete("DELETE FROM questions WHERE paper_id = #{PaperId}")
    int deletePaperQuestions(long PaperId);

    /**
     * 更新试卷信息
     *
     * @param PaperId    试卷Id
     * @param PaperName  试卷名称
     * @param TotalScore 试卷总分
     * @return 更新成功返回1，更新失败返回0
     */
    @Update("UPDATE papers SET paper_name = #{PaperName}, total_score = #{TotalScore} WHERE paper_id = #{PaperId}")
    int updatePaper(long PaperId,String PaperName,long TotalScore);

    /**
     * 删除试卷
     *
     * @param PaperId 试卷Id
     * @return 删除成功返回1，删除失败返回0
     */
    @Delete("DELETE FROM papers WHERE paper_id = #{PaperId}")
    int deletePaper(long PaperId);


    /**
     * 根据考试Id和创建者员工Id获取考试信息
     *
     * @param ExamId 考试Id，用于标识特定的考试
     * @param CreatorStaffId 创建者员工Id，用于标识考试的创建者
     * @return 返回Exams对象，包含考试的详细信息如果找不到匹配的考试，则返回null
     */
    @Select("SELECT * FROM exams WHERE exam_id = #{ExamId} AND creator_teacher_id=#{CreatorStaffId}")
    @Results(id="ExamResultMap", value={
            @Result(column="exam_id", property="examId", id=true),
            @Result(column="paper_id", property="paperId"),
            @Result(column="exam_name", property="examName"),
            @Result(column="creator_teacher_id", property="creatorTeacherId"),
            @Result(column="creation_date", property="creationDate"),
            @Result(column="start_time", property="startTime"),
            @Result(column="end_time", property="endTime"),
            @Result(column="status", property="status")
    })
    Exams getTest(long ExamId,String CreatorStaffId);

    /**
     * 获取教师创建的考试列表
     *
     * @param CreatorStaffId 教师Id
     * @param status 考试状态
     * @return 返回教师创建的考试列表
     */
    @Select("SELECT * FROM exams WHERE creator_teacher_id = #{CreatorStaffId} AND status = #{Status}")
    @Results(id="Examlist1ResultMap", value={
            @Result(column="exam_id", property="examId", id=true),
            @Result(column="paper_id", property="paperId"),
            @Result(column="exam_name", property="examName"),
            @Result(column="creator_teacher_id", property="creatorTeacherId"),
            @Result(column="creation_date", property="creationDate"),
            @Result(column="start_time", property="startTime"),
            @Result(column="end_time", property="endTime"),
            @Result(column="status", property="status")
    })
    List<Exams> getAllTests(@Param("CreatorStaffId") String CreatorStaffId,@Param("Status")long status);

    /**
     * 获取教师创建的草稿列表
     *
     * @param CreatorStaffId 教师Id
     * @param status 考试状态
     * @return 返回教师创建的草稿列表
     */
    @Select("SELECT * FROM exams " +
            "WHERE creator_teacher_id = #{CreatorStaffId} AND status = #{Status}")
    @Results(id="Examlist2ResultMap", value={
            @Result(column="exam_id", property="examId", id=true),
            @Result(column="paper_id", property="paperId"),
            @Result(column="exam_name", property="examName"),
            @Result(column="creator_teacher_id", property="creatorTeacherId"),
            @Result(column="creation_date", property="creationDate"),
            @Result(column="start_time", property="startTime"),
            @Result(column="end_time", property="endTime"),
            @Result(column="status", property="status")
    })
    List<Exams> getDraft(@Param("CreatorStaffId") String CreatorStaffId,@Param("Status")long status);

    /**
     * 获取教师创建的已结束考试列表
     *
     * @param CreatorStaffId 教师Id
     * @param status 考试状态
     * @return 返回教师创建的已结束考试列表
     */
    @Select("SELECT * FROM exams WHERE creator_teacher_id = #{CreatorStaffId} AND status = #{Status} AND end_time < NOW()")
    @Results(id="Examlist3ResultMap", value={
            @Result(column="exam_id", property="examId", id=true),
            @Result(column="paper_id", property="paperId"),
            @Result(column="exam_name", property="examName"),
            @Result(column="creator_teacher_id", property="creatorTeacherId"),
            @Result(column="creation_date", property="creationDate"),
            @Result(column="start_time", property="startTime"),
            @Result(column="end_time", property="endTime"),
            @Result(column="status", property="status")
    })
    List<Exams> getFinishedTest(@Param("CreatorStaffId") String CreatorStaffId,@Param("Status")long status);

    /**
     * 获取教师创建的未结束考试列表
     *
     * @param CreatorStaffId 教师Id
     * @param status 考试状态
     * @return 返回教师创建的未结束考试列表
     */
    @Select("SELECT * FROM exams WHERE creator_teacher_id = #{CreatorStaffId} AND status = #{Status} AND start_time > NOW()")
    @Results(id="Examlist4ResultMap", value={
            @Result(column="exam_id", property="examId", id=true),
            @Result(column="paper_id", property="paperId"),
            @Result(column="exam_name", property="examName"),
            @Result(column="creator_teacher_id", property="creatorTeacherId"),
            @Result(column="creation_date", property="creationDate"),
            @Result(column="start_time", property="startTime"),
            @Result(column="end_time", property="endTime"),
            @Result(column="status", property="status")
    })
    List<Exams> getUnfinishedTest(@Param("CreatorStaffId") String CreatorStaffId, @Param("Status")long status);

    /**
     * 创建考试
     *
     * @param requestExam 包含考试信息的对象
     * @return 返回创建成功的考试Id，如果创建失败，则返回-1
     */
    @Insert("INSERT INTO exams(exam_id,paper_id,exam_name,creator_teacher_id,creation_date,start_time,end_time,status)" +
            "values (#{examId},#{paperId},#{examName},#{creatorStaffId},NOW(),#{startTime},#{endTime},#{status})")
    int createTest(RequestExam requestExam);

    /**
     * 根据考试Id和学生Id查询学生是否存在于考试中
     *
     * @param examId 考试Id，用于指定具体的考试
     * @param studentId 学生Id，用于指定具体的学生
     * @return 返回查询到的学生人数，0表示学生未参加该考试，非0表示学生已参加该考试
     */
    @Select("SELECT count(*) " +
            "FROM exam_student_association " +
            "WHERE exam_id = #{examId} AND student_id = #{studentId}")
    int findStudentInExam(long examId, String studentId);

    /**
     * 根据教师用户名获取教师信息
     *
     * @param username 教师的用户名，用于查询教师信息
     * @return 返回Teachers对象，包含查询到的教师信息如果无相关信息，则返回null
     */
    @Select("select * " +
            "from teachers " +
            "where teacher_id=#{username}")
    Teachers getInfoByTeacher(String username);


    /**
     * 根据班级Id获取该班级所有学生的Id列表
     *
     * @param classId 班级Id，用于查询对应班级的学生
     * @return 包含学生Id的列表，每个学生Id都是一个字符串
     */
    @Select("select student_id " +
            "from student_compositions " +
            "where class_id=#{classId}")
    List<String>getStudentsByClassId(long classId);

    /**
     * 获取最大考试Id
     *
     * @return 返回最大考试Id，如果无相关信息，则返回0
     */
    @Select("select COALESCE(MAX(exams.exam_id), 0) from exams")
    Long getMaxExamId();

    /**
     * 添加考试学生
     *
     * @param examId 考试Id，用于指定具体的考试
     * @param studentId 学生Id，用于指定具体的学生
     * @return 返回添加成功的学生人数，如果添加失败，则返回-1
     */
    @Insert("INSERT INTO exam_student_association(exam_id,student_id) " +
            "VALUES (#{examId},#{studentId})")
    int insertTestStudents(long examId, String studentId);

//    /**
//     * 批量插入学生到考试
//     *
//     * @param examId    考试 ID
//     * @param studentIds 学生 ID 列表
//     * @return 插入成功的行数
//     */
//    @Insert("<script>" +
//            "INSERT INTO exam_student_association (exam_id, student_id) " +
//            "VALUES " +
//            "<foreach collection='studentIds' item='studentId' separator=','>" +
//            "(#{examId}, #{studentId})" +
//            "</foreach>" +
//            "ON DUPLICATE KEY UPDATE exam_id = VALUES(exam_id), student_id = VALUES(student_id)" +
//            "</script>")
//    int batchInsertTestStudents(long examId, List<String> studentIds);

    /**
     * 批量插入学生到考试
     *
     * @param examId    考试 ID
     * @param studentIds 学生 ID 列表
     * @return 插入成功的行数
     */
    @org.apache.ibatis.annotations.Insert("<script>" +
            "INSERT INTO exam_student_association (exam_id, student_id) " +
            "VALUES " +
            "<foreach collection='studentIds' item='studentId' separator=','>" +
            "(#{examId}, #{studentId})" +
            "</foreach>" +
            "ON DUPLICATE KEY UPDATE exam_id = VALUES(exam_id), student_id = VALUES(student_id)" +
            "</script>")
    int batchInsertTestStudents(long examId, List<String> studentIds);

    /**
     * 删除考试
     *
     * @param ExamId 考试Id，用于指定具体的考试
     * @return 返回删除成功的考试Id，如果删除失败，则返回-1
     */
    @Delete("DELETE FROM exams " +
            "WHERE exam_id = #{ExamId}")
    int deleteTest(long ExamId);

    /**
     * 发布考试
     *
     * @param ExamId 考试Id，用于指定具体的考试
     * @param Status 考试状态，用于指定发布状态
     * @return 返回发布成功的考试Id，如果发布失败，则返回-1
     */
    @Update("UPDATE exams SET status = #{Status} " +
            "WHERE exam_id = #{ExamId}")
    int publish(long ExamId,long Status);

    /**
     * 切换考试状态
     *
     * @param ExamId 考试Id，用于指定具体的考试
     * @return 返回切换成功的考试Id，如果切换失败，则返回-1
     */
    @Update("UPDATE exams " +
            "SET status = CASE WHEN status = 0 THEN 1 ELSE 0 END " +
            "WHERE exam_id = #{ExamId}")
    int toggleStatus(long ExamId);

    /**
     * 获取考试学生列表
     *
     * @param examId 考试Id，用于指定具体的考试
     * @return 返回包含学生信息的Map对象，键为学生Id，值为学生姓名，如果无相关信息，则返回null
     */
    @Select("SELECT a.student_id,b.name " +
            "FROM exam_student_association as a " +
            "JOIN students as b ON a.student_id = b.student_id " +
            "WHERE a.exam_id = #{examId}")
    @Results(value = {
            @Result( property = "studentId", column = "student_id"),
            @Result( property = "studentName", column = "name")
    })
    List<Map<String,String>>getInTestList(long examId);

    /**
     * 获取考试信息
     *
     * @param examId 考试Id，用于指定具体的考试
     * @return 返回Exams对象，包含查询到的考试信息，如果无相关信息，则返回null
     */
    @Select("SELECT SUM(diagnosis_score + prescription_score) as total_score " +
            "FROM student_answer_details " +
            "WHERE exam_id = #{examId} AND student_id = #{studentId}")
    int getStudentTotalScore(@Param("examId") long examId, @Param("studentId") String studentId);

    // 批量获取学生总分
    @Select("<script>" +
            "SELECT student_id, SUM(diagnosis_score + prescription_score) as total_score " +
            "FROM student_answer_details " +
            "WHERE exam_id = #{examId} AND student_id IN " +
            "<foreach item='id' collection='studentIds' open='(' separator=',' close=')'>" +
            "#{id}" +
            "</foreach> " +
            "GROUP BY student_id" +
            "</script>")
    List<Map<String, Object>> getBatchStudentTotalScores(@Param("examId") long examId, @Param("studentIds") List<String> studentIds);


    @Update("UPDATE exams " +
            "SET paper_id = #{paperId}, exam_name = #{examName}, start_time = #{startTime}, end_time = #{endTime}, status = #{status} " +
            "WHERE exam_id = #{examId}")
    int updateTest(RequestExam requestExam);

    @Delete("DELETE FROM exam_student_association WHERE exam_id = #{examId}")
    int deleteTestStudents(long examId);


    /**
     * 获取考试学生信息
     *
     * @param examId 考试Id，用于指定具体的考试
     * @param classId 班级Id，用于指定具体的班级
     * @return 返回ReturnStatistics对象列表，包含查询到的考试学生信息，如果无相关信息，则返回空列表
     */
    @Select("SELECT " +
            "c.class_id, " +
            "c.class_name, " +
            "b.student_id, " +
            "b.name " +
            "FROM exam_student_association as a " +
            "JOIN students as b ON a.student_id = b.student_id " +
            "JOIN student_compositions as d ON b.student_id = d.student_id " +
            "JOIN classes as c ON d.class_id = c.class_id " +
            "WHERE a.exam_id = #{examId} AND c.class_id = #{classId}")
    @Results(id="ReturnStatisticsResultMap", value={
            @Result(column="class_id", property="classId"),
            @Result(column="class_name", property="className"),
            @Result(column="student_id", property="studentId"),
            @Result(column="name", property="studentName")

    })
    List<ReturnStatistics> getStatistics(@Param("examId") long examId, @Param("classId") long classId);

//    @Select("SELECT " +
//            "b.student_id, " +
//            "b.name, " +
//            "SUM(diagnosis_score + prescription_score) as total_score " +
//            "FROM exam_student_association as a " +
//            "JOIN students as b ON a.student_id = b.student_id " +
//            "JOIN student_answer_details as c ON a.student_id = c.student_id " +
//            "WHERE a.exam_id =#{examId} " +
//    )
//    @Results(Id="ReturnStatisticsResultMap2", value={
//            @Result(column="student_id", property="studentId"),
//            @Result(column="name", property="studentName"),
//            @Result(column="total_score", property="score")
//    })
//    List<ReturnStatistics> getPersonalScore(@Param("examId") long examId);

    /**
     * 获取考试学生信息
     *
     * @param examId 考试Id，用于指定具体的考试
     * @return 返回ReturnStatistics对象列表，包含查询到的考试学生信息，如果无相关信息，则返回空列表
     */
    @Select("SELECT " +
            "sad.question_id AS questionId ," +
            "sad.question_type_id AS questionTypeId ," +
            "sad.diagnosis_answer AS myDiagnosis, " +  // 学生的诊断答案
            "sad.prescription_answer AS myPrescriptionAnswer, " +  // 学生的处方答案
            "sad.diagnosis_score AS myDiagnosisScore, " +  // 学生的诊断分数
            "sad.prescription_score AS myPrescriptionScore, " +  // 学生的处方分数
            "sad.teacher_comment AS myTeacherComment, " +  // 教师评论
            "qbank.stem AS questionStem, " +  // 问题题干
            "qbank.diagnosis_answer AS correctDiagnosisAnswer, " +  // 标准诊断答案
            "qbank.prescription_answer AS correctPrescriptionAnswer, " +  // 标准处方答案
            "qbank.diagnosis_score AS correctDiagnosisScore, " +  // 标准诊断分数
            "qbank.prescription_score AS correctPrescriptionScore " +  // 标准处方分数
            "FROM student_answer_details AS sad " +
            "JOIN question_bank AS qbank ON sad.question_type_id = qbank.question_type_id " +
            "AND sad.question_id = qbank.question_id " +
            "WHERE sad.student_id = #{userId} " +
            "AND sad.exam_id = #{examId}")
    public List<Map<String, Object>> getPersonalStatistics(String userId, long examId);

    /**
     * 根据教师Id获取该教师所教授的所有班级信息
     *
     * @param teacherId 教师Id，用于查询特定教师所教授的班级
     * @return 包含Classes对象的列表，每个对象代表一个班级的信息
     */
    @Select("SELECT " +
            "c.class_id, " +
            "c.class_name, " +
            "c.teacher_id, " +
            "c.semester ," +
            "c.subject, " +
            "t.name "+
            "FROM classes as c " +
            "JOIN teachers as t on c.teacher_id=t.teacher_id " +
            "WHERE c.teacher_id = #{teacherId}")
    @Results(id="ClassResultMap", value={
            @Result(column="class_id", property="classId"),
            @Result(column="class_name", property="className"),
            @Result(column="teacher_id", property="teacherId"),
            @Result(column="semester", property="semester"),
            @Result(column="subject", property="subject"),
            @Result(column="name", property="teacherName")
    })
    public List<Classes> getClasses(String teacherId);

    /**
     * 根据教师Id获取该教师所教授的所有学生信息
     *
     * @param teacherId 教师Id，用于查询特定教师所教授的班级
     * @return 包含Students对象的列表，每个对象代表一个学生的信息
     */
    @Select("SELECT DISTINCT " +
            "a.student_id, " +
            "a.name, " +
            "a.birth_date, " +
            "a.gender, " +
            "a.password, " +
            "a.major_id, " +
            "a.enrollment_year, " +
            "a.avatar_path, " +
            "a.contact, " +
            "m.major_name " +
            "FROM students as a " +
            "JOIN student_compositions as b ON a.student_id = b.student_id " +
            "JOIN classes as c ON b.class_id = c.class_id " +
            "JOIN majors as m ON a.major_id = m.major_id " +
            "WHERE c.teacher_id = #{teacherId}")
    @Results(id="StudentResultMap", value={
            @Result(column="student_id", property="studentId"),
            @Result(column="name", property="name"),
            @Result(column="birth_date", property="birthDate"),
            @Result(column="gender", property="gender"),
            @Result(column="password", property="password"),
            @Result(column="major_id", property="majorId"),
            @Result(column="enrollment_year", property="enrollmentYear"),
            @Result(column="avatar_path", property="avatarPath"),
            @Result(column="contact", property="contact"),
            @Result(column="major_name", property="majorName")
    })
    public List<Students> getStudents(String teacherId);


    @Update("UPDATE  student_answer_details " +
            "SET teacher_comment=#{comment} " +
            "WHERE student_id=#{studentId} " +
            "AND exam_id=#{examId} " +
            "AND question_id=#{questionId} " +
            "AND question_type_id=#{questionTypeId}")
    int comment(long examId, String studentId, long questionId, long questionTypeId, String comment);

    @Select("SELECT comment FROM student_answer_details " +
            "WHERE exam_id=#{examId} " +
            "AND student_id=#{studentId} " +
            "AND question_id=#{questionId} " +
            "AND question_type_id=#{questionTypeId}")
    String getComment(long examId, String studentId, long questionId, long questionTypeId);

    @Update("UPDATE  student_answer_details " +
            "SET diagnosis_score=#{diagnosisScore}  , " +
            "prescription_score=#{prescriptionScore}  " +
            "WHERE student_id=#{studentId} " +
            "AND exam_id=#{examId} " +
            "AND question_id=#{questionId} " +
            "AND question_type_id=#{questionTypeId}")
    int changeScore(long examId, String studentId, long questionId, long questionTypeId, long diagnosisScore, long prescriptionScore);
}
