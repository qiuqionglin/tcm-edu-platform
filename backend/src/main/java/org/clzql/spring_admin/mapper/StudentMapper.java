package org.clzql.spring_admin.mapper;

import org.apache.ibatis.annotations.*;
import org.apache.ibatis.annotations.Result;
import org.clzql.spring_admin.dto.Answer;
import org.clzql.spring_admin.dto.QuestionbankDao;
import org.clzql.spring_admin.dto.ReturnWoringSet;
import org.clzql.spring_admin.dto.StudentFeedback;
import org.clzql.spring_admin.entity.*;

import java.util.List;
import java.util.Map;

@Mapper
public interface StudentMapper {
    @Insert("INSERT IGNORE INTO exam_analysis(user_id,exam_id,comment,student_total_score,right_total_score) VALUES(#{userId},#{examId},#{comment},#{studentTotalScore},#{rightTotalScore})")
     int  insertComment(String userId,long examId,String comment,int studentTotalScore,int rightTotalScore);

    @Insert({
            "<script>",
            "INSERT IGNORE INTO mastery_of_question_bank(user_id, exam_id, question_type_name, percent) VALUES",
            "<foreach collection='masteryOfQuestionBank' item='item' separator=','>",
            "(#{userId}, #{examId}, #{item.questionTypeName}, #{item.percent})",
            "</foreach>",
            "</script>"
    })
    int insertMasteryOfQuestionBank(@Param("userId") String userId, @Param("examId") long examId, @Param("masteryOfQuestionBank") List<StudentFeedback.QuestionBank> masteryOfQuestionBank);

    @Select("SELECT question_type_name,percent from mastery_of_question_bank where exam_id = #{examId} and user_id = #{userId}" )
    @Results(value = {
            @Result(column = "question_type_name", property = "questionTypeName"),
            @Result(column = "percent", property = "percent")
    })
    List<Map<String, Object>> getMasteryOfQuestionBank(String userId,long examId);

    @Select("SELECT  comment,student_total_score,right_total_score from exam_analysis  where user_id = #{userId} and exam_id = #{examId}")
    @Results(value = {
            @Result(column = "comment", property = "comment"),
            @Result(column = "student_total_score", property = "studentTotalScore"),
            @Result(column = "right_total_score", property = "rightTotalScore")
    })
    Map<String,Object>  findComment(String userId,long  examId);

    @Select("SELECT SUM(sad.diagnosis_score + sad.prescription_score) AS studentTotalScore, " +
            "SUM(qb.diagnosis_score + qb.prescription_score) AS rightTotalScore " +
            "FROM student_answer_details sad " +
            "JOIN question_bank qb ON sad.question_type_id = qb.question_type_id " +
            "AND sad.question_id = qb.question_id " +
            "WHERE sad.student_id = #{userId} AND sad.exam_id = #{examId}")
    Map<String, Object> getTwoScore(String userId, long examId);

    @Select("SELECT qb.stem AS question_detail, qt.question_type_name, " +
            "sta.diagnosis_answer AS studentDiagnosisAnswer, sta.prescription_answer AS studentPrescriptionAnswer, " +
            "sta.diagnosis_score AS studentDiagnosisScore, sta.prescription_score AS studentPrescriptionScore, " +
            "qb.diagnosis_answer AS rightDiagnosisAnswer, qb.prescription_answer AS rightPrescriptionAnswer, " +
            "qb.diagnosis_score AS rightDiagnosisScore, qb.prescription_score AS rightPrescriptionScore " +
            "FROM student_answer_details sta " +
            "JOIN question_bank qb ON sta.question_type_id = qb.question_type_id AND sta.question_id = qb.question_id " +  // 连接question_bank表
            "JOIN question_types qt ON qt.question_type_id = sta.question_type_id " +
            "WHERE sta.student_id = #{userId} AND sta.exam_id = #{examId}")
    List<Map<String, Object>> getComment(String userId, long examId);

