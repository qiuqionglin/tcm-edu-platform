package org.clzql.spring_admin.entity;


/**
 * 学生训练情况
 */
public class StudentTrainingStatus {

  private String studentId;
  private long questionTypeId;
  private long questionId;
  private String diagnosisAnswer;
  private String prescriptionAnswer;
  private long isIncludedInWrongSet;
  private long diagnosisScore;
  private long prescriptionScore;


  public String getStudentId() {
    return studentId;
  }

  public void setStudentId(String studentId) {
    this.studentId = studentId;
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


  public String getDiagnosisAnswer() {
    return diagnosisAnswer;
  }

  public void setDiagnosisAnswer(String diagnosisAnswer) {
    this.diagnosisAnswer = diagnosisAnswer;
  }


  public String getPrescriptionAnswer() {
    return prescriptionAnswer;
  }

  public void setPrescriptionAnswer(String prescriptionAnswer) {
    this.prescriptionAnswer = prescriptionAnswer;
  }


  public long getIsIncludedInWrongSet() {
    return isIncludedInWrongSet;
  }

  public void setIsIncludedInWrongSet(long isIncludedInWrongSet) {
    this.isIncludedInWrongSet = isIncludedInWrongSet;
  }


  public long getDiagnosisScore() {
    return diagnosisScore;
  }

  public void setDiagnosisScore(long diagnosisScore) {
    this.diagnosisScore = diagnosisScore;
  }


  public long getPrescriptionScore() {
    return prescriptionScore;
  }

  public void setPrescriptionScore(long prescriptionScore) {
    this.prescriptionScore = prescriptionScore;
  }

}
