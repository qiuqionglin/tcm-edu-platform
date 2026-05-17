package org.clzql.spring_admin.dto;

import lombok.Data;

/**
 * 答案类
 */
@Data
public class Answer {

    private int questionId;
    private int questionTypeId;
    private String diagnosisAnswer;
    private String prescriptionAnswer;
    private int diagnosisAnswerScore;
    private int prescriptionAnswerScore;

    public  int getQuestionId() {
        return questionId;
    }

    public void setQuestionId(int questionId) {
        this.questionId = questionId;
    }

    /**
     * 获取诊断答案
     *
     * @return 诊断答案
     */
    public String getDiagnosisAnswer() {
        return diagnosisAnswer;
    }

    /**
     * 设置诊断答案
     *
     * @param diagnosisAnswer 诊断答案
     */
    public void setDiagnosisAnswer(String diagnosisAnswer) {
        this.diagnosisAnswer = diagnosisAnswer;
    }

    /**
     * 获取处方答案
     *
     * @return 处方答案
     */
    public String getPrescriptionAnswer() {
        return prescriptionAnswer;
    }

    /**
     * 设置处方答案
     *
     * @param prescriptionAnswer 处方答案
     */
    public void setPrescriptionAnswer(String prescriptionAnswer) {
        this.prescriptionAnswer = prescriptionAnswer;
    }
}
