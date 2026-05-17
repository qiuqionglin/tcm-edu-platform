package org.clzql.spring_admin.dto;

import java.util.List;

import org.clzql.spring_admin.entity.QuestionBank;
import org.clzql.spring_admin.mapper.QuestionBankMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

/**
 * 试题库数据访问对象，用于操作试题库
 */
@Repository
public class QuestionbankDao {

    @Autowired
    private QuestionBankMapper questionBankMapper;

    /**
     * 插入一条新的试题记录
     *
     * @param questionbank 试题对象
     * @return 影响的行数
     */
    public int insertQuestionBank(QuestionBank questionbank) {
        return questionBankMapper.insertQuestionbank(questionbank);
    }

    public int updateQuestionBank(QuestionBank questionbank) {
        return questionBankMapper.updateQuestionbank(questionbank);
    }

    /**
     * 根据ID获取试题记录
     *
     * @param id 试题ID
     * @return 试题对象
     */
    public QuestionBank getQuestionBankById(questionBankPk id) {
        return questionBankMapper.getQuestionbankById(id);
    }

    /**
     * 获取指定题型的最大试题ID
     *
     * @param questionTypeId 题型ID
     * @return 最大试题ID
     */
    public long getMaxQuestionID(long questionTypeId) {
        return questionBankMapper.getMaxQuestionId(questionTypeId);
    }

    /**
     * 获取指定题型和试题ID的分数
     *
     * @param questionTypeId 题型ID
     * @param questionId 试题ID
     * @return 分数
     */
    public long getScore(long questionTypeId, long questionId) {
        return questionBankMapper.getScore(questionTypeId, questionId);
    }

    public long getDiagnosisScore(long questionTypeId, long questionId) {
        return questionBankMapper.getDiagnosisScore(questionTypeId, questionId);
    }

    public long getPrescriptionScore(long questionTypeId, long questionId) {
        return questionBankMapper.getPrescriptionScore(questionTypeId, questionId);
    }

    /**
     * 获取所有试题记录
     *
     * @return 试题列表
     */
    public List<QuestionBank> getAllQuestions() {
        return questionBankMapper.getAllQuestions();
    }

    /**
     * 获取指定题型的所有试题记录
     *
     * @param questionTypeId 题型ID
     * @return 试题列表
     */
    public List<QuestionBank> getAllQuestionsByQuestionType(long questionTypeId) {
        return questionBankMapper.getAllQuestionsByQuestionType(questionTypeId);
    }

    /**
     * 更改试题的使用状态
     *
     * @param questionTypeID 题型ID
     * @param questionID 试题ID
     * @return 操作结果
     */
    public Result changeUseState(long questionTypeID, long questionID) {
        int affectedRows = questionBankMapper.changeUseState(questionTypeID, questionID);
        if (affectedRows > 0) {
            return Result.success("状态更新成功");
        } else {
            return Result.error("状态更新失败");
        }
    }

    /**
     * 删除指定题型和试题ID的试题记录
     *
     * @param questionTypeID 题型ID
     * @param questionID 试题ID
     * @return 影响的行数
     */
    public int deleteQuestion(long questionTypeID, long questionID) {
        return questionBankMapper.deleteQuestion(questionTypeID, questionID);
    }

    /**
     * 增加指定题型的试题数量
     *
     * @param questionTypeID 题型ID
     * @return 操作结果
     */
    public Integer addQuestionCount(long questionTypeID) {
        Integer result = questionBankMapper.addQuestionCount(questionTypeID);
        if (result == null) {
            // 处理 null 情况，例如返回 0 或抛出异常
            return 0; // 或者抛出自定义异常
        }
        return result;
    }

    /**
     * 减少指定题型的试题数量
     *
     * @param questionTypeID 题型ID
     * @return 操作结果
     */
    public Integer subQuestionCount(long questionTypeID) {
        Integer result = questionBankMapper.subQuestionCount(questionTypeID);
        if (result == null) {
            // 处理 null 情况，例如返回 0 或抛出异常
            return 0; // 或者抛出自定义异常
        }
        return result;
    }
}
