package org.clzql.spring_admin.entity;


import lombok.Data;

/**
 * 考试类
 */
@Data
public class Exams {

  private long examId;
  private long paperId;
  private String examName;
  private String creatorTeacherId;
  private java.sql.Timestamp creationDate;
  private java.sql.Timestamp startTime;
  private java.sql.Timestamp endTime;
  private long status;


  public long getExamId() {
    return examId;
  }

  public void setExamId(long examId) {
    this.examId = examId;
  }


  public long getPaperId() {
    return paperId;
  }

  public void setPaperId(long paperId) {
    this.paperId = paperId;
  }


  public String getExamName() {
    return examName;
  }

  public void setExamName(String examName) {
    this.examName = examName;
  }


  public String getCreatorTeacherId() {
    return creatorTeacherId;
  }

  public void setCreatorTeacherId(String creatorTeacherId) {
    this.creatorTeacherId = creatorTeacherId;
  }


  public java.sql.Timestamp getCreationDate() {
    return creationDate;
  }

  public void setCreationDate(java.sql.Timestamp creationDate) {
    this.creationDate = creationDate;
  }


  public java.sql.Timestamp getStartTime() {
    return startTime;
  }

  public void setStartTime(java.sql.Timestamp startTime) {
    this.startTime = startTime;
  }


  public java.sql.Timestamp getEndTime() {
    return endTime;
  }

  public void setEndTime(java.sql.Timestamp endTime) {
    this.endTime = endTime;
  }


  public long getStatus() {
    return status;
  }

  public void setStatus(long status) {
    this.status = status;
  }

}
