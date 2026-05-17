package org.clzql.spring_admin.service.impl;

import org.clzql.spring_admin.dto.QuestionTypeDao;
import org.clzql.spring_admin.entity.QuestionTypes;
import org.clzql.spring_admin.dto.ResultBoolean;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class QuestionTypeService {

    @Autowired
    private QuestionTypeDao questionTypeDao;

    /**
     * 根据名称获取问题类型ID
     * 此方法用于通过问题类型的名称查询其对应的ID，便于在只知道问题类型名称时，获取具体的数据库标识
     *
     * @param name 问题类型的名称，用于查询对应的ID
     * @return 如果找到对应的问题类型，则返回其ID；否则返回-1，表示未找到
     */
    public long getQuestionTypeIdByName(String name) {
        System.out.println("name: " + name);
        QuestionTypes questionType = questionTypeDao.getQuestionTypeByName(name);
        System.out.println("questionType: " + questionType);
        if (questionType != null) {
            return questionType.getQuestionTypeId();
        }
        return -1;
    }

    /**
     * 获取所有问题类型
     *
     * @return 包含所有问题类型的列表
     */
    public ResultBoolean getAllQuestionTypes(){

        return new ResultBoolean(true,questionTypeDao.showQuestionType());
    }

    /**
     * 添加问题类型
     *
     * @param questionBankTypeName 问题类型的名称
     * @return 如果添加成功，则返回包含添加的问题类型的对象；否则返回null
     */
    public ResultBoolean addQuestionBankType(String questionBankTypeName){
        int id=questionTypeDao.getQuestionIdTypeByName(questionBankTypeName);
        if (id==0) {
            long maxQuestionTypeID = questionTypeDao.getMaxQuestionTypeId() + 1;
            QuestionTypes questionTypes = new QuestionTypes();
            questionTypes.setQuestionTypeId(maxQuestionTypeID);
            questionTypes.setQuestionTypeName(questionBankTypeName);
            questionTypes.setQuestionCount(0);
            questionTypes.setIsEnabled(0);
            int addRows = questionTypeDao.addQuestionType(questionBankTypeName);
            if (addRows > 0) {
                return new ResultBoolean(true, questionTypes);
            } else {
                return new ResultBoolean(false, null);
            }
        }
        else {
            return new ResultBoolean(false, "重复创建题库");
        }
    }

    /**
     * 删除问题类型
     *
     * @param questionBankTypeID 问题类型的ID
     * @return 如果删除成功，则返回true；否则返回false
     */
    public ResultBoolean deleteQuestionType(int questionBankTypeID){
        int deleteRows=questionTypeDao.deleteQuestionType(questionBankTypeID);
        if(deleteRows>0){
            return new ResultBoolean(true,null);
        }else{
            return new ResultBoolean(false,null);
        }
    }

    /**
     * 更新问题类型的启用状态
     *
     * @param questionBankTypeId 问题类型的ID
     * @return 如果更新成功，则返回true；否则返回false
    */
    public ResultBoolean updateQuestionTypeIsEnabled(int questionBankTypeId){
        int updateRows=questionTypeDao.updateQuestionTypeIsEnabled(questionBankTypeId);
        if(updateRows>0){
            return new ResultBoolean(true,null);
        }else{
            return new ResultBoolean(false,null);
        }
    }
}