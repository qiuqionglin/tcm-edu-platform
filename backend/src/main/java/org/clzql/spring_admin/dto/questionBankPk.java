package org.clzql.spring_admin.dto;

import lombok.Data;

@Data
public class questionBankPk {

    private long questionTypeId;
    private long questionId;

    public questionBankPk(long questionTypeId, long questionId) {
        this.questionTypeId = questionTypeId;
        this.questionId = questionId;
    }

    public questionBankPk() {
    }

    public long getQuestionTypeId() {
        return questionTypeId;
    }

    public void setQuestionTypeId(long questionTypeId) {
        this.questionTypeId = questionTypeId;
    }

    public long getQuestionId() {
        return questionId;
    }

    public void setQuestionId(long questionId) {
        this.questionId = questionId;
    }
}