    @Update("update student_training_status " +
            "set diagnosis_answer=#{diagnosisAnswer}, " +
            "prescription_answer=#{prescriptionAnswer}, " +
            "diagnosis_score=#{diagnosisScore}, " +
            "prescription_score=#{prescriptionScore} " +
            "where student_id = #{studentId} " +
            "and question_type_id = #{questionTypeId} " +
            "and question_id = #{questionId}")
    int updateTrainingRecord(
            @Param("studentId") String studentId,
            @Param("questionTypeId") long questionTypeId,
            @Param("questionId") long questionId,
            @Param("diagnosisAnswer") String diagnosisAnswer,
            @Param("prescriptionAnswer") String prescriptionAnswer,
            @Param("diagnosisScore") int diagnosisScore,
            @Param("prescriptionScore") int prescriptionScore
    );

    @Select("select count(*) from student_training_status where student_id = #{userId} and question_id = #{questionId} and question_type_id = #{questionTypeId}")
    int isSubmitted(@Param("userId") String userId, @Param("questionId") int questionId, @Param("questionTypeId") int questionTypeId);

    @Select("select stem as question_description, question_type_id, question_id,diagnosis_answer,prescription_answer, diagnosis_score,prescription_score from question_bank where question_id = #{questionId} and question_type_id = #{questionTypeId}")
    Map<String, Object> getQuestionNew(@Param("questionTypeId") int questionTypeId, @Param("questionId") int questionId);

    /*
    获取考试列表
     */
    @Select("select el.exam_id,exam_name,el.start_time,el.end_time,is_exam  from exams el join exam_student_association es on el.exam_id = es.exam_id where student_id = #{userId} AND status=1 ORDER BY el.exam_id  DESC ")
    @Results(value = {
            @Result(column = "exam_id", property = "examId"),
            @Result(column = "exam_name", property = "examName"),
            @Result(column = "start_time", property = "startTime"),
            @Result(column = "end_time", property = "endTime"),
            @Result(column = "is_exam", property = "isExam")
    })
    List<Map<String, Object>> getExamList(String userId);

    /*
    获取已完成的考试部分信息
     */
    @Select("SELECT  exam_name, exam_student_association.start_time as start_time, exam_student_association.end_time as end_time,e.start_time as startTime,e.end_time as endTime, is_exam " +
            " FROM exam_student_association join clzql.exams e on exam_student_association.exam_id = e.exam_id " +
            "WHERE e.exam_id=#{examId} AND exam_student_association.student_id=#{userId} ")
    @Results(value = {
            @Result(column = "exam_name", property = "name"),
            @Result(column = "start_time", property = "receivedTime"),
            @Result(column = "end_time", property = "submittedTime"),
            @Result(column = "is_exam", property = "isExam"),
            @Result(column = "startTime", property = "startTime"),
            @Result(column = "endTime", property = "endTime")
    })
    Map<String,Object> getCompletedDetails(String userId,long examId);

    /*
    获取考试分数
     */
    @Select("SELECT sum(diagnosis_score+prescription_score)score FROM student_answer_details WHERE exam_id = #{examId} AND student_id = #{userId}")
    Long getScore(String userId,long examId);

    /*
    获取未完成的考试部分信息
     */
    @Select("SELECT  exams.exam_name, exams.start_time, exams.end_time,papers.total_score as total_score " +
            " FROM exam_student_association join clzql.exams  on exam_student_association.exam_id = exams.exam_id  join clzql.papers on clzql.exams.paper_id = clzql.papers.paper_id " +
            "WHERE exams.exam_id=#{examId} AND exam_student_association.student_id=#{userId} AND exam_student_association.is_exam=0 AND exams.end_time > now()")
    @Results(value = {
            @Result(column = "exam_name", property = "name"),
            @Result(column = "start_time", property = "startTime"),
            @Result(column = "end_time", property = "endTime"),
            @Result(column = "total_score", property = "score")
    })
    Map<String,Object> getIncompletedDetails(String userId,long examId);

