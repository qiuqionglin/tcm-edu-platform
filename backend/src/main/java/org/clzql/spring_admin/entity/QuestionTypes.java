package org.clzql.spring_admin.entity;

import jakarta.persistence.Column;
import lombok.Data;

/**
 * 题库类型
 */
@Data
public class QuestionTypes {

  @Column(name = "question_type_id")
  private long questionTypeId;

  @Column(name = "question_type_name")
  private String questionTypeName;

  @Column(name = "question_count")
  private long questionCount;

  @Column(name = "is_enabled")
  private long isEnabled;


  public long getQuestionTypeId() {
    return questionTypeId;
  }

  public void setQuestionTypeId(long questionTypeId) {
    this.questionTypeId = questionTypeId;
  }


  public String getQuestionTypeName() {
    return questionTypeName;
  }

  public void setQuestionTypeName(String questionTypeName) {
    this.questionTypeName = questionTypeName;
  }


  public long getQuestionCount() {
    return questionCount;
  }

  public void setQuestionCount(long questionCount) {
    this.questionCount = questionCount;
  }


  public long getIsEnabled() {
    return isEnabled;
  }

  public void setIsEnabled(long isEnabled) {
    this.isEnabled = isEnabled;
  }

}
