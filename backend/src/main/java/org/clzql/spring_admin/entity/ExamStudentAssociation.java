package org.clzql.spring_admin.entity;


import lombok.Data;

/**
 * 考试学生关联表
 */
@Data
public class ExamStudentAssociation {

  private long examId;
  private String studentId;


  public long getExamId() {
    return examId;
  }

  public void setExamId(long examId) {
    this.examId = examId;
  }


  public String getStudentId() {
    return studentId;
  }

  public void setStudentId(String studentId) {
    this.studentId = studentId;
  }

}
