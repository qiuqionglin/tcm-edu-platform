package org.clzql.spring_admin.service.impl;

import org.clzql.spring_admin.RequestDto.RequestQuestionBank;
import org.clzql.spring_admin.dto.QuestionbankDao;

import org.clzql.spring_admin.dto.questionBankPk;
import org.clzql.spring_admin.dto.Result;
import org.clzql.spring_admin.entity.QuestionBank;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class QuestionBankService {

    @Autowired
    private QuestionbankDao questionBankDao;

    @Autowired
    private QuestionTypeService questionTypeService;

    /**
     * 获取所有问题
     *
     * 此方法用于从数据库中检索所有问题，并以列表形式返回
     * 它利用了QuestionBankDao接口中的getAllQuestions方法来实现这一功能
     *
     * @return List<QuestionBank> 包含所有问题的列表
     */
    public List<QuestionBank> getAllQuestions() {
        return questionBankDao.getAllQuestions();
    }

    /**
     * 根据问题类型名称获取问题
     *
     * 此方法用于根据问题类型名称检索问题，并返回一个包含所有问题的列表
     * 它利用了QuestionBankDao接口中的getAllQuestionsByQuestionType方法来实现这一功能
     *
     * @param questionTypeName 问题类型名称
     * @return List<QuestionBank> 包含所有问题列表
     */
    public List<QuestionBank> getQuestionByQuestionTypeName(String questionTypeName) {
        long questionTypeId = questionTypeService.getQuestionTypeIdByName(questionTypeName);
        List<QuestionBank>  questionBankList= questionBankDao.getAllQuestionsByQuestionType(questionTypeId);
        return questionBankList;
    }

    /**
     * 创建问题
     *
     * 此方法用于创建一个新的问题，并将其保存到数据库中
     * 它利用了QuestionBankDao接口中的insertQuestionbank方法来实现这一功能
     *
     * @param requestQuestionBank 包含问题信息的对象
     * @return QuestionBank 创建的问题对象
     */
    public QuestionBank createQuestionBank(RequestQuestionBank requestQuestionBank) {
        QuestionBank questionbank = new QuestionBank();
        long newQuestionTypeID = questionTypeService.getQuestionTypeIdByName(requestQuestionBank.getQuestionTypeName());
        if (newQuestionTypeID == -1) {
            throw new RuntimeException("Question type not found");
        }

        questionBankPk id = new questionBankPk();
        // 获取当前最大的 QuestionID
        long maxID= questionBankDao.getMaxQuestionID(newQuestionTypeID)+1;
        System.out.println("maxID: " + maxID);

        // Assuming questionID is auto-generated, you can set it to 0 or any default value
        id.setQuestionId(maxID);
        id.setQuestionTypeId(newQuestionTypeID);

        BeanUtils.copyProperties(requestQuestionBank, questionbank);
        questionbank.setId(id);
        questionBankDao.insertQuestionBank(questionbank);

        // After insertion, the questionID should be populated
        questionbank.getId().setQuestionId(questionbank.getId().getQuestionId());
        int typeCount = questionBankDao.addQuestionCount(newQuestionTypeID);
        return questionbank;
    }

    /**
     * 更改问题使用状态
     *
     * 此方法用于更改问题使用状态，并将其保存到数据库中
     * 它利用了QuestionBankDao接口中的changeUseState方法来实现这一功能
     *
     * @param questionTypeId 问题类型ID
     * @param questionId 问题ID
     * @return Result 包含操作结果的对象
     */
    public Result changeUseState(long questionTypeId, long questionId) {
        return questionBankDao.changeUseState(questionTypeId, questionId);
    }

    /**
     * 删除问题
     *
     * 此方法用于删除问题，并将其从数据库中删除
     * 它利用了QuestionBankDao接口中的deleteQuestion方法来实现这一功能
     *
     * @param questionTypeId 问题类型ID
     * @param questionId 问题ID
     * @return Result 包含操作结果的对象
     */
    public Result deleteQuestion(long questionTypeId, long questionId) {
        int affectedRows = questionBankDao.deleteQuestion(questionTypeId, questionId);
        int typeCount = questionBankDao.subQuestionCount(questionTypeId);
        if(affectedRows > 0){
            return Result.success();
        }else{
            return Result.error("删除失败");
        }
    }

    /**
     * 更改问题
     *
     * 此方法用于更改问题，并将其保存到数据库中
     * 它利用了QuestionBankDao接口中的deleteQuestion和insertQuestionbank方法来实现这一功能
     *
     * @param requestQuestionBank 包含问题信息的对象
     * @return QuestionBank 更改后的问题对象
     */
    public QuestionBank changeQuestion(RequestQuestionBank requestQuestionBank) {
        //int deletedRows = questionBankDao.deleteQuestion(requestQuestionBank.getOldQuestionTypeId(), requestQuestionBank.getOldQuestionId());
        QuestionBank questionbank = new QuestionBank();

        long newQuestionTypeID = requestQuestionBank.getOldQuestionTypeId();
        // 获取当前最大的 QuestionID
        long newQuestionId = requestQuestionBank.getOldQuestionId();
        System.out.println("newQuestionId: " + newQuestionId);
        System.out.println("newQuestionTypeID: " + newQuestionTypeID);
        questionBankPk id = new questionBankPk();

        // Assuming questionID is auto-generated, you can set it to 0 or any default value
        id.setQuestionId(newQuestionId);
        id.setQuestionTypeId(newQuestionTypeID);

        BeanUtils.copyProperties(requestQuestionBank, questionbank);

        questionbank.setId(id);
        int updatedRows =questionBankDao.updateQuestionBank(questionbank);
        if(updatedRows > 0){

        }
        // After insertion, the questionID should be populated
        questionbank.getId().setQuestionId(questionbank.getId().getQuestionId());
        int typeCount = questionBankDao.addQuestionCount(newQuestionTypeID);
        return questionbank;
    }

}