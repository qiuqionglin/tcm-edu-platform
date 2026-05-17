package org.clzql.spring_admin.entity;

import lombok.Data;

/**
 * 历史问题
 */
@Data
public class HistoricalQuestions {

  private long dialogueId;
  private long questionId;
  private String studentId;
  private String teacherId;
  private long accountType;
  private java.sql.Timestamp time;
  private String questionContent;
  private String questionAnswer;


  public long getDialogueId() {
    return dialogueId;
  }

  public void setDialogueId(long dialogueId) {
    this.dialogueId = dialogueId;
  }


  public long getQuestionId() {
    return questionId;
  }

  public void setQuestionId(long questionId) {
    this.questionId = questionId;
  }


  public String getStudentId() {
    return studentId;
  }

  public void setStudentId(String studentId) {
    this.studentId = studentId;
  }


  public String getTeacherId() {
    return teacherId;
  }

  public void setTeacherId(String teacherId) {
    this.teacherId = teacherId;
  }


  public long getAccountType() {
    return accountType;
  }

  public void setAccountType(long accountType) {
    this.accountType = accountType;
  }


  public java.sql.Timestamp getTime() {
    return time;
  }

  public void setTime(java.sql.Timestamp time) {
    this.time = time;
  }


  public String getQuestionContent() {
    return questionContent;
  }

  public void setQuestionContent(String questionContent) {
    this.questionContent = questionContent;
  }


  public String getQuestionAnswer() {
    return questionAnswer;
  }

  public void setQuestionAnswer(String questionAnswer) {
    this.questionAnswer = questionAnswer;
  }

}
