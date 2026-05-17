package org.clzql.spring_admin.mapper;

import org.apache.ibatis.annotations.*;
import org.clzql.spring_admin.entity.QuestionBank;
import org.clzql.spring_admin.dto.questionBankPk;


import java.util.List;

@Mapper
public interface QuestionBankMapper {
    /**
     * 获取最大问题Id
     *
     * @param questionTypeId 问题类型Id，用于指定问题类型
     * @return 最大问题Id，如果不存在则返回-1
     */
    long getMaxQuestionId(long questionTypeId);

    /**
     * 根据问题类型Id和问题Id获取对应的问题
     *
     * @return 返回对应的问题对象
     */
    QuestionBank getQuestionbankById(questionBankPk Id);

    /**
     * 根据问题类型Id和问题Id获取对应的分数
     *
     * @param questionTypeId 问题类型Id，用于定位问题类型
     * @param questionId 问题Id，用于定位具体问题
     * @return 返回问题的分数
     */
    @Select("select score from question_bank where question_type_id = #{questionTypeId} AND question_id = #{questionId}")
    int getScore(long questionTypeId, long questionId);

    @Select("select diagnosis_score from question_bank where question_type_id = #{questionTypeId} AND question_id = #{questionId}")
    long getDiagnosisScore(long questionTypeId, long questionId);

    @Select("select prescription_score from question_bank where question_type_id = #{questionTypeId} AND question_id = #{questionId}")
    long getPrescriptionScore(long questionTypeId, long questionId);

    /**
    增删改查题库题目
     */
    int insertQuestionbank(QuestionBank questionbank);

    @Update("UPDATE question_bank " +
            "SET stem = #{stem}, " +
            "diagnosis_answer = #{diagnosisAnswer}, " +
            "prescription_answer = #{prescriptionAnswer}, " +
            "diagnosis_score = #{diagnosisScore}, " +
            "prescription_score = #{prescriptionScore}, " +
            "score = #{score}, " +
            "is_enabled = #{isEnabled} " +
            "WHERE question_type_id = #{id.questionTypeId} AND question_id = #{id.questionId} ")
    @Results(value = {
            @Result(column = "question_type_id", property = "id.questionTypeId"),
            @Result(column = "question_id", property = "id.questionId"),
            @Result(column = "stem", property = "stem"),
            @Result(column = "diagnosis_answer", property = "diagnosisAnswer"),
            @Result(column = "prescription_answer", property = "prescriptionAnswer"),
            @Result(column = "diagnosis_score", property = "diagnosisScore"),
            @Result(column = "prescription_score", property = "prescriptionScore"),
            @Result(column = "score", property = "score"),
            @Result(column = "is_enabled", property = "isEnabled")
    })
    int updateQuestionbank(QuestionBank questionbank);

    /**
     * 从题库中删除指定的问题
     *
     * @param questionTypeId 问题类型的Id，用于定位问题类型
     * @param questionId 问题的Id，用于定位具体的问题
     * @return 返回删除操作影响的行数，通常为1表示成功，0表示失败或未找到问题
     */
    @Delete("delete from question_bank where question_type_id = #{questionTypeId} AND question_id = #{questionId}")
    int deleteQuestion(long questionTypeId, long questionId);

    /**
     * 更新问题状态
     *
     * @param questionTypeId 问题类型的Id，用于定位问题类型
     * @param questionId 问题的Id，用于定位具体的问题
     * @return 返回更新操作影响的行数，通常为1表示成功，0表示失败或未找到问题
     */
    @Update("UPDATE question_bank " +
            "SET is_enabled = CASE " +
            "WHEN is_enabled = 1 THEN 0 " +
            "WHEN is_enabled = 0 THEN 1 " +
            "END " +
            "WHERE question_type_id = #{questionTypeId} AND question_id = #{questionId}")
    int changeUseState(long questionTypeId, long questionId);


//    @Select("SELECT " +
//            "a.question_type_id, " +
//            "b.question_type_name, " +
//            "a.question_id, " +
//            "a.stem, " +
//            "a.diagnosis_answer, " +
//            "a.prescription_answer, " +
//            "a.diagnosis_score, " +
//            "a.prescription_score, " +
//            "a.score, " +
//            "a.is_enabled " +
//            "FROM " +
//            "question_bank AS a " +
//            "JOIN " +
//            "question_types AS b ON a.question_type_id = b.question_type_id ")

    /**
     * 获取所有问题
     *
     * @return List<QuestionBank> 返回一个包含所有问题的列表如果题库为空，则返回空列表
     */
    List<QuestionBank> getAllQuestions();

//    @Select("SELECT " +
//            "a.question_type_id, " +
//            "b.question_type_name, " +
//            "a.question_id, " +
//            "a.stem, " +
//            "a.diagnosis_answer, " +
//            "a.prescription_answer, " +
//            "a.diagnosis_score, " +
//            "a.prescription_score, " +
//            "a.score, " +
//            "a.is_enabled " +
//            "FROM " +
//            "question_bank AS a " +
//            "JOIN " +
//            "question_types AS b ON a.question_type_id = b.question_type_id " +
//            "WHERE a.question_type_id = #{questionTypeId}")
    /**
     * 根据问题类型Id获取对应的所有问题
     *
     * @param questionTypeId 问题类型Id，用于定位问题类型
     * @return List<QuestionBank> 返回一个包含所有问题的列表，如果题库为空，则返回空列表
     */
    List<QuestionBank> getAllQuestionsByQuestionType(long questionTypeId);

    /**
     * 添加问题数量
     *
     * @param questionTypeId 问题类型Id，用于定位问题类型
     * @return 返回更新操作影响的行数，通常为1表示成功，0表示失败或未找到问题类型
     */
    @Select("UPDATE question_types " +
            "SET question_count = question_count + 1 " +
            "WHERE question_type_id = #{questionTypeId}")
    Integer addQuestionCount(long questionTypeId);

    /**
     * 减少问题数量
     *
     * @param questionTypeId 问题类型Id，用于定位问题类型
     * @return 返回更新操作影响的行数，通常为1表示成功，0表示失败或未找到问题类型
     */
    @Select("UPDATE question_types " +
            "SET question_count = question_count - 1 " +
            "WHERE question_type_id = #{questionTypeId}")
    Integer subQuestionCount(long questionTypeId);
}
