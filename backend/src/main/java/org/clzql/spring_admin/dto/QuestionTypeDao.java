package org.clzql.spring_admin.dto;

import org.clzql.spring_admin.entity.QuestionTypes;
import org.clzql.spring_admin.mapper.QuestionTypeMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class QuestionTypeDao {

    @Autowired
    private QuestionTypeMapper questionTypeMapper;

    public QuestionTypes getQuestionTypeByName(String name) {
        return questionTypeMapper.getQuestionTypeByName(name);
    }

    public int getQuestionIdTypeByName(String name){
        return questionTypeMapper.getQuestionIdTypeByName(name);
    }

    public List<QuestionTypes> showQuestionType(){
        return questionTypeMapper.showQuestionType();
    }

    public long getMaxQuestionTypeId(){
        return questionTypeMapper.getMaxQuestionTypeId();
    }
    public int addQuestionType(String questionTypeName) {
        return questionTypeMapper.addQuestionType(questionTypeName);
    }

    public int deleteQuestionType(long questionTypeID) {
        return questionTypeMapper.deleteQuestionType(questionTypeID);
    }

    public int updateQuestionTypeIsEnabled(long QuestionTypeID){
        return questionTypeMapper.updateQuestionTypeIsEnabled(QuestionTypeID);
    }
}