    /*
   多表考试信息
   */
    @Select("SELECT qb.question_id, qb.question_type_id, qb.stem, qb.diagnosis_answer, qb.prescription_answer, qb.score " +
            "FROM question_bank AS qb " +
            "JOIN questions AS q ON qb.question_id = q.question_id  AND qb.question_type_id = q.question_type_id " +
            "WHERE q.paper_id = #{paperId}")
    @Results(value = {
            @Result(column = "question_id", property = "questionId"),
            @Result(column = "question_type_id", property = "questionTypeId"),
            @Result(column = "stem", property = "stem"),
            @Result(column = "diagnosis_answer", property = "diagnosisAnswer"),
            @Result(column = "prescription_answer", property = "prescriptionAnswer"),
            @Result(column = "score", property = "score")
    })
    List<Map<String, Object>> getExamInfo(long paperId);

    /*
    获取考试名字
     */
    @Select("SELECT exam_name from clzql.exams where exam_id = #{examId}")
    String getExamName(long examId);

    /*
    获取paperId
     */
    @Select("SELECT paper_id from clzql.exams where exam_id = #{examId}")
    long getPaperId(long examId);

    /*
    获取试卷总分
     */
    @Select("select total_score from papers where  paper_id=#{paperId}")
    @Results(value = {
        @Result(column = "total_score", property = "totalScore")
    })
    long  getTotalScore(long paperId);

    // 用于映射 `questionbank` 中的 Questionbank 对象
    @Select("SELECT " +
            "question_bank.question_id, question_bank.question_type_id, question_bank.stem, " +
            "question_bank.diagnosis_answer, question_bank.prescription_answer, " +
            "question_bank.diagnosis_score, question_bank.prescription_score, " +
            "question_bank.score, question_bank.is_enabled " +
            "FROM question_bank " +
            "WHERE question_bank.question_id = #{questionId} " +
            "AND question_bank.question_type_id = #{questionTypeId}")
    @Results({
            @Result(property = "Id.questionId", column = "question_id"),
            @Result(property = "Id.questionTypeId", column = "question_type_id"),
            @Result(property = "stem", column = "stem"),
            @Result(property = "diagnosisAnswer", column = "diagnosis_answer"),
            @Result(property = "prescriptionAnswer", column = "prescription_answer"),
            @Result(property = "diagnosisScore", column = "diagnosis_score"),
            @Result(property = "prescriptionScore", column = "prescription_score"),
            @Result(property = "score", column = "score"),
            @Result(property = "isEnabled", column = "is_enabled")
    })
    List<QuestionbankDao> selectQuestionbankByQuestionId(Integer questionId, Integer questionTypeId);

    /*
    插入考试学生的答案
     */
    @Insert("INSERT INTO student_answer_details " +
            "(question_id, question_type_id, diagnosis_answer, prescription_answer,  exam_id, student_id) " +
            "VALUES " +
            "(#{questionId}, #{questionTypeId}, #{diagnosisAnswer}, #{prescriptionAnswer},  #{examId}, #{studentId})")
    int insertAnswer(long questionId, long questionTypeId, String diagnosisAnswer, String prescriptionAnswer,  long examId, String studentId);

    /*
    获取考试后更新exam_student
     */
    @Update("UPDATE exam_student_association " +
            "SET start_time = #{startTime}, end_time = #{endTime}, is_exam = 1 " +
            "WHERE exam_id = #{examId} AND student_id = #{studentId}")
    int updateExamStudentAssociation(String startTime,
                                     String endTime,
                                     long examId,
                                     String studentId);

