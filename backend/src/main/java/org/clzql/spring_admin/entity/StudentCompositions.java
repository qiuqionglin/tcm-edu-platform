package org.clzql.spring_admin.entity;

/**
 * 学生班级组成
 */
public class StudentCompositions {

  private long classId;
  private String studentId;


  public long getClassId() {
    return classId;
  }

  public void setClassId(long classId) {
    this.classId = classId;
  }


  public String getStudentId() {
    return studentId;
  }

  public void setStudentId(String studentId) {
    this.studentId = studentId;
  }

}
