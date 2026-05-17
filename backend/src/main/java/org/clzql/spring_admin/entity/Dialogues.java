package org.clzql.spring_admin.entity;


import lombok.Data;

/**
 * 对话类
 */
@Data
public class Dialogues {

  private long dialogueId;
  private String studentId;
  private String teacherId;
  private java.sql.Timestamp createTime;
  private long accountType;


  public long getDialogueId() {
    return dialogueId;
  }

  public void setDialogueId(long dialogueId) {
    this.dialogueId = dialogueId;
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


  public java.sql.Timestamp getCreateTime() {
    return createTime;
  }

  public void setCreateTime(java.sql.Timestamp createTime) {
    this.createTime = createTime;
  }


  public long getAccountType() {
    return accountType;
  }

  public void setAccountType(long accountType) {
    this.accountType = accountType;
  }

}
