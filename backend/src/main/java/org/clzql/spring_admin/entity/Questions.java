package org.clzql.spring_admin.entity;


import lombok.Data;

/**
 * 试卷题目
 */
@Data
public class Questions {

  private long paperId;
  private long questionTypeId;
  private long questionId;


  public long getPaperId() {
    return paperId;
  }

  public void setPaperId(long paperId) {
    this.paperId = paperId;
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
