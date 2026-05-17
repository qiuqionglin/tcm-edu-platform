package org.clzql.spring_admin.entity;


import lombok.Data;
import org.clzql.spring_admin.dto.questionBankPk;

/**
 * 题库题目类
 */
@Data
public class QuestionBank {

  private questionBankPk id;
  private String stem;
  private String diagnosisAnswer;
  private String prescriptionAnswer;
  private long diagnosisScore;
  private long prescriptionScore;
  private long score;
  private long isEnabled;

  private String questionTypeName;

  public String getStem() {
    return stem;
  }

  public void setStem(String stem) {
    this.stem = stem;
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


  public long getScore() {
    return score;
  }

  public void setScore(long score) {
    this.score = score;
  }


  public long getIsEnabled() {
    return isEnabled;
  }

  public void setIsEnabled(long isEnabled) {
    this.isEnabled = isEnabled;
  }



}
