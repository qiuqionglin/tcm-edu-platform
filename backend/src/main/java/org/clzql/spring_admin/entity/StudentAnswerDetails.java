package org.clzql.spring_admin.entity;


import lombok.Data;

import java.util.List;
import java.util.Map;

/**
 * 学生答题详情
 */
@Data
public class StudentAnswerDetails {

  private String studentId;
  private long examId;
  private String endExamTime;
  private String startExamTime;
  private List<Map<String, Object>> answers;

  public String getStudentId() {
    return studentId;
  }

  public void setStudentId(String studentId) {
    this.studentId = studentId;
  }

  public long getExamId() {
    return examId;
  }

  public void setExamId(long examId) {
    this.examId = examId;
  }

  public String getEndExamTime() {
    return endExamTime;
  }

  public void setEndExamTime(String endExamTime) {
    this.endExamTime = endExamTime;
  }

  public String getStartExamTime() {
    return startExamTime;
  }

  public void setStartExamTime(String startExamTime) {
    this.startExamTime = startExamTime;
  }

  public List<Map<String, Object>> getAnswers() {
    return answers;
  }

  public void setAnswers(List<Map<String, Object>> answers) {
    this.answers = answers;
  }

}