    /*
    查看考试结果
     */
    @Select("SELECT " +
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
    List<Map<String, Object>> getExamResult(String userId, long examId);

    /*
    获得考试总分
     */
    @Select("SELECT SUM(prescription_score+diagnosis_score) AS total_score " +
            "FROM student_answer_details where student_id=#{userId} and exam_id=#{examId}")
    long getExamScore(long examId,String userId);

    /*
    获取试卷名字
     */
    @Select("SELECT exam_name FROM exams WHERE exam_id = #{examId}")
    String getExamNameById(long examId);

    /*
    获取题库
     */
    @Select("select * from question_types where is_enabled = 1")
    List<QuestionTypes> getQuestionBank();

    /*
    获取题库题目信息
     */
    @Select("select question_id,stem,diagnosis_answer,prescription_answer,diagnosis_score,prescription_score,score from question_bank where question_type_id = #{questionTypeId} AND question_id=#{questionId} AND is_enabled=1")
    @Results({
            @Result(property = "questionId", column = "question_id"),
            @Result(property = "questionTypeId", column = "question_type_id"),
            @Result(property = "stem", column = "stem"),
            @Result(property = "diagnosisAnswer", column = "diagnosis_answer"),
            @Result(property = "prescriptionAnswer", column = "prescription_answer"),
            @Result(property = "diagnosisScore", column ="diagnosis_score"),
            @Result(property = "prescriptionScore", column = "prescription_score"),
            @Result(property = "score", column = "score")
    })
    Map<String,Object> getQuestionBankInfo(long questionTypeId,long questionId);

    /*
    获取完成信息
     */
    @Select("select count(*) from student_training_status where student_id = #{userId} AND question_type_id = #{questionTypeId}")
    int getQuestionFinishCount(String userId,long questionTypeId);


    //获取题库信息
    @Select("<script>" +
            "SELECT qb.question_id, qb.stem, qb.diagnosis_answer, qb.prescription_answer, qb.diagnosis_score, qb.prescription_score, qb.score, " +
            "       (SELECT IFNULL(st.diagnosis_score, -1) " +
            "        FROM student_training_status st " +
            "        WHERE st.student_id = #{userId} AND st.question_id = qb.question_id AND st.question_type_id = qb.question_type_id AND st.diagnosis_score IS NOT NULL) AS student_diagnosis_score, " +
            "       (SELECT IFNULL(st.prescription_score, -1) " +
            "        FROM student_training_status st " +
            "        WHERE st.student_id = #{userId} AND st.question_id = qb.question_id AND st.question_type_id = qb.question_type_id AND st.prescription_score IS NOT NULL) AS student_prescription_score, " +
            "       (SELECT IFNULL(st.diagnosis_answer, ' ') " +
            "        FROM student_training_status st " +
            "        WHERE  st.student_id = #{userId} AND st.question_id = qb.question_id AND st.question_type_id = qb.question_type_id AND st.diagnosis_score IS NOT NULL ) AS student_diagnosis_answer, " +
            "       (SELECT IFNULL(st.prescription_answer, ' ') " +
            "        FROM student_training_status st " +
            "        WHERE st.student_id = #{userId} AND st.question_id = qb.question_id AND st.question_type_id = qb.question_type_id AND st.prescription_score IS NOT NULL ) AS student_prescription_answer " +
            "FROM question_bank qb " +
            "WHERE qb.question_type_id = #{questionTypeId} " +
            "AND qb.question_id IN " +
            "<foreach item='id' collection='questionIds' open='(' separator=',' close=')'>" +
            "#{id}" +
            "</foreach> " +
            "AND qb.is_enabled = 1" +
            "</script>")
    @Results({
            @Result(property = "questionId", column = "question_id"),
            @Result(property = "stem", column = "stem"),
            @Result(property = "diagnosisAnswer", column = "diagnosis_answer"),
            @Result(property = "prescriptionAnswer", column = "prescription_answer"),
            @Result(property = "diagnosisScore", column = "diagnosis_score"),
            @Result(property = "prescriptionScore", column = "prescription_score"),
            @Result(property = "score", column = "score"),
            @Result(property = "studentDiagnosisScore", column = "student_diagnosis_score"),
            @Result(property = "studentPrescriptionScore", column = "student_prescription_score"),
            @Result(property = "diagnosisAns", column = "student_diagnosis_answer"),
            @Result(property = "prescriptionAns", column = "student_prescription_answer")
    })
    List<Map<String, Object>> getBatchQuestionBankInfo(@Param("userId") String userId,@Param("questionTypeId") long questionTypeId, @Param("questionIds") List<Integer> questionIds);

    /*
    获取题目的信息
     */
    @Select("select * from question_bank where question_type_id = #{questionTypeId} and question_id = #{questionId} AND is_enabled=1")
    @Results(id = "QuestionbankResultMap", value = {
            @Result(column = "question_id", property = "Id.questionId", id = true),
            @Result(column = "question_type_id", property = "Id.questionTypeId", id = true),
            @Result(column = "stem", property = "stem"),
            @Result(column = "diagnosis_answer", property = "diagnosisAnswer"),
            @Result(column = "prescription_answer", property = "prescriptionAnswer"),
            @Result(column = "diagnosis_score", property = "diagnosisScore"),
            @Result(column = "prescription_score", property = "prescriptionScore"),
            @Result(column = "score", property = "score"),
            @Result(column = "is_enabled", property = "isEnabled")
    })
    QuestionBank  getQuestion(int questionTypeId, int questionId);

    /*
    添加答题记录
     */
    @Insert("INSERT INTO student_training_status (student_id, question_type_id, question_id, diagnosis_answer, prescription_answer, is_included_in_wrong_set,diagnosis_score, prescription_score) " +
            "VALUES (#{userId}, #{questionTypeId}, #{questionId}, #{diagnosisAnswer}, #{prescriptionAnswer}, #{isIncludedInWrongSet}, #{diagnosisScore}, #{prescriptionScore})")
    int addTrainingRecord(@Param("userId") String userId,
                          @Param("questionTypeId") long questionTypeId,
                          @Param("questionId") long questionId,
                          @Param("diagnosisAnswer") String diagnosisAnswer,
                          @Param("prescriptionAnswer") String prescriptionAnswer,
                          @Param("isIncludedInWrongSet") int isIncludedInWrongSet,
                          @Param("diagnosisScore") int diagnosisScore,
                          @Param("prescriptionScore") int prescriptionScore);

    @Update({
            "UPDATE student_training_status",
            "SET ",
            "    is_included_in_wrong_set = 1",
            "WHERE student_id = #{studentId}",
            "  AND question_type_id = #{questionTypeId}",
            "  AND question_id = #{questionId}"
    })
    int updateTrainingRecordWithStudentId(String studentId, long questionTypeId, long questionId);

    @Insert("INSERT INTO student_answer_details (student_id, exam_id, question_type_id, question_id, diagnosis_answer, prescription_answer, diagnosis_score, prescription_score) " +
            "VALUES (#{userId}, #{examId}, #{questionTypeId}, #{questionId}, #{diagnosisAnswer}, #{prescriptionAnswer}, #{diagnosisAnswerScore}, #{prescriptionAnswerScore})")
    int insertStudentAnswerDetails(String userId, long examId, int questionTypeId, int questionId, String diagnosisAnswer, String prescriptionAnswer, int diagnosisAnswerScore, int prescriptionAnswerScore);

    @Select("SELECT " +
            "question_bank.question_id AS questionId, " +
            "question_bank.question_type_id AS questionTypeId, " +
            "question_bank.stem AS stem, " +
            "question_bank.diagnosis_answer AS rightdiagnosisAnswer, " +
            "question_bank.prescription_answer AS rightprescriptionAnswer, " +
            "question_bank.diagnosis_score AS rightdiagnosisScore, " +
            "question_bank.prescription_score AS rightprescriptionScore, " +
            "student_training_status.diagnosis_answer AS diagnosisAnswer, " +
            "student_training_status.prescription_answer AS prescriptionAnswer, " +
            "student_training_status.diagnosis_score AS diagnosisScore, " +
            "student_training_status.prescription_score AS prescriptionScore " +
            "FROM student_training_status " +
            "JOIN question_bank ON question_bank.question_type_id = student_training_status.question_type_id " +
            "AND question_bank.question_id = student_training_status.question_id " +
            "WHERE student_training_status.is_included_in_wrong_set ='1' AND student_training_status.student_id = #{userId} " +

            "UNION " +

            "SELECT " +
            "s.question_type_id AS questionTypeId, " +
            "s.question_id AS questionId, " +
            "q.stem AS stem, " +
            "q.diagnosis_answer AS rightDiagnosisAnswer, " +
            "q.prescription_answer AS rightPrescriptionAnswer, " +
            "q.diagnosis_score AS rightDiagnosisScore, " +
            "q.prescription_score AS rightPrescriptionScore, " +
            "s.diagnosis_answer AS diagnosisAnswer, " +
            "s.prescription_answer AS prescriptionAnswer, " +
            "s.diagnosis_score AS diagnosisScore, " +
            "s.prescription_score AS prescriptionScore " +
            "FROM student_answer_details s " +
            "JOIN question_bank q ON s.question_type_id = q.question_type_id " +
            "AND s.question_id = q.question_id " +
            "WHERE s.student_id = #{userId} " +
            "AND (s.diagnosis_score < q.diagnosis_score OR s.prescription_score < q.prescription_score)"
    )
    @Results(value = {
            @Result(column = "questionId", property = "questionId"),
            @Result(column = "questionTypeId", property = "questionTypeId"),
            @Result(column = "stem", property = "stem"),
            @Result(column = "rightDiagnosisAnswer", property = "rightDiagnosisAnswer"),
            @Result(column = "rightPrescriptionAnswer", property = "rightPrescriptionAnswer"),
            @Result(column = "rightDiagnosisScore", property = "rightDiagnosisScore"),
            @Result(column = "rightPrescriptionScore", property = "rightPrescriptionScore"),
            @Result(column = "diagnosisAnswer", property = "diagnosisAnswer"),
            @Result(column = "prescriptionAnswer", property = "prescriptionAnswer"),
            @Result(column = "diagnosisScore", property = "diagnosisScore"),
            @Result(column = "prescriptionScore", property = "prescriptionScore")
    })
    List<ReturnWoringSet> getWrongSet(String userId);

    /*
    获取学生信息
     */
    @Select("SELECT * FROM students WHERE students.student_id = #{userId} ")
    org.clzql.spring_admin.entity.Students getInfoByStudent(String userId);

    @Insert("<script>" +
            "INSERT IGNORE INTO student_answer_details (student_id, exam_id, question_type_id, question_id, diagnosis_answer, prescription_answer, diagnosis_score, prescription_score) " +
            "VALUES " +
            "<foreach collection='answerList' item='answer' separator=','> " +
            " (#{userId}, #{examId}, #{answer.questionTypeId}, #{answer.questionId}, #{answer.diagnosisAnswer}, #{answer.prescriptionAnswer}, #{answer.diagnosisAnswerScore}, #{answer.prescriptionAnswerScore})" +
            "</foreach> " +
            "</script>")
    int batchInsertStudentAnswerDetails(@Param("userId") String userId,
                                        @Param("examId") long examId,
                                        @Param("answerList") List<Answer> answerList);

    @Select("<script>" +
            "SELECT * FROM student_answer_details " +
            "WHERE student_id = #{userId} AND exam_id = #{examId} " +
            "<foreach collection='answerList' item='answer' open='AND (' close=')' separator='OR'> " +
            "question_type_id = #{answer.questionTypeId} AND question_id = #{answer.questionId}" +
            "</foreach> " +
            "</script>")
    List<Answer> getExistingAnswers(@Param("userId") String userId,
                                    @Param("examId") long examId,
                                    @Param("answerList") List<Answer> answerList);

    @Insert({
            "INSERT INTO student_training_status (student_id, question_type_id, question_id, diagnosis_answer, prescription_answer,is_included_in_wrong_set,diagnosis_score,prescription_score)"+
                    "VALUES (#{studentId}, #{questionTypeId}, #{questionId}, #{diagnosisAnswer}, #{prescriptionAnswer},0,#{diagnosisScore},#{prescriptionScore})"
    })
    @Results(value = {
            @Result(column = "student_id", property = "studentId"),
            @Result(column = "question_type_id", property = "questionTypeId"),
            @Result(column = "question_id", property = "questionId"),
            @Result(column = "diagnosis_answer", property = "diagnosisAnswer"),
            @Result(column = "prescription_answer", property = "prescriptionAnswer"),
            @Result(column = "is_included_in_wrong_set", property= "isIncludedInWrongSet")
    }
    )
    int  submitTrainingRecord(String studentId,long questionTypeId,long questionId,String diagnosisAnswer,String prescriptionAnswer,int diagnosisScore,int prescriptionScore);

    @Select("SELECT question_id FROM question_bank WHERE question_type_id = #{questionTypeId} AND is_enabled=1")
    List<Integer> getQuestionId(int questionTypeId);

    @Select("SELECT diagnosis_answer,prescription_answer FROM student_training_status WHERE student_id = #{userId} AND question_type_id = #{questionTypeId} AND question_id=#{questionId}")
    Map<String, Object> checkFinish(String userId, int questionTypeId, Object questionId);

    // 优化后的 SQL 查询
    @Select("<script>" +
            "SELECT qb.question_id " +
            "FROM question_bank qb " +
            "LEFT JOIN student_training_status sts " +
            "ON qb.question_id = sts.question_id " +
            "AND qb.question_type_id = sts.question_type_id " +
            "AND sts.student_id = #{userId} " +
            "WHERE qb.question_type_id = #{questionTypeId} " +
            "AND qb.is_enabled = 1 " +
            "AND sts.question_id IS NULL" +
            "</script>")
    List<Integer> getQuestionIdNotFinished(@Param("userId") String userId, @Param("questionTypeId") long questionTypeId);

    @Select("<script>" +
            "SELECT question_type_id, COUNT(question_id) AS finished_count " +
            "FROM student_training_status " +
            "WHERE student_id = #{userId} " +
            "<if test='questionTypeIds != null and questionTypeIds.size() > 0'> " +
            "AND question_type_id IN " +
            "<foreach item='id' collection='questionTypeIds' open='(' separator=',' close=')'>" +
            "#{id}" +
            "</foreach> " +
            "</if> " +
            "GROUP BY question_type_id" +
            "</script>")
    List<Map<String, Object>> getQuestionFinishCounts(@Param("userId") String userId, @Param("questionTypeIds") List<Long> questionTypeIds);

    @Select({
            "<script>",
            "SELECT ",
            "qb.question_id, ",
            "qb.question_type_id, ",
            "qb.stem AS question_description, ",
            "qb.diagnosis_answer, ",
            "qb.prescription_answer, ",
            "qb.diagnosis_score, ",
            "qb.prescription_score, ",
            "a.diagnosisAnswer AS studentDiagnosisAnswer, ",
            "a.prescriptionAnswer AS studentPrescriptionAnswer ",
            "FROM question_bank qb ",
            "LEFT JOIN (",
            "    <foreach item='answer' index='index' collection='answerList' separator=' UNION ALL '>",
            "        SELECT #{answer.questionId} AS questionId, #{answer.questionTypeId} AS questionTypeId, #{answer.diagnosisAnswer} AS diagnosisAnswer, #{answer.prescriptionAnswer} AS prescriptionAnswer",
            "    </foreach>",
            ") a ON qb.question_id = a.questionId AND qb.question_type_id = a.questionTypeId ",
            "WHERE (qb.question_id, qb.question_type_id) IN ",
            "(",
            "    <foreach item='answer' index='index' collection='answerList' separator=','>",
            "        (#{answer.questionId}, #{answer.questionTypeId}) ",
            "    </foreach>",
            ")",
            "</script>"
    })
    List<Map<String, Object>> getMessage(List<Answer> answerList);

    @Delete("DELETE from dialogues " +
            "WHERE (dialogues.account_type = #{userType} AND teacher_id = #{userId} AND dialogue_id = #{dialogueId}) " +
            "OR (dialogues.account_type = #{userType} AND student_id = #{userId} AND dialogue_id = #{dialogueId})")
    int deleteDialogues(String userId, Integer userType, Integer dialogueId);

    @Select("Select students.password from students where  student_id = #{userId}")
    String getStudentPassword(String userId);

    @Select("Select teachers.password from teachers where  teacher_id = #{userId}")
    String getTeacherPassword(String userId);

    @Update("UPDATE teachers set password = #{newPassword} where teacher_id = #{teacherId}")
    int changePasswordByTeacher(String teacherId, String newPassword);

    @Update("UPDATE students set password = #{newPassword} where student_id = #{studentId}")
    int changePasswordByStudent(String studentId, String newPassword);

    @Select("SELECT academic_staff.password from academic_staff where  account = #{adminId}")
    String getAdminPassword(String adminId);

    @Update("UPDATE academic_staff set password = #{newPassword} where account = #{adminId}")
    int changePasswordByAdmin(String adminId, String newPassword);


}